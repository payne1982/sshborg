package com.sshborg.data.ssh

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * What a path typed by hand means. Every case here is one somebody will type on the first day:
 * a shell habit, a stray space, a slash too many.
 */
class SftpPathsTest {

    private fun resolve(input: String, cwd: String = "/home/payne", home: String = "/home/payne") =
        SftpPaths.resolve(input, cwd, home)

    @Test
    fun `an absolute path is itself`() {
        assertEquals("/etc/ssh", resolve("/etc/ssh"))
    }

    @Test
    fun `a bare name hangs off the directory you are in`() {
        assertEquals("/home/payne/Documents", resolve("Documents"))
        assertEquals("/home/payne/a/b", resolve("a/b"))
    }

    @Test
    fun `dot dot goes up, and stops at the root`() {
        assertEquals("/home", resolve(".."))
        assertEquals("/", resolve("../.."))
        assertEquals("/", resolve("../../../../.."))
        assertEquals("/etc", resolve("/home/payne/../../etc"))
    }

    @Test
    fun `a single dot is where you already are`() {
        assertEquals("/home/payne", resolve("."))
        assertEquals("/home/payne/x", resolve("./x"))
    }

    @Test
    fun `a tilde is the home the connection opened in`() {
        assertEquals("/home/payne", resolve("~"))
        assertEquals("/home/payne/.ssh", resolve("~/.ssh"))
        // A home of "/" (root logins, and the fallback when pwd could not be read).
        assertEquals("/", SftpPaths.resolve("~", cwd = "/etc", home = "/"))
        assertEquals("/etc", SftpPaths.resolve("~/etc", cwd = "/", home = "/"))
    }

    @Test
    fun `a tilde anywhere but the front is a name`() {
        // Because that is what it is on disk: `mkdir '~'` makes a folder called tilde.
        assertEquals("/home/payne/a~b", resolve("a~b"))
        assertEquals("/tmp/~", resolve("/tmp/~"))
    }

    @Test
    fun `slashes are tidied rather than passed on`() {
        assertEquals("/etc/ssh", resolve("//etc//ssh//"))
        assertEquals("/", resolve("/"))
        assertEquals("/", resolve("///"))
    }

    @Test
    fun `the whitespace around what was typed goes`() {
        assertEquals("/etc", resolve("  /etc  "))
        assertEquals("/home/payne/x", resolve("x\n"))
    }

    @Test
    fun `nothing typed means nowhere to go`() {
        assertNull(resolve(""))
        assertNull(resolve("   "))
    }

    @Test
    fun `a NUL is not a path`() {
        assertNull(resolve("/etc/pass\u0000wd"))
    }

    @Test
    fun `the segments of a path are its names`() {
        assertEquals(listOf("home", "payne"), SftpPaths.segments("/home/payne"))
        assertEquals(listOf("home", "payne"), SftpPaths.segments("/home/payne/"))
        assertEquals(emptyList<String>(), SftpPaths.segments("/"))
        assertEquals(emptyList<String>(), SftpPaths.segments(""))
    }

    @Test
    fun `an ancestor is where a crumb goes`() {
        val p = "/home/payne/Documents/progetti"
        assertEquals("/", SftpPaths.ancestor(p, 0))
        assertEquals("/home", SftpPaths.ancestor(p, 1))
        assertEquals("/home/payne", SftpPaths.ancestor(p, 2))
        assertEquals("/home/payne/Documents/progetti", SftpPaths.ancestor(p, 4))
        // Asking for more than there is gives the whole path, not a broken one.
        assertEquals("/home/payne/Documents/progetti", SftpPaths.ancestor(p, 9))
        assertEquals("/", SftpPaths.ancestor("/", 3))
    }
}
