package com.sshborg.data.ssh

import com.sshborg.BuildConfig
import com.jcraft.jsch.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.ByteArrayInputStream
import java.util.Properties

/**
 * Wraps JSch to provide coroutine-friendly SSH sessions.
 */
object SshManager {

    /** How wide ssh-keygen wraps the body of an OpenSSH private key. PEM would say 64. */
    private const val OPENSSH_PEM_WIDTH = 70

    /**
     * The address to dial for [hostname] when a family has been asked for, or the name itself.
     *
     * Returning the name is what this app has always done and what `auto` keeps doing: the
     * resolver picks, and on Android that means IPv6 first. A host that has asked for a family
     * gets the first address of it, and the *name* if that family has nothing — a preference is
     * not worth failing a connection over.
     *
     * Only mosh has a reason to care, and the reason is in [SshConnectionParams.addressFamily]: a
     * mosh session is bound to the family it was born on. Resolving here rather than twice also
     * closes something that was merely unlikely before — the handover gives mosh no address, so it
     * used to resolve the name again and could in principle have landed on a different one than
     * SSH had used.
     */
    private fun preferredAddress(hostname: String, family: String): String {
        if (family != "ipv4" && family != "ipv6") return hostname
        val wanted = if (family == "ipv4") java.net.Inet4Address::class.java
        else java.net.Inet6Address::class.java
        return runCatching {
            java.net.InetAddress.getAllByName(hostname)
                .firstOrNull { wanted.isInstance(it) }
                ?.hostAddress
                ?: hostname
        }.getOrDefault(hostname)
    }

    /**
     * The body of an OpenSSH private key, broken into lines the way ssh-keygen breaks them.
     *
     * The breaking is done here instead of by `Base64.getMimeEncoder(width, …)` because MIME wants
     * a line length that is a multiple of four and the JDK rounds a request down to one — asking
     * it for 70 quietly returns 68, measured. OpenSSH does not follow that rule: it cuts the
     * encoded string every 70 characters whatever that lands on. So the only way to match the file
     * ssh-keygen writes is to encode it unbroken and break it afterwards.
     */
    private fun opensshPemBody(bytes: ByteArray): String =
        java.util.Base64.getEncoder().encodeToString(bytes)
            .chunked(OPENSSH_PEM_WIDTH).joinToString("\n")

    /**
     * Blocking JSch calls run here rather than in the caller's scope. A socket read cannot be
     * interrupted, so a connect stuck in one would hold a cancelled caller until it returned —
     * which, through a jump host, is never. Off the caller's job tree the caller leaves at
     * once and [ConnectGuard.abort] takes the half-built chain down behind it.
     */
    private val connectScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** How often the watchdog looks at the clock. */
    private const val DEADLINE_TICK_MS = 250L

    /** How long the liveness probe waits for the jump host to grant a channel. */
    private const val PROBE_MS = 5_000

    /**
     * Holds the sessions an attempt has opened so far, so they can be closed from outside.
     *
     * Closing them is the only way to end a stuck connect: JSch applies its read timeout only
     * when [com.jcraft.jsch.Proxy.getSocket] hands it a real socket, and a hop tunnelled
     * through [JumpProxy] has none — so the handshake with the final host of a jump chain
     * waits on a pipe with no deadline of any kind.
     */
    private class ConnectGuard(
        private val onHostKeyVerify: (hostname: String, fingerprint: String, keyLine: String, changed: Boolean) -> Boolean,
        private val onPasswordNeeded: ((hostname: String, banner: String?, retry: Boolean) -> String?)? = null,
    ) {
        private val sessions = mutableListOf<Session>()
        private val jumpHops = mutableListOf<Session>()
        private var aborted = false

        /** Set while a host-key dialog is up, so the user's own thinking time isn't counted. */
        @Volatile var waitingForUser = false

        /** True when the watchdog, and not the caller, ended the attempt. */
        @Volatile var timedOut = false

        /** What the attempt was last seen doing, and the thread doing it. */
        @Volatile private var stage = "starting"
        @Volatile private var worker: Thread? = null
        @Volatile private var stuck: Throwable? = null

        /** What the liveness probe found, when one was run. */
        @Volatile private var jumpAnswered: Boolean? = null

        /**
         * Marks the stage the attempt has reached. Cheap on purpose — it runs on the connect
         * path — and it is the only thing that can tell the four ways a jump connect stalls
         * apart afterwards: the TCP connect to the bastion, the bastion's own handshake, the
         * tunnel being opened, and the handshake with the final host.
         */
        fun at(stage: String) {
            this.stage = stage
            worker = Thread.currentThread()
        }

        /**
         * Photographs the blocked thread. Must run *before* [abort], which unblocks it: a
         * moment later the interesting frame is gone and the stack shows the unwinding.
         */
        fun captureStuckFrame() {
            val frames = worker?.stackTrace ?: return
            stuck = Throwable("blocked while $stage").apply { stackTrace = frames }
        }

        /**
         * Asks the last jump hop for a channel, to find out whether it is still talking to us
         * at all. It answers the one question the stack alone cannot: a stall waiting for the
         * final host means either that the host stayed silent, or that the way back from the
         * jump host closed while we waited — the same symptom, two different machines at
         * fault. Must run before [abort], while the hop is still connected.
         */
        fun probeJumpLiveness() {
            val hop = synchronized(this) { jumpHops.lastOrNull() } ?: return
            jumpAnswered = runCatching {
                val channel = hop.openChannel("session")
                try { channel.connect(PROBE_MS) } finally { runCatching { channel.disconnect() } }
                true
            }.getOrDefault(false)
        }

        /** The failure to report, carrying the stage in its message and the frames as cause. */
        val timeoutError: JSchException
            get() {
                val verdict = when (jumpAnswered) {
                    true  -> " (the jump host was still answering, the host itself was not)"
                    false -> " (the jump host had stopped answering too)"
                    null  -> ""
                }
                return JSchException("Connection timed out while $stage$verdict", stuck)
            }

        /** The host-key callback, wrapped so it stops the clock for as long as it blocks. */
        val verify: (String, String, String, Boolean) -> Boolean = { hostname, fingerprint, keyLine, changed ->
            waitingForUser = true
            try { onHostKeyVerify(hostname, fingerprint, keyLine, changed) } finally { waitingForUser = false }
        }

        /**
         * Asks for a password mid-connect, with the server's banner if it sent one. Null when
         * nothing can be asked — no caller took the question — or when the person cancelled.
         *
         * Wrapped like [verify], and for the same reason: reading a banner and typing a password
         * is thinking time, and the watchdog must not spend the connection's budget on it.
         */
        val askPassword: (String, String?, Boolean) -> String? = { hostname, banner, retry ->
            val ask = onPasswordNeeded
            if (ask == null) null else {
                waitingForUser = true
                try { ask(hostname, banner, retry) } finally { waitingForUser = false }
            }
        }

        @Synchronized fun track(session: Session) {
            if (aborted) runCatching { session.disconnect() } else sessions.add(session)
        }

        /** As [track], but the hop is also the one the liveness probe will question. */
        @Synchronized fun trackJump(session: Session) {
            track(session)
            if (!aborted) jumpHops.add(session)
        }

        /** Closes everything opened so far; safe to call more than once. */
        @Synchronized fun abort() {
            aborted = true
            sessions.forEach { runCatching { it.disconnect() } }
            sessions.clear()
            jumpHops.clear()
        }
    }

    /**
     * The banner the servers send before letting anyone in, and the password the person types
     * when the server asks for one.
     *
     * Both belong to the attempt rather than to a single hop. The banner, because it arrives
     * during authentication and must be in front of the person *before* they type — which is
     * the whole reason the prompt is raised from in here instead of before the connect. The
     * password, because a jump host without credentials of its own borrows the target's (see
     * [parseJumpHosts]): asked once, used by every hop, exactly as a saved password is.
     */
    private class InteractivePassword(private val guard: ConnectGuard) {
        private var banner: String? = null
        private var value: String? = null
        private var asked = false

        /** Keeps what a server said, in the order it was said. */
        fun noteBanner(message: String?) { banner = SshManager.appendBanner(banner, message) }

        /** The answer already given, asking for one if nothing has been asked yet. */
        fun get(hostname: String): String? {
            if (!asked) ask(hostname)
            return value
        }

        /** Asks again, telling the prompt that what it gave last time was refused. */
        fun ask(hostname: String): String? {
            value = guard.askPassword(hostname, banner, asked)
            asked = true
            return value
        }
    }

    /**
     * One banner after another, as something that can be read on a screen.
     *
     * A banner travels with CR LF line endings, which would show as a blank line between every
     * line, and nothing says a server sends only one. Trailing blank lines go — most banners end
     * with one — while blank lines inside stay: a banner is usually laid out on purpose.
     */
    internal fun appendBanner(current: String?, incoming: String?): String? {
        val text = incoming?.replace("\r\n", "\n")?.replace('\r', '\n')?.trimEnd() ?: return current
        if (text.isBlank()) return current
        return if (current.isNullOrEmpty()) text else current + "\n" + text
    }

