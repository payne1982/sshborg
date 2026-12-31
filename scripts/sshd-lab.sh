#!/bin/sh
# Runs the SSH integration tests against a throwaway sshd that accepts ONE key exchange, so the
# algorithm under test is the one that gets used. See docs/release-checklist.md for the rest.
#
# Why this exists: `sntrup761x25519-sha512@openssh.com` is what OpenSSH 9.0 to 9.8 speak, and the
# machines here run 10.x, which prefers ML-KEM. Proposing sntrup therefore changes nothing that
# can be observed — against every server we own, ML-KEM wins the negotiation and the sntrup code
# is never executed. A server that refuses everything else is the only way to find out whether
# that code works at all, and it did not take a second machine to build: one sshd, one port on
# loopback, one host key that exists for thirty seconds.
#
#     scripts/sshd-lab.sh                                   # the default, sntrup761x25519
#     scripts/sshd-lab.sh mlkem768x25519-sha256             # or any other single algorithm
#     SSHD_LAB_CLASS=com.sshborg.data.ssh.SshIntegrationTest scripts/sshd-lab.sh
#     SSHD_LAB_CIPHERS=aes128-gcm@openssh.com scripts/sshd-lab.sh   # pin the cipher as well
#
# The server authenticates the user running this script, with `i_plain` from the key directory
# test.properties already names, and listens on 127.0.0.1 only. Nothing it creates is kept.
set -e

cd "$(dirname "$0")/.."
KEX="${1:-sntrup761x25519-sha512@openssh.com}"
PORT="${SSHD_LAB_PORT:-2223}"
CLASS="${SSHD_LAB_CLASS:-com.sshborg.data.ssh.KeyExchangeTest}"
SSHD="${SSHD_LAB_BINARY:-/usr/sbin/sshd}"
# Optional, for the cost measurement: pin the cipher too, so the comparison is between two
# ciphers and not between whatever each run happened to negotiate.
CIPHER_LINE=""
[ -n "${SSHD_LAB_CIPHERS:-}" ] && CIPHER_LINE="Ciphers $SSHD_LAB_CIPHERS"

[ -x "$SSHD" ] || { echo "no sshd at $SSHD (set SSHD_LAB_BINARY)" >&2; exit 1; }
KEYDIR=$(sed -n 's/^sshKeyDir=//p' test.properties 2>/dev/null | tail -1)
[ -f "$KEYDIR/i_plain.pub" ] || { echo "sshKeyDir in test.properties must hold i_plain.pub" >&2; exit 2; }

LAB=$(mktemp -d -t sshd-lab-XXXXXX)
cleanup() {
    [ -f "$LAB/sshd.pid" ] && kill "$(cat "$LAB/sshd.pid")" 2>/dev/null
    rm -rf "$LAB"
}
trap cleanup EXIT INT TERM
chmod 700 "$LAB"

# Its own host key, thrown away with the directory: the tests accept whatever is offered, and a
# key that lives as long as one run is a key nobody has to think about again.
ssh-keygen -q -t ed25519 -f "$LAB/hostkey" -N '' -C sshd-lab
cp "$KEYDIR/i_plain.pub" "$LAB/authorized_keys"
chmod 600 "$LAB/authorized_keys"

cat > "$LAB/sshd_config" <<EOF
Port $PORT
ListenAddress 127.0.0.1
HostKey $LAB/hostkey
AuthorizedKeysFile $LAB/authorized_keys
KexAlgorithms $KEX
${CIPHER_LINE}
PubkeyAuthentication yes
PasswordAuthentication no
KbdInteractiveAuthentication no
UsePAM no
StrictModes no
PidFile $LAB/sshd.pid
LogLevel VERBOSE
Subsystem sftp internal-sftp
EOF

"$SSHD" -t -f "$LAB/sshd_config" || { echo "this sshd will not take KexAlgorithms $KEX" >&2; exit 1; }
"$SSHD" -f "$LAB/sshd_config" -E "$LAB/sshd.log"
echo "== sshd on 127.0.0.1:$PORT, offering $KEX and nothing else"

# -P wins over test.properties (see app/build.gradle.kts), so the same tests run against the lab
# without the file being touched.
JAVA_HOME=${JAVA_HOME:-/home/payne/jdk21} ./gradlew testDebugUnitTest --tests "$CLASS" --rerun \
    -PsshHost=127.0.0.1 -PsshPort="$PORT" -PsshUser="$(id -un)" \
    -PsshLabKex="$KEX" -PsshLabCipher="${SSHD_LAB_CIPHERS:-}"
STATUS=$?

echo "== what the server made of it ---"
grep -iE "kex|cipher|Accepted|Connection from" "$LAB/sshd.log" | tail -8
exit $STATUS
