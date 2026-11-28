package com.sshborg.data.ssh

/**
 * Remote paths, as arithmetic on strings.
 *
 * The browser normally only ever appends a name to the directory it is already in, so it never
 * had to work out what a path means. A path bar does: it can be jumped into halfway along, and it
 * can be typed into by hand, and what is typed is a shell habit — `..`, a bare name, `~` — not a
 * path. Resolving that here, away from the channel, is what makes it testable without a server.
 *
 * Nothing in here asks the server anything: the answer is only the path to go and ask about.
 */
object SftpPaths {

    /** The names in [path], the root not among them: `/home/payne` → `[home, payne]`. */
    fun segments(path: String): List<String> = path.split('/').filter { it.isNotEmpty() }

    /**
     * The absolute path of the first [depth] names of [path]; `0` is the root.
     * This is how a tap on a crumb becomes somewhere to go.
     */
    fun ancestor(path: String, depth: Int): String =
        if (depth <= 0) "/" else "/" + segments(path).take(depth).joinToString("/")

    /**
     * What [input], typed by hand, means for someone standing in [cwd] on a connection that
     * opened in [home] — or null when it means nothing at all.
     *
     * A leading `~` is the home directory, anything not starting with `/` hangs off [cwd], and
     * `.`, `..` and repeated slashes are resolved here rather than left for the server, which is
     * free to answer about `/a/../b` without ever telling us it was `/b`. `..` at the root stays
     * at the root, as `cd` does.
     *
     * The outer whitespace goes: a name may legitimately end in a space, but a path arriving from
     * a soft keyboard legitimately ends in one far more often, and the second case is the one
     * worth being right about. A NUL cannot be in a path at all — see [SftpNames].
     */
    fun resolve(input: String, cwd: String, home: String): String? {
        val typed = input.trim()
        if (typed.isEmpty() || typed.contains('\u0000')) return null
        val base = home.trimEnd('/').ifEmpty { "" }
        val expanded = when {
            typed == "~" -> "$base/"
            typed.startsWith("~/") -> "$base/" + typed.removePrefix("~/")
            typed.startsWith("/") -> typed
            else -> cwd.trimEnd('/') + "/" + typed
        }
        val names = mutableListOf<String>()
        for (part in expanded.split('/')) when (part) {
            "", "." -> Unit
            ".." -> if (names.isNotEmpty()) names.removeAt(names.lastIndex)
            else -> names.add(part)
        }
        return "/" + names.joinToString("/")
    }
}