    /**
     * Runs one connect attempt under a deadline, off the caller's job tree.
     *
     * Two things end it early: the watchdog, when the attempt has spent its budget, and the
     * caller being cancelled — the X in the connecting overlay. Both land on
     * [ConnectGuard.abort]: closing the sockets is what unblocks the JSch thread, which no
     * cancellation can reach on its own, and it also keeps a cancelled attempt from leaving an
     * authenticated session behind on the jump host.
     */
    private suspend fun <T> guardedConnect(
        params: SshConnectionParams,
        onHostKeyVerify: (hostname: String, fingerprint: String, keyLine: String, changed: Boolean) -> Boolean,
        onPasswordNeeded: ((hostname: String, banner: String?, retry: Boolean) -> String?)? = null,
        block: suspend (ConnectGuard) -> T,
    ): T {
        val guard = ConnectGuard(onHostKeyVerify, onPasswordNeeded)
        // A hop's worth of handshake on top of the base budget for every jump in the chain.
        val budgetMs = 30_000L + 15_000L * params.jumpHosts.size
        // One attempt, deliberately: retrying automatically would paper over the stall while
        // we are still working out which machine causes it, and a failure nobody sees is a
        // failure nobody can diagnose. The retry belongs here once that is settled.
        val work = connectScope.async { block(guard) }
        val watchdog = connectScope.launch {
            var left = budgetMs
            while (left > 0) {
                delay(DEADLINE_TICK_MS)
                if (!guard.waitingForUser) left -= DEADLINE_TICK_MS
            }
            if (!work.isActive) return@launch
            guard.timedOut = true
            guard.captureStuckFrame()
            guard.probeJumpLiveness()
            guard.abort()
        }
        try {
            val session = work.await()
            // The watchdog can fire in the instant the attempt finishes; it is already closing
            // what we are holding, so don't hand the caller a session on its way out.
            if (guard.timedOut) throw guard.timeoutError
            return session
        } catch (e: Throwable) {
            guard.abort()
            work.cancel()
            if (guard.timedOut && e !is CancellationException) throw guard.timeoutError
            throw e
        } finally {
            watchdog.cancel()
        }
    }

    /**
     * Opens an interactive shell session.
     */
    suspend fun openShell(
        params: SshConnectionParams,
        termType: String = "xterm-256color",
        columns: Int = 80,
        rows: Int = 24,
        onPasswordNeeded: ((hostname: String, banner: String?, retry: Boolean) -> String?)? = null,
        onHostKeyVerify: (hostname: String, fingerprint: String, keyLine: String, changed: Boolean) -> Boolean,
    ): ShellSession = guardedConnect(params, onHostKeyVerify, onPasswordNeeded) { guard -> runInterruptible {

        val (session, dialled, jumpSessions, newJumpKeyLines, newJumpHostKeyUpdates, forwards) = createSession(params, guard)

        val channel = session.openChannel("shell") as ChannelShell
        channel.setPtyType(termType)
        channel.setPtySize(columns, rows, columns * 8, rows * 16)
        channel.setAgentForwarding(params.agentForwarding)

        // Stdout: initialise JSch's internal pipe BEFORE connecting so no bytes are lost.
        val channelInput = channel.inputStream

        // Stdin: write straight to the channel's output stream. We deliberately do NOT use
        // channel.setInputStream(PipedInputStream): that spawns a JSch helper thread that
        // reads our pipe, and PipedInputStream tracks the *writer* thread. Since each
        // sendInput() writes from a fresh Dispatchers.IO coroutine, once such a transient
        // thread is reclaimed by the pool the JSch stdin thread (blocked in read()) throws
        // "Pipe broken" and dies — silently killing input on a backgrounded session after it
        // is resumed, while the channel still reports connected. Writing directly avoids the
        // helper thread and the writer-thread tracking entirely.
        val channelOutput = channel.outputStream

        guard.at("opening the shell")
        channel.connect(10_000)

        val hostKeyLine = buildKnownHostsLine(session.hostKey)
        ShellSession(session, channel, channelInput, channelOutput, params.hostname, hostKeyLine, jumpSessions, newJumpKeyLines, newJumpHostKeyUpdates, dialled, forwards, Negotiated.of(session))
    } }

    /**
     * Opens an SFTP session.
     */
    suspend fun openSftp(
        params: SshConnectionParams,
        onPasswordNeeded: ((hostname: String, banner: String?, retry: Boolean) -> String?)? = null,
        onHostKeyVerify: (hostname: String, fingerprint: String, keyLine: String, changed: Boolean) -> Boolean,
    ): SftpSession = guardedConnect(params, onHostKeyVerify, onPasswordNeeded) { guard ->

        // SFTP has no use for the address it was dialled at; only mosh does.
        val (session, _, jumpSessions, newJumpKeyLines, newJumpHostKeyUpdates, forwards) =
            runInterruptible { createSession(params, guard) }

        val channel = runInterruptible {
            guard.at("opening the SFTP channel")
            (session.openChannel("sftp") as com.jcraft.jsch.ChannelSftp).also { it.connect(10_000) }
        }

        // Tighter than the attempt's own deadline: the transport is up by now, so a pwd that
        // doesn't come back means the SFTP channel itself is wedged.
        val homePath = withTimeoutOrNull(5_000) {
            runInterruptible { guard.at("reading the remote home directory"); runCatching { channel.pwd() }.getOrDefault("/") }
        } ?: run {
            guard.captureStuckFrame()
            guard.abort()
            throw guard.timeoutError
        }
        val hostKeyLine = buildKnownHostsLine(session.hostKey)
        SftpSession(session, channel, params.hostname, hostKeyLine, jumpSessions, newJumpKeyLines, newJumpHostKeyUpdates, homePath, forwards, Negotiated.of(session))
    }

    private data class SessionResult(
        val session: Session,
        /**
         * The address the session was dialled at: the name, or a literal when a family was asked
         * for. Carried out of here because mosh needs the address SSH actually used, not the name
         * resolved a second time.
         */
        val dialled: String,
        val jumpSessions: List<Session>,
        /** New host-key lines for simple-mode jump hops (no prior stored key). */
        val newJumpKeyLines: List<String>,
        /**
         * New host-key lines for host-list-mode jump hops: pairs of (hostId, keyLine).
         * The caller should persist each keyLine to the corresponding HostEntity.
         */
        val newJumpHostKeyUpdates: List<Pair<Long, String>>,
        /** What became of each forwarding rule. See [ForwardOutcome]. */
        val forwards: List<ForwardOutcome>,
    )

