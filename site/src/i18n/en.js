'use strict';
module.exports = {
  // ── index.html ─────────────────────────────────────────────────────────────
  page_title:        'SSHBorg – SSH & SFTP Client for Android and iOS',
  meta_description:  'SSHBorg is a powerful SSH and SFTP client for Android, iPhone and iPad. Manage your servers securely from your phone with key authentication, encrypted storage, and biometric lock.',

  nav_features:  'Features',
  nav_security:  'Security',
  nav_guide:     'User Guide',
  nav_support:   'Issues',
  nav_privacy:   'Privacy Policy',
  nav_tip:       'Support the project',
  nav_contact:   'Contact',

  hero_sub: 'A powerful SSH &amp; SFTP client for Android and iOS.<br>Manage your servers securely, directly from your phone.',

  badge_no_ads:      'No ads',
  badge_no_tracking: 'No tracking',
  badge_no_cloud:    'No cloud',
  badge_free:        'Free',
  badge_android:     'Android 9+',
  badge_ios:         'iOS 16+',

  cta_download:   'DOWNLOAD',
  cta_play:       'Google Play',
  cta_appgallery: 'AppGallery',
  cta_fdroid:     'F-Droid',
  cta_appstore:   'App Store',

  features_title: '// SYSTEM CAPABILITIES',

  feat_terminal_title: 'FULL SSH TERMINAL',
  feat_terminal_desc:  'Interactive terminal with VT100/xterm emulation, full UTF-8 support, and multiple concurrent sessions.',
  feat_mosh_title:     'MOSH SESSIONS',
  feat_mosh_desc:      'Carry a host\'s terminal over mosh and the session survives a change of IP, a Wi-Fi to mobile handover, a phone asleep in your pocket. Tested against mosh-server 1.4.0. Experimental, and switched on per host.',
  feat_mosh_badge:     'Mosh 1.4.0',
  feat_sftp_title:     'SFTP FILE MANAGER',
  feat_sftp_desc:      'Browse, upload, download, rename, and delete files on your servers with an intuitive file manager.',
  feat_keys_title:     'SSH KEY AUTH',
  feat_keys_desc:      'Generate Ed25519, ECDSA, and RSA keys directly on your device. No passwords needed.',
  feat_jump_title:     'JUMP HOST SUPPORT',
  feat_jump_desc:      'Connect through one or more bastion hosts with transparent tunnelling. Full SSH agent forwarding.',
  feat_biometric_title:'APP LOCK',
  feat_biometric_desc: 'Lock the app with biometrics or your device passcode — and on Android also with an in-app PIN or passphrase, which works even on Android TV. Configurable timeout.',
  feat_multilingual_title: 'MULTILINGUAL',
  feat_multilingual_desc:  'Available in English, Italian, French, German, Spanish, Portuguese, Ukrainian, Russian, Chinese, and Japanese.',
  feat_theme_title:    'DARK &amp; LIGHT THEME',
  feat_theme_desc:     'Follows the system theme or let you choose. Fully readable in any lighting condition.',
  feat_sessions_title: 'MULTIPLE SESSIONS',
  feat_sessions_desc:  'Keep several SSH and SFTP sessions open simultaneously. Switch between them instantly.',

  security_title: '// PRIVACY FIRST, BY DESIGN',
  security_desc:  'SSHBorg never collects your data. Everything stays on your device — your credentials, your keys, your connections.',

  sec_badge_keystore:   'Device hardware encryption',
  sec_badge_analytics:  'No analytics',
  sec_badge_sdks:       'No third-party SDKs',
  sec_badge_screenshots:'Screen content protection',
  sec_badge_opensource: 'Open source — GPL v3',

  security_pp_link: 'Read the full Privacy Policy &rarr;',

  tip_title:  '// SUPPORT THE PROJECT',
  tip_desc:   'SSHBorg is free, with no ads and no tracking. If it saves you time, a small contribution keeps it going.',
  kofi_cta:        'Support the project on Ko-fi',
  kofi_hero_cta:   'Support the project',

  support_title:          '// ISSUES',
  support_desc:           'Found a bug or have an idea? Open an issue in the repository of the app you use — or just write to me.',
  support_issues_android: 'Android issues',
  support_issues_ios:     'iOS issues',

  footer_privacy: 'Privacy Policy',
  footer_issues:  'Issues &amp; Feedback',
  footer_source:  'Source Code',
  footer_licenses: 'Licenses',
  footer_powered: 'SSH connectivity powered by',

  // ── docs.html ──────────────────────────────────────────────────────────────
  page_title_docs:       'SSHBorg – User Guide',
  meta_description_docs: 'SSHBorg user guide for Android and iOS: SSH keys, jump hosts, agent forwarding, command suggestions, tmux, and more.',

  nav_home:          'Home',
  nav_getting_started:'Getting Started',
  nav_ssh_keys:      'SSH Keys',
  nav_jump_hosts:    'Jump Hosts',
  nav_sftp:          'SFTP',
  nav_backup:        'Backup',

  doc_page_title:    '// USER GUIDE',
  doc_page_subtitle: 'Operational guide — what to do, step by step, to get the most out of SSHBorg on Android and iOS. Where the iOS app differs, a note marked iOS says so.',

  toc_title: '// CONTENTS',

  doc_toc: `            <li><a href="#adding-host">Adding a Host</a></li>
            <li><a href="#host-groups">Host Groups</a></li>
            <li class="sub"><a href="#host-groups">List order</a></li>
            <li><a href="#sftp">SFTP File Manager</a></li>
            <li class="sub"><a href="#sftp">Navigation</a></li>
            <li class="sub"><a href="#sftp">Upload &amp; download</a></li>
            <li class="sub"><a href="#sftp">Multi-select</a></li>
            <li class="sub"><a href="#sftp">Editing files</a></li>
            <li class="sub"><a href="#sftp">Hex editor</a></li>
            <li><a href="#ssh-keys">SSH Keys</a></li>
            <li class="sub"><a href="#ssh-keys">Generating a key</a></li>
            <li class="sub"><a href="#ssh-keys">Authorizing on server</a></li>
            <li class="sub"><a href="#ssh-keys">Key security</a></li>
            <li><a href="#suggestions">Command Suggestions</a></li>
            <li class="sub"><a href="#suggestions">How it works</a></li>
            <li class="sub"><a href="#suggestions">Troubleshooting</a></li>
            <li><a href="#terminal">Terminal Gestures</a></li>
            <li><a href="#terminal-settings">Terminal Settings</a></li>
            <li><a href="#extra-keys">Extra Key Bar</a></li>
            <li><a href="#agent-forwarding">Agent Forwarding</a></li>
            <li><a href="#encryption">Connection Encryption</a></li>
            <li class="sub"><a href="#encryption">Post-quantum key exchange</a></li>
            <li class="sub"><a href="#encryption">Which servers do it</a></li>
            <li><a href="#legacy-ciphers">Legacy Ciphers</a></li>
            <li><a href="#connection-drops">Connection Drops</a></li>
            <li class="sub"><a href="#connection-drops">tmux / screen</a></li>
            <li><a href="#mosh">Mosh (experimental)</a></li>
            <li class="sub"><a href="#mosh">What the server needs</a></li>
            <li class="sub"><a href="#mosh">Through a bastion</a></li>
            <li><a href="#jump-hosts">Jump Hosts</a></li>
            <li class="sub"><a href="#jump-hosts">Multi-hop chains</a></li>
            <li><a href="#sessions">Multiple Sessions</a></li>
            <li><a href="#security">App Security</a></li>
            <li class="sub"><a href="#security">The strongest setup</a></li>
            <li><a href="#backup">Configuration Backup</a></li>
            <li><a href="#android-tv">Android TV</a></li>
            <li><a href="#licenses">Open source licenses</a></li>`,

  doc_adding_host: `
            <h2>// ADDING A HOST</h2>
            <p>Tap the <strong>+</strong> button on the hosts screen to add a new server (on iOS it opens a short menu: choose <em>Add Host</em>).</p>
            <h3>Required fields</h3>
            <ul>
                <li><strong>Hostname / IP</strong> — the server address or IP. Both IPv4 and IPv6 are supported.</li>
                <li><strong>Port</strong> — defaults to 22. Change it if your server runs SSH on a different port.</li>
                <li><strong>Username</strong> — the Unix user you want to log in as (e.g. <code>ubuntu</code>, <code>root</code>, <code>deploy</code>).</li>
                <li><strong>Authentication</strong> — choose between password or SSH key (recommended).</li>
            </ul>
            <h3>Host fingerprint verification</h3>
            <p>On the first connection SSHBorg shows you the server's fingerprint and asks you to accept it. This is a security check: it ensures you are connecting to the right machine and not to an impostor. You should verify the fingerprint matches the one shown by your server admin or obtained via a trusted channel before accepting.</p>
            <p>Once accepted, the fingerprint is stored locally. If it changes on a future connection, SSHBorg will warn you — this could indicate a server rebuild, a key rotation, or a man-in-the-middle attack.</p>
            <p>That warning is unmistakable: a red line saying this is not the key saved for this host, the fingerprint of the key the server has just offered, and a button that says <strong>Replace key</strong> rather than <em>Trust</em>. Accepting really does replace the saved key, so the next connection is quiet again; a jump host is asked about in exactly the same way. If you were not expecting the change, do not accept it — ask whoever runs the server first.</p>
            <div class="callout callout-info">
                <h3>The server's pre-login message</h3>
            <p>Many servers send a message before letting anyone in: a legal notice, a maintenance window, a reference number to quote. SSHBorg shows it above the password request, so you can read it before you type, and it stays in view if the password is refused and asked for again.</p>
            <p>It appears whenever the app asks you for a password — in the terminal and in the file manager. With a saved password or a key there is no request, so there is nothing to show. The message is displayed as the server drew it: lines are never re-wrapped, so a banner laid out in columns keeps its shape, and the box scrolls down and sideways when it does not fit. On Android TV the box has the focus as soon as the dialog opens — scroll it with the D-pad, and when there is nothing left to scroll the focus moves on to the password field.</p>
            <div class="callout-label">// TIP</div>
                You can check the server fingerprint at any time with:
                <pre><code>ssh-keygen -lf /etc/ssh/ssh_host_ed25519_key.pub</code></pre>
            </div>`,

  doc_host_groups: `
            <h2>// HOST GROUPS</h2>
            <p>When the server list grows, you can organize hosts into collapsible, color-coded groups — for example <em>Production</em>, <em>Home lab</em>, <em>Clients</em>.</p>
            <h3>Creating a group</h3>
            <ol class="steps">
                <li>Add or edit a host and open the <strong>Group</strong> dropdown.</li>
                <li>Choose <strong>New group…</strong>, type a name and pick one of the predefined colors.</li>
                <li>Save the host — the host list now shows the group as its own section.</li>
            </ol>
            <p>On iOS a group can also be created on its own, from the <strong>+</strong> button → <em>New group</em>.</p>
            <h3>Working with groups</h3>
            <ul>
                <li><strong>Collapse / expand</strong> — tap a group header to fold or reopen it. The state is remembered, even after restarting the app.</li>
                <li><strong>Color</strong> — the group color appears as a dot in the header and as the tint of the host icons inside the group.</li>
                <li><strong>Edit</strong> — long-press the group header and choose <em>Edit</em> to rename the group or change its color.</li>
                <li><strong>Delete</strong> — long-press the header and choose <em>Delete</em>. The hosts in the group are <em>not</em> deleted — they simply become ungrouped.</li>
            </ul>
            <p>Colors can be picked from the quick swatches or, on Android, mixed freely with the gradient color picker — on iOS the swatches are the choice. A host can also have its <strong>own color</strong> — set it in the host editor, right below the group — which overrides the group color and works for ungrouped hosts too.</p>
            <p>Hosts without a group stay at the top of the list, and if you never create a group the list looks and behaves exactly as before.</p>
            <h3>List order</h3>
            <p>Choose how the list is arranged in <strong>Settings → Host list order</strong>:</p>
            <ul>
                <li><strong>Alphabetical</strong> (default) — groups by name, hosts by label inside each one.</li>
                <li><strong>Recently used</strong> — the host you connected to last comes first; hosts never used sit at the bottom.</li>
                <li><strong>Most used</strong> — the hosts with the most connections first.</li>
                <li><strong>Manual</strong> — the order you set by hand.</li>
            </ul>
            <p>In the first three modes the groups stay in alphabetical order, so the section headers never move and only the hosts inside them are rearranged. In manual order the groups can be moved as well.</p>
            <p>To rearrange, pick <strong>Manual</strong>, then open the menu of a host or of a group header — the <strong>⋮</strong> button (<strong>…</strong> on iOS), a long press, or the <em>Menu</em> key on an Android TV remote — and use <strong>Move up</strong> / <strong>Move down</strong>. A host only moves inside its own section: to put it in another group, change the group in the host editor. Switching to manual keeps exactly the order that was on screen at that moment, so nothing jumps, and hosts added later go to the end of their section.</p>`,

  doc_sftp: `
            <h2>// SFTP FILE MANAGER</h2>
            <p>The SFTP file manager lets you browse, upload, download, rename, and delete files on your server directly from your phone. Open it from the hosts screen with <strong>Files</strong> in a host's menu.</p>
            <h3>Navigation</h3>
            <p>Tap a folder to open it. Use the back arrow or tap any segment of the path bar to jump up the directory tree. A tap on a file opens what you can do with it: download, open in the editor, rename, delete.</p>
            <p>The path can also be written: the pencil at the end of the bar turns it into a field. A leading <code>~</code> is your home directory, a name on its own is taken from the folder you are in, and <code>..</code> goes up a level — as in a shell. If what you wrote is not a folder, nothing moves and the reason is shown.</p>
            <p>Symbolic links are shown with a small link icon badge. Tapping a symlink navigates to its target: if it points to a directory you enter it, if it points to a file it behaves like a regular file.</p>
            <h3>Uploading files</h3>
            <p>Tap the <strong>upload</strong> button (↑) to pick one or more files from your phone's storage. The upload starts immediately and progress is shown at the top of the screen.</p>
            <h3>Downloading files and folders</h3>
            <p>Tap the <strong>download</strong> icon at the right of a file's row to download it at once. To download an entire folder, tap the <strong>download</strong> icon next to it — SSHBorg will download the entire directory tree and save it under the <strong>Downloads</strong> folder on your phone.</p>
            <p>If a file already exists at the destination, a dialog will ask you whether to <strong>overwrite</strong>, <strong>skip</strong> the file, or <strong>cancel</strong> the entire transfer.</p>
            <div class="callout callout-info">
                <div class="callout-label">// NOTE ON SYMLINKS</div>
                During a folder download, symbolic links that point to directories are skipped — only regular files (including symlinks to files) are downloaded. This prevents unintended recursive downloads.
            </div>
            <h3>Multi-select and batch operations</h3>
            <p>Tap <strong>Select items</strong> in the toolbar to enter selection mode, then tick the items you want. The toolbar shows actions for the current selection:</p>
            <ul>
                <li><strong>Download</strong> — downloads all selected files and folders at once, with a progress dialog and cancellation support.</li>
                <li><strong>Delete</strong> — deletes all selected items. Deleting a non-empty folder removes all its contents recursively. <em>There is no undo.</em></li>
            </ul>
            <h3>Moving files on the server</h3>
            <p>Choose <strong>Cut</strong> in a file's or a folder's menu — or several at once with <strong>Select items</strong> — then open the destination folder and tap <strong>Paste</strong> in the bar that appears above the list. The move is done by the server itself: nothing is downloaded and nothing is uploaded, so a file of any size moves instantly.</p>
            <p>If the destination already holds that name, SSHBorg asks before touching anything. A file can be replaced or kept alongside the existing one; two folders with the same name can only be kept side by side, because no SFTP server can merge folders — <code>mv</code> refuses as well. Moving between two different disks on the server is also refused: a move is a rename, and a rename cannot cross filesystems. That needs a copy, which SSHBorg does not do yet.</p>
            <h3>Editing files</h3>
            <p>Tap a file to open its menu and choose <strong>Open in editor</strong> to change it directly on the server. Nothing is stored on the phone: the file is read into memory, edited, and written straight back.</p>
            <p>The file goes back as it came. Its character encoding is detected and used again when saving, LF or CRLF line endings are preserved, a file that ended without a newline still does, and the permissions stay as they were. If the encoding was read wrong, tap it in the bar at the bottom of the editor and choose another — the list only offers encodings that can reproduce this file's bytes exactly, so a wrong choice can look wrong on screen but cannot damage the file.</p>
            <p>Saving writes to a temporary file beside the original and renames it into place, so a connection lost halfway cannot leave a half-written file on the server.</p>
            <p>Files open up to 4 MB, whatever their length: only the lines on screen are drawn, so a file of megabytes scrolls like a short one. Above that the terminal is the answer, with <code>nano</code> or <code>vi</code>, and it has no limit at all.</p>
            <p>Configuration files are coloured — comments, strings, numbers, keys, section headers, shell variables and XML tags — from the file's name or, when the name says nothing, from the shape of its contents: shell scripts, nginx and sshd style directives, INI, YAML, JSON and XML. Prose, notes and logs are deliberately left plain, where colour would only be noise. Colouring is appearance alone and never changes a byte.</p>
            <h3>Hex editor</h3>
            <p>A file that is not text opens in the hex editor: offsets on the left, the bytes in the middle, the printable characters on the right, and a keypad for the hex digits. Tap a byte and type two digits to replace it. Values change but the length never does, so every offset in the file stays where it was. <strong>Open in hex</strong> in a file's menu opens any file this way, and a text file mistaken for binary — one with a stray NUL byte in it — can still be opened as text from the same dialog.</p>
            <div class="callout callout-ios">
                <div class="callout-label">// iOS</div>
                <ul>
                    <li><strong>Upload</strong> — open the <strong>Actions</strong> menu (⋯) and choose <em>Upload…</em>; files are picked with the system Files browser.</li>
                    <li><strong>Where downloads go</strong> — into SSHBorg's own folder, which the Files app shows under <em>On My iPhone → SSHBorg</em> (<em>On My iPad</em> on an iPad). A download never overwrites anything: if the name is taken, the new file gets a numbered name.</li>
                    <li><strong>Folders</strong> — long-press a file or folder for its menu: <em>Download</em>, <em>Rename</em>, <em>Delete</em>.</li>
                    <li><strong>Multi-select</strong> — choose <em>Select items</em> in the Actions menu, then tick the items. A long press opens the item's menu instead.</li>
                    <li><strong>Upload conflicts</strong> — the dialog offers <em>Overwrite</em>, <em>Keep both</em> (the upload gets a new name) or <em>Cancel</em>.</li>
                    <li><strong>Editing</strong> — the editor and the hex editor are here too: a file's long-press menu offers <em>Open in editor</em> and <em>Open in hex</em>. While it loads, the file passes through the app's temporary folder and is removed as soon as it has been read.</li>
                    <li><strong>Saving</strong> — the file is written straight over the original, not to a temporary file beside it that is then renamed into place, so a connection lost halfway through a save can leave it half written.</li>
                </ul>
            </div>`,

  doc_ssh_keys: `
            <h2>// SSH KEYS</h2>
            <p>Key-based authentication is more secure than passwords and does not require you to remember or type anything after setup.</p>
            <h3>Generating a key</h3>
            <p>Tap the <strong>key</strong> icon at the top of the hosts screen to open <strong>SSH Keys</strong>, then generate a new key. SSHBorg supports:</p>
            <ul>
                <li><strong>Ed25519</strong> — recommended. Fast, compact, and secure.</li>
                <li><strong>ECDSA (P-256 / P-384)</strong> — good compatibility with older servers.</li>
                <li><strong>RSA (2048 / 4096 bit)</strong> — maximum compatibility, but slower.</li>
            </ul>
            <p>Give the key a meaningful name (e.g. <em>my-vps</em> or <em>work-server</em>) so you can identify it later.</p>
            <div class="callout callout-warn">
                <div class="callout-label">// SECURITY NOTE</div>
                SSHBorg intentionally does not allow exporting private keys. The key never leaves the device. If you need the same key on another device, generate a new key on that device and authorize it separately on your servers — this is the safer approach.
            </div>
            <h3>Authorizing the key on the server</h3>
            <p>After generating a key, tap it to see the <strong>public key</strong>. Copy it and paste it into the server's <code>~/.ssh/authorized_keys</code> file for the user you want to log in as.</p>
            <ol class="steps">
                <li>On your phone, open SSHBorg → SSH Keys (the key icon on the hosts screen) → tap the key → copy the public key.</li>
                <li>Log into your server (with a password, or another key you already have).</li>
                <li>Append the public key to the authorized keys file:
                    <pre><code>mkdir -p ~/.ssh
chmod 700 ~/.ssh
echo "ssh-ed25519 AAAA...yourcopiedkey..." >> ~/.ssh/authorized_keys
chmod 600 ~/.ssh/authorized_keys</code></pre>
                </li>
                <li>Try connecting with SSHBorg — it should log in without asking for a password.</li>
            </ol>
            <div class="callout callout-info">
                <div class="callout-label">// SERVER REQUIREMENT</div>
                Make sure your server has <code>PubkeyAuthentication yes</code> in <code>/etc/ssh/sshd_config</code>. This is the default on most distributions, but some hardened images disable it.
            </div>
            <h3>Encrypting stored keys and passwords</h3>
            <p>Turn on <strong>Settings → Security → Encrypt sensitive data</strong> to store private keys and saved host passwords encrypted with a key held in the device's secure hardware — the Android Keystore, or the Keychain on iOS. It stays off until you enable it; the security tip shown at first launch points to it.</p>
            <p>Encrypted data is bound to the device and to this installation of the app: after uninstalling, the stored keys cannot be recovered, and you would generate new ones and authorize them on your servers again. Together with an app lock, this is strongly recommended if you keep sensitive server credentials on your phone.</p>
            <p>A key protected by a passphrase asks for it once, when you import it, and is then stored unlocked: the passphrase itself is never written to the device. A passphrase is usually reused somewhere else, while a private key is worth only itself — and a key stored next to its own passphrase would not be protected by it anyway. What protects it here is the app's private storage, <strong>Encrypt sensitive data</strong>, and the app lock. A key imported by an earlier version was stored still encrypted and cannot authenticate; the key list marks those, and they have to be imported again.</p>
            <p>Two encrypted formats the app cannot open: an OpenSSL container (<code>BEGIN ENCRYPTED PRIVATE KEY</code>) and PuTTY's <code>.ppk</code>. The import says so rather than taking the key half-way. Decrypt it with the tool that created it and import it again — working on a copy, never on your only file:</p>
            <pre><code>ssh-keygen -p -N "" -f id_ed25519_copy
openssl pkcs8 -in key.pem -out key_plain.pem</code></pre>
            <p>PuTTYgen converts a <code>.ppk</code> from <em>Conversions → Export OpenSSH key</em>.</p>
            <div class="callout callout-ios">
                <div class="callout-label">// iOS</div>
                iOS works the same way: the passphrase is asked once, at import, the key is stored unlocked, and the passphrase is written nowhere. It refuses one format more than Android — besides the OpenSSL container and the PuTTY <code>.ppk</code>, also the older PEM encryption (<code>Proc-Type: 4,ENCRYPTED</code>), which <code>ssh-keygen -m PEM</code> writes when given a passphrase. Decrypt such a key and import it again.
            </div>`,

  doc_suggestions: `
            <h2>// COMMAND SUGGESTIONS</h2>
            <p>SSHBorg shows a suggestion bar above the keyboard while you type in the terminal. Suggestions are drawn from the shell history of the user you connected as.</p>
            <h3>How it works</h3>
            <p>When a terminal session opens, SSHBorg reads the shell history file from the remote server. It tries the following locations in order:</p>
            <ol>
                <li><code>~/.bash_history</code> — default for Bash shells</li>
                <li><code>~/.zsh_history</code> — default for Zsh (also checked as <code>$HISTFILE</code> if set)</li>
                <li><code>~/.local/share/fish/fish_history</code> — for Fish shell users</li>
            </ol>
            <p>The first file that exists and is readable is used. As you type, commands are filtered in real time and shown as chips in the suggestion bar. Tap a chip to insert the command.</p>
            <h3>Troubleshooting</h3>
            <p><strong>No suggestions appear</strong></p>
            <ul>
                <li>The history file may not exist yet (first login, or shell not configured to save history).</li>
                <li>Make sure your shell is configured to write history. For Bash, add to <code>~/.bashrc</code>:
                    <pre><code>HISTFILE=~/.bash_history
HISTSIZE=10000
HISTFILESIZE=20000</code></pre>
                </li>
                <li>For Zsh, add to <code>~/.zshrc</code>:
                    <pre><code>HISTFILE=~/.zsh_history
HISTSIZE=10000
SAVEHIST=10000
setopt APPEND_HISTORY SHARE_HISTORY</code></pre>
                </li>
            </ul>
            <p><strong>Suggestions are from the wrong user</strong></p>
            <div class="callout callout-warn">
                <div class="callout-label">// KNOWN LIMITATION</div>
                If you connect as one user and then run <code>sudo su - root</code> (or switch to another user with <code>su</code>), the suggestion bar still shows the history of the <em>original login user</em>, not of <code>root</code>. This is because SSHBorg reads the history file before the shell starts, using the credentials you connected with.
                <br><br>
                To get root's history suggestions, add a separate host entry in SSHBorg configured to log in directly as <code>root</code> (if your server allows it).
            </div>`,

  doc_terminal: `
            <h2>// TERMINAL GESTURES</h2>
            <p>The terminal responds to a few touch gestures beyond typing:</p>
            <ul>
                <li><strong>Scroll history</strong> — swipe up or down to browse the terminal's scrollback buffer.</li>
                <li><strong>Zoom</strong> — pinch to increase or decrease the text size.</li>
                <li><strong>Copy text</strong> — long-press anywhere on the terminal to enter selection mode. Drag the handles to adjust the selected area, then tap <em>Copy selection</em> to copy only the highlighted text, or <em>Copy all</em> to copy the entire output. Tap anywhere else to cancel. On iOS a long press selects the word under your finger and opens the system menu with <em>Copy</em>, <em>Paste</em> and <em>Select All</em>; drag from either end of the selection to extend it.</li>
                <li><strong>Paste</strong> — use the <em>Paste</em> button in the extra-key bar (visible when the keyboard is open).</li>
            </ul>
            <p><strong>The host can be allowed to copy for you.</strong> A program on the server — tmux, vim, a script — can put text straight on the device clipboard by sending <code>OSC 52</code>. It is off for every host, and turned on one host at a time: <strong>host editor → Write to the clipboard</strong>. Per host because what it grants is trust in a machine rather than a convenience: anything able to write to the terminal can use it, a line of a log being tailed included. When it happens the app says so, and the message carries a <em>Disable</em> for that host. The reverse direction — a server <em>asking</em> to be given the clipboard, which <code>OSC 52</code> also allows — is not implemented and will not be.</p>
            <p><strong>The title bar.</strong> Three seconds after the session comes up, the bar at the top slides away and the text takes the whole height of the screen. A tap anywhere brings it back for another three seconds, and it does not leave while a finger is resting on it, so there is time to reach its buttons. If you would rather keep it in sight, turn <em>Auto-hide the title bar</em> off in <strong>Settings &rarr; Terminal</strong>. On a television the bar never hides: there would be nothing to tap to bring it back.</p>

            <p><strong>Full-screen apps.</strong> Programs that take over the whole screen — tmux, vim, nano, less — have no scrollback of their own, so while one is running the view stays on the live screen instead of drifting into the shell output underneath it.</p>
            <p>To scroll inside them, the application has to handle the scrolling itself. In tmux, add <code>set -g mouse on</code> to <code>~/.tmux.conf</code>: a swipe then scrolls the history of the pane under your finger. The same goes for any program that accepts mouse input, such as vim with <code>set mouse=a</code>. With <code>screen</code>, check that <code>altscreen on</code> is set in <code>~/.screenrc</code> — on many systems it is off by default, and screen then draws over the ordinary scrollback.</p>
            <p><strong>A mouse works too.</strong> A mouse on USB or Bluetooth is reported to the program on the server — left, middle and right button, dragging and the wheel — whenever that program asks for one. Nothing about touch changes: a finger is still a finger.</p>
            <p><strong>And a tap can be a click.</strong> While a program is asking for the mouse, a single tap can go to it as a click instead of opening the keyboard. It is off until you ask for it: <strong>Settings &rarr; Terminal &rarr; Mouse clicks with touch</strong> is what a session starts with, and a key on the extra key bar turns it on and off for the session you are in. While it is on, a keyboard key appears at the left of the bar — that one opens the keyboard, and brings the title bar back with it.</p>`,

  doc_terminal_settings: `
            <h2>// TERMINAL SETTINGS</h2>
            <p>Under <strong>Settings → Terminal</strong> you can adapt the terminal to your needs:</p>
            <ul>
                <li><strong>Terminal colors</strong> — the classic <em>dark</em> scheme (white on black), a <em>light</em> scheme (black on white) that is easier to read in bright daylight, or <em>match app theme</em>, which switches automatically together with the app theme. The change applies immediately, including to sessions that are already open.</li>
                <li><strong>Keep screen on</strong> — prevents the display from turning off while a terminal is open. Handy when watching logs or long-running commands. Off by default.</li>
                <li><strong>Auto-hide the title bar</strong> &mdash; the retracting bar described above. On by default; off keeps the bar always visible.</li>
                <li><strong>Hide the status bar</strong> &mdash; in the terminal, hide the system's clock and notification strip as well, for a couple of lines more. Swipe down from the top edge to see it again for a moment. Off by default; Android only.</li>
                <li><strong>Default font size</strong> — the text size new terminal sessions start with; you can still pinch-zoom each session individually.</li>
                <li><strong>Scrollback</strong>, <strong>inverted scrolling</strong> and <strong>command suggestions</strong> — control how much output history is kept, the scroll direction, and the suggestion bar described above.</li>
                <li><strong>Double-tap action</strong> — optionally make a double-tap on the terminal send <em>Tab</em> (auto-complete), or two Tabs (list all candidates). Off by default; on iOS, while it is off, a double-tap selects a word.</li>
            </ul>
            <p><strong>A colour scheme on the server can set them instead.</strong> <code>OSC 4</code>, <code>10</code> and <code>11</code> — the palette and the two default colours — are honoured for as long as the session lasts, and a change of app theme does not disturb them. Over mosh they never arrive: mosh sends the screen, not the terminal’s own colours.</p>`,

  doc_extra_keys: `
            <h2>// EXTRA KEY BAR</h2>
            <p>When the soft keyboard is open, a row of shortcut buttons appears above it. Scroll the bar sideways to reach all the keys.</p>
            <h3>Modifier keys</h3>
            <p><strong>Ctrl</strong> and <strong>Alt</strong> are sticky toggles — tap one, then tap a letter key to send the combination. They reset automatically after the next keystroke.</p>
            <ul>
                <li><strong>Ctrl+C</strong> — interrupt the running process.</li>
                <li><strong>Ctrl+D</strong> — send EOF / close the shell.</li>
                <li><strong>Ctrl+Z</strong> — suspend the process.</li>
                <li><strong>Ctrl+L</strong> — clear the screen.</li>
            </ul>
            <h3>Word mode</h3>
            <p>The spellcheck icon toggles the keyboard between <em>terminal mode</em> and <em>word mode</em>. In terminal mode (default) autocorrect and word suggestions are disabled — ideal for commands and file paths. In word mode the keyboard behaves like a normal text field, with suggestions and autocorrect enabled. Useful when typing natural language over SSH, for example with Claude Code or other interactive tools.</p>
            <p>On Android, word mode is also what makes voice typing work. The keyboard's microphone key needs a real text field to write into, so dictation produces nothing in terminal mode — switch to word mode before dictating.</p>
            <h3>Navigation and editing</h3>
            <ul>
                <li><strong>ESC</strong> — Escape key.</li>
                <li><strong>Tab</strong> — shell autocomplete.</li>
                <li><strong>↑ ↓ ← →</strong> — cursor arrow keys.</li>
                <li><strong>Home / End</strong> — jump to the beginning or end of the line.</li>
                <li><strong>PgUp / PgDn</strong> — page up / page down.</li>
                <li><strong>Del</strong> — forward delete (character to the right of the cursor).</li>
                <li><strong>Paste</strong> — paste the clipboard into the terminal.</li>
            </ul>
            <h3>Function keys</h3>
            <p>Scroll the bar to the right to reach <strong>F1 through F12</strong>.</p>
            <h3>Layouts and custom bars</h3>
            <p>The bar comes in several layouts. Tap the <strong>⇄</strong> key on the bar to switch: the keys make room for the list of available bars, tap one and you are done — the choice is remembered. You can also pick and manage bars in <strong>Settings → Terminal → Extra key bar → Customise</strong>.</p>
            <ul>
                <li><strong>Standard</strong> — the classic single scrolling row.</li>
                <li><strong>Natural</strong> — one row ordered by frequency of use, with <code>/ - | ~</code> and the arrows in keyboard order (← ↑ ↓ →).</li>
                <li><strong>Natural ×2</strong> — two rows that fill the width: <code>ESC / - Home ↑ End PgUp</code> over <code>Tab Ctrl Alt ← ↓ → PgDn</code>.</li>
                <li><strong>Natural ×3</strong> — the same plus a third row with the function keys.</li>
                <li><strong>Minimal</strong> — just ESC, Tab, Ctrl and the arrows, for narrow screens.</li>
            </ul>
            <p>To build your own, duplicate a preset (the <strong>⋮</strong> menu next to it, or a long press on iOS) or create a new bar. The editor shows the bar exactly as it will look: tap a key to select it, then use the buttons below to move it left or right, to another row, change it, add a key after it or remove it. Each row can either <em>scroll</em> (keys keep their natural width) or <em>fill</em> the screen width (up to about nine keys per row on a phone). Up to three rows; the key size is adjustable.</p>
            <p>Besides the usual keys, a custom bar can hold <strong>text keys</strong>: any text, sent as typed — a single <code>|</code>, a <code>sudo </code> prefix, or a whole command. Use <code>\\n</code> for Enter, <code>\\t</code> for Tab and <code>\\e</code> for Escape, so <code>ls -la\\n</code> becomes a one-tap macro. Two more action keys are available: <strong>pin</strong> keeps the bar visible with the keyboard closed, <strong>keyboard</strong> shows or hides the keyboard.</p>
            <p>Custom bars are included in the settings backup. On Android TV everything works with the remote: the editor's keys and buttons are all reachable with the D-pad.</p>`,

  doc_agent_forwarding: `
            <h2>// AGENT FORWARDING</h2>
            <p>SSH agent forwarding lets the keys stored in SSHBorg be used to authenticate further connections made <em>from inside</em> the remote server — for example, to <code>git clone</code> a private repo, or to hop to a second machine.</p>
            <h3>Enabling forwarding in SSHBorg</h3>
            <p>When adding or editing a host, enable the <strong>Agent forwarding</strong> toggle. SSHBorg will act as an SSH agent for that session.</p>
            <h3>Server-side configuration</h3>
            <p>The server must allow agent forwarding. Check <code>/etc/ssh/sshd_config</code>:</p>
            <pre><code>AllowAgentForwarding yes</code></pre>
            <p>This is the default on most systems. After changing it, restart the SSH daemon:</p>
            <pre><code>sudo systemctl restart sshd</code></pre>
            <h3>Per-host client configuration (optional)</h3>
            <p>If you also connect to this server from a laptop or desktop, you can configure forwarding persistently in your local <code>~/.ssh/config</code>:</p>
            <pre><code>Host myserver
    HostName 203.0.113.42
    User ubuntu
    ForwardAgent yes</code></pre>
            <div class="callout callout-warn">
                <div class="callout-label">// SECURITY NOTE</div>
                Agent forwarding gives the remote server temporary access to your SSH agent socket. A root user (or a compromised process) on that server could use your keys to connect elsewhere while your session is active. Only enable forwarding on servers you trust.
            </div>`,

  doc_encryption: `
            <h2>// CONNECTION ENCRYPTION</h2>
            <p>There is nothing to set up here: every connection is encrypted, and the two ends agree on how the moment they meet. This section is for when you want to know what they agreed on — and why the order they ask in is the part that decides it.</p>
            <p>Each side sends the algorithms it accepts, in the order it prefers them, and the server takes the first name on the client's list that it also knows. The client's order is therefore the order you get: SSHBorg asks for the strongest first, and anything older is reached only when a server has nothing better to offer.</p>
            <h3>What SSHBorg asks for</h3>
            <ul>
                <li><strong>Key exchange</strong>, which derives the keys everything else is encrypted with: <code>mlkem768x25519-sha256</code> first, then <code>sntrup761x25519-sha512</code> (also under its older <code>@openssh.com</code> name), then <code>curve25519-sha256</code> for a server that has neither.</li>
                <li><strong>Host key</strong>, how the server proves it is itself: Ed25519 first, then ECDSA, then RSA signed with SHA-2. RSA signed with SHA-1 (<code>ssh-rsa</code>) is never offered.</li>
                <li><strong>Encryption</strong> of the traffic itself: <code>aes256-gcm@openssh.com</code> first, then <code>aes128-gcm@openssh.com</code>, then the AES-CTR ciphers.</li>
                <li><strong>Integrity</strong>: GCM authenticates what it encrypts, so with either GCM cipher there is no separate MAC to agree on. With AES-CTR it is HMAC-SHA2, applied to the encrypted packet.</li>
            </ul>
            <p>These names come from the SSH library the app is built on, so an update to it can move them. What a particular connection settled on is never a guess:</p>
            <div class="callout callout-info">
                <div class="callout-label">// WHERE TO LOOK</div>
                In the terminal, the <strong>&#8942;</strong> button in the title bar opens <strong>Connection</strong>: the key exchange, the host key, the cipher and the integrity of this session, each with the name that went over the wire. The key exchange line also says whether it was <em>post-quantum</em> or <em>classical</em>, and <strong>Copy</strong> puts the lot on the clipboard — the quickest way to answer "what did it negotiate?" in a bug report.
            </div>
            <h3>Post-quantum key exchange</h3>
            <p>The first two names above are hybrids: a classical X25519 exchange and a post-quantum one — ML-KEM-768, or Streamlined NTRU Prime — carried out side by side, with the session keys derived from both. Whoever wants those keys has to break both, so the hybrid is never weaker than the classical exchange it stands in for.</p>
            <p>The reason to want it now, rather than when quantum computers exist, is that traffic can be recorded now and decrypted later. A session captured this morning and kept on a disk gives up everything in it the day X25519 falls. The host key is a different case: a signature only has to hold while the handshake is happening, and no future machine can retroactively have been the server you connected to last year. That asymmetry is why the key exchange is hybrid while the host key is still classical — a choice, not an omission.</p>
            <h3>Which servers do it</h3>
            <p>OpenSSH <strong>9.0</strong> and newer offer <code>sntrup761x25519-sha512</code>, and have done by default since that release. OpenSSH <strong>9.9</strong> and newer add <code>mlkem768x25519-sha256</code>, which became OpenSSH's own first choice in <strong>10.0</strong>. Neither has to be switched on: a server that has one will use it.</p>
            <p>A server that has neither needs nothing done to it either. It agrees on <code>curve25519-sha256</code>, the same exchange it was already using — that connection is no weaker than it was yesterday, it simply is not hedged against a machine that does not exist yet.</p>
            <p>To see what a server really offers, run <code>sshd -T | grep -i kexalgorithms</code> on it as root. <code>ssh -Q kex</code> lists something else: everything that build of OpenSSH knows how to do, offered or not.</p>
            <div class="callout callout-warn">
                <div class="callout-label">// SSHD_CONFIG</div>
                If <code>KexAlgorithms</code> is set explicitly in <code>sshd_config</code> — by a hardening guide, a compliance template or a configuration management tool — the server offers that list and nothing else. A list written before these algorithms existed switches them off on a server new enough to have them, and the version number will not show it.
            </div>`,

  doc_legacy_ciphers: `
            <h2>// LEGACY CIPHER SUPPORT</h2>
            <p>Some older servers — network appliances, embedded devices, or systems running outdated OpenSSH versions — only support cipher algorithms that modern SSH clients no longer advertise by default.</p>
            <p>When you enable the <strong>Allow Legacy Ciphers</strong> toggle in the host settings, SSHBorg appends the following additional algorithms to the negotiation list:</p>
            <h3>Added algorithms</h3>
            <ul>
                <li><strong>Ciphers:</strong> <code>aes128-cbc</code>, <code>aes192-cbc</code>, <code>aes256-cbc</code>, <code>3des-cbc</code></li>
                <li><strong>Key exchange:</strong> <code>diffie-hellman-group14-sha1</code>, <code>diffie-hellman-group-exchange-sha1</code>, <code>diffie-hellman-group1-sha1</code></li>
                <li><strong>Host key type:</strong> <code>ssh-dss</code> (DSA 1024-bit)</li>
            </ul>
            <p>The added algorithms go to the back of the list, and the server takes the first name on SSHBorg's list that it also supports (see <a href="#encryption">Connection encryption</a>), so enabling this option does not weaken connections to modern servers — the legacy algorithms are reached only when a server can offer nothing better.</p>
            <div class="callout callout-ios">
                <div class="callout-label">// iOS</div>
                On iOS <code>ssh-dss</code> host keys are not available: the SSH library the app is built with no longer includes DSA, so a server whose only host key is DSA cannot be reached from an iPhone or iPad, even with this option on.
            </div>
            <div class="callout callout-warn">
                <div class="callout-label">// SECURITY NOTE</div>
                The algorithms in this list are considered cryptographically weak. Enable this option only for servers you cannot upgrade.
            </div>`,

  doc_connection_drops: `
            <h2>// CONNECTION DROPS &amp; TERMINAL MULTIPLEXERS</h2>
            <p>SSH is a live TCP connection between your phone and the server. If the connection is interrupted — even for a second — the session and everything running inside it is lost.</p>
            <h3>Why connections drop on mobile</h3>
            <p>Mobile networks are particularly prone to connection drops for several reasons:</p>
            <ul>
                <li><strong>IP address changes</strong> — when travelling or switching between cell towers, your carrier may assign you a new public IP. Since TCP connections are tied to the IP address, the existing SSH session becomes invalid immediately.</li>
                <li><strong>Wi-Fi ↔ mobile handover</strong> — switching between a Wi-Fi network and mobile data (or vice versa) changes your IP and breaks any open TCP connection.</li>
                <li><strong>Idle timeouts</strong> — carriers and NAT routers often drop idle connections after a few minutes. Long-running but silent sessions (watching logs, waiting for input) are vulnerable to this.</li>
                <li><strong>Signal loss</strong> — tunnels, underground car parks, or simply a weak signal can briefly drop the network, which is enough to kill a session.</li>
                <li><strong>Android background limits</strong> — while a session is open SSHBorg keeps a foreground service running, with its own notification, so Android does not stop your sessions on a timer: one left open goes on working while you use other apps. What can still end it is the phone reclaiming memory, or the battery saving that some manufacturers apply to background apps — if your sessions stop on their own, excluding SSHBorg from battery optimisation is the first thing to try. Reopening the app lets you connect again.</li>
                <li><strong>iOS suspends apps in the background</strong> — about thirty seconds after SSHBorg leaves the screen, iOS suspends it and its connections drop. When you come back, SSHBorg reconnects by itself (asking for the password only if none is saved) and marks the spot in the output: it is a new shell, and whatever was running in the old one is gone. On iOS a multiplexer is the only way to keep work running while you use another app.</li>
            </ul>
            <div class="callout callout-warn">
                <div class="callout-label">// IMPORTANT</div>
                If you are running a long command (a build, a backup, a database migration) directly in the SSH terminal and the connection drops, the command is killed immediately. Any partial work may be left in an inconsistent state.
            </div>
            <h3>The solution: tmux or screen</h3>
            <p>A terminal multiplexer runs a persistent session <em>on the server</em>, completely independent of your SSH connection. If the connection drops, the session and everything running inside it keeps going. When you reconnect, you re-attach and find everything exactly as you left it.</p>
            <p>This is the single most useful habit for anyone managing servers from a phone.</p>
            <h3>Quick start with tmux</h3>
            <p><code>tmux</code> is available on most modern Linux distributions and is the recommended choice.</p>
            <pre><code># Start a new named session
tmux new -s work

# Detach from the session (leave it running)
Ctrl+B, then D

# List running sessions
tmux ls

# Re-attach to a session
tmux attach -t work

# Re-attach to the most recent session
tmux attach</code></pre>
            <h3>Quick start with screen</h3>
            <p><code>screen</code> is older but available on virtually every Unix system, including minimal server images where tmux may not be installed.</p>
            <pre><code># Start a new named session
screen -S work

# Detach from the session
Ctrl+A, then D

# List running sessions
screen -ls

# Re-attach to a session
screen -r work</code></pre>
            <h3>Recommended workflow on mobile</h3>
            <ol class="steps">
                <li>Connect to the server with SSHBorg.</li>
                <li>Start or re-attach a tmux/screen session immediately: <code>tmux attach || tmux new -s main</code></li>
                <li>Run your commands inside the multiplexer.</li>
                <li>If the connection drops, just reconnect — your session is still there.</li>
            </ol>
            <div class="callout callout-info">
                <div class="callout-label">// TIP</div>
                You can add <code>tmux attach || tmux new -s main</code> to your <code>~/.bashrc</code> or <code>~/.zshrc</code> on the server so that a multiplexer session starts automatically every time you log in via SSHBorg.
            </div>`,

  doc_mosh: `
            <h2>// MOSH (EXPERIMENTAL)</h2>
            <p>Mosh is a second way of carrying the terminal. Instead of sending the server's output down the SSH connection, it keeps the terminal <em>on the server</em> and sends your phone a picture of what the screen looks like, over UDP. Because nothing is tied to a TCP connection any more, the session survives what normally ends one: a change of IP, a Wi-Fi to mobile handover, a tunnel, a phone that was asleep in your pocket. You come back and the session is simply there.</p>
            <p>There is one limit worth knowing before relying on it: a session stays on the address family it was born on. <code>mosh-server</code> listens on the one address the SSH connection arrived on, so a session made over IPv6 cannot follow you onto a network that has no IPv6, and the reverse is just as true on a mobile network that has only IPv6. The <strong>IPv4 / IPv6</strong> setting in the host editor is there for exactly this: choose the family your networks have in common and the session can move between them.</p>
            <p>SSHBorg does not replace SSH with it. SSH still logs you in, starts the mosh server and <strong>stays open</strong>, which is what keeps SFTP, port forwarding, agent forwarding and the command suggestions working on the same host while the terminal rides UDP.</p>
            <p>That half is ordinary SSH, though, so it does not survive what mosh survives: a change of network takes the SSH connection with it, and SFTP, a port forwarding or the command suggestions on that host stop working until you open it again. The terminal carries on.</p>
            <h3>What the server needs</h3>
            <ul>
                <li><strong>mosh installed</strong> — the <code>mosh-server</code> program must be on the server. On most distributions the package is called <code>mosh</code>.</li>
                <li><strong>A UTF-8 locale</strong> — mosh refuses to start without one, because it has to interpret the terminal's contents itself.</li>
                <li><strong>Inbound UDP, ports 60001–60999</strong> — the server must be reachable on them from your phone. This is the one that hotel, campus and corporate networks tend to block.</li>
            </ul>
            <h3>Turning it on</h3>
            <p>Open the host editor and turn on <strong>Mosh</strong>, with the connection switches just above its own three settings. It is per host and off by default: nothing changes for the hosts you leave alone. It is marked experimental because it is new, not because it is unfinished.</p>
            <div class="callout callout-warn">
                <div class="callout-label">// BATTERY</div>
                A mosh session sends a small packet about every three seconds while the server is answering, which is what lets it notice a change of network straight away. That is more radio than a plain SSH session uses, and on a phone it costs battery. While there is no contact those packets slow down by themselves, so an outage does not cost what a conversation does. Leave it off for hosts where you do not need it.
            </div>
            <h3>How long a session survives without contact</h3>
            <p>A mosh session does not die when the phone loses the network: it stays where it is, on the server, and picks up when the phone comes back. How long it waits is yours to set, in <strong>Settings → Mosh session timeout</strong>: from one hour, the default, up to a day.</p>
            <p>The figure is the <strong>server's</strong> — how long <code>mosh-server</code> keeps the session, and the shell inside it, alive after it stops hearing this phone. The app gives up five minutes earlier, because waiting longer than the server means hoping for a session that has already ended.</p>
            <p>The cost of a long one is not battery but the server: a session you forget about holds a <code>mosh-server</code> and its shell, with whatever was running in it, for that whole time. An hour is the careful choice; raise it if you want to close the phone in the evening and find the session in the morning, knowing that this is what you are agreeing to.</p>
            <p>While contact is missing the presence packets slow down on their own — from three seconds out to one a minute, the longer the silence lasts — so a session allowed to last hours does not cost hours of radio. Type something and they start again at once: coming back does not wait for the slowdown.</p>
            <h3>What is different in the terminal</h3>
            <p><strong>The scrollback is partial, and mosh is the reason.</strong> Over SSH everything the server has ever printed passes through your phone, so all of it can be kept. Over mosh only the screen is sent, and a line reaches the history only when the far end expresses the change as <em>scrolling</em>, which it does for anything up to a screenful at a time. One command at a time, that is what happens and the history fills as you would expect. Faster than that, and the whole screen arrives redrawn instead: a build log, a <code>cat</code> of a long file, a long listing leave nothing behind at all. The lines in between never reached the phone, so no app can go back and find them. The scroll gesture is not the problem; there is simply less above the screen than there is over SSH.</p>
            <p>For a history you can rely on over mosh, run <strong>tmux</strong> on the server and scroll in its copy mode: it keeps the lines where they are printed.</p>
            <p><strong>Typing is not faster.</strong> Mosh is famous for instant local echo, which SSHBorg does not do yet: a keystroke still goes to the server and back. Measured on a phone over the same network, typing over mosh is about as quick as over SSH. What you gain is the session not dying.</p>
                        <p><strong>A full-screen program leaves its screen behind.</strong> Over SSH, quitting <code>htop</code> or an editor puts back what was underneath in one stroke: that is the terminal’s alternate screen, and mosh does not carry it. Over mosh the terminal lives on the server, so what the program painted is simply still there when it exits, colours and all. <code>clear</code> puts it right.</p>
            <h3>Mosh through a bastion</h3>
            <p>Mosh cannot be tunnelled. A jump hop is a channel inside an SSH connection, and mosh has no channels: it carries one terminal's screen over UDP and nothing else. A host reachable only through a bastion therefore cannot be reached over mosh — and not only here. The stock mosh client cannot do it either, because the UDP has to travel between your phone and the target directly, while a bastion forwards TCP.</p>
            <p>So SSHBorg turns the arrangement around, which is what mosh's own documentation recommends: <strong>mosh to the bastion</strong>, and one <code>ssh</code> command from there inwards. The terminal then lives on a machine whose network never changes, and your walk from Wi-Fi to mobile touches only the hop mosh protects.</p>
            <p>It takes two host rows and no new setting:</p>
            <ol class="steps">
                <li>On the <strong>bastion's own row</strong>, turn Mosh on.</li>
                <li>On the <strong>target's row</strong>, choose that bastion as the first hop of the jump chain, exactly as for any chain.</li>
            </ol>
            <p>The bastion's switch is the whole decision. The target's own Mosh switch stays off and unavailable — a host with a chain cannot have mosh of its own — and the jump-host section tells you what will happen instead. On connecting, the terminal reaches the bastion over mosh and SSHBorg types the <code>ssh</code> line into it: you see the command on screen, as though you had typed it yourself.</p>
            <p>Everything else follows from the inward hop being run by the bastion and not by your phone:</p>
            <ul>
                <li><strong>The mosh settings that count are the bastion's</strong> — its address family, its UDP ports, its <code>mosh-server</code> command. The target's are never read, because no mosh server is started there.</li>
                <li><strong>Passwords are asked in the terminal.</strong> The bastion's ssh cannot be handed a password SSHBorg is holding, so it asks for one itself and you answer on screen. It also means a hop beyond the bastion needs nothing saved at all: the picker shows what each host logs in with, and a hop with nothing saved can still be chosen there. The bastion's own password is still used normally: that hop is dialled by your phone.</li>
                <li><strong>The target's host key is checked by the bastion</strong>, against its <code>known_hosts</code> rather than the key SSHBorg pinned. The first time, its question appears in the terminal and you answer it there.</li>
                <li><strong>SFTP is unaffected.</strong> The files tab opens an SSH session of its own through the whole chain, exactly as before, because that one can be tunnelled.</li>
                <li><strong>Port forwarding runs from the bastion.</strong> A rule naming a machine reaches it as it always did; a rule saying <code>localhost</code> now means the bastion, not the host behind it.</li>
            </ul>
            <p>If mosh cannot start on the bastion the usual choice appears — carry on over SSH, or leave — and carrying on still walks the chain the same way, only without mosh's protection.</p>
            <div class="callout callout-info">
                <div class="callout-label">// TIP</div>
                Want the same bastion both ways? Duplicate its host row and leave Mosh off on the copy: a chain that starts at the copy is tunnelled as it always was, and one that starts at the original is walked from it over mosh.
            </div>
            <h3>When it cannot start</h3>
            <p>SSHBorg never falls back quietly. If the mosh server cannot be started, or no answer comes back over UDP, it tells you which of those happened and offers two choices: carry on over SSH — the login is already done, so it costs nothing — or leave. Three of the four possible causes are on the server, and the message names the one you have.</p>
            <div class="callout callout-info">
                <div class="callout-label">// TIP</div>
                Mosh is not a substitute for tmux. It keeps a session alive across changes of network; tmux keeps your <em>work</em> alive across everything else, including the app being closed or the phone being restarted. The two together are the strongest arrangement: start mosh to reach the server, and run anything long inside tmux.
            </div>`,

  doc_jump_hosts: `
            <h2>// JUMP HOSTS</h2>
            <p>A jump host (also called a bastion host) is an intermediate server you must pass through to reach a target server that is not directly accessible from the internet. SSHBorg supports single and multi-hop jump chains natively.</p>
            <h3>Configuring a jump host in SSHBorg</h3>
            <ol class="steps">
                <li>Add the bastion server as a regular host in SSHBorg (e.g. <em>bastion</em>).</li>
                <li>Add the target server as another host.</li>
                <li>In the target host settings, set <strong>Jump host</strong> to the bastion host you created.</li>
                <li>Enable <strong>Agent forwarding</strong> on the bastion entry — this allows your key to be forwarded through the bastion to authenticate on the target.</li>
            </ol>
            <div class="callout callout-info">
                <div class="callout-label">// HOW IT WORKS</div>
                SSHBorg establishes an SSH connection to the bastion first, then opens a forwarded TCP channel through it to the target server. Your private key never leaves the phone — the bastion only proxies the encrypted stream.
            </div>
            <h3>Multi-hop chains</h3>
            <p>If you need to jump through more than one intermediate server (e.g. internet → bastion → dmz → target), create an entry for each hop and chain them:</p>
            <ul>
                <li><strong>bastion</strong> — no jump host, agent forwarding on</li>
                <li><strong>dmz</strong> — jump host = bastion, agent forwarding on</li>
                <li><strong>target</strong> — jump host = dmz</li>
            </ul>
            <div class="callout callout-warn">
                <div class="callout-label">// IMPORTANT</div>
                Agent forwarding must be enabled on <em>every intermediate hop</em>, not just the first one. Without it, the authentication chain breaks and the connection to the final server will fail with a "permission denied" error.
            </div>
            <h3>Equivalent manual configuration (for reference)</h3>
            <p>The equivalent setup in a desktop <code>~/.ssh/config</code> looks like this:</p>
            <pre><code>Host bastion
    HostName bastion.example.com
    User admin
    ForwardAgent yes

Host target
    HostName 10.0.1.50
    User ubuntu
    ProxyJump bastion
    ForwardAgent yes</code></pre>
            <p>With this config, <code>ssh target</code> on your laptop transparently jumps through the bastion.</p>
            <h3>Firewall requirements</h3>
            <ul>
                <li>Your phone must be able to reach the bastion on its SSH port (usually 22).</li>
                <li>The bastion must be able to reach the target on its SSH port.</li>
                <li>The target does <em>not</em> need to be reachable directly from your phone.</li>
            </ul>`,

  doc_sessions: `
            <h2>// MULTIPLE SESSIONS</h2>
            <p>SSHBorg lets you keep several SSH terminal sessions and SFTP file manager sessions open at the same time, even to different servers.</p>
            <ul>
                <li>Tap a host to open a terminal, or choose <strong>Files</strong> in its menu to open the file manager. On a host that already has sessions open, the same menu opens further ones.</li>
                <li>Switch between open sessions with the tabs below the terminal; a host with several sessions opens a numbered picker.</li>
                <li>Sessions stay alive in the background as long as the network connection holds — on iOS only for a short while, see <a href="#connection-drops">Connection Drops</a>.</li>
                <li>The host list shows a small badge next to each host with the number of active SSH and SFTP sessions, so you can see at a glance what is open.</li>
            </ul>
            <div class="callout callout-info">
                <div class="callout-label">// TIP</div>
                Long-running commands (builds, backups, log tailing) keep running even when you switch to another session. Use a terminal multiplexer like <code>tmux</code> or <code>screen</code> on the server side if you want them to survive even if the SSH connection drops.
            </div>`,

  doc_security: `
            <h2>// APP SECURITY</h2>
            <h3>App lock</h3>
            <p>Choose how the app is protected in <strong>Settings → Security → App lock</strong>: <strong>None</strong> (default), <strong>Biometric only</strong> (fingerprint or face unlock), <strong>Device lock</strong> (the device PIN, pattern, or password, alongside biometrics), or an in-app <strong>PIN or passphrase</strong>. When a lock is active, SSHBorg requires authentication before showing any host, credential, or session data. If authentication is refused, or you cancel it, the app stays on its own lock screen with a button to try again — it does not close, so the sessions you had open are still there when you unlock.</p>
            <p>The in-app <strong>PIN or passphrase</strong> works on any device, even without biometric hardware or a system screen lock — which makes it the right choice on an Android TV. Changing or removing it asks for the current one first. There is no way to recover it if forgotten: you would have to clear the app's data or reinstall, so keep a backup of your hosts.</p>
            <p>You can set an inactivity timeout — after that long in the background the app locks automatically.</p>
            <div class="callout callout-ios">
                <div class="callout-label">// iOS</div>
                The lock offers <strong>None</strong>, <strong>Biometric only</strong> (Face ID or Touch ID) and <strong>Device lock</strong> (the device passcode or biometrics). There is no in-app PIN or passphrase.
            </div>
            <h3>Screenshot protection</h3>
            <p>By default SSHBorg blocks screenshots and screen recording to prevent sensitive terminal content from leaking via the recent-apps screen or screen capture tools.</p>
            <p>If you need to take a screenshot (e.g. to share a terminal output), you can temporarily disable screenshot protection in <strong>Settings → Security → Allow screenshots</strong>.</p>
            <div class="callout callout-ios">
                <div class="callout-label">// iOS</div>
                iOS does not let an app block screenshots or screen recording, so there is no such setting. With an app lock enabled, SSHBorg covers its contents the moment it leaves the screen, so hosts and terminals do not show in the app switcher.
            </div>
            <h3>Credential storage</h3>
            <p>With <strong>Encrypt sensitive data</strong> turned on (see <a href="#ssh-keys">SSH Keys</a>), passwords and private keys are stored encrypted with a key held in the <strong>Android Keystore</strong> — hardware-backed on Android 10+ — or, on iOS, in the <strong>Keychain</strong>, restricted to this device. Credentials are never written to external storage or transmitted anywhere.</p>
            <div class="callout callout-warn">
                <div class="callout-label">// BACKUP NOTE</div>
                Because the encryption key never leaves the device's secure hardware, keys <strong>cannot be restored</strong> from a cloud or device backup and will not transfer to a new phone automatically. Before switching devices, make sure to authorize a new key generated on the new device on all your servers.
            </div>
            <h3>The strongest setup</h3>
            <p>Each piece above is useful on its own. Together they are as tight as the app gets, and it takes a couple of minutes:</p>
            <ol>
                <li>Turn on <strong>Settings → Security → Encrypt sensitive data</strong>.</li>
                <li>Set the app lock to <strong>Biometric only</strong> — or to <strong>PIN or passphrase</strong> if you would rather not rely on the phone's biometrics.</li>
                <li>Set the lock timeout to <strong>Immediately</strong>, or at most <strong>30 seconds</strong>.</li>
                <li>Generate a new key in the app, with a name that tells you which device it is.</li>
                <li>Authorize that key on your servers, and use it instead of a password.</li>
            </ol>
            <p>A key generated on the phone has never existed anywhere else: there is no older copy of it that might already have leaked, and nothing to clean up on another machine. One key per device also means that losing the phone costs you one line in <code>authorized_keys</code> — remove it and your other devices keep working, which is why the name is worth choosing well.</p>
            <p>What none of this can do: if the phone itself is compromised, that key is compromised with it, whatever protects it on disk. A passphrase on the key would not save it either — anything able to read the app's storage can also read what you type. That is why SSHBorg asks for a key's passphrase once, when importing it, and stores the key unlocked instead of keeping the passphrase (see <a href="#ssh-keys">SSH Keys</a>).</p>`,

  doc_android_tv: `
            <h2>// ANDROID TV</h2>
            <p>SSHBorg runs on Android TV and Google TV. It works with the remote's D-pad, but because it is a text-heavy app, a physical keyboard makes a real difference.</p>
            <h3>Navigating with the remote</h3>
            <ul>
                <li><strong>D-pad arrows</strong> — move the focus between rows and controls.</li>
                <li><strong>OK (center)</strong> — the primary action: connect to a host, open a folder, download a file, expand a group. In the terminal it opens the on-screen keyboard.</li>
                <li><strong>Back</strong> — go up a level or leave the screen.</li>
            </ul>
            <h3>Opening a row's menu</h3>
            <p>To rename, delete, edit, duplicate or download from a row, open its menu: press the remote's <strong>Menu (options) key</strong> on the focused row, or <strong>hold OK</strong> (long-press). OK by itself runs the primary action, not the menu.</p>
            <h3>Typing: use a physical keyboard</h3>
            <p>A <strong>physical keyboard — USB or Bluetooth</strong> (Android TV supports both) is strongly recommended, and effectively required for the terminal. With one, text fields and the shell behave normally.</p>
            <p>Without one, the on-screen keyboard still handles short entries: focus a field, press OK to open it, type, and press the keyboard's <strong>OK / Go</strong> to confirm — on the password prompt this connects directly. Entering shell commands with the on-screen keyboard, however, is impractical. In the terminal that keyboard is opened with OK and put away with Back.</p>
            <h3>Locking the app on a TV</h3>
            <p>A TV usually has no fingerprint reader or screen lock, so protect the app with the built-in <strong>PIN or passphrase</strong> lock (Settings → Security) — it works entirely with the remote or a keyboard. See <a href="#security">App Security</a>.</p>`,

  doc_licenses: `
            <h2>// OPEN SOURCE LICENSES</h2>
            <p>SSHBorg is free software, released under the <strong>GNU General Public License v3</strong>. Its source code is on GitHub, for both the Android and the iOS app. It uses the following libraries, each under its own licence:</p>
            <ul>
                <li><a href="https://github.com/mwiede/jsch" target="_blank" rel="noopener"><strong>mwiede/JSch</strong></a> — the SSH protocol on Android — BSD-style licence</li>
                <li><a href="https://www.bouncycastle.org" target="_blank" rel="noopener"><strong>Bouncy Castle</strong></a> — cryptography on Android — MIT-style licence</li>
                <li><a href="https://github.com/Rosemoe/sora-editor" target="_blank" rel="noopener"><strong>sora-editor</strong></a> — the text editor widget for editing files on the server, on Android — GNU LGPL v2.1</li>
                <li><a href="https://libssh2.org" target="_blank" rel="noopener"><strong>libssh2</strong></a> — the SSH protocol on iOS — BSD licence</li>
            </ul>
            <p>None of them connects to anything on its own: the only addresses SSHBorg contacts are the servers you tell it about, and sshborg.com when you tap a link. There are no analytics libraries, no advertising libraries and no trackers of any kind.</p>`,

  doc_backup: `
            <h2>// CONFIGURATION BACKUP</h2>
            <p>SSHBorg can export and import host configurations and app settings as a JSON file. This lets you transfer your server list to another device or keep a portable backup of your setup.</p>
            <div class="callout callout-warn">
                <div class="callout-label">// IMPORTANT</div>
                The backup includes your host configurations and app settings (terminal, appearance, behaviour). <strong>Passwords and SSH keys are never exported</strong> — the key material must be set up again on a new device. The backup does record the <em>name</em> of the key each host uses, so if you re-create a key with the same name before importing, its hosts are re-linked to it automatically. The app lock does not travel either: the PIN or passphrase and the biometric setting are set up again on the new device.
            </div>
            <h3>Exporting</h3>
            <p>Go to <strong>Settings → Backup → Export backup</strong>. Choose where to save the file using the system file picker. The file is named <code>sshborg_backup.json</code> by default (<code>sshborg-backup-</code><em>date</em><code>.json</code> on iOS).</p>
            <h3>Importing</h3>
            <p>Go to <strong>Settings → Backup → Import backup</strong>. Select the <code>.json</code> file you previously exported (or created manually). SSHBorg merges it with the existing host list:</p>
            <ul>
                <li>Hosts whose <strong>label</strong> matches an existing entry are <strong>updated</strong>.</li>
                <li>Hosts with a new label are <strong>added</strong>.</li>
                <li>Hosts not present in the file are <strong>left unchanged</strong>.</li>
                <li>An updated host keeps its saved password, key and accepted host key — the backup never carries them.</li>
                <li>A host with no key is linked to a key whose name matches the exported <code>keyLabel</code>, if one exists; otherwise the field is ignored.</li>
                <li>An updated host keeps the usage data this device already has — last connection, counter and manual position; the file only fills in what is missing.</li>
</ul>
            <h3>JSON format</h3>
            <p>The export file is a plain JSON object. You can also create it by hand to bulk-import a server list from another source.</p>
            <pre><code>{
  "version": 11,
  "exported_at": "2026-05-14T10:00:00Z",
  "groups": [
    { "name": "Production", "color": -1754827, "position": 0 }
  ],
  "hosts": [
    {
      "label":           "My VPS",
      "hostname":        "203.0.113.42",
      "port":            22,
      "username":        "ubuntu",
      "agentForwarding": false,
      "jumpMode":        "simple",
      "jumpHosts":       null,
      "jumpHostIdList":  null,
      "portForwardings": null,
      "sftpStartMode":   "last",
      "sftpStartDir":    null,
      "sftpShowHidden":  false,
      "allowLegacyCiphers": false,
      "mosh":            false,
      "moshFamily":      "auto",
      "moshPorts":       null,
      "moshCommand":     null,
      "clipboardWrite":  false,
      "position":        0,
      "lastConnected":   1757404800000,
      "connectCount":    12,
      "keyLabel":         "My VPS key",
      "group":           "Production"
    }
  ],
  "settings": {
    "night_mode":            0,
    "scrollback_lines":      2000,
    "terminal_font_size":    13,
    "terminal_color_scheme": 0,
    "double_tap_action":     0
  }
}</code></pre>
            <p>The optional <code>settings</code> object holds your app preferences and is written automatically on export; you can leave it out when creating the file by hand.</p>
            <h3>Field reference</h3>
            <ul>
                <li><code>label</code> — display name shown in SSHBorg. Used as the unique key for merging on import. <strong>Required.</strong></li>
                <li><code>hostname</code> — server address or IP (IPv4 or IPv6). <strong>Required.</strong></li>
                <li><code>port</code> — SSH port. Defaults to <code>22</code>.</li>
                <li><code>username</code> — login user. <strong>Required.</strong></li>
                <li><code>agentForwarding</code> — <code>true</code> to enable SSH agent forwarding. Defaults to <code>false</code>.</li>
                <li><code>jumpMode</code> — <code>"simple"</code> (use the <code>jumpHosts</code> text) or <code>"host_list"</code> (use SSHBorg internal host IDs). Use <code>"simple"</code> when creating the file manually.</li>
                <li><code>jumpHosts</code> — comma-separated jump hosts in <code>[user@]host[:port]</code> format. Only used when <code>jumpMode</code> is <code>"simple"</code>.</li>
                <li><code>portForwardings</code> — newline-separated forwarding rules in SSH syntax, <code>-L</code> (the default) or <code>-R</code>, e.g. <code>"8080:localhost:8080\\n-R 9000:localhost:3000"</code>.</li>
                <li><code>sftpStartMode</code> — SFTP starting directory: <code>"last"</code> (remember last visited), <code>"fixed"</code> (always use <code>sftpStartDir</code>), <code>"home"</code> (server home). Defaults to <code>"last"</code>.</li>
                <li><code>sftpStartDir</code> — path to use when <code>sftpStartMode</code> is <code>"fixed"</code>.</li>
                <li><code>sftpShowHidden</code> — <code>true</code> to show hidden files (dotfiles, names starting with ".") in the SFTP browser for this host. Defaults to <code>false</code>.</li>
                <li><code>allowLegacyCiphers</code> — <code>true</code> to enable the legacy cipher algorithms described above. Defaults to <code>false</code>.</li>
                <li><code>mosh</code> — <code>true</code> to carry this host's terminal over mosh. Needs <code>mosh-server</code> on the server. Default: <code>false</code>.</li>
                <li><code>moshFamily</code> — which address family the session is made over: <code>"auto"</code>, <code>"ipv4"</code> or <code>"ipv6"</code>. A session stays on the family it was born on, so this is what lets it follow you between networks. Default: <code>"auto"</code>.</li>
                <li><code>moshPorts</code> — the UDP ports <code>mosh-server</code> may choose from, as <code>60001-60999</code> or a single port. Omitted, mosh uses its own range of a thousand.</li>
                <li><code>moshCommand</code> — what to run on the server when <code>mosh-server</code> is not what a non-interactive shell finds on its PATH.</li>
                <li><code>clipboardWrite</code> — <code>true</code> to let programs on this host put text on the device clipboard, with <code>OSC 52</code>. Off for every host that does not say so, including every host in a backup written before this field existed: it grants a machine something, so a silence can only mean no.</li>
                <li><code>keyLabel</code> — name of the SSH key this host uses. On import, if a key with this name exists it is linked to the host; otherwise the field is ignored. The key itself is never included in the backup.</li>
                <li><code>group</code> — name of the group the host belongs to. Groups are listed in the top-level <code>groups</code> array with their <code>name</code> and <code>color</code> (ARGB as a signed 32-bit integer). If a host references a group that is not in the array, it is created automatically with a default color — so you can omit the array entirely when writing the file by hand.</li>
                <li><code>color</code> — optional per-host color (ARGB as a signed 32-bit integer). It overrides the group color.</li>
                            <li><code>position</code> — place of the host in the manual list order, counted inside its own section (the ungrouped block, or one group). Omit it and the host is appended at the end. Groups carry a <code>position</code> of their own in the <code>groups</code> array.</li>
                <li><code>lastConnected</code> — time of the last connection, in milliseconds since the Unix epoch. Feeds the "recently used" order.</li>
                <li><code>connectCount</code> — how many terminal sessions were opened to this host. Feeds the "most used" order.</li>
            </ul>
            <div class="callout callout-info">
                <div class="callout-label">// OPTIONAL FIELDS</div>
                All fields except <code>label</code>, <code>hostname</code>, and <code>username</code> are optional. Omitted fields fall back to their defaults.
            </div>`,

  // ── changelog.html ─────────────────────────────────────────────────────────
  nav_changelog:               'Changelog',
  page_title_changelog:        'SSHBorg – Changelog',
  meta_description_changelog:  'Release history of SSHBorg for {PLATFORM}: what changed in every version.',
  changelog_subtitle:          'Every released version, newest first.',
};
