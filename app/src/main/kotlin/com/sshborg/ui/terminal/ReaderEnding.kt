package com.sshborg.ui.terminal

import com.sshborg.data.terminal.TerminalTransport
import com.sshborg.service.SessionManager

/**
 * What a reader that has reached the end of its transport may do about it.
 *
 * A reader arrives at the end three ways and only one of them is the session ending under
 * somebody who is looking at it. Telling them apart used to be one condition in the middle of
 * [TerminalViewModel.finishSession], and the condition answered two questions with one test:
 * anything that was not "still mine" was treated as "not mine to end", including a session that
 * had been closed from outside. So the screen was never told, and the terminal stayed on its
 * last frame with nothing to touch.
 */
enum class ReaderEnding {

    /**
     * The session is still open, on a different transport: the ssh channel a mosh session was
     * started over is the one that happens. This reader is the old one, the end it saw is not
     * the session's, and the session that replaced it has its own reader to answer for it.
     */
    NotOurs,

    /**
     * The session is no longer in the [SessionManager] although this reader never took it out,
     * which leaves one way in: somebody closed it from outside. In the app that somebody is
     * **Disconnect all** in the notification, which closes every session at once and tells no
     * screen anything.
     *
     * Nothing failed and there is nothing left to remove, so the screen leaves the same way it
     * leaves when a shell exits — quietly, to the host list. Which is what the person asked for
     * when they pressed it.
     */
    ClosedFromOutside,

    /** The session ended under this reader: the one case with something to report. */
    Ours;

    companion object {
        /** @param session the session as the [SessionManager] holds it *now*, null when gone. */
        fun of(session: SessionManager.ActiveSession?, transport: TerminalTransport): ReaderEnding =
            when {
                session == null -> ClosedFromOutside
                session.transport !== transport -> NotOurs
                else -> Ours
            }
    }
}