    /**
     * Shared session setup: auth, known hosts, config, keepalives, connect.
     */
    private fun createSession(
        params: SshConnectionParams,
        guard: ConnectGuard,
    ): SessionResult {
        // Asked for at most once, and only if some server asks us for a password.
        val typed = InteractivePassword(guard)

        // ── 1. Build jump-host chain ────────────────────────────────────────────
        val jumpSessions = mutableListOf<Session>()
        val newJumpKeyLines = mutableListOf<String>()
        val newJumpHostKeyUpdates = mutableListOf<Pair<Long, String>>()
        var proxy: com.jcraft.jsch.Proxy? = null

        for ((hop, jump) in params.jumpHosts.withIndex()) {
            // Use per-hop auth if provided (host-list mode), otherwise fall back to target auth
            val jumpAuth = jump.auth ?: params.auth

            val jumpJsch = JSch()
            if (jumpAuth is SshAuth.PublicKey) {
                jumpJsch.addIdentity(
                    "key",
                    jumpAuth.privateKeyPem.toByteArray(),
                    null,
                    jumpAuth.passphrase?.toByteArray(),
                )
            }
            if (!jump.knownHostsEntry.isNullOrBlank()) {
                jumpJsch.setKnownHosts(ByteArrayInputStream(jump.knownHostsEntry.toByteArray()))
            }

            val jumpSession = jumpJsch.getSession(jump.username ?: params.username, jump.host, jump.port)
            guard.trackJump(jumpSession)
            if (proxy != null) jumpSession.setProxy(proxy)

            jumpSession.setUserInfo(object : UserInfo, UIKeyboardInteractive {
                private var passwordUsed = false
                private var kbiUsed = false
                override fun getPassphrase(): String? = null
                override fun getPassword(): String? = when (jumpAuth) {
                    is SshAuth.Password -> jumpAuth.password
                    // Simple mode: this hop has no credentials of its own and borrows the
                    // target's, which here means the one being typed during this attempt.
                    SshAuth.Interactive -> typed.get(jump.host)
                    else -> null
                }
                override fun promptPassword(message: String?): Boolean {
                    if (passwordUsed) return false
                    passwordUsed = true
                    return when (jumpAuth) {
                        is SshAuth.Password -> true
                        SshAuth.Interactive -> typed.get(jump.host) != null
                        else -> false
                    }
                }
                override fun promptPassphrase(message: String?) = false
                override fun promptYesNo(message: String?): Boolean {
                    val fp = fingerprintOf(jumpJsch, jumpSession.hostKey, message)
                    val line = buildKnownHostsLine(jumpSession.hostKey)
                    return guard.verify(jump.host, fp, line, KnownHosts.identityChanged(jump.knownHostsEntry, line))
                }
                override fun showMessage(message: String?) = typed.noteBanner(message)
                override fun promptKeyboardInteractive(
                    destination: String?, name: String?, instruction: String?,
                    prompt: Array<out String>?, echo: BooleanArray?,
                ): Array<String>? {
                    if (prompt.isNullOrEmpty()) return arrayOf()
                    if (kbiUsed) return null
                    val pw = when (jumpAuth) {
                        is SshAuth.Password -> jumpAuth.password
                        SshAuth.Interactive -> typed.get(jump.host)
                        else -> null
                    } ?: return null
                    kbiUsed = true
                    return Array(prompt.size) { pw }
                }
            })

            val jumpConfig = Properties().apply {
                // `ask`, as for the machine at the end of the chain. A hop used to be `yes` once
                // it had a key pinned, which meant a hop whose key had changed was refused by JSch
                // with its own English sentence and no dialog at all — while the destination, the
                // machine that matters most, asked. Strictness that cannot be answered is not
                // protection: the way out of it was "reset accepted host keys", which throws every
                // pin away. Asked, it is a dialog that names the hop, says in red that this is not
                // the key that was saved, and replaces that key only if the person says so.
                setProperty("StrictHostKeyChecking", "ask")
                setProperty("PreferredAuthentications", when (jumpAuth) {
                    is SshAuth.PublicKey -> "publickey"
                    is SshAuth.Password, SshAuth.Interactive -> "password,keyboard-interactive"
                })
                setProperty("HashKnownHosts", "no")
                setProperty("TCPKeepAlive", "yes")
                applyOurPreferences(this)
                if (params.allowLegacyCiphers) applyLegacyCiphers(this)
            }
            jumpSession.setConfig(jumpConfig)
            jumpSession.setServerAliveInterval(15_000)
            jumpSession.setServerAliveCountMax(20)

            // The read timeout connect() leaves behind is deliberately kept — see the note on
            // the target session below.
            guard.at(if (proxy == null) "connecting to jump host ${hop + 1}"
                     else "connecting to jump host ${hop + 1} through the previous hop")
            jumpSession.connect(20_000)

            // Collect the hop's key unless it is already the pinned one: nothing pinned, a
            // second algorithm, or a key the person has just accepted in place of the old one.
            val hopKey = buildKnownHostsLine(jumpSession.hostKey)
            if (!KnownHosts.isPinned(jump.knownHostsEntry, hopKey)) {
                val keyLine = hopKey
                if (jump.hostId != null) {
                    // Host-list mode: associate key update with the jump host entity
                    newJumpHostKeyUpdates.add(jump.hostId to keyLine)
                } else {
                    // Simple mode: accumulate in list; ViewModel saves to target's jumpHostKeys
                    newJumpKeyLines.add(keyLine)
                }
            }

            jumpSessions.add(jumpSession)

            // Create a proxy that tunnels through this jump session to the next hop
            proxy = JumpProxy(jumpSession)
        }

        // ── 2. Connect the real target session (possibly through the jump chain) ──
        val jsch = JSch()

        if (params.auth is SshAuth.PublicKey) {
            jsch.addIdentity(
                "key",
                params.auth.privateKeyPem.toByteArray(),
                null,
                params.auth.passphrase?.toByteArray(),
            )
        }

        if (!params.knownHostsEntry.isNullOrBlank()) {
            jsch.setKnownHosts(ByteArrayInputStream(params.knownHostsEntry.toByteArray()))
        }

        // The address we actually dial. Normally the name, left to the resolver as it always has
        // been; an address of a chosen family when a host asked for one, which only mosh has a
        // reason to. See [preferredAddress] for why the name still does the vouching.
        val dialled = if (proxy != null) params.hostname
        else preferredAddress(params.hostname, params.addressFamily)

        val session = jsch.getSession(params.username, dialled, params.port)
        guard.track(session)
        // Connect to the address, check the host key under the name. Without this a host whose
        // family is chosen would be dialled as a literal, find nothing under that literal in its
        // own pinned known-hosts entry, and ask to trust the server all over again — turning a
        // preference about routing into a hole in the one check that says the server is the server.
        if (dialled != params.hostname) session.setHostKeyAlias(params.hostname)
        if (proxy != null) session.setProxy(proxy)

        // Tag the session with the jump sessions so ShellSession/SftpSession can clean them up
        session.setUserInfo(object : UserInfo, UIKeyboardInteractive {
            private var passwordUsed = false
            private var kbiUsed = false
            override fun getPassphrase(): String? = null
            override fun getPassword(): String? = when (params.auth) {
                is SshAuth.Password -> params.auth.password
                SshAuth.Interactive -> typed.get(params.hostname)
                else -> null
            }
            override fun promptPassword(message: String?): Boolean {
                // A password the person types can be asked for again: being asked a second time
                // means the server refused the first, and the prompt says so. A saved one is
                // offered once and then given up on, or a wrong password would be sent until
                // the server's own limit stopped us.
                if (params.auth is SshAuth.Interactive) {
                    val pw = if (passwordUsed) typed.ask(params.hostname) else typed.get(params.hostname)
                    passwordUsed = true
                    return pw != null
                }
                if (passwordUsed) return false
                passwordUsed = true
                return params.auth is SshAuth.Password
            }
            override fun promptPassphrase(message: String?) = false
            override fun promptYesNo(message: String?): Boolean {
                val fp = fingerprintOf(jsch, session.hostKey, message)
                val line = buildKnownHostsLine(session.hostKey)
                // Whether this is a host being introduced or the host we pinned offering a
                // different key. The dialog has to say which, and saying yes has to mean
                // something different in each case — see [KnownHosts].
                return guard.verify(params.hostname, fp, line, KnownHosts.identityChanged(params.knownHostsEntry, line))
            }
            // Where the banner arrives: during authentication, which is why the prompt for a
            // password that is not saved anywhere is raised from in here (see [SshAuth.Interactive]).
            override fun showMessage(message: String?) = typed.noteBanner(message)
            // Servers with `PasswordAuthentication no` but `KbdInteractiveAuthentication yes`
            // deliver the typed password over keyboard-interactive; answer its prompt(s) with it.
            override fun promptKeyboardInteractive(
                destination: String?, name: String?, instruction: String?,
                prompt: Array<out String>?, echo: BooleanArray?,
            ): Array<String>? {
                if (prompt.isNullOrEmpty()) return arrayOf()   // info-only round: continue
                val pw = when (params.auth) {
                    // A second round means the server refused what we sent, so ask again —
                    // this is the only method some servers offer, and then it is here that the
                    // person is asked at all.
                    SshAuth.Interactive ->
                        if (kbiUsed) typed.ask(params.hostname) else typed.get(params.hostname)
                    is SshAuth.Password ->
                        if (kbiUsed) null else params.auth.password  // don't retry a wrong password forever
                    else -> null
                } ?: return null
                kbiUsed = true
                return Array(prompt.size) { pw }
            }
        })

        val config = Properties().apply {
            setProperty("StrictHostKeyChecking", "ask")
            setProperty("PreferredAuthentications", when (params.auth) {
                is SshAuth.PublicKey -> "publickey"
                is SshAuth.Password, SshAuth.Interactive -> "password,keyboard-interactive"
            })
            setProperty("HashKnownHosts", "no")
            setProperty("TCPKeepAlive", "yes")
            applyOurPreferences(this)
            if (params.allowLegacyCiphers) applyLegacyCiphers(this)
        }
        session.setConfig(config)
        // Keepalive every 15s, give up after 20 missed (~5 minutes). The two numbers answer
        // different questions. The interval keeps the path warm (see the WifiLock in
        // SshForegroundService) and wants to stay short. The count decides how long a silence
        // is tolerated before the session is declared dead, and wants to be generous: a tunnel
        // or a lift is a silence a TCP connection often survives, and until 2026-09 the count
        // never ran at all — setTimeout(0) after connect had disabled the mechanism — so no
        // session was ever given up this way. A connection that dies with an actual error
        // still reports immediately; this threshold only governs the silent, half-open case.
        // Note the count advances only while the app is running: a frozen process wakes to a
        // single expired read, not to one per minute spent frozen.
        session.setServerAliveInterval(15_000)
        session.setServerAliveCountMax(20)

        // Bug in JSch mwiede 0.2.19: ChannelSession.setAgentForwarding(true) sets only the
        // channel-level flag but never sets Session.agent_forwarding. Fix via reflection.
        if (params.agentForwarding) {
            try {
                val f = session.javaClass.getDeclaredField("agent_forwarding")
                f.isAccessible = true
                f.setBoolean(session, true)
            } catch (_: Exception) {}
        }

        guard.at(if (proxy == null) "connecting to the host"
                 else "connecting to the host through the jump chain")
        session.connect(20_000)
        // Deliberately no setTimeout(0) here. JSch drives its keepalive entirely off the socket
        // read timeout: the reader thread takes a SocketTimeoutException, sends a probe, and
        // gives up after serverAliveCountMax of them. connect() leaves that timeout at exactly
        // serverAliveInterval, so resetting it to infinite — which we did from before the
        // keepalives existed until 2026-09 — silently stopped every probe from ever being sent,
        // and a half-dead connection was then never detected.

        // Activate the forwarding rules. Each one answers for itself: see [ForwardOutcome].
        guard.at("setting up port forwarding")
        val forwards = params.portForwardings.map { pf -> openForward(session, params, pf) }

        return SessionResult(session, dialled, jumpSessions, newJumpKeyLines, newJumpHostKeyUpdates, forwards)
    }

    /** See [ForwardRegistry]: what this process already has listening. */
    private val forwardRegistry = ForwardRegistry()

    private fun hostKeyOf(params: SshConnectionParams) =
        "${params.username}@${params.hostname}:${params.port}"

    /**
     * Activates one rule and says what became of it. Nothing thrown here reaches the connection:
     * a rule is a wish about a port, not a condition of the login. See [ForwardOutcome].
     */
    private fun openForward(
        session: Session,
        params: SshConnectionParams,
        pf: PortForwarding,
    ): ForwardOutcome {
        val host = hostKeyOf(params)
        if (forwardRegistry.alreadyOpen(host, pf)) {
            return ForwardOutcome(pf, ForwardOutcome.State.ALREADY_OPEN)
        }
        return runCatching {
            when (pf.direction) {
                // JSch binds a null address to 0.0.0.0 here (PortWatcher's own default), so
                // loopback is named rather than left out: a rule with no bind address must not
                // put a port of somebody's server on the Wi-Fi.
                ForwardDirection.LOCAL -> session.setPortForwardingL(
                    pf.bindAddress ?: "127.0.0.1", pf.bindPort, pf.targetHost, pf.targetPort,
                )
                // Here null is already loopback — ChannelForwardedTCPIP turns it into
                // "localhost", which is also what sshd does with a `-R` that names no address
                // unless GatewayPorts says otherwise. `*` is how the user asks for more.
                ForwardDirection.REMOTE -> session.setPortForwardingR(
                    pf.bindAddress, pf.bindPort, pf.targetHost, pf.targetPort,
                )
            }
        }.fold(
            onSuccess = {
                forwardRegistry.hold(host, pf) { session.isConnected }
                ForwardOutcome(pf, ForwardOutcome.State.OPEN)
            },
            onFailure = { e ->
                ForwardOutcome(
                    pf,
                    ForwardOutcome.State.FAILED,
                    e.message?.takeIf { it.isNotBlank() } ?: e.javaClass.simpleName,
                )
            },
        )
    }

    /** JSch [Proxy] implementation that tunnels through an already-connected SSH [Session]. */
    private class JumpProxy(private val via: Session) : com.jcraft.jsch.Proxy {
        private var channel: com.jcraft.jsch.ChannelDirectTCPIP? = null
        private var tunnelIn: java.io.InputStream? = null
        private var tunnelOut: java.io.OutputStream? = null

        override fun connect(sf: com.jcraft.jsch.SocketFactory?, host: String, port: Int, timeout: Int) {
            val ch = via.openChannel("direct-tcpip") as com.jcraft.jsch.ChannelDirectTCPIP
            ch.setHost(host)
            ch.setPort(port)
            ch.setOrgIPAddress("127.0.0.1")
            ch.setOrgPort(0)
            // Both streams BEFORE connect, and not as a matter of taste: getInputStream() is
            // what installs the pipe that arriving channel data is written into, and until it
            // has run Channel.write() hits a NullPointerException on the missing stream and
            // *swallows it* — the bytes are dropped without a trace. The jump host confirms
            // the channel only once its own connection to the target is up, so the target's
            // SSH banner can be immediately behind that confirmation, in the same read: the
            // jump session's reader thread then hands both to the channel while our thread is
            // still on its way back out of connect(). Losing the banner deadlocks the
            // handshake — we go on waiting for a greeting that will not be sent twice, the
            // target waits for the key exchange we cannot start. JSch knows the trap and logs
            // "getInputStream() should be called before connect()" when it catches us late.
            tunnelIn = ch.inputStream
            tunnelOut = ch.outputStream
            ch.connect(if (timeout <= 0) 20_000 else timeout)
            channel = ch
        }

        override fun getInputStream(): java.io.InputStream = tunnelIn!!
        override fun getOutputStream(): java.io.OutputStream = tunnelOut!!
        override fun getSocket(): java.net.Socket? = null
        override fun close() { runCatching { channel?.disconnect() } }
    }

    /**
     * Generates a new SSH key pair.
     * @return Pair(privateKeyPem, publicKeyOpenSSH)
     *
     * Ed25519 uses BouncyCastle directly because JSch's KeyPairEdDSA.getPrivateKey()
     * throws UnsupportedOperationException when serialising the key.
     * RSA and ECDSA continue to use JSch which handles them correctly.
     */
    suspend fun generateKeyPair(
        type: String = "ed25519",
        comment: String = "",
        passphrase: ByteArray? = null,
        bits: Int? = null,
    ): Pair<String, String> = withContext(Dispatchers.IO) {
        when (type.lowercase()) {
            "ed25519" -> generateEd25519WithBc(comment)
            else      -> generateWithJsch(type, comment, passphrase, bits)
        }
    }

    private fun generateEd25519WithBc(comment: String): Pair<String, String> {
        val gen = org.bouncycastle.crypto.generators.Ed25519KeyPairGenerator()
        gen.init(org.bouncycastle.crypto.params.Ed25519KeyGenerationParameters(java.security.SecureRandom()))
        val kp = gen.generateKeyPair()
        val priv = kp.private as org.bouncycastle.crypto.params.Ed25519PrivateKeyParameters
        val pub  = kp.public  as org.bouncycastle.crypto.params.Ed25519PublicKeyParameters

        // Private key in OpenSSH format (understood by all modern SSH clients)
        val privBytes = org.bouncycastle.crypto.util.OpenSSHPrivateKeyUtil.encodePrivateKey(priv)
        // 70, which is what ssh-keygen writes. PEM says 64 and that is what this did until now, but
        // OpenSSH's own private-key format is the one being written here and it wraps at 70 — and
        // the iOS app follows ssh-keygen too, so the same key is now the same file on both.
        val b64 = opensshPemBody(privBytes)
        val privPem = "-----BEGIN OPENSSH PRIVATE KEY-----\n$b64\n-----END OPENSSH PRIVATE KEY-----\n"

        // Public key in OpenSSH wire format → base64
        val pubBytes = org.bouncycastle.crypto.util.OpenSSHPublicKeyUtil.encodePublicKey(pub)
        val pubStr = "ssh-ed25519 ${java.util.Base64.getEncoder().encodeToString(pubBytes)}" +
            if (comment.isNotEmpty()) " $comment" else ""

        return privPem to pubStr
    }

    private fun generateWithJsch(type: String, comment: String, passphrase: ByteArray?, bits: Int?): Pair<String, String> {
        val jsch = JSch()
        val isRsa = type.lowercase() == "rsa"
        val keyType = if (isRsa) KeyPair.RSA else KeyPair.ECDSA
        // For RSA: use requested bits (default 4096). For ECDSA: bits maps to curve (256→nistp256, 384→nistp384, 521→nistp521).
        val kp = if (isRsa) {
            KeyPair.genKeyPair(jsch, keyType, bits ?: 4096)
        } else {
            KeyPair.genKeyPair(jsch, keyType, bits ?: 256)
        }
        val privOut = java.io.ByteArrayOutputStream()
        if (passphrase != null) kp.writePrivateKey(privOut, passphrase) else kp.writePrivateKey(privOut)
        val pubOut = java.io.ByteArrayOutputStream()
        kp.writePublicKey(pubOut, comment)
        kp.dispose()
        // ByteArrayOutputStream.toString(Charset) needs API 33; the String overload works everywhere
        return privOut.toString(Charsets.UTF_8.name()) to pubOut.toString(Charsets.UTF_8.name())
    }

    /**
     * Loads a PEM or OpenSSH private key, unlocks it if it is encrypted, and returns it in a
     * form that needs no passphrase again.
     *
     * The passphrase is used here and **nowhere else**: it is never stored. A passphrase is a
     * secret people reuse — on other keys, on other machines — while a private key is worth only
     * itself, so keeping the key unlocked beside its own passphrase, which is what a stored
     * passphrase amounts to, would give away the second secret for nothing. What the app keeps
     * is the unlocked key, protected exactly like a key that never had a passphrase: the app's
     * private storage, and the Keystore blob when that setting is on.
     *
     * Not every encrypted key can be written back out — see [unlockedText] — and one that cannot
     * is refused rather than stored half-way, with `unsupported_encryption`.
     *
     * @param pem  private key text (PEM / OpenSSH format)
     * @param passphrase  only needed if the key is encrypted
     */
    fun importPrivateKey(pem: String, passphrase: String? = null): ImportedKey {
        val jsch = JSch()
        val normalizedPem = pem.replace("\r\n", "\n").trim()
        val kp = KeyPair.load(jsch, normalizedPem.toByteArray(Charsets.UTF_8), null)
        try {
            // Read before decrypting: a successful decrypt clears JSch's own flag, so asking
            // afterwards reports every key as unencrypted.
            val wasEncrypted = kp.isEncrypted
            if (wasEncrypted) {
                if (passphrase.isNullOrEmpty()) throw JSchException("encrypted")
                if (!kp.decrypt(passphrase.toByteArray(Charsets.UTF_8))) throw JSchException("wrong_passphrase")
            }
            val pubOut = java.io.ByteArrayOutputStream()
            kp.writePublicKey(pubOut, "")
            val pub = pubOut.toString(Charsets.UTF_8.name()).trim()
            val algToken = pub.substringBefore(" ")
            val keyType = when {
                algToken == "ssh-rsa"        -> "rsa"
                algToken == "ssh-ed25519"    -> "ed25519"
                algToken.startsWith("ecdsa") -> "ecdsa"
                else                         -> algToken
            }
            // An unencrypted key is stored as it arrived, byte for byte.
            val stored =
                if (!wasEncrypted) normalizedPem
                else unlockedText(kp, pub) ?: throw JSchException("unsupported_encryption")
            return ImportedKey(stored, pub, keyType)
        } finally {
            kp.dispose()
        }
    }

    /**
     * The text of an unlocked [kp], or null when it cannot be produced.
     *
     * Two routes, because JSch has no single one. `writePrivateKey` covers RSA, ECDSA and the
     * old PEM form, and throws for the rest — `UnsupportedOperationException` for ed25519, whose
     * private half it refuses to serialise, and a `NullPointerException` for a key that came out
     * of a PKCS#8 container. What those have in common is `forSSHAgent`, which is public and has
     * to contain the private material, since that is what an agent is handed; from an ed25519
     * blob the 32-byte seed is enough to write the file with the same BouncyCastle encoder
     * [generateEd25519WithBc] already uses.
     *
     * Whatever comes out is verified before it is trusted: it is loaded back, and its public key
     * must match [expectedPublicKey] exactly, with nothing left encrypted. So a mistake here
     * cannot produce a key that looks imported and is in fact something else — it produces null,
     * and the import is refused.
     */
    private fun unlockedText(kp: KeyPair, expectedPublicKey: String): String? {
        val candidate = writtenOut(kp) ?: fromAgentBlob(kp) ?: return null
        val reloaded = runCatching {
            KeyPair.load(JSch(), candidate.toByteArray(Charsets.UTF_8), null)
        }.getOrNull() ?: return null
        return try {
            if (reloaded.isEncrypted) return null
            val out = java.io.ByteArrayOutputStream()
            reloaded.writePublicKey(out, "")
            candidate.takeIf { out.toString(Charsets.UTF_8.name()).trim() == expectedPublicKey }
        } catch (_: Exception) {
            null
        } finally {
            reloaded.dispose()
        }
    }

    /** JSch's own serialisation, which works for some key types and throws for others. */
    private fun writtenOut(kp: KeyPair): String? = runCatching {
        val out = java.io.ByteArrayOutputStream()
        kp.writePrivateKey(out)
        out.toString(Charsets.UTF_8.name()).takeIf { it.isNotBlank() }
    }.getOrNull()

    /**
     * An ed25519 key rebuilt from the blob JSch would hand to an SSH agent, which is
     * `string type, string publicKey, string privateKey, string comment` — the private string
     * being the 32-byte seed followed by the public key.
     */
    private fun fromAgentBlob(kp: KeyPair): String? = runCatching {
        val blob = kp.forSSHAgent()
        val reader = SshStringReader(blob)
        if (reader.next()?.toString(Charsets.UTF_8) != "ssh-ed25519") return@runCatching null
        val publicKey = reader.next() ?: return@runCatching null
        val privateKey = reader.next() ?: return@runCatching null
        if (privateKey.size < 32) return@runCatching null
        val seed = privateKey.copyOfRange(0, 32)
        val params = org.bouncycastle.crypto.params.Ed25519PrivateKeyParameters(seed, 0)
        // Cheap self-check before the caller's: the seed has to belong to this key.
        if (!params.generatePublicKey().encoded.contentEquals(publicKey)) return@runCatching null
        val encoded = org.bouncycastle.crypto.util.OpenSSHPrivateKeyUtil.encodePrivateKey(params)
        // @see OPENSSH_PEM_WIDTH — this one re-serialises a key the user imported, so writing it
        // at a width of our own would hand them back a file that no longer matches theirs.
        val base64 = opensshPemBody(encoded)
        "-----BEGIN OPENSSH PRIVATE KEY-----\n$base64\n-----END OPENSSH PRIVATE KEY-----\n"
    }.getOrNull()

    /** Walks the `uint32 length, bytes` strings an SSH blob is made of. */
    private class SshStringReader(private val blob: ByteArray) {
        private var at = 0

        fun next(): ByteArray? {
            if (at + 4 > blob.size) return null
            var length = 0
            repeat(4) { length = (length shl 8) or (blob[at++].toInt() and 0xff) }
            if (length < 0 || at + length > blob.size) return null
            return blob.copyOfRange(at, at + length).also { at += length }
        }
    }

    /**
     * Whether [pem] is an encrypted private key, and therefore useless without its passphrase.
     * A key this cannot parse at all counts as not encrypted: the failure to report then is
     * "unreadable key", which the import path already words for itself.
     */
    fun isKeyEncrypted(pem: String): Boolean = runCatching {
        val kp = KeyPair.load(JSch(), pem.replace("\r\n", "\n").trim().toByteArray(Charsets.UTF_8), null)
        try { kp.isEncrypted } finally { kp.dispose() }
    }.getOrDefault(false)

    /**
     * The fingerprint of the key the server has just offered, taken from the key itself.
     *
     * It used to be read out of JSch's own warning, by taking the first line with the word
     * "fingerprint" in it. That works for a host we have never met, where the word and the value
     * share a line — and fails in the case that matters: the changed-key warning puts the value on
     * the line *after* "The fingerprint for the … key sent by the remote host … is", so the dialog
     * showed that sentence where the fingerprint should have been. The key is in our hands here,
     * and it is the thing being asked about, so it is asked.
     *
     * The message is still the fallback, because a fingerprint the library declines to compute is
     * no reason to show an empty dialog.
     */
    private fun fingerprintOf(jsch: JSch, hostKey: HostKey, message: String?): String =
        runCatching { hostKey.getFingerPrint(jsch) }.getOrNull()?.takeIf { it.isNotBlank() }
            ?: message?.lines()?.firstOrNull { it.contains("SHA256") || it.contains("MD5") }
            ?: message ?: "unknown"

    /** Builds a known_hosts line from a JSch HostKey. */
    fun buildKnownHostsLine(hostKey: HostKey): String =
        "${hostKey.host} ${hostKey.type} ${hostKey.getKey()}"

    /**
     * What this app proposes over and above JSch's own defaults: the post-quantum key exchange
     * JSch implements but does not offer, and the 256-bit cipher it offers second. See
     * [kexProposal] and [cipherProposal] for why each one is where it is.
     *
     * Applied to every session, hops included — a chain is only as quantum-safe as the weakest
     * handshake in it, and the hop is the one that carries the rest.
     *
     * Internal rather than private so that what it and [applyLegacyCiphers] compose **together**
     * can be checked without a server: the regression those two can produce is silent — a legacy
     * host connecting perfectly well on JSch's defaults, with our own preferences dropped.
     */
    internal fun applyOurPreferences(config: Properties) {
        config.setProperty("kex", kexProposal())
        config.setProperty("cipher.c2s", cipherProposal(JSch.getConfig("cipher.c2s").orEmpty()))
        config.setProperty("cipher.s2c", cipherProposal(JSch.getConfig("cipher.s2c").orEmpty()))
    }

    internal fun applyLegacyCiphers(config: Properties) {
        val legacyCiphers = "aes128-cbc,aes192-cbc,aes256-cbc,3des-cbc"
        val legacyKex     = "diffie-hellman-group14-sha1,diffie-hellman-group-exchange-sha1,diffie-hellman-group1-sha1"
        val legacyHostKey = "ssh-dss"
        // Appended to what this session already proposes — which is no longer JSch's global list,
        // since applyOurPreferences has been here first. Reading the global one back would throw
        // our own order away, and the legacy path would be the only one without it.
        fun base(key: String): String = config.getProperty(key) ?: JSch.getConfig(key).orEmpty()
        config.setProperty("cipher.s2c", "${base("cipher.s2c")},$legacyCiphers")
        config.setProperty("cipher.c2s", "${base("cipher.c2s")},$legacyCiphers")
        config.setProperty("kex",              "${base("kex")},$legacyKex")
        config.setProperty("server_host_key",  "${base("server_host_key")},$legacyHostKey")
    }
}

/**
 * The outcome of [SshManager.importPrivateKey]: the key text to store, which never needs a
 * passphrase, its public half, and its type.
 */
data class ImportedKey(
    val pem: String,
    val publicKey: String,
    val keyType: String,
)

/**
 * A live interactive SSH shell.
 *
 * It is a [com.sshborg.data.terminal.ShellChannel] so that the read loop which consumes it can be
 * tested without one of these: the five members below are everything a transport touches.
 */
class ShellSession(
    private val session: Session,
    private val channel: ChannelShell,
    private val channelInput: java.io.InputStream,
    private val stdinOutput: java.io.OutputStream,
    val hostname: String,
    /** Known-hosts line to persist in DB after first successful connect. */
    val hostKeyLine: String,
    private val jumpSessions: List<Session> = emptyList(),
    /**
     * Simple-mode: new host-key lines for jump hops with no prior stored key.
     * Persist these to the target host's jumpHostKeys field.
     */
    val newJumpHostKeyLines: List<String> = emptyList(),
    /**
     * Host-list-mode: (hostId, keyLine) pairs for jump hops with no prior stored key.
     * Persist each keyLine to the corresponding HostEntity's knownHostsEntry.
     */
    val newJumpHostKeyUpdates: List<Pair<Long, String>> = emptyList(),
    /**
     * The address this session was actually dialled at — the name, or a literal when a family was
     * chosen. It is what mosh is handed, so that the UDP half talks to exactly the address the SSH
     * half used rather than resolving the name a second time and hoping to agree.
     */
    val dialledAddress: String = hostname,
    /** What became of each of the host's forwarding rules. See [ForwardOutcome]. */
    val forwards: List<ForwardOutcome> = emptyList(),
    /**
     * What this connection settled on, read while it was being made. Null only for a session
     * built by a test, which has no JSch session to ask.
     */
    val negotiated: Negotiated? = null,
) : com.sshborg.data.terminal.ShellChannel {
    override val inputStream: java.io.InputStream get() = channelInput
    override val isConnected get() = channel.isConnected && session.isConnected
    override val exitStatus get() = channel.exitStatus

    // JSch's channel OutputStream (channel.outputStream) is NOT thread-safe: its write/flush
    // are unsynchronized and accumulate into a shared packet buffer. We write to it from
    // several threads (each sendInput coroutine, plus the reader thread's terminal-response
    // callback), so concurrent writes could interleave into one corrupt packet and drop the
    // connection. Serialize every write through this lock.
    private val writeLock = Any()

    /** Writes [data] to the remote shell's stdin and flushes, serialized against other writers. */
    override fun write(data: ByteArray) {
        synchronized(writeLock) {
            try {
                stdinOutput.write(data)
                stdinOutput.flush()
                if (BuildConfig.DEBUG) SshDiagnostics.event("write ${data.size}b")
            } catch (e: Exception) {
                SshDiagnostics.onWriteError(e)   // debug-only; record before it propagates
                throw e
            }
        }
    }

    override fun resize(columns: Int, rows: Int) {
        channel.setPtySize(columns, rows, columns * 8, rows * 16)
    }

    /**
     * Starts a `mosh-server` on this connection and reads its handover line.
     *
     * One exec channel, one command, one line of output. Three details are not obvious:
     *
     * - **no pty is asked for.** `mosh-server` takes its initial size from `TIOCGWINSZ` on its
     *   stdin and falls back to 80x24, and the stock client does not request one either: the real
     *   size arrives a moment later in the first datagram, which costs one extra frame and avoids
     *   handing a detaching daemon a controlling terminal;
     * - **`env` rather than `VAR=value cmd`.** sshd runs the command through the account's login
     *   shell, and `fish` has no such syntax at all — we already know fish users exist, because
     *   the history reader looks for its history file;
     * - **the network timeout is raised far above the default.** A server hears nothing for forty
     *   seconds and detaches, then exits. On a phone that is not an edge case: Doze batches our
     *   heartbeat as soon as the screen goes off, so the default would end the session in exactly
     *   the situation mosh exists for. Making the server patient is the cure, and it costs one
     *   environment variable.
     *
     * @param networkTimeoutSeconds what the server waits, hearing nothing, before giving up.
     * @param command the server binary, for the accounts where it is installed somewhere the
     *   login shell's PATH does not reach.
     * @throws MoshUnavailable with the reason, which the caller shows to the user. Never with the
     *   key in it: anything echoed back into a diagnostic has the handover line taken out first.
     */
    fun startMoshServer(
        networkTimeoutSeconds: Int,
        command: String = "mosh-server",
        ports: String? = null,
        timeoutMs: Int = 20_000,
    ): MoshBootstrap {
        val channel = session.openChannel("exec") as com.jcraft.jsch.ChannelExec
        // -p only when a host asked for one: left out, mosh picks from its own range of a
        // thousand ports, which is the default precisely because nobody should have to care.
        val range = MoshBootstrap.portRange(ports)?.let { " -p $it" } ?: ""
        channel.setCommand(
            "env MOSH_SERVER_NETWORK_TMOUT=$networkTimeoutSeconds $command new -s$range -c 256"
        )
        val errors = java.io.ByteArrayOutputStream()
        channel.setErrStream(errors)
        // The pipe has to exist before connect() or JSch silently drops what arrives first.
        val output = channel.inputStream
        try {
            channel.connect(timeoutMs)
            val said = readUntilClosed(channel, output, timeoutMs)
            val full = said + errors.toString(Charsets.UTF_8.name())

            MoshBootstrap.CONNECT_LINE.find(said)?.let { match ->
                return MoshBootstrap(
                    host = dialledAddress,
                    port = match.groupValues[1].toInt(),
                    key = match.groupValues[2],
                )
            }
            throw MoshUnavailable(
                reason = when {
                    channel.exitStatus == 127 || "not found" in full -> MoshUnavailable.Reason.NotInstalled
                    "UTF-8" in full || "utf-8" in full -> MoshUnavailable.Reason.LocaleNotUtf8
                    else -> MoshUnavailable.Reason.NoConnectLine
                },
                detail = MoshBootstrap.redact(full),
            )
        } finally {
            runCatching { channel.disconnect() }
        }
    }

    /** Reads an exec channel's output until it closes or [timeoutMs] runs out. */
    private fun readUntilClosed(
        channel: com.jcraft.jsch.ChannelExec,
        output: java.io.InputStream,
        timeoutMs: Int,
    ): String {
        val deadline = System.currentTimeMillis() + timeoutMs
        val said = StringBuilder()
        val buffer = ByteArray(1024)
        while (System.currentTimeMillis() < deadline) {
            if (output.available() > 0) {
                val n = output.read(buffer)
                if (n < 0) break
                said.append(String(buffer, 0, n, Charsets.UTF_8))
                // The handover is the first line; waiting for the channel to close as well would
                // mean waiting for the daemon to let go of it.
                if (MoshBootstrap.CONNECT_LINE.containsMatchIn(said)) break
            } else if (channel.isClosed) {
                break
            } else {
                Thread.sleep(POLL_MS)
            }
        }
        return said.toString()
    }

    /**
     * Opens an SFTP channel on this connection, already authenticated and host-key checked —
     * for a quick side read (the shell history) without logging in a second time. The caller
     * owns the channel and must disconnect it; it runs alongside the shell, not in place of it.
     */
    fun openSftpChannel(timeoutMs: Int = 10_000): com.jcraft.jsch.ChannelSftp =
        (session.openChannel("sftp") as com.jcraft.jsch.ChannelSftp).also { it.connect(timeoutMs) }

    fun disconnect() {
        if (BuildConfig.DEBUG) SshDiagnostics.event("app disconnect() [shell]")
        runCatching { channel.disconnect() }
        runCatching { session.disconnect() }
        jumpSessions.reversed().forEach { runCatching { it.disconnect() } }
    }

    private companion object {
        /** How long to wait between looks at an exec channel that has said nothing yet. */
        const val POLL_MS = 20L
    }
}

/** A single entry returned by [SftpSession.listDir]. */
data class SftpEntry(
    val name: String,
    val isDir: Boolean,
    val isLink: Boolean,       // true if this is a symbolic link
    val size: Long,
    val modTimeSeconds: Int,   // Unix timestamp
)

/** Thrown by [SftpSession.readFile] when the file is larger than the caller is willing to hold. */
class FileTooLargeException(val size: Long, val limit: Long) :
    Exception("$size bytes exceeds the $limit byte limit")

/** A live SFTP session. */
class SftpSession(
    private val session: Session,
    channel: com.jcraft.jsch.ChannelSftp,
    val hostname: String,
    val hostKeyLine: String,
    private val jumpSessions: List<Session> = emptyList(),
    /** See [ShellSession.newJumpHostKeyLines]. */
    val newJumpHostKeyLines: List<String> = emptyList(),
    /** See [ShellSession.newJumpHostKeyUpdates]. */
    val newJumpHostKeyUpdates: List<Pair<Long, String>> = emptyList(),
    /** The working directory at the time the channel was opened (i.e. the user's home). */
    val homePath: String = "/",
    /** What became of each of the host's forwarding rules. See [ForwardOutcome]. */
    val forwards: List<ForwardOutcome> = emptyList(),
    /** See [ShellSession.negotiated]. The file browser has no panel for it yet; the facts are
     *  the same facts, and a transfer is where a cipher is actually paid for. */
    val negotiated: Negotiated? = null,
) {
    /**
     * The foreground channel. Replaced by [recycle] when it can no longer be trusted — see there.
     */
    @Volatile private var channel: com.jcraft.jsch.ChannelSftp = channel

    val isConnected get() = channel.isConnected && session.isConnected

    /**
     * Runs [block] on the channel; if it fails in a way that can leave the channel out of step,
     * swaps in a fresh channel before rethrowing.
     *
     * SFTP matches replies to requests by reading them in order from one stream. A transfer
     * sends many writes ahead of their acknowledgements, so when it fails midway those
     * acknowledgements are still on their way; the next request then reads a stale reply as its
     * own, takes a length out of the middle of it and fails with an IndexOutOfBoundsException
     * or a corrupt packet — and so does every request after it. A plain status from the server
     * (no such file, permission denied) is a complete reply and leaves the stream in step; any
     * other failure — local I/O, a wrapped exception, a reply of the wrong type (JSch's
     * SSH_FX_FAILURE with no message), anything during a transfer — does not.
     *
     * Operations take turns: a channel serves one request/reply exchange at a time, and two
     * threads in it at once interleave their packets into the same buffer — the server then
     * reads garbage (an unknown message type, a bad MAC) and the channel or the whole
     * connection dies. A caller that finds the channel busy waits for it; debug builds log who
     * held it, so the path that overlapped can be found.
     */
    private inline fun <T> op(transfer: Boolean = false, block: (com.jcraft.jsch.ChannelSftp) -> T): T {
        if (!opLock.tryLock()) {
            if (BuildConfig.DEBUG) logContention()
            opLock.lock()
        }
        holder = Thread.currentThread()
        try {
            val ch = channel
            try {
                return block(ch)
            } catch (e: Exception) {
                val inStep = !transfer && e is com.jcraft.jsch.SftpException && e.cause == null &&
                    !(e.id == com.jcraft.jsch.ChannelSftp.SSH_FX_FAILURE && e.message.isNullOrEmpty())
                if (!inStep) recycle(ch)
                throw e
            }
        } finally {
            if (opLock.holdCount == 1) holder = null
            opLock.unlock()
        }
    }

    private val opLock = java.util.concurrent.locks.ReentrantLock()
    @Volatile private var holder: Thread? = null

    private fun logContention() {
        val busy = holder ?: return
        val here = Throwable("SFTP channel busy: waiting").stackTraceToString()
        val there = Throwable("…held by ${busy.name}").apply { stackTrace = busy.stackTrace }.stackTraceToString()
        android.util.Log.w("SftpSession", "$here\n$there")
    }

    /** Replaces [broken] with a new channel on the same session, if it is still the current one. */
    private fun recycle(broken: com.jcraft.jsch.ChannelSftp) = synchronized(this) {
        if (channel !== broken) return@synchronized
        runCatching { broken.disconnect() }
        if (!session.isConnected) return@synchronized
        runCatching {
            channel = (session.openChannel("sftp") as com.jcraft.jsch.ChannelSftp).also { it.connect(10_000) }
        }
    }

    /** Lists [path], returning entries sorted: dirs first, then files, both alphabetically. */
    @Suppress("UNCHECKED_CAST")
    fun listDir(path: String): List<SftpEntry> {
        val base = path.trimEnd('/')
        val raw = op { it.ls(path) } as Collection<com.jcraft.jsch.ChannelSftp.LsEntry>
        // `.` and `..` are in every listing and are simply not shown; anything else that is not
        // a plain name is a server answering with a path where a name belongs, which is counted
        // out loud because it should never happen. See [SftpNames].
        val odd = raw.count { !SftpNames.isPlain(it.filename) && it.filename != "." && it.filename != ".." }
        if (odd > 0) android.util.Log.w("SftpSession", "$odd entries were not plain names and were left out")
        return raw
            .filter { SftpNames.isPlain(it.filename) }
            .map { e ->
                // lstat returns the symlink's own attrs, not the target's.
                // For symlinks we call stat() so isDir correctly reflects the target type.
                val isLink = e.attrs.isLink
                val isDir = if (isLink)
                    runCatching { op { it.stat("$base/${e.filename}") }.isDir }.getOrDefault(false)
                else
                    e.attrs.isDir
                SftpEntry(
                    name           = e.filename,
                    isDir          = isDir,
                    isLink         = isLink,
                    size           = e.attrs.size,
                    modTimeSeconds = e.attrs.mTime,
                )
            }
            .sortedWith(compareByDescending<SftpEntry> { it.isDir }.thenBy { it.name.lowercase() })
    }

    /**
     * Downloads [remotePath] into [dest], calling [onProgress] with cumulative bytes received.
     * Runs synchronously — call from an IO coroutine.
     */
    fun downloadFile(
        remotePath: String,
        dest: java.io.OutputStream,
        onProgress: (bytesReceived: Long) -> Unit = {},
    ) {
        var received = 0L
        op(transfer = true) { it.get(remotePath, dest, object : com.jcraft.jsch.SftpProgressMonitor {
            override fun init(op: Int, src: String?, dest: String?, max: Long) {}
            override fun count(count: Long): Boolean { received += count; onProgress(received); return true }
            override fun end() {}
        }) }
    }

    /**
     * Uploads [src] to [remotePath], calling [onProgress] with cumulative bytes sent.
     * Runs synchronously — call from an IO coroutine.
     */
    fun uploadFile(
        src: java.io.InputStream,
        remotePath: String,
        onProgress: (bytesSent: Long) -> Unit = {},
    ) {
        var sent = 0L
        op(transfer = true) { it.put(src, remotePath, object : com.jcraft.jsch.SftpProgressMonitor {
            override fun init(op: Int, src: String?, dest: String?, max: Long) {}
            override fun count(count: Long): Boolean { sent += count; onProgress(sent); return true }
            override fun end() {}
        }, com.jcraft.jsch.ChannelSftp.OVERWRITE) }
    }

    /** The size of [remotePath] in bytes. */
    fun sizeOf(remotePath: String): Long = op { it.stat(remotePath) }.size

    /**
     * Reads [remotePath] whole into memory, for the editor. Checks the size first and refuses
     * anything over [limit]: a file too big to edit is also too big to be worth downloading.
     *
     * The declared size is checked, and then the arriving bytes are counted against the same
     * limit — because the first number is the server's word and the second is our memory. A file
     * that grew between the two, or a server that answers `stat` with whatever it likes, stops at
     * the limit instead of filling the heap.
     */
    fun readFile(
        remotePath: String,
        limit: Long,
        onProgress: (bytesReceived: Long) -> Unit = {},
    ): ByteArray {
        val size = op { it.stat(remotePath) }.size
        if (size > limit) throw FileTooLargeException(size, limit)
        val out = java.io.ByteArrayOutputStream(size.coerceIn(0L, limit).toInt())
        try {
            downloadFile(remotePath, CountedStream(out, limit), onProgress)
        } catch (e: Exception) {
            // JSch wraps what a stream throws at it, so the reason has to be fished back out of
            // the chain to be reported as the limit it is rather than as a transfer failure.
            var cause: Throwable? = e
            while (cause != null) {
                if (cause is TooMuchArriving) throw FileTooLargeException(cause.got, limit)
                cause = cause.cause
            }
            throw e
        }
        return out.toByteArray()
    }

    private class TooMuchArriving(val got: Long) : java.io.IOException("more bytes than the limit allows")

    /** Passes bytes on until there have been more than [limit] of them. */
    private class CountedStream(
        private val sink: java.io.OutputStream,
        private val limit: Long,
    ) : java.io.OutputStream() {
        private var written = 0L
        override fun write(b: Int) { count(1); sink.write(b) }
        override fun write(b: ByteArray, off: Int, len: Int) { count(len.toLong()); sink.write(b, off, len) }
        override fun flush() = sink.flush()
        private fun count(n: Long) {
            written += n
            if (written > limit) throw TooMuchArriving(written)
        }
    }

    /**
     * Replaces [remotePath]'s contents with [bytes] without ever leaving it half-written: the
     * new contents go to a hidden sibling first and take the original's place only once they
     * are all there, so a connection lost mid-write costs the temporary file and nothing else.
     *
     * The swap is a plain rename, which JSch turns into posix-rename@openssh.com wherever the
     * server offers it (OpenSSH always does) — one atomic step, and the original survives if it
     * fails. Servers with only the SFTP v3 rename refuse to replace a name that already exists,
     * and v3 has one generic FAILURE for every reason a rename can be refused — so there is no
     * way to tell "the name is taken" from "no room", "no permission" or "no". The old answer was
     * to upload over the original instead, and that is exactly the wrong one: an upload opens the
     * file for writing, which **truncates it before the first byte arrives**, so a save that then
     * failed took the original with it.
     *
     * So the fallback never writes over anything. The original is moved aside, the temporary
     * takes its name, and only then is the original removed; if the second move fails, the first
     * is undone. At no point is the file opened for writing, which is the only way it could be
     * lost — and a crash in the middle leaves the contents under one name or the other, never
     * under neither.
     *
     * ### Why the name is random and the mode comes first
     *
     * The temporary used to be `.<name>.sshborg-tmp`, which is a name anyone can work out in
     * advance. In a directory a second account can write to — a shared project, a group-writable
     * folder — that account could leave a symlink waiting under that name, and SFTP's write
     * follows it: saving a file here would have truncated a file somewhere else, chosen by
     * somebody else, with our own access. An unguessable name is the part of that we can fix.
     *
     * It is a mitigation and not a guarantee, and the difference is worth writing down: the
     * guarantee would be creating the file exclusively, which is `SSH_FXF_EXCL` in the protocol
     * and is not reachable through the SFTP client we use — `put` offers overwrite, resume and
     * append, and nothing else. So the name is made unpredictable, the name is checked to be free
     * first, and that is as far as this goes.
     *
     * The permissions are put on the empty file before its contents go in, which costs one small
     * round trip and closes a different window: the temporary was being created with the server's
     * default mode, so the whole of a 0600 file passed through a world-readable name under an
     * umask of 022. A mode we fail to set is a save that does not happen, rather than one that
     * quietly widens the file it is saving.
     */
    fun writeFile(remotePath: String, bytes: ByteArray) {
        val slash = remotePath.lastIndexOf('/')
        val dir = if (slash <= 0) "" else remotePath.substring(0, slash)
        val name = remotePath.substring(slash + 1)
        val mode = runCatching { op { it.stat(remotePath) }.permissions }.getOrNull()
        val suffix = ByteArray(9).also { java.security.SecureRandom().nextBytes(it) }
            .joinToString("") { "%02x".format(it) }
        val temp = "$dir/.$name.$suffix.sshborg-tmp"
        if (runCatching { op { it.stat(temp) } }.isSuccess) {
            throw java.io.IOException("the temporary file $temp already exists")
        }

        // A file whose own mode we could not read is written owner-only: we have just read this
        // file, so it barely happens, and that is the safe way for it to be wrong.
        val wanted = mode ?: OWNER_ONLY
        try {
            // Empty first, then the mode, then the contents.
            uploadFile(java.io.ByteArrayInputStream(ByteArray(0)), temp)
            if (!isWearing(temp, wanted)) {
                runCatching { op { it.chmod(wanted, temp) } }
                // Asked for, and then looked at. A server that cannot change a mode at all — a
                // filesystem without them, where every file reads back as the same thing — is
                // already wearing it and never gets here; one that failed for any other reason
                // would otherwise write the contents under whatever the umask chose, which is
                // how a 0600 file came to pass through a readable name in the first place.
                if (!isWearing(temp, wanted)) {
                    throw java.io.IOException("$temp could not be given the file's own permissions")
                }
            }
            uploadFile(java.io.ByteArrayInputStream(bytes), temp)
        } catch (e: Exception) {
            runCatching { op { it.rm(temp) } }
            throw e
        }
        try {
            op { it.rename(temp, remotePath) }
        } catch (refused: Exception) {
            // Why the reason is not examined: SFTP v3 answers every refusal with the same generic
            // FAILURE, so "the name is taken" is not a thing that can be recognised. The way out
            // has to be one that is safe whatever the reason was — and moving a file is that,
            // while writing over it is not.
            val aside = "$dir/.$name.$suffix.sshborg-old"
            try {
                op { it.rename(remotePath, aside) }
            } catch (_: Exception) {
                // Not even that was allowed: nothing has been touched, so the original refusal is
                // the honest answer and the temporary goes away with it.
                runCatching { op { it.rm(temp) } }
                throw refused
            }
            android.util.Log.w("SftpSession", "rename onto an existing name refused, moving the original aside", refused)
            try {
                op { it.rename(temp, remotePath) }
            } catch (e: Exception) {
                // Put it back. The file is where it was, and the save is reported as the failure
                // it is rather than leaving a hole where the original used to be.
                runCatching { op { it.rename(aside, remotePath) } }
                runCatching { op { it.rm(temp) } }
                throw e
            }
            runCatching { op { it.rm(aside) } }
        }
    }

    /** Whether [remotePath]'s permission bits are already the ones in [mode]. */
    private fun isWearing(remotePath: String, mode: Int): Boolean =
        runCatching { op { it.stat(remotePath) }.permissions }
            .getOrNull()
            ?.let { (it and PERMISSION_BITS) == (mode and PERMISSION_BITS) } ?: false

    /** `0600`, for a temporary whose original mode could not be read. */
    private val OWNER_ONLY = 0b110_000_000

    /** The low twelve bits: the mode itself, without the bits that say what kind of file it is. */
    private val PERMISSION_BITS = 0b111_111_111_111

    fun deleteFile(remotePath: String) = op { it.rm(remotePath) }
    fun deleteDir(remotePath: String)  = op { it.rmdir(remotePath) }

    fun rename(oldPath: String, newPath: String) = op { it.rename(oldPath, newPath) }

    /**
     * What [remotePath] is, or null when that name is free.
     *
     * lstat, not stat: a symbolic link whose target is gone still occupies its name, and a move
     * onto it would fail. Used before every move, because "the destination already exists" is the
     * one case where the two SFTP clients this project ships behave differently — see
     * docs/sftp-move.md.
     */
    fun lstatOrNull(remotePath: String): SftpEntry? = runCatching {
        val a = op { it.lstat(remotePath) }
        SftpEntry(
            name = remotePath.substringAfterLast('/'),
            isDir = a.isDir,
            isLink = a.isLink,
            size = a.size,
            modTimeSeconds = a.mTime,
        )
    }.getOrNull()

    /**
     * Whether [remotePath] is a directory, throwing the server's own answer when it is nothing.
     *
     * stat, not lstat: a symbolic link to a directory is a directory to walk into, which is how
     * most homes reach the disk they are really on.
     *
     * Asked before going somewhere that was typed rather than tapped. [listDir] cannot answer
     * this itself: `ls` of a file replies with that one file, and its last component is a glob, so
     * a typed `*` lists its matches — both would land the browser in a folder that does not
     * exist, with an upload button and a New folder button pointing into it.
     */
    fun isDirectory(remotePath: String): Boolean = op { it.stat(remotePath) }.isDir

    fun mkdir(remotePath: String)      = op { it.mkdir(remotePath) }

    /** Opens a second SFTP channel on the same authenticated session for background transfers. */
    fun openBackgroundChannel(): com.jcraft.jsch.ChannelSftp {
        val ch = session.openChannel("sftp") as com.jcraft.jsch.ChannelSftp
        ch.connect()
        return ch
    }

    fun disconnect() {
        runCatching { channel.disconnect() }
        runCatching { session.disconnect() }
        jumpSessions.reversed().forEach { runCatching { it.disconnect() } }
    }
}
