'use strict';
module.exports = {
  page_title:        'SSHBorg – SSH- &amp; SFTP-Client für Android und iOS',
  meta_description:  'SSHBorg ist ein leistungsstarker SSH- und SFTP-Client für Android, iPhone und iPad. Verwalte deine Server sicher vom Smartphone aus – mit Schlüssel-Authentifizierung, verschlüsseltem Speicher und biometrischer Sperre.',

  nav_features:  'Funktionen',
  nav_security:  'Sicherheit',
  nav_guide:     'Benutzerhandbuch',
  nav_support:   'Fehler melden',
  nav_privacy:   'Datenschutz',
  nav_tip:       'Projekt unterstützen',
  nav_contact:   'Kontakt',

  hero_sub: 'Ein leistungsstarker SSH- &amp; SFTP-Client für Android und iOS.<br>Verwalte deine Server sicher direkt vom Smartphone aus.',

  badge_no_ads:      'Keine Werbung',
  badge_no_tracking: 'Kein Tracking',
  badge_no_cloud:    'Keine Cloud',
  badge_free:        'Kostenlos',
  badge_android:     'Android 9+',
  badge_ios: 'iOS 16+',

  cta_download:   'DOWNLOAD',
  cta_play:       'Google Play',
  cta_appgallery: 'AppGallery',
  cta_fdroid:     'F-Droid',
  cta_appstore: 'App Store',

  features_title: '// FUNKTIONEN',

  feat_terminal_title: 'VOLLES SSH-TERMINAL',
  feat_terminal_desc:  'Interaktives Terminal mit VT100/xterm-Emulation, vollständiger UTF-8-Unterstützung und mehreren gleichzeitigen Sitzungen.',
  feat_mosh_title:     'MOSH-SITZUNGEN',
  feat_mosh_desc:      'Das Terminal eines Hosts über mosh führen: die Sitzung übersteht einen IP-Wechsel, den Übergang von WLAN zu Mobilfunk und ein Telefon, das in der Tasche geschlafen hat. Getestet mit mosh-server 1.4.0. Experimentell, pro Host einschaltbar.',
  feat_mosh_badge:     'Mosh 1.4.0',
  feat_sftp_title:     'SFTP-DATEIMANAGER',
  feat_sftp_desc:      'Dateien auf deinen Servern durchsuchen, hochladen, herunterladen, umbenennen und löschen – mit einem intuitiven Dateimanager.',
  feat_keys_title:     'SSH-SCHLÜSSEL-AUTH',
  feat_keys_desc:      'Ed25519-, ECDSA- und RSA-Schlüssel direkt auf deinem Gerät generieren. Kein Passwort erforderlich.',
  feat_jump_title:     'JUMP-HOST-UNTERSTÜTZUNG',
  feat_jump_desc:      'Verbinde dich über einen oder mehrere Bastion-Hosts mit transparentem Tunneling. Vollständiges SSH-Agent-Forwarding.',
  feat_biometric_title:'APP-SPERRE',
  feat_biometric_desc: 'Sperre die App mit Biometrie oder dem Gerätecode — und auf Android auch mit einem In-App-PIN bzw. einer Passphrase, die sogar auf Android TV funktioniert. Konfigurierbares Timeout.',
  feat_multilingual_title: 'MEHRSPRACHIG',
  feat_multilingual_desc:  'Verfügbar in Englisch, Italienisch, Französisch, Deutsch, Spanisch, Portugiesisch, Ukrainisch, Russisch, Chinesisch und Japanisch.',
  feat_theme_title:    'DUNKLES &amp; HELLES DESIGN',
  feat_theme_desc:     'Folgt dem Systemdesign oder lässt dich selbst wählen. In jeder Lichtsituation gut lesbar.',
  feat_sessions_title: 'MEHRERE SITZUNGEN',
  feat_sessions_desc:  'Mehrere SSH- und SFTP-Sitzungen gleichzeitig offen halten. Sofort zwischen ihnen wechseln.',

  security_title: '// DATENSCHUTZ BY DESIGN',
  security_desc:  'SSHBorg erfasst niemals deine Daten. Alles bleibt auf deinem Gerät – Zugangsdaten, Schlüssel, Verbindungen.',

  sec_badge_keystore:   'Hardware-Verschlüsselung des Geräts',
  sec_badge_analytics:  'Keine Analysen',
  sec_badge_sdks:       'Keine Drittanbieter-SDKs',
  sec_badge_screenshots:'Schutz der Bildschirminhalte',
  sec_badge_opensource: 'Open Source — GPL v3',

  security_pp_link: 'Vollständige Datenschutzerklärung lesen &rarr;',

  tip_title:  '// PROJEKT UNTERSTÜTZEN',
  tip_desc:   'SSHBorg ist kostenlos, ohne Werbung und ohne Tracking. Wenn es dir Zeit spart, hilft ein kleiner Beitrag dabei, es am Laufen zu halten.',
  kofi_cta:        'Projekt auf Ko-fi unterstützen',
  kofi_hero_cta:   'Projekt unterstützen',
  support_title: '// FEHLER MELDEN',
  support_desc: 'Einen Fehler gefunden oder eine Idee? Eröffne ein Issue im Repository der App, die du nutzt — oder schreib mir einfach.',
  support_issues_android: 'Android-Issues',
  support_issues_ios: 'iOS-Issues',

  footer_privacy: 'Datenschutz',
  footer_issues:  'Fehler &amp; Feedback',
  footer_source:  'Quellcode',
  footer_licenses: 'Lizenzen',
  footer_powered: 'SSH-Konnektivität bereitgestellt von',

  page_title_docs:       'SSHBorg – Benutzerhandbuch',
  meta_description_docs: 'SSHBorg-Benutzerhandbuch für Android und iOS: SSH-Schlüssel, Jump-Hosts, Agent-Forwarding, Befehlsvorschläge, tmux und mehr.',

  nav_home:           'Startseite',
  nav_getting_started:'Erste Schritte',
  nav_ssh_keys:       'SSH-Schlüssel',
  nav_jump_hosts:     'Jump-Hosts',
  nav_sftp:           'SFTP',
  nav_backup:         'Backup',

  doc_page_title:    '// BENUTZERHANDBUCH',
  doc_page_subtitle: 'Praxisanleitung — Schritt für Schritt, um das Beste aus SSHBorg auf Android und iOS herauszuholen. Wo sich die iOS-App unterscheidet, sagt es ein mit iOS markierter Hinweis.',

  toc_title: '// INHALT',

  doc_toc: `            <li><a href="#adding-host">Host hinzufügen</a></li>
            <li><a href="#host-groups">Host-Gruppen</a></li>
            <li class="sub"><a href="#host-groups">Reihenfolge</a></li>
            <li><a href="#sftp">SFTP-Dateimanager</a></li>
            <li class="sub"><a href="#sftp">Navigation</a></li>
            <li class="sub"><a href="#sftp">Hoch- &amp; Herunterladen</a></li>
            <li class="sub"><a href="#sftp">Mehrfachauswahl</a></li>
            <li class="sub"><a href="#sftp">Dateien bearbeiten</a></li>
            <li class="sub"><a href="#sftp">Hex-Editor</a></li>
            <li><a href="#ssh-keys">SSH-Schlüssel</a></li>
            <li class="sub"><a href="#ssh-keys">Schlüssel generieren</a></li>
            <li class="sub"><a href="#ssh-keys">Auf Server autorisieren</a></li>
            <li class="sub"><a href="#ssh-keys">Schlüsselsicherheit</a></li>
            <li><a href="#suggestions">Befehlsvorschläge</a></li>
            <li class="sub"><a href="#suggestions">Funktionsweise</a></li>
            <li class="sub"><a href="#suggestions">Fehlerbehebung</a></li>
            <li><a href="#terminal">Terminal-Gesten</a></li>
            <li><a href="#terminal-settings">Terminal-Einstellungen</a></li>
            <li><a href="#extra-keys">Extra-Tastenleiste</a></li>
            <li><a href="#agent-forwarding">Agent-Forwarding</a></li>
            <li><a href="#encryption">Verbindungsverschlüsselung</a></li>
            <li class="sub"><a href="#encryption">Post-quantensicherer Schlüsselaustausch</a></li>
            <li class="sub"><a href="#encryption">Welche Server es können</a></li>
            <li><a href="#legacy-ciphers">Legacy-Verschlüsselung</a></li>
            <li><a href="#connection-drops">Verbindungsabbrüche</a></li>
            <li class="sub"><a href="#connection-drops">tmux / screen</a></li>
            <li><a href="#mosh">Mosh (experimentell)</a></li>
            <li class="sub"><a href="#mosh">Was der Server braucht</a></li>
            <li class="sub"><a href="#mosh">Über einen Bastion-Host</a></li>
            <li><a href="#jump-hosts">Jump-Hosts</a></li>
            <li class="sub"><a href="#jump-hosts">Multi-Hop-Ketten</a></li>
            <li><a href="#sessions">Mehrere Sitzungen</a></li>
            <li><a href="#security">App-Sicherheit</a></li>
            <li class="sub"><a href="#security">Die sicherste Einrichtung</a></li>
            <li><a href="#backup">Konfiguration sichern</a></li>
            <li><a href="#android-tv">Android TV</a></li>
            <li><a href="#licenses">Open-Source-Lizenzen</a></li>`,

  doc_adding_host: `
            <h2>// HOST HINZUFÜGEN</h2>
            <p>Tippe auf die Schaltfläche <strong>+</strong> im Host-Bildschirm, um einen neuen Server hinzuzufügen (unter iOS öffnet sie ein kurzes Menü: wähle <em>Host hinzufügen</em>).</p>
            <h3>Pflichtfelder</h3>
            <ul>
                <li><strong>Hostname / IP</strong> — die Server-Adresse oder IP. Sowohl IPv4 als auch IPv6 werden unterstützt.</li>
                <li><strong>Port</strong> — Standard ist 22. Ändere ihn, wenn dein Server SSH auf einem anderen Port betreibt.</li>
                <li><strong>Benutzername</strong> — der Unix-Benutzer, mit dem du dich anmelden möchtest (z. B. <code>ubuntu</code>, <code>root</code>, <code>deploy</code>).</li>
                <li><strong>Authentifizierung</strong> — wähle zwischen Passwort oder SSH-Schlüssel (empfohlen).</li>
            </ul>
            <h3>Host-Fingerabdruck-Verifizierung</h3>
            <p>Bei der ersten Verbindung zeigt SSHBorg den Fingerabdruck des Servers und bittet dich, ihn zu akzeptieren. Dies ist eine Sicherheitsprüfung: Sie stellt sicher, dass du dich mit dem richtigen Gerät verbindest und nicht mit einem Angreifer. Überprüfe, ob der Fingerabdruck mit dem übereinstimmt, den dir dein Server-Administrator mitgeteilt hat oder den du über einen vertrauenswürdigen Kanal erhalten hast.</p>
            <p>Nach der Akzeptanz wird der Fingerabdruck lokal gespeichert. Wenn er sich bei einer zukünftigen Verbindung ändert, warnt dich SSHBorg — dies könnte auf einen Server-Neuaufbau, eine Schlüsselrotation oder einen Man-in-the-Middle-Angriff hinweisen.</p>
            <p>Diese Warnung ist unmissverständlich: eine rote Zeile, die sagt, dass dies nicht der für diesen Host gespeicherte Schlüssel ist, der Fingerabdruck des gerade angebotenen Schlüssels und eine Schaltfläche <strong>Schlüssel ersetzen</strong> statt <em>Vertrauen</em>. Beim Akzeptieren wird der gespeicherte Schlüssel wirklich ersetzt, sodass die nächste Verbindung wieder still ist; bei einem Jump-Host wird genauso gefragt. Wenn du die Änderung nicht erwartet hast, akzeptiere sie nicht — frage zuerst die Serververwaltung.</p>
            <div class="callout callout-info">
                <h3>Die Meldung des Servers vor der Anmeldung</h3>
            <p>Viele Server senden eine Meldung, bevor sie jemanden hereinlassen: einen rechtlichen Hinweis, ein Wartungsfenster, eine Vorgangsnummer. SSHBorg zeigt sie über der Passwortabfrage, damit du sie lesen kannst, bevor du tippst, und sie bleibt stehen, wenn das Passwort abgelehnt und erneut verlangt wird.</p>
            <p>Sie erscheint immer dann, wenn die App dich nach einem Passwort fragt — im Terminal und im Dateimanager. Mit gespeichertem Passwort oder mit einem Schlüssel gibt es keine Abfrage und daher nichts zu zeigen. Die Meldung wird so dargestellt, wie der Server sie gezeichnet hat: Zeilen werden nie umgebrochen, damit ein spaltenweise gesetztes Banner seine Form behält, und das Feld lässt sich nach unten und zur Seite scrollen, wenn es nicht passt. Auf Android TV hat das Feld den Fokus, sobald der Dialog aufgeht — scrolle mit dem D-Pad, und wenn nichts mehr zu scrollen ist, wandert der Fokus weiter zum Passwortfeld.</p>
            <div class="callout-label">// TIPP</div>
                Den Server-Fingerabdruck kannst du jederzeit überprüfen mit:
                <pre><code>ssh-keygen -lf /etc/ssh/ssh_host_ed25519_key.pub</code></pre>
            </div>`,

  doc_host_groups: `
            <h2>// HOST-GRUPPEN</h2>
            <p>Wenn die Serverliste wächst, kannst du Hosts in einklappbare, farblich markierte Gruppen organisieren — zum Beispiel <em>Produktion</em>, <em>Homelab</em>, <em>Kunden</em>.</p>
            <h3>Eine Gruppe erstellen</h3>
            <ol class="steps">
                <li>Füge einen Host hinzu oder bearbeite ihn und öffne das Dropdown <strong>Gruppe</strong>.</li>
                <li>Wähle <strong>Neue Gruppe…</strong>, gib einen Namen ein und wähle eine der vordefinierten Farben.</li>
                <li>Speichere den Host — die Hostliste zeigt die Gruppe nun als eigenen Abschnitt.</li>
            </ol>
            <p>Unter iOS lässt sich eine Gruppe auch für sich allein anlegen, über die Schaltfläche <strong>+</strong> → <em>Neue Gruppe</em>.</p>
            <h3>Mit Gruppen arbeiten</h3>
            <ul>
                <li><strong>Ein-/Ausklappen</strong> — tippe auf die Gruppenüberschrift, um sie zu- oder wieder aufzuklappen. Der Zustand wird gemerkt, auch nach einem Neustart der App.</li>
                <li><strong>Farbe</strong> — die Gruppenfarbe erscheint als Punkt in der Überschrift und als Einfärbung der Host-Symbole in der Gruppe.</li>
                <li><strong>Bearbeiten</strong> — halte die Überschrift gedrückt und wähle <em>Bearbeiten</em>, um die Gruppe umzubenennen oder die Farbe zu ändern.</li>
                <li><strong>Löschen</strong> — halte die Überschrift gedrückt und wähle <em>Löschen</em>. Die Hosts der Gruppe werden <em>nicht</em> gelöscht — sie sind danach einfach ohne Gruppe.</li>
            </ul>
            <p>Farben lassen sich aus den Schnellauswahl-Feldern wählen oder unter Android frei mit dem Verlaufs-Farbwähler mischen — unter iOS stehen die Farbfelder zur Auswahl. Ein Host kann auch eine <strong>eigene Farbe</strong> haben — einstellbar im Host-Editor direkt unter der Gruppe —, die die Gruppenfarbe überschreibt und auch für Hosts ohne Gruppe funktioniert.</p>
            <p>Hosts ohne Gruppe bleiben oben in der Liste, und solange du keine Gruppe erstellst, sieht die Liste genauso aus und verhält sich genauso wie bisher.</p>
            <h3>Reihenfolge</h3>
            <p>Wähle unter <strong>Einstellungen → Reihenfolge der Hostliste</strong>, wie die Liste angeordnet wird:</p>
            <ul>
                <li><strong>Alphabetisch</strong> (Standard) — Gruppen nach Name, Hosts nach Bezeichnung innerhalb jeder Gruppe.</li>
                <li><strong>Zuletzt verwendet</strong> — der zuletzt verbundene Host steht oben; nie verwendete Hosts stehen unten.</li>
                <li><strong>Am meisten verwendet</strong> — Hosts mit den meisten Verbindungen zuerst.</li>
                <li><strong>Manuell</strong> — die Reihenfolge, die du selbst festlegst.</li>
            </ul>
            <p>In den ersten drei Modi bleiben die Gruppen alphabetisch, sodass die Abschnittsüberschriften nie wandern und nur die Hosts darin neu angeordnet werden. In der manuellen Reihenfolge lassen sich auch die Gruppen verschieben.</p>
            <p>Zum Umsortieren wähle <strong>Manuell</strong>, öffne dann das Menü eines Hosts oder einer Gruppenüberschrift — die Schaltfläche <strong>⋮</strong> (<strong>…</strong> unter iOS), ein langer Druck oder die <em>Menü</em>-Taste der Android-TV-Fernbedienung — und nutze <strong>Nach oben</strong> / <strong>Nach unten</strong>. Ein Host bewegt sich nur innerhalb seines eigenen Abschnitts: um ihn in eine andere Gruppe zu legen, ändere die Gruppe im Host-Editor. Beim Wechsel auf manuell bleibt genau die Reihenfolge erhalten, die gerade zu sehen war, es springt also nichts, und später hinzugefügte Hosts landen am Ende ihres Abschnitts.</p>`,

  doc_sftp: `
            <h2>// SFTP-DATEIMANAGER</h2>
            <p>Der SFTP-Dateimanager ermöglicht es, Dateien auf dem Server direkt vom Telefon aus zu durchsuchen, hochzuladen, herunterzuladen, umzubenennen und zu löschen. Öffne ihn vom Host-Bildschirm aus über <strong>Dateien</strong> im Menü eines Hosts.</p>
            <h3>Navigation</h3>
            <p>Tippe auf einen Ordner, um ihn zu öffnen. Verwende den Zurück-Pfeil oder tippe auf ein Segment der Pfadleiste, um im Verzeichnisbaum nach oben zu navigieren. Ein Tippen auf eine Datei öffnet, was du mit ihr tun kannst: herunterladen, im Editor öffnen, umbenennen, löschen.</p>
            <p>Der Pfad lässt sich auch schreiben: Der Stift am Ende der Leiste macht daraus ein Eingabefeld. Ein führendes <code>~</code> ist dein Home-Verzeichnis, ein Name allein zählt ab dem aktuellen Ordner, und <code>..</code> geht eine Ebene nach oben — wie in einer Shell. Ist das Geschriebene kein Ordner, bleibt alles, wo es war, und der Grund wird angezeigt.</p>
            <p>Symbolische Links werden mit einem kleinen Ketten-Badge angezeigt. Antippen eines Symlinks navigiert zum Ziel: Zeigt er auf ein Verzeichnis, wird es geöffnet; zeigt er auf eine Datei, verhält er sich wie eine normale Datei.</p>
            <h3>Dateien hochladen</h3>
            <p>Tippe auf die <strong>Upload</strong>-Schaltfläche (↑), um eine oder mehrere Dateien aus dem Gerätespeicher auszuwählen. Der Upload startet sofort, der Fortschritt wird oben im Bildschirm angezeigt.</p>
            <h3>Dateien und Ordner herunterladen</h3>
            <p>Tippe auf das <strong>Download</strong>-Symbol rechts in der Zeile einer Datei, um sie sofort herunterzuladen. Um einen ganzen Ordner herunterzuladen, tippe auf das <strong>Download</strong>-Symbol daneben — SSHBorg lädt den gesamten Verzeichnisbaum herunter und speichert ihn im <strong>Downloads</strong>-Ordner des Telefons.</p>
            <p>Existiert eine Datei am Ziel bereits, fragt ein Dialog, ob sie <strong>überschrieben</strong>, <strong>übersprungen</strong> oder der gesamte Transfer <strong>abgebrochen</strong> werden soll.</p>
            <div class="callout callout-info">
                <div class="callout-label">// HINWEIS ZU SYMLINKS</div>
                Beim Download eines Ordners werden symbolische Links, die auf Verzeichnisse zeigen, übersprungen — es werden nur reguläre Dateien (einschließlich Symlinks auf Dateien) heruntergeladen. Dies verhindert unbeabsichtigte rekursive Downloads.
            </div>
            <h3>Mehrfachauswahl und Batch-Operationen</h3>
            <p>Tippe in der Symbolleiste auf <strong>Elemente auswählen</strong>, um den Auswahlmodus zu aktivieren, und hake dann die gewünschten Elemente an. Die Symbolleiste zeigt die verfügbaren Aktionen:</p>
            <ul>
                <li><strong>Herunterladen</strong> — lädt alle ausgewählten Dateien und Ordner auf einmal herunter, mit Fortschrittsdialog und Abbruchmöglichkeit.</li>
                <li><strong>Löschen</strong> — löscht alle ausgewählten Elemente. Das Löschen eines nicht leeren Ordners entfernt alle Inhalte rekursiv. <em>Dies kann nicht rückgängig gemacht werden.</em></li>
            </ul>
            <h3>Dateien auf dem Server verschieben</h3>
            <p>Wähle <strong>Ausschneiden</strong> im Menü einer Datei oder eines Ordners — oder mehrere zugleich über <strong>Elemente auswählen</strong> — öffne dann den Zielordner und tippe in der Leiste über der Liste auf <strong>Einfügen</strong>. Das Verschieben erledigt der Server selbst: nichts wird herunter- oder hochgeladen, also ist eine Datei jeder Größe sofort verschoben.</p>
            <p>Ist der Name im Ziel schon vergeben, fragt SSHBorg, bevor es etwas anfasst. Eine Datei kann ersetzt oder neben der vorhandenen behalten werden; zwei Ordner mit gleichem Namen können nur nebeneinander bestehen, denn kein SFTP-Server kann Ordner zusammenführen — <code>mv</code> verweigert das ebenso. Auch das Verschieben zwischen zwei verschiedenen Datenträgern des Servers wird abgelehnt: ein Verschieben ist ein Umbenennen, und das reicht nicht über Dateisystemgrenzen. Dafür bräuchte es eine Kopie, die SSHBorg noch nicht kann.</p>
            <h3>Dateien bearbeiten</h3>
            <p>Tippe auf eine Datei, um ihr Menü zu öffnen, und wähle <strong>Im Editor öffnen</strong>, um sie direkt auf dem Server zu ändern. Auf dem Telefon bleibt nichts: Die Datei wird in den Speicher gelesen, bearbeitet und direkt zurückgeschrieben.</p>
            <p>Die Datei geht zurück, wie sie kam. Die Zeichenkodierung wird erkannt und beim Speichern wieder verwendet, Zeilenenden (LF oder CRLF) bleiben erhalten, eine Datei ohne abschließenden Zeilenumbruch behält das, und die Rechte bleiben unverändert. Wurde die Kodierung falsch gelesen, tippe sie in der Leiste am unteren Rand an und wähle eine andere — die Liste bietet nur Kodierungen an, die die Bytes dieser Datei exakt wiedergeben können, eine falsche Wahl kann also falsch aussehen, die Datei aber nicht beschädigen.</p>
            <p>Beim Speichern wird zuerst eine temporäre Datei neben dem Original geschrieben und dann an dessen Stelle umbenannt, damit eine auf halbem Weg verlorene Verbindung keine halb geschriebene Datei zurücklässt.</p>
            <p>Dateien öffnen bis 4 MB, gleich welcher Länge: gezeichnet werden nur die Zeilen auf dem Bildschirm, also scrollt eine Datei von Megabyte wie eine kurze. Darüber ist das Terminal die Antwort, mit <code>nano</code> oder <code>vi</code>, und das kennt gar keine Grenze.</p>
            <p>Konfigurationsdateien werden eingefärbt — Kommentare, Zeichenketten, Zahlen, Schlüssel, Abschnittsüberschriften, Shell-Variablen und XML-Tags — anhand des Dateinamens oder, wenn der nichts sagt, anhand der Form des Inhalts: Shell-Skripte, Direktiven im Stil von nginx und sshd, INI, YAML, JSON und XML. Fließtext, Notizen und Logs bleiben bewusst ohne Farbe, wo sie nur Lärm wäre. Das Einfärben ist reine Darstellung und ändert kein einziges Byte.</p>
            <h3>Hex-Editor</h3>
            <p>Eine Datei, die kein Text ist, öffnet im Hex-Editor: links die Offsets, in der Mitte die Bytes, rechts die druckbaren Zeichen und unten ein Tastenfeld für die Hex-Ziffern. Tippe ein Byte an und gib zwei Ziffern ein, um es zu ersetzen. Werte ändern sich, die Länge nie — jedes Offset bleibt, wo es war. <strong>Hexadezimal öffnen</strong> im Menü einer Datei öffnet jede Datei so, und eine fälschlich für binär gehaltene Textdatei — etwa mit einem versehentlichen NUL-Byte — lässt sich im selben Dialog trotzdem als Text öffnen.</p>
            <div class="callout callout-ios">
                <div class="callout-label">// iOS</div>
                <ul>
                    <li><strong>Hochladen</strong> — öffne das Menü <strong>Aktionen</strong> (⋯) und wähle <em>Hochladen …</em>; die Dateien wählst du im Dateien-Browser des Systems aus.</li>
                    <li><strong>Wohin Downloads gehen</strong> — in den eigenen Ordner von SSHBorg, den die Dateien-App unter <em>Auf meinem iPhone → SSHBorg</em> zeigt (<em>Auf meinem iPad</em> auf einem iPad). Ein Download überschreibt nie etwas: Ist der Name vergeben, erhält die neue Datei einen nummerierten Namen.</li>
                    <li><strong>Ordner</strong> — drücke lange auf eine Datei oder einen Ordner, um das Menü zu öffnen: <em>Herunterladen</em>, <em>Umbenennen</em>, <em>Löschen</em>.</li>
                    <li><strong>Mehrfachauswahl</strong> — wähle <em>Elemente auswählen</em> im Menü Aktionen und hake dann die Elemente an. Ein langer Druck öffnet stattdessen das Menü des Elements.</li>
                    <li><strong>Konflikte beim Hochladen</strong> — der Dialog bietet <em>Überschreiben</em>, <em>Beide behalten</em> (die hochgeladene Datei bekommt einen neuen Namen) oder <em>Abbrechen</em>.</li>
                    <li><strong>Bearbeiten</strong> — den Editor und den Hex-Editor gibt es auch hier: das Menü einer Datei (langer Druck) bietet <em>Im Editor öffnen</em> und <em>Hexadezimal öffnen</em>. Während sie lädt, liegt die Datei kurz im temporären Ordner der App und wird entfernt, sobald sie gelesen ist.</li>
                    <li><strong>Speichern</strong> — die Datei wird direkt über das Original geschrieben, nicht in eine temporäre Datei daneben, die dann an ihre Stelle umbenannt wird; eine mitten im Speichern abgebrochene Verbindung kann sie also halb geschrieben zurücklassen.</li>
                </ul>
            </div>`,

  doc_ssh_keys: `
            <h2>// SSH-SCHLÜSSEL</h2>
            <p>Schlüsselbasierte Authentifizierung ist sicherer als Passwörter und erfordert nach der Einrichtung kein Eintippen mehr.</p>
            <h3>Schlüssel generieren</h3>
            <p>Tippe auf das <strong>Schlüssel</strong>-Symbol oben im Host-Bildschirm, um <strong>SSH-Schlüssel</strong> zu öffnen, und generiere dann einen neuen Schlüssel. SSHBorg unterstützt:</p>
            <ul>
                <li><strong>Ed25519</strong> — empfohlen. Schnell, kompakt und sicher.</li>
                <li><strong>ECDSA (P-256 / P-384)</strong> — gute Kompatibilität mit älteren Servern.</li>
                <li><strong>RSA (2048 / 4096 Bit)</strong> — maximale Kompatibilität, aber langsamer.</li>
            </ul>
            <p>Gib dem Schlüssel einen aussagekräftigen Namen (z. B. <em>mein-vps</em> oder <em>arbeits-server</em>), damit du ihn später wiedererkennen kannst.</p>
            <div class="callout callout-warn">
                <div class="callout-label">// SICHERHEITSHINWEIS</div>
                SSHBorg erlaubt absichtlich keinen Export privater Schlüssel. Der Schlüssel verlässt das Gerät nie. Wenn du denselben Schlüssel auf einem anderen Gerät benötigst, generiere dort einen neuen und autorisiere ihn separat auf deinen Servern — das ist der sicherere Ansatz.
            </div>
            <h3>Schlüssel auf dem Server autorisieren</h3>
            <p>Nach dem Generieren eines Schlüssels tippe darauf, um den <strong>öffentlichen Schlüssel</strong> zu sehen. Kopiere ihn und füge ihn in die Datei <code>~/.ssh/authorized_keys</code> des Servers für den gewünschten Benutzer ein.</p>
            <ol class="steps">
                <li>Öffne auf deinem Smartphone SSHBorg → SSH-Schlüssel (das Schlüssel-Symbol im Host-Bildschirm) → tippe auf den Schlüssel → öffentlichen Schlüssel kopieren.</li>
                <li>Melde dich bei deinem Server an (mit Passwort oder einem anderen bereits vorhandenen Schlüssel).</li>
                <li>Füge den öffentlichen Schlüssel zur Authorized-Keys-Datei hinzu:
                    <pre><code>mkdir -p ~/.ssh
chmod 700 ~/.ssh
echo "ssh-ed25519 AAAA...deinkopierterSchlüssel..." >> ~/.ssh/authorized_keys
chmod 600 ~/.ssh/authorized_keys</code></pre>
                </li>
                <li>Versuche, dich mit SSHBorg zu verbinden — es sollte sich ohne Passwortabfrage anmelden.</li>
            </ol>
            <div class="callout callout-info">
                <div class="callout-label">// SERVER-VORAUSSETZUNG</div>
                Stelle sicher, dass dein Server <code>PubkeyAuthentication yes</code> in <code>/etc/ssh/sshd_config</code> hat. Dies ist auf den meisten Distributionen der Standard, aber einige gehärtete Images deaktivieren es.
            </div>
            <h3>Gespeicherte Schlüssel und Passwörter verschlüsseln</h3>
            <p>Aktiviere <strong>Einstellungen → Sicherheit → Sensible Daten verschlüsseln</strong>, um private Schlüssel und gespeicherte Host-Passwörter verschlüsselt abzulegen, mit einem Schlüssel in der sicheren Hardware des Geräts — dem Android Keystore bzw. unter iOS dem Schlüsselbund. Die Option bleibt aus, bis du sie einschaltest; der Sicherheitstipp beim ersten Start weist darauf hin.</p>
            <p>Verschlüsselte Daten sind an das Gerät und an diese Installation der App gebunden: Nach dem Deinstallieren lassen sich die gespeicherten Schlüssel nicht wiederherstellen, und du müsstest neue generieren und erneut auf deinen Servern autorisieren. Zusammen mit einer App-Sperre wird das dringend empfohlen, wenn du sensible Server-Zugangsdaten auf dem Smartphone hast.</p>
            <p>Ein mit einer Passphrase geschützter Schlüssel verlangt sie einmal, beim Import, und wird danach entsperrt gespeichert: die Passphrase selbst landet nie auf dem Gerät. Eine Passphrase wird meist noch woanders verwendet, ein privater Schlüssel gilt nur für sich — und ein Schlüssel, der neben seiner eigenen Passphrase liegt, wäre von ihr ohnehin nicht geschützt. Hier schützen ihn der private Speicher der App, <strong>Sensible Daten verschlüsseln</strong> und die App-Sperre. Ein von einer früheren Version importierter Schlüssel blieb verschlüsselt und kann sich nicht anmelden; die Liste zeigt sie, und sie müssen neu importiert werden.</p>
            <p>Zwei verschlüsselte Formate, die die App nicht öffnen kann: der OpenSSL-Container (<code>BEGIN ENCRYPTED PRIVATE KEY</code>) und PuTTYs <code>.ppk</code>. Der Import sagt das, anstatt den Schlüssel halb zu übernehmen. Entschlüssle ihn mit dem Werkzeug, das ihn erstellt hat, und importiere ihn erneut — an einer Kopie, nie an der einzigen Datei, die du hast:</p>
            <pre><code>ssh-keygen -p -N "" -f id_ed25519_copy
openssl pkcs8 -in key.pem -out key_plain.pem</code></pre>
            <p>PuTTYgen wandelt ein <code>.ppk</code> über <em>Conversions → Export OpenSSH key</em> um.</p>
            <div class="callout callout-ios">
                <div class="callout-label">// iOS</div>
                Auf iOS läuft es genauso: die Passphrase wird einmal beim Import verlangt, der Schlüssel entsperrt gespeichert, die Passphrase nirgends geschrieben. Ein Format lehnt iOS zusätzlich ab: neben dem OpenSSL-Container und PuTTYs <code>.ppk</code> auch die alte PEM-Verschlüsselung (<code>Proc-Type: 4,ENCRYPTED</code>), die <code>ssh-keygen -m PEM</code> mit Passphrase schreibt. Entschlüssle einen solchen Schlüssel und importiere ihn erneut.
            </div>`,

  doc_suggestions: `
            <h2>// BEFEHLSVORSCHLÄGE</h2>
            <p>SSHBorg zeigt eine Vorschlagsleiste über der Tastatur an, während du im Terminal tippst. Die Vorschläge stammen aus der Shell-Historie des Benutzers, mit dem du dich verbunden hast.</p>
            <h3>Funktionsweise</h3>
            <p>Wenn eine Terminal-Sitzung geöffnet wird, liest SSHBorg die Shell-Historiendatei vom Remote-Server. Es werden folgende Pfade der Reihe nach geprüft:</p>
            <ol>
                <li><code>~/.bash_history</code> — Standard für Bash-Shells</li>
                <li><code>~/.zsh_history</code> — Standard für Zsh (wird auch als <code>$HISTFILE</code> geprüft, wenn gesetzt)</li>
                <li><code>~/.local/share/fish/fish_history</code> — für Fish-Shell-Benutzer</li>
            </ol>
            <p>Die erste vorhandene und lesbare Datei wird verwendet. Während du tippst, werden Befehle in Echtzeit gefiltert und als Chips in der Vorschlagsleiste angezeigt. Tippe auf einen Chip, um den Befehl einzufügen.</p>
            <h3>Fehlerbehebung</h3>
            <p><strong>Es werden keine Vorschläge angezeigt</strong></p>
            <ul>
                <li>Die Historiendatei existiert möglicherweise noch nicht (erste Anmeldung oder Shell nicht für das Speichern der Historie konfiguriert).</li>
                <li>Stelle sicher, dass deine Shell die Historie speichert. Für Bash füge zu <code>~/.bashrc</code> hinzu:
                    <pre><code>HISTFILE=~/.bash_history
HISTSIZE=10000
HISTFILESIZE=20000</code></pre>
                </li>
                <li>Für Zsh füge zu <code>~/.zshrc</code> hinzu:
                    <pre><code>HISTFILE=~/.zsh_history
HISTSIZE=10000
SAVEHIST=10000
setopt APPEND_HISTORY SHARE_HISTORY</code></pre>
                </li>
            </ul>
            <p><strong>Vorschläge gehören dem falschen Benutzer</strong></p>
            <div class="callout callout-warn">
                <div class="callout-label">// BEKANNTE EINSCHRÄNKUNG</div>
                Wenn du dich als ein Benutzer verbindest und dann <code>sudo su - root</code> ausführst (oder mit <code>su</code> zu einem anderen Benutzer wechselst), zeigt die Vorschlagsleiste weiterhin die Historie des <em>ursprünglichen Anmeldebenutzers</em>, nicht von <code>root</code>. Dies liegt daran, dass SSHBorg die Historiendatei liest, bevor die Shell startet, und dabei die Anmeldedaten verwendet.
                <br><br>
                Um Vorschläge aus der Root-Historie zu erhalten, füge in SSHBorg einen separaten Host-Eintrag hinzu, der direkt als <code>root</code> anmeldet (sofern dein Server dies erlaubt).
            </div>`,

  doc_terminal: `
            <h2>// TERMINAL-GESTEN</h2>
            <p>Das Terminal reagiert neben der Tastatureingabe auf einige Touch-Gesten:</p>
            <ul>
                <li><strong>Verlauf scrollen</strong> — nach oben oder unten wischen, um den Scrollback-Puffer zu durchsuchen.</li>
                <li><strong>Zoom</strong> — mit zwei Fingern zoomen, um die Textgröße anzupassen.</li>
                <li><strong>Text kopieren</strong> — lange auf das Terminal drücken, um den Auswahlmodus zu aktivieren. Griffe ziehen, um den ausgewählten Bereich anzupassen, dann auf <em>Auswahl kopieren</em> tippen für den markierten Text, oder <em>Alles kopieren</em> für die gesamte Ausgabe. Außerhalb tippen zum Abbrechen. Unter iOS wählt ein langer Druck das Wort unter dem Finger aus und öffnet das Systemmenü mit <em>Kopieren</em>, <em>Einsetzen</em> und <em>Alles auswählen</em>; ziehe an einem Ende der Auswahl, um sie zu erweitern.</li>
                <li><strong>Einfügen</strong> — die Schaltfläche <em>Einfügen</em> in der Zusatztastenleiste verwenden (sichtbar, wenn die Tastatur geöffnet ist).</li>
            </ul>
            <p><strong>Der Host darf für Sie kopieren, wenn Sie es erlauben.</strong> Ein Programm auf dem Server — tmux, vim, ein Skript — kann Text direkt in die Zwischenablage des Geräts legen, indem es <code>OSC 52</code> sendet. Für jeden Host ist das aus und wird einzeln eingeschaltet: <strong>Host-Editor → In die Zwischenablage schreiben</strong>. Pro Host, weil es Vertrauen in eine Maschine gewährt und keine Bequemlichkeit: alles, was ins Terminal schreiben kann, kann es nutzen, auch eine Zeile eines Logs, dem Sie folgen. Wenn es passiert, sagt die App es, und die Meldung trägt ein <em>Abschalten</em> für diesen Host. Die Gegenrichtung — ein Server, der die Zwischenablage <em>anfordert</em>, was <code>OSC 52</code> ebenfalls erlaubt — ist nicht umgesetzt und wird es nicht werden.</p>
            <p><strong>Die Titelleiste.</strong> Drei Sekunden nachdem die Sitzung steht, fährt die Leiste oben ein und der Text nutzt die volle Höhe des Bildschirms. Ein Tippen an beliebiger Stelle holt sie für weitere drei Sekunden zurück, und sie verschwindet nicht, solange ein Finger auf ihr liegt &mdash; so bleibt Zeit, ihre Schaltflächen zu erreichen. Wenn du sie lieber immer im Blick hast, schalte <em>Titelleiste automatisch ausblenden</em> unter <strong>Einstellungen &rarr; Terminal</strong> aus. Auf einem Fernseher blendet sie sich nie aus: es gäbe nichts anzutippen, um sie zurückzuholen.</p>

            <p><strong>Vollbild-Anwendungen.</strong> Programme, die den ganzen Bildschirm übernehmen — tmux, vim, nano, less — haben keinen eigenen Verlauf, daher bleibt die Ansicht währenddessen auf dem laufenden Bildschirm und rutscht nicht in die darunterliegende Shell-Ausgabe.</p>
            <p>Das Scrollen darin muss die Anwendung selbst übernehmen. In tmux <code>set -g mouse on</code> in <code>~/.tmux.conf</code> eintragen: Eine Wischgeste scrollt dann den Verlauf des Bereichs unter dem Finger. Das gilt für jedes Programm, das Mauseingaben annimmt, etwa vim mit <code>set mouse=a</code>. Bei <code>screen</code> prüfen, ob in <code>~/.screenrc</code> <code>altscreen on</code> steht — auf vielen Systemen ist es standardmäßig aus, und screen zeichnet dann über den normalen Verlauf.</p>
            <p><strong>Auch eine Maus funktioniert.</strong> Eine Maus an USB oder Bluetooth wird an das Programm auf dem Server gemeldet — linke, mittlere und rechte Taste, Ziehen und das Rad — sobald dieses Programm danach fragt. Am Tippen ändert sich nichts: ein Finger bleibt ein Finger.</p>
            <p><strong>Und ein Tippen kann ein Klick sein.</strong> Solange ein Programm die Maus anfordert, kann ein einzelnes Tippen als Klick an es gehen, statt die Tastatur zu öffnen. Es ist aus, bis Sie es verlangen: <strong>Einstellungen &rarr; Terminal &rarr; Mausklicks per Tippen</strong> bestimmt, womit eine Sitzung startet, und eine Taste auf der Zusatztastenleiste schaltet es für die laufende Sitzung ein und aus. Währenddessen erscheint links auf der Leiste eine Tastatur-Taste: sie öffnet die Tastatur und holt die Titelleiste mit zurück.</p>`,

  doc_terminal_settings: `
            <h2>// TERMINAL-EINSTELLUNGEN</h2>
            <p>Unter <strong>Einstellungen → Terminal</strong> kannst du das Terminal an deine Bedürfnisse anpassen:</p>
            <ul>
                <li><strong>Terminalfarben</strong> — das klassische <em>dunkle</em> Schema (Weiß auf Schwarz), ein <em>helles</em> Schema (Schwarz auf Weiß), das bei Tageslicht besser lesbar ist, oder <em>dem App-Design folgen</em>, das automatisch zusammen mit dem App-Design wechselt. Die Änderung gilt sofort, auch für bereits geöffnete Sitzungen.</li>
                <li><strong>Bildschirm eingeschaltet lassen</strong> — verhindert, dass sich der Bildschirm ausschaltet, solange ein Terminal geöffnet ist. Praktisch beim Beobachten von Logs oder lang laufenden Befehlen. Standardmäßig aus.</li>
                <li><strong>Titelleiste automatisch ausblenden</strong> &mdash; die oben beschriebene einfahrende Leiste. Standardmäßig an; aus bleibt die Leiste immer sichtbar.</li>
                <li><strong>Statusleiste ausblenden</strong> &mdash; blendet im Terminal auch die Uhr- und Benachrichtigungsleiste des Systems aus, für ein paar Zeilen mehr. Zum kurzen Anzeigen vom oberen Rand nach unten wischen. Standardmäßig aus; nur unter Android.</li>
                <li><strong>Standard-Schriftgröße</strong> — die Textgröße, mit der neue Terminalsitzungen starten; in jeder Sitzung kannst du weiterhin per Pinch-Geste zoomen.</li>
                <li><strong>Scrollback</strong>, <strong>umgekehrtes Scrollen</strong> und <strong>Befehlsvorschläge</strong> — steuern, wie viel Ausgabeverlauf behalten wird, die Scrollrichtung und die oben beschriebene Vorschlagsleiste.</li>
                <li><strong>Doppeltipp-Aktion</strong> — optional sendet ein Doppeltippen im Terminal <em>Tab</em> (Autovervollständigung) oder zweimal <em>Tab</em> (listet alle Kandidaten auf). Standardmäßig aus. Unter iOS wählt ein Doppeltippen, solange die Option aus ist, ein Wort aus.</li>
            </ul>
            <p><strong>Ein Farbschema auf dem Server kann sie stattdessen setzen.</strong> <code>OSC 4</code>, <code>10</code> und <code>11</code> — die Palette und die beiden Standardfarben — gelten, solange die Sitzung dauert, und ein Themenwechsel der App rührt sie nicht an. Über mosh kommen sie nie an: mosh schickt den Bildschirm, nicht die Farben des Terminals.</p>`,

  doc_extra_keys: `
            <h2>// EXTRA-TASTENLEISTE</h2>
            <p>Wenn die Bildschirmtastatur geöffnet ist, erscheint darüber eine Reihe von Schnelltasten. Scrolle die Leiste seitwärts, um alle Tasten zu erreichen.</p>
            <h3>Modifikatortasten</h3>
            <p><strong>Ctrl</strong> und <strong>Alt</strong> sind Klebetasten — tippe eine an, dann tippe eine Buchstabentaste, um die Kombination zu senden. Sie setzen sich nach dem nächsten Tastendruck automatisch zurück.</p>
            <ul>
                <li><strong>Ctrl+C</strong> — bricht den laufenden Prozess ab.</li>
                <li><strong>Ctrl+D</strong> — sendet EOF / schließt die Shell.</li>
                <li><strong>Ctrl+Z</strong> — hält den Prozess an.</li>
                <li><strong>Ctrl+L</strong> — löscht den Bildschirminhalt.</li>
            </ul>
            <h3>Wortmodus</h3>
            <p>Das Rechtschreibprüfungs-Symbol schaltet die Tastatur zwischen <em>Terminalmodus</em> und <em>Wortmodus</em> um. Im Terminalmodus (Standard) sind Autokorrektur und Wortvorschläge deaktiviert — ideal für Befehle und Dateipfade. Im Wortmodus verhält sich die Tastatur wie ein normales Textfeld, mit aktivierten Vorschlägen und Autokorrektur. Nützlich beim Tippen natürlicher Sprache über SSH, zum Beispiel mit Claude Code oder anderen interaktiven Werkzeugen.</p>
            <p>Unter Android ist der Wortmodus auch die Voraussetzung für die Spracheingabe. Die Mikrofontaste der Tastatur benötigt ein echtes Textfeld zum Schreiben, daher liefert das Diktieren im Terminalmodus nichts — wechsle vor dem Diktieren in den Wortmodus.</p>
            <h3>Navigation und Bearbeitung</h3>
            <ul>
                <li><strong>ESC</strong> — Escape-Taste.</li>
                <li><strong>Tab</strong> — Shell-Autovervollständigung.</li>
                <li><strong>↑ ↓ ← →</strong> — Cursor-Pfeiltasten.</li>
                <li><strong>Home / End</strong> — zum Anfang oder Ende der Zeile springen.</li>
                <li><strong>PgUp / PgDn</strong> — Seite hoch / Seite runter.</li>
                <li><strong>Del</strong> — Vorwärtslöschen (Zeichen rechts vom Cursor).</li>
                <li><strong>Einfügen</strong> — Zwischenablage in das Terminal einfügen.</li>
            </ul>
            <h3>Funktionstasten</h3>
            <p>Scrolle die Leiste nach rechts, um die Tasten <strong>F1 bis F12</strong> zu erreichen.</p>
            <h3>Layouts und eigene Leisten</h3>
            <p>Die Leiste gibt es in mehreren Layouts. Tippe auf die Taste <strong>⇄</strong> in der Leiste, um zu wechseln: Die Tasten machen der Liste der verfügbaren Leisten Platz, eine antippen, fertig — die Wahl wird gespeichert. Leisten lassen sich auch unter <strong>Einstellungen → Terminal → Zusatztastenleiste → Anpassen</strong> auswählen und verwalten.</p>
            <ul>
                <li><strong>Standard</strong> — die klassische einzelne, scrollende Reihe.</li>
                <li><strong>Natürlich</strong> — eine Reihe nach Nutzungshäufigkeit, mit <code>/ - | ~</code> und den Pfeilen in Tastaturreihenfolge (← ↑ ↓ →).</li>
                <li><strong>Natürlich ×2</strong> — zwei Reihen über die volle Breite: <code>ESC / - Home ↑ End PgUp</code> über <code>Tab Ctrl Alt ← ↓ → PgDn</code>.</li>
                <li><strong>Natürlich ×3</strong> — dasselbe plus eine dritte Reihe mit den Funktionstasten.</li>
                <li><strong>Minimal</strong> — nur ESC, Tab, Ctrl und die Pfeile, für schmale Bildschirme.</li>
            </ul>
            <p>Für eine eigene Leiste dupliziere eine Vorlage (Menü <strong>⋮</strong> daneben oder langer Druck unter iOS) oder lege eine neue an. Der Editor zeigt die Leiste genau so, wie sie aussehen wird: Tippe eine Taste an, um sie auszuwählen, und verschiebe sie mit den Schaltflächen darunter nach links oder rechts oder in eine andere Reihe, ändere sie, füge danach eine Taste ein oder entferne sie. Jede Reihe kann entweder <em>scrollen</em> (Tasten behalten ihre natürliche Breite) oder die Bildschirmbreite <em>füllen</em> (auf einem Telefon bis zu etwa neun Tasten pro Reihe). Bis zu drei Reihen; die Tastengröße ist einstellbar.</p>
            <p>Neben den üblichen Tasten kann eine eigene Leiste <strong>Texttasten</strong> enthalten: beliebiger Text, der so gesendet wird, wie er ist — ein einzelnes <code>|</code>, ein <code>sudo </code>-Präfix oder ein ganzer Befehl. <code>\\n</code> steht für Eingabe, <code>\\t</code> für Tab und <code>\\e</code> für Escape, sodass <code>ls -la\\n</code> zu einem Makro mit einem Tipp wird. Zwei weitere Aktionstasten: <strong>Anheften</strong> hält die Leiste bei geschlossener Tastatur sichtbar, <strong>Tastatur</strong> blendet die Tastatur ein oder aus.</p>
            <p>Eigene Leisten sind im Einstellungs-Backup enthalten. Auf Android TV funktioniert alles mit der Fernbedienung: Tasten und Schaltflächen des Editors sind per D-Pad erreichbar.</p>`,

  doc_agent_forwarding: `
            <h2>// AGENT-FORWARDING</h2>
            <p>SSH-Agent-Forwarding ermöglicht es, die in SSHBorg gespeicherten Schlüssel für weitere Verbindungen zu verwenden, die <em>vom Remote-Server aus</em> hergestellt werden — zum Beispiel für <code>git clone</code> eines privaten Repos oder um zu einer zweiten Maschine zu springen.</p>
            <h3>Forwarding in SSHBorg aktivieren</h3>
            <p>Beim Hinzufügen oder Bearbeiten eines Hosts aktiviere den Schalter <strong>Agent-Forwarding</strong>. SSHBorg fungiert dann als SSH-Agent für diese Sitzung.</p>
            <h3>Server-seitige Konfiguration</h3>
            <p>Der Server muss Agent-Forwarding erlauben. Überprüfe <code>/etc/ssh/sshd_config</code>:</p>
            <pre><code>AllowAgentForwarding yes</code></pre>
            <p>Dies ist auf den meisten Systemen der Standard. Nach einer Änderung den SSH-Daemon neu starten:</p>
            <pre><code>sudo systemctl restart sshd</code></pre>
            <h3>Client-Konfiguration pro Host (optional)</h3>
            <p>Wenn du dich auch von Laptop oder Desktop mit diesem Server verbindest, kannst du das Forwarding dauerhaft in deiner lokalen <code>~/.ssh/config</code> konfigurieren:</p>
            <pre><code>Host myserver
    HostName 203.0.113.42
    User ubuntu
    ForwardAgent yes</code></pre>
            <div class="callout callout-warn">
                <div class="callout-label">// SICHERHEITSHINWEIS</div>
                Agent-Forwarding gibt dem Remote-Server vorübergehend Zugriff auf deinen SSH-Agent-Socket. Ein Root-Benutzer (oder ein kompromittierter Prozess) auf diesem Server könnte deine Schlüssel verwenden, um sich anderswo zu verbinden, solange deine Sitzung aktiv ist. Aktiviere Forwarding nur auf Servern, denen du vertraust.
            </div>`,

  doc_encryption: `
            <h2>// VERBINDUNGSVERSCHLÜSSELUNG</h2>
            <p>Hier ist nichts einzurichten: Jede Verbindung ist verschlüsselt, und die beiden Enden einigen sich in dem Moment, in dem sie sich treffen, darauf, wie. Dieser Abschnitt ist für den Fall, dass du wissen willst, worauf sie sich geeinigt haben — und warum die Reihenfolge, in der gefragt wird, das entscheidet.</p>
            <p>Jede Seite schickt die Algorithmen, die sie akzeptiert, in der Reihenfolge ihrer Vorliebe, und der Server nimmt den ersten Namen aus der Liste des Clients, den er auch kennt. Die Reihenfolge des Clients ist also die, die du bekommst: SSHBorg fragt den stärksten zuerst, und etwas Älteres kommt nur dann zum Zug, wenn ein Server nichts Besseres anzubieten hat.</p>
            <h3>Was SSHBorg anfragt</h3>
            <ul>
                <li><strong>Schlüsselaustausch</strong>, aus dem die Schlüssel für alles Weitere abgeleitet werden: zuerst <code>mlkem768x25519-sha256</code>, dann <code>sntrup761x25519-sha512</code> (auch unter seinem älteren Namen <code>@openssh.com</code>), dann <code>curve25519-sha256</code> für einen Server, der keines von beiden hat.</li>
                <li><strong>Host-Schlüssel</strong>, mit dem der Server nachweist, dass er er selbst ist: zuerst Ed25519, dann ECDSA, dann RSA mit SHA-2 signiert. RSA mit SHA-1 signiert (<code>ssh-rsa</code>) wird nie angeboten.</li>
                <li><strong>Verschlüsselung</strong> des eigentlichen Verkehrs: zuerst <code>aes256-gcm@openssh.com</code>, dann <code>aes128-gcm@openssh.com</code>, dann die AES-CTR-Verfahren.</li>
                <li><strong>Integrität</strong>: GCM authentifiziert, was es verschlüsselt, also gibt es mit einem der beiden GCM-Verfahren keinen getrennten MAC auszuhandeln. Mit AES-CTR ist es HMAC-SHA2, angewandt auf das bereits verschlüsselte Paket.</li>
            </ul>
            <p>Diese Namen stammen aus der SSH-Bibliothek, auf der die App aufbaut, ein Update daran kann sie also verschieben. Worauf eine bestimmte Verbindung hinauslief, ist nie zu erraten:</p>
            <div class="callout callout-info">
                <div class="callout-label">// WO ES STEHT</div>
                Im Terminal öffnet die Schaltfläche <strong>&#8942;</strong> in der Titelleiste <strong>Verbindung</strong>: Schlüsselaustausch, Host-Schlüssel, Verschlüsselung und Integrität dieser Sitzung, jeweils mit dem Namen, der tatsächlich über die Leitung ging. Die Zeile zum Schlüsselaustausch sagt auch, ob er <em>post-quantensicher</em> oder <em>klassisch</em> war, und <strong>Kopieren</strong> legt alles in die Zwischenablage — der schnellste Weg, in einem Fehlerbericht die Frage "was wurde ausgehandelt?" zu beantworten.
            </div>
            <h3>Post-quantensicherer Schlüsselaustausch</h3>
            <p>Die ersten beiden Namen oben sind Hybride: ein klassischer X25519-Austausch und ein post-quantensicherer — ML-KEM-768 oder Streamlined NTRU Prime — nebeneinander ausgeführt, und die Sitzungsschlüssel werden aus beiden abgeleitet. Wer diese Schlüssel will, muss beide brechen, der Hybrid ist also nie schwächer als der klassische Austausch, für den er einsteht.</p>
            <p>Der Grund, ihn jetzt zu wollen und nicht erst, wenn es Quantencomputer gibt: Verkehr lässt sich heute aufzeichnen und später entschlüsseln. Eine heute Morgen mitgeschnittene und auf einer Platte aufbewahrte Sitzung gibt alles preis, was in ihr steckt, an dem Tag, an dem X25519 fällt. Der Host-Schlüssel ist ein anderer Fall: Eine Signatur muss nur halten, solange der Handschlag läuft, und keine künftige Maschine kann rückwirkend der Server gewesen sein, mit dem du dich letztes Jahr verbunden hast. Diese Asymmetrie ist der Grund, warum der Schlüsselaustausch hybrid und der Host-Schlüssel noch klassisch ist — eine Entscheidung, kein Versäumnis.</p>
            <h3>Welche Server es können</h3>
            <p>OpenSSH <strong>9.0</strong> und neuer bieten <code>sntrup761x25519-sha512</code> an, und zwar seit dieser Version standardmäßig. OpenSSH <strong>9.9</strong> und neuer fügen <code>mlkem768x25519-sha256</code> hinzu, das in <strong>10.0</strong> zu OpenSSHs eigener erster Wahl wurde. Einzuschalten ist nichts: Ein Server, der eines davon hat, benutzt es.</p>
            <p>Und an einem Server, der keines von beiden hat, ist ebenfalls nichts zu tun. Er einigt sich auf <code>curve25519-sha256</code>, denselben Austausch, den er ohnehin schon verwendet hat — diese Verbindung ist nicht schwächer als gestern, sie ist nur nicht gegen eine Maschine abgesichert, die es noch nicht gibt.</p>
            <p>Um zu sehen, was ein Server wirklich anbietet, führe darauf als root <code>sshd -T | grep -i kexalgorithms</code> aus. <code>ssh -Q kex</code> listet etwas anderes: alles, was dieser OpenSSH-Build kann, angeboten oder nicht.</p>
            <div class="callout callout-warn">
                <div class="callout-label">// SSHD_CONFIG</div>
                Ist <code>KexAlgorithms</code> in <code>sshd_config</code> ausdrücklich gesetzt — durch einen Härtungsleitfaden, eine Compliance-Vorlage oder ein Konfigurationswerkzeug —, bietet der Server genau diese Liste an und sonst nichts. Eine Liste, die geschrieben wurde, bevor es diese Algorithmen gab, schaltet sie auf einem Server ab, der neu genug wäre, sie zu haben, und die Versionsnummer zeigt das nicht.
            </div>`,

  doc_legacy_ciphers: `
            <h2>// LEGACY-VERSCHLÜSSELUNG</h2>
            <p>Einige ältere Server — Netzwerkgeräte, Embedded-Systeme oder Systeme mit veralteten OpenSSH-Versionen — unterstützen nur Algorithmen, die moderne SSH-Clients standardmäßig nicht mehr anbieten.</p>
            <p>Wenn Sie den Schalter <strong>Legacy-Verschlüsselung zulassen</strong> in den Host-Einstellungen aktivieren, fügt SSHBorg die folgenden Algorithmen zur Aushandlungsliste hinzu:</p>
            <h3>Hinzugefügte Algorithmen</h3>
            <ul>
                <li><strong>Verschlüsselung:</strong> <code>aes128-cbc</code>, <code>aes192-cbc</code>, <code>aes256-cbc</code>, <code>3des-cbc</code></li>
                <li><strong>Schlüsselaustausch:</strong> <code>diffie-hellman-group14-sha1</code>, <code>diffie-hellman-group-exchange-sha1</code>, <code>diffie-hellman-group1-sha1</code></li>
                <li><strong>Host-Schlüsseltyp:</strong> <code>ssh-dss</code> (DSA 1024-bit)</li>
            </ul>
            <p>Die hinzugefügten Algorithmen kommen ans Ende der Liste, und der Server nimmt den ersten Namen aus SSHBorgs Liste, den er auch unterstützt (siehe <a href="#encryption">Verbindungsverschlüsselung</a>). Das Einschalten dieser Option schwächt Verbindungen zu modernen Servern also nicht: Die Legacy-Algorithmen kommen nur dann zum Zug, wenn der Server nichts Besseres anbieten kann.</p>
            <div class="callout callout-ios">
                <div class="callout-label">// iOS</div>
                Unter iOS sind <code>ssh-dss</code>-Host-Schlüssel nicht verfügbar: Die SSH-Bibliothek, mit der die App gebaut ist, enthält kein DSA mehr. Ein Server, dessen einziger Host-Schlüssel DSA ist, ist daher vom iPhone oder iPad aus nicht erreichbar, auch nicht mit dieser Option.
            </div>
            <div class="callout callout-warn">
                <div class="callout-label">// SICHERHEITSHINWEIS</div>
                Die Algorithmen in dieser Liste gelten als kryptografisch schwach. Aktivieren Sie diese Option nur für Server, die nicht aktualisiert werden können.
            </div>`,

  doc_connection_drops: `
            <h2>// VERBINDUNGSABBRÜCHE &amp; TERMINAL-MULTIPLEXER</h2>
            <p>SSH ist eine aktive TCP-Verbindung zwischen deinem Smartphone und dem Server. Wenn die Verbindung unterbrochen wird — auch nur für eine Sekunde — gehen die Sitzung und alles, was darin läuft, verloren.</p>
            <h3>Warum Verbindungen auf Mobilgeräten abbrechen</h3>
            <p>Mobilfunknetze sind aus mehreren Gründen besonders anfällig für Verbindungsabbrüche:</p>
            <ul>
                <li><strong>IP-Adressänderungen</strong> — beim Reisen oder Wechseln zwischen Sendemasten kann dir dein Anbieter eine neue öffentliche IP zuweisen. Da TCP-Verbindungen an die IP-Adresse gebunden sind, wird die bestehende SSH-Sitzung sofort ungültig.</li>
                <li><strong>WLAN ↔ Mobilfunk-Wechsel</strong> — das Wechseln zwischen WLAN und Mobilfunkdaten (oder umgekehrt) ändert deine IP und unterbricht alle offenen TCP-Verbindungen.</li>
                <li><strong>Inaktivitäts-Timeouts</strong> — Mobilfunkanbieter und NAT-Router beenden oft inaktive Verbindungen nach wenigen Minuten. Lang laufende, aber stille Sitzungen (Log-Beobachtung, auf Eingabe warten) sind gefährdet.</li>
                <li><strong>Signalverlust</strong> — Tunnel, Tiefgaragen oder einfach ein schwaches Signal können kurz die Netzwerkverbindung unterbrechen, was ausreicht, um eine Sitzung zu beenden.</li>
                <li><strong>Android-Hintergrundgrenzen</strong> — solange eine Sitzung offen ist, hält SSHBorg einen Vordergrunddienst mit eigener Benachrichtigung am Leben, sodass Android die Sitzungen nicht mehr nach einer festen Zeit beendet: eine offen gelassene Sitzung arbeitet weiter, während du andere Apps benutzt. Beenden kann sie noch das Telefon, das Speicher zurückholt, oder das Energiesparen, das manche Hersteller auf Hintergrund-Apps anwenden — wenn deine Sitzungen von selbst stoppen, solltest du SSHBorg zuerst von der Akku-Optimierung ausnehmen. Durch erneutes Öffnen der App kannst du dich wieder verbinden.</li>
                <li><strong>iOS setzt Apps im Hintergrund aus</strong> — etwa dreißig Sekunden nachdem SSHBorg den Bildschirm verlassen hat, setzt iOS die App aus und ihre Verbindungen brechen ab. Kehrst du zurück, verbindet sich SSHBorg selbst neu (und fragt nur nach dem Passwort, wenn keines gespeichert ist) und markiert die Stelle in der Ausgabe: Es ist eine neue Shell, und was in der alten lief, ist weg. Unter iOS ist ein Multiplexer der einzige Weg, Arbeit weiterlaufen zu lassen, während du eine andere App nutzt.</li>
            </ul>
            <div class="callout callout-warn">
                <div class="callout-label">// WICHTIG</div>
                Wenn du einen langen Befehl (einen Build, ein Backup, eine Datenbankmigration) direkt im SSH-Terminal ausführst und die Verbindung abbricht, wird der Befehl sofort beendet. Eventuell hinterlässt er einen inkonsistenten Zustand.
            </div>
            <h3>Die Lösung: tmux oder screen</h3>
            <p>Ein Terminal-Multiplexer führt eine persistente Sitzung <em>auf dem Server</em> aus, völlig unabhängig von deiner SSH-Verbindung. Wenn die Verbindung abbricht, läuft die Sitzung weiter. Nach der Wiederverbindung hängst du dich wieder ein und findest alles genau so vor, wie du es verlassen hast.</p>
            <p>Dies ist die nützlichste Gewohnheit für alle, die Server vom Smartphone aus verwalten.</p>
            <h3>Schnellstart mit tmux</h3>
            <p><code>tmux</code> ist auf den meisten modernen Linux-Distributionen verfügbar und die empfohlene Wahl.</p>
            <pre><code># Neue benannte Sitzung starten
tmux new -s work

# Von der Sitzung trennen (laufen lassen)
Ctrl+B, dann D

# Laufende Sitzungen auflisten
tmux ls

# Sitzung wieder einbinden
tmux attach -t work

# Zuletzt verwendete Sitzung wieder einbinden
tmux attach</code></pre>
            <h3>Schnellstart mit screen</h3>
            <p><code>screen</code> ist älter, aber auf praktisch jedem Unix-System verfügbar, auch auf minimalen Server-Images, auf denen tmux möglicherweise nicht installiert ist.</p>
            <pre><code># Neue benannte Sitzung starten
screen -S work

# Von der Sitzung trennen
Ctrl+A, dann D

# Laufende Sitzungen auflisten
screen -ls

# Sitzung wieder einbinden
screen -r work</code></pre>
            <h3>Empfohlener Workflow auf Mobilgeräten</h3>
            <ol class="steps">
                <li>Mit SSHBorg mit dem Server verbinden.</li>
                <li>Sofort eine tmux/screen-Sitzung starten oder wieder einbinden: <code>tmux attach || tmux new -s main</code></li>
                <li>Befehle innerhalb des Multiplexers ausführen.</li>
                <li>Falls die Verbindung abbricht, einfach neu verbinden — die Sitzung ist noch da.</li>
            </ol>
            <div class="callout callout-info">
                <div class="callout-label">// TIPP</div>
                Du kannst <code>tmux attach || tmux new -s main</code> zu deiner <code>~/.bashrc</code> oder <code>~/.zshrc</code> auf dem Server hinzufügen, damit bei jeder Anmeldung über SSHBorg automatisch eine Multiplexer-Sitzung gestartet wird.
            </div>`,

  doc_mosh: `
            <h2>// MOSH (EXPERIMENTELL)</h2>
            <p>Mosh ist ein zweiter Weg, das Terminal zu übertragen. Statt die Ausgabe des Servers durch die SSH-Verbindung zu schicken, behält es das Terminal <em>auf dem Server</em> und sendet dem Telefon über UDP ein Bild davon, wie der Bildschirm aussieht. Da nichts mehr an eine TCP-Verbindung gebunden ist, übersteht die Sitzung genau das, was sie sonst beendet: eine neue IP-Adresse, den Wechsel von WLAN zu Mobilfunk, einen Tunnel, ein Telefon, das in der Tasche geschlafen hat. Sie kommen zurück, und die Sitzung ist einfach da.</p>
            <p>Eine Einschränkung sollte man kennen, bevor man sich darauf verlässt: eine Sitzung bleibt bei der Adressfamilie, mit der sie entstanden ist. <code>mosh-server</code> lauscht auf der einen Adresse, über die die SSH-Verbindung kam — eine über IPv6 entstandene Sitzung kann Ihnen also nicht in ein Netz ohne IPv6 folgen, und umgekehrt gilt dasselbe in einem Mobilnetz, das nur IPv6 hat. Genau dafür gibt es im Host-Editor die Einstellung <strong>IPv4 / IPv6</strong>: wählen Sie die Familie, die Ihre Netze gemeinsam haben, dann kann die Sitzung zwischen ihnen wechseln.</p>
            <p>SSHBorg ersetzt SSH damit nicht. SSH meldet Sie weiterhin an, startet den Mosh-Server und <strong>bleibt offen</strong> — das ist es, was SFTP, Portweiterleitung, Agent-Weiterleitung und die Befehlsvorschläge auf demselben Host weiter funktionieren lässt, während das Terminal über UDP läuft.</p>
            <p>Diese Hälfte ist allerdings gewöhnliches SSH und übersteht daher nicht, was mosh übersteht: ein Netzwechsel nimmt die SSH-Verbindung mit, und SFTP, eine Portweiterleitung oder die Befehlsvorschläge auf diesem Host funktionieren erst wieder, wenn Sie ihn neu öffnen. Das Terminal läuft weiter.</p>
            <h3>Was der Server braucht</h3>
            <ul>
                <li><strong>mosh installiert</strong> — das Programm <code>mosh-server</code> muss auf dem Server liegen. In den meisten Distributionen heißt das Paket <code>mosh</code>.</li>
                <li><strong>Eine UTF-8-Locale</strong> — ohne sie startet mosh nicht, denn es muss den Inhalt des Terminals selbst deuten.</li>
                <li><strong>Eingehendes UDP, Ports 60001–60999</strong> — der Server muss darauf von Ihrem Telefon aus erreichbar sein. Das ist die Voraussetzung, die Hotel-, Campus- und Firmennetze gern blockieren.</li>
            </ul>
            <h3>Einschalten</h3>
            <p>Öffnen Sie den Host-Editor und schalten Sie <strong>Mosh</strong> ein; es steht bei den Verbindungsschaltern, direkt über seinen eigenen drei Einstellungen. Es gilt pro Host und ist standardmäßig aus: für Hosts, die Sie so lassen, ändert sich nichts. Als experimentell ist es markiert, weil es neu ist, nicht weil es unfertig wäre.</p>
            <div class="callout callout-warn">
                <div class="callout-label">// AKKU</div>
                Eine Mosh-Sitzung sendet etwa alle drei Sekunden ein kleines Paket, solange der Server antwortet — genau dadurch bemerkt sie einen Netzwechsel sofort. Das ist mehr Funk als eine gewöhnliche SSH-Sitzung braucht, und auf einem Telefon kostet es Akku. Solange kein Kontakt besteht, werden diese Pakete von selbst seltener, ein Ausfall kostet also nicht so viel wie ein Gespräch. Für Hosts, wo Sie es nicht brauchen, lassen Sie es aus.
            </div>
            <h3>Wie lange eine Sitzung ohne Kontakt überlebt</h3>
            <p>Eine Mosh-Sitzung stirbt nicht, wenn das Telefon das Netz verliert: sie bleibt, wo sie ist — auf dem Server — und macht weiter, sobald das Telefon zurück ist. Wie lange sie wartet, entscheiden Sie unter <strong>Einstellungen → Timeout der Mosh-Sitzung</strong>: von einer Stunde, dem Standard, bis zu einem Tag.</p>
            <p>Der Wert gehört dem <strong>Server</strong>: so lange hält <code>mosh-server</code> die Sitzung und die Shell darin am Leben, nachdem er dieses Telefon nicht mehr hört. Die App gibt fünf Minuten früher auf, denn länger als der Server zu warten heißt, auf eine Sitzung zu hoffen, die es nicht mehr gibt.</p>
            <p>Der Preis eines langen Werts ist nicht der Akku, sondern der Server: eine vergessene Sitzung hält einen <code>mosh-server</code> und seine Shell — mitsamt dem, was darin lief — die ganze Zeit offen. Eine Stunde ist die vorsichtige Wahl; erhöhen Sie sie, wenn Sie abends das Telefon zuklappen und die Sitzung morgens wiederfinden wollen, im Wissen, worauf Sie sich damit einlassen.</p>
            <p>Solange der Kontakt fehlt, werden die Lebenszeichen von selbst seltener — von drei Sekunden bis auf eines pro Minute, je länger die Stille dauert — damit eine Sitzung, die Stunden dauern darf, nicht Stunden Funk kostet. Tippen Sie etwas, beginnen sie sofort wieder: die Rückkehr wartet nicht auf die Verlangsamung.</p>
            <h3>Was im Terminal anders ist</h3>
            <p><strong>Der Verlauf ist unvollständig, und mosh ist der Grund.</strong> Über SSH geht alles, was der Server je ausgegeben hat, durch Ihr Telefon und kann deshalb vollständig aufbewahrt werden. Über mosh wird nur der Bildschirm übertragen, und eine Zeile erreicht den Verlauf nur dann, wenn die Gegenseite die Änderung als <em>Scrollen</em> ausdrückt — was sie für bis zu einen ganzen Bildschirm auf einmal kann. Ein Befehl nach dem anderen ist genau das, und der Verlauf füllt sich wie erwartet. Geht es schneller, kommt stattdessen der neu gezeichnete Bildschirm: ein Build-Protokoll, ein <code>cat</code> einer langen Datei, eine lange Auflistung lassen gar nichts zurück. Die Zeilen dazwischen haben das Telefon nie erreicht, also kann keine App sie nachträglich finden. Die Wischgeste ist nicht das Problem; über dem Bildschirm ist nur weniger zu finden als über SSH.</p>
            <p>Für einen Verlauf, auf den Sie sich über mosh verlassen können: <strong>tmux</strong> auf dem Server starten und in seinem Copy-Mode scrollen — es behält die Zeilen dort, wo sie ausgegeben werden.</p>
            <p><strong>Tippen wird nicht schneller.</strong> Mosh ist für sein sofortiges lokales Echo bekannt, das SSHBorg noch nicht hat: ein Tastendruck geht nach wie vor zum Server und zurück. Auf einem Telefon im selben Netz gemessen ist Tippen über mosh etwa so schnell wie über SSH. Der Gewinn ist, dass die Sitzung nicht stirbt.</p>
                        <p><strong>Ein Vollbildprogramm lässt seinen Bildschirm zurück.</strong> Über SSH stellt das Beenden von <code>htop</code> oder eines Editors mit einem Schlag wieder her, was darunter lag: das ist der alternative Bildschirm des Terminals, und mosh überträgt ihn nicht. Über mosh liegt das Terminal auf dem Server, also bleibt beim Beenden einfach stehen, was das Programm gemalt hat – Farben inklusive. <code>clear</code> räumt auf.</p>
            <h3>Mosh über einen Bastion-Host</h3>
            <p>Mosh lässt sich nicht tunneln. Ein Jump-Hop ist ein Kanal innerhalb einer SSH-Verbindung, und mosh hat keine Kanäle: es überträgt den Bildschirm eines Terminals über UDP und sonst nichts. Ein Host, der nur über einen Bastion-Host erreichbar ist, ist deshalb nicht über mosh erreichbar — und das nicht nur hier. Auch der Original-Client von mosh kann es nicht, weil das UDP direkt zwischen Telefon und Ziel laufen muss, während ein Bastion-Host TCP weiterleitet.</p>
            <p>SSHBorg dreht die Sache deshalb um, was auch die Dokumentation von mosh empfiehlt: <strong>mosh bis zum Bastion-Host</strong>, und von dort ein einzelnes <code>ssh</code>-Kommando nach innen. Das Terminal liegt dann auf einer Maschine, deren Netz sich nie ändert, und der Weg von WLAN zu Mobilfunk berührt nur den Abschnitt, den mosh schützt.</p>
            <p>Dazu braucht es zwei Host-Einträge und keine neue Einstellung:</p>
            <ol class="steps">
                <li>Im <strong>Eintrag des Bastion-Hosts</strong> Mosh einschalten.</li>
                <li>Im <strong>Eintrag des Ziels</strong> diesen Bastion-Host als ersten Hop der Jump-Kette wählen, genau wie bei jeder Kette.</li>
            </ol>
            <p>Der Schalter des Bastion-Hosts ist die ganze Entscheidung. Der Mosh-Schalter des Ziels bleibt aus und nicht verfügbar — ein Host mit einer Kette kann kein eigenes mosh haben — und der Jump-Host-Abschnitt sagt, was stattdessen geschieht. Beim Verbinden erreicht das Terminal den Bastion-Host über mosh, und SSHBorg schreibt die <code>ssh</code>-Zeile hinein: Sie sehen das Kommando auf dem Bildschirm, als hätten Sie es selbst getippt.</p>
            <p>Alles Weitere folgt daraus, dass der Hop nach innen vom Bastion-Host ausgeführt wird und nicht vom Telefon:</p>
            <ul>
                <li><strong>Es gelten die Mosh-Einstellungen des Bastion-Hosts</strong> — seine Adressfamilie, seine UDP-Ports, sein <code>mosh-server</code>-Kommando. Die des Ziels werden nie gelesen, weil dort kein Mosh-Server gestartet wird.</li>
                <li><strong>Passwörter werden im Terminal erfragt.</strong> Dem ssh des Bastion-Hosts kann kein Passwort übergeben werden, das SSHBorg hält, also fragt es selbst und Sie antworten auf dem Bildschirm. Das heißt auch, dass ein Hop hinter dem Bastion-Host überhaupt nichts Gespeichertes braucht: die Auswahl zeigt, womit sich jeder Host anmeldet, und ein Hop ohne alles kann dort trotzdem gewählt werden. Das Passwort des Bastion-Hosts selbst wird weiterhin normal verwendet: diesen Hop wählt das Telefon.</li>
                <li><strong>Den Hostschlüssel des Ziels prüft der Bastion-Host</strong>, gegen sein <code>known_hosts</code> und nicht gegen den von SSHBorg hinterlegten. Beim ersten Mal erscheint seine Frage im Terminal, und Sie antworten dort.</li>
                <li><strong>SFTP bleibt unberührt.</strong> Der Dateien-Tab öffnet eine eigene SSH-Sitzung durch die ganze Kette, genau wie vorher, denn die lässt sich tunneln.</li>
                <li><strong>Port-Weiterleitungen laufen vom Bastion-Host aus.</strong> Eine Regel, die eine Maschine benennt, erreicht sie wie immer; eine Regel mit <code>localhost</code> meint jetzt den Bastion-Host und nicht den Host dahinter.</li>
            </ul>
            <p>Kann mosh auf dem Bastion-Host nicht starten, erscheint die gewohnte Wahl — über SSH weitermachen oder abbrechen — und beim Weitermachen wird die Kette genauso gegangen, nur ohne den Schutz von mosh.</p>
            <div class="callout callout-info">
                <div class="callout-label">// TIPP</div>
                Denselben Bastion-Host in beiden Varianten? Duplizieren Sie seinen Eintrag und lassen Sie Mosh in der Kopie aus: eine Kette, die bei der Kopie beginnt, wird getunnelt wie immer, eine, die beim Original beginnt, wird von ihm aus über mosh gegangen.
            </div>
            <h3>Wenn es nicht starten kann</h3>
            <p>SSHBorg fällt niemals stillschweigend zurück. Lässt sich der Mosh-Server nicht starten, oder kommt über UDP keine Antwort, sagt SSHBorg, welcher der beiden Fälle vorliegt, und bietet zwei Wege an: mit SSH weitermachen — die Anmeldung ist schon erfolgt, es kostet also nichts — oder abbrechen. Drei der vier möglichen Ursachen liegen auf dem Server, und die Meldung nennt die, die Sie haben.</p>
            <div class="callout callout-info">
                <div class="callout-label">// TIPP</div>
                Mosh ist kein Ersatz für tmux. Es hält eine Sitzung über Netzwechsel hinweg am Leben; tmux hält Ihre <em>Arbeit</em> über alles andere hinweg am Leben, auch über das Schließen der App oder einen Neustart des Telefons. Zusammen sind sie die stabilste Anordnung: mosh, um den Server zu erreichen, und alles Langlaufende innerhalb von tmux.
            </div>`,

  doc_jump_hosts: `
            <h2>// JUMP-HOSTS</h2>
            <p>Ein Jump-Host (auch Bastion-Host genannt) ist ein Zwischenserver, durch den du einen Zielserver erreichen musst, der nicht direkt aus dem Internet zugänglich ist. SSHBorg unterstützt einfache und mehrstufige Jump-Ketten nativ.</p>
            <h3>Jump-Host in SSHBorg konfigurieren</h3>
            <ol class="steps">
                <li>Den Bastion-Server als normalen Host in SSHBorg hinzufügen (z. B. <em>bastion</em>).</li>
                <li>Den Zielserver als weiteren Host hinzufügen.</li>
                <li>In den Einstellungen des Ziel-Hosts <strong>Jump-Host</strong> auf den erstellten Bastion-Host setzen.</li>
                <li><strong>Agent-Forwarding</strong> auf dem Bastion-Eintrag aktivieren — damit kann dein Schlüssel durch den Bastion weitergeleitet werden, um sich auf dem Ziel zu authentifizieren.</li>
            </ol>
            <div class="callout callout-info">
                <div class="callout-label">// FUNKTIONSWEISE</div>
                SSHBorg stellt zuerst eine SSH-Verbindung zum Bastion her und öffnet dann einen weitergeleiteten TCP-Kanal durch diesen zum Zielserver. Der private Schlüssel verlässt niemals das Smartphone — der Bastion leitet nur den verschlüsselten Datenstrom weiter.
            </div>
            <h3>Multi-Hop-Ketten</h3>
            <p>Wenn du durch mehrere Zwischenserver springen musst (z. B. Internet → Bastion → DMZ → Ziel), erstelle einen Eintrag für jeden Hop und verkette sie:</p>
            <ul>
                <li><strong>bastion</strong> — kein Jump-Host, Agent-Forwarding aktiv</li>
                <li><strong>dmz</strong> — Jump-Host = bastion, Agent-Forwarding aktiv</li>
                <li><strong>target</strong> — Jump-Host = dmz</li>
            </ul>
            <div class="callout callout-warn">
                <div class="callout-label">// WICHTIG</div>
                Agent-Forwarding muss auf <em>jedem Zwischenhop</em> aktiviert sein, nicht nur auf dem ersten. Ohne dies bricht die Authentifizierungskette ab und die Verbindung zum letzten Server schlägt mit einem „Permission denied"-Fehler fehl.
            </div>
            <h3>Äquivalente manuelle Konfiguration (zur Referenz)</h3>
            <p>Die entsprechende Konfiguration in einer Desktop-<code>~/.ssh/config</code> sieht so aus:</p>
            <pre><code>Host bastion
    HostName bastion.example.com
    User admin
    ForwardAgent yes

Host target
    HostName 10.0.1.50
    User ubuntu
    ProxyJump bastion
    ForwardAgent yes</code></pre>
            <p>Mit dieser Konfiguration springt <code>ssh target</code> auf dem Laptop transparent durch den Bastion.</p>
            <h3>Firewall-Anforderungen</h3>
            <ul>
                <li>Das Smartphone muss den Bastion über seinen SSH-Port (normalerweise 22) erreichen können.</li>
                <li>Der Bastion muss das Ziel über seinen SSH-Port erreichen können.</li>
                <li>Das Ziel muss <em>nicht</em> direkt vom Smartphone aus erreichbar sein.</li>
            </ul>`,

  doc_sessions: `
            <h2>// MEHRERE SITZUNGEN</h2>
            <p>SSHBorg ermöglicht es, mehrere SSH-Terminal- und SFTP-Dateimanager-Sitzungen gleichzeitig offen zu halten, auch zu verschiedenen Servern.</p>
            <ul>
                <li>Tippe auf einen Host, um ein Terminal zu öffnen, oder wähle <strong>Dateien</strong> in seinem Menü, um den Dateimanager zu öffnen. Hat der Host bereits offene Sitzungen, öffnet dasselbe Menü weitere.</li>
                <li>Mit den Tabs unter dem Terminal zwischen offenen Sitzungen wechseln; ein Host mit mehreren Sitzungen öffnet eine nummerierte Auswahl.</li>
                <li>Sitzungen bleiben im Hintergrund aktiv, solange die Netzwerkverbindung besteht — unter iOS nur kurz, siehe <a href="#connection-drops">Verbindungsabbrüche</a>.</li>
                <li>Die Host-Liste zeigt ein kleines Abzeichen neben jedem Host mit der Anzahl aktiver SSH- und SFTP-Sitzungen, sodass du auf einen Blick sehen kannst, was offen ist.</li>
            </ul>
            <div class="callout callout-info">
                <div class="callout-label">// TIPP</div>
                Lang laufende Befehle (Builds, Backups, Log-Beobachtung) laufen weiter, auch wenn du zu einer anderen Sitzung wechselst. Verwende einen Terminal-Multiplexer wie <code>tmux</code> oder <code>screen</code> auf der Server-Seite, wenn sie auch einen SSH-Verbindungsabbruch überleben sollen.
            </div>`,

  doc_security: `
            <h2>// APP-SICHERHEIT</h2>
            <h3>App-Sperre</h3>
            <p>Wähle unter <strong>Einstellungen → Sicherheit → App-Sperre</strong>, wie die App geschützt wird: <strong>Keine</strong> (Standard), <strong>Nur biometrisch</strong> (Fingerabdruck oder Gesichtserkennung), <strong>Gerätesperre</strong> (die PIN, das Muster oder das Passwort des Geräts, zusätzlich zur Biometrie) oder ein <strong>In-App-PIN oder eine Passphrase</strong>. Wenn eine Sperre aktiv ist, erfordert SSHBorg eine Authentifizierung, bevor Host-, Anmelde- oder Sitzungsdaten angezeigt werden. Wird die Authentifizierung abgelehnt oder abgebrochen, bleibt die App auf ihrem eigenen Sperrbildschirm, mit einer Schaltfläche für einen neuen Versuch — sie schließt sich nicht, die offenen Sitzungen sind nach dem Entsperren also noch da.</p>
            <p>Der <strong>In-App-PIN bzw. die Passphrase</strong> funktioniert auf jedem Gerät, auch ohne biometrische Hardware oder eine System-Bildschirmsperre — das macht ihn zur richtigen Wahl auf einem Android TV. Zum Ändern oder Entfernen wird zuerst der aktuelle abgefragt. Bei Verlust gibt es keine Wiederherstellung: Du müsstest die App-Daten löschen oder die App neu installieren — halte also ein Backup deiner Hosts bereit.</p>
            <p>Du kannst ein Inaktivitäts-Timeout festlegen — nach dieser Zeit im Hintergrund sperrt sich die App automatisch.</p>
            <div class="callout callout-ios">
                <div class="callout-label">// iOS</div>
                Die Sperre bietet <strong>Keine</strong>, <strong>Nur biometrisch</strong> (Face ID oder Touch ID) und <strong>Gerätesperre</strong> (Gerätecode oder Biometrie). Einen In-App-PIN oder eine Passphrase gibt es nicht.
            </div>
            <h3>Screenshot-Schutz</h3>
            <p>Standardmäßig blockiert SSHBorg Screenshots und Bildschirmaufnahmen, um zu verhindern, dass sensible Terminal-Inhalte über den Zuletzt-Geöffnet-Bildschirm oder Aufnahme-Tools durchsickern.</p>
            <p>Wenn du einen Screenshot machen musst (z. B. um eine Terminal-Ausgabe zu teilen), kannst du den Screenshot-Schutz vorübergehend unter <strong>Einstellungen → Sicherheit → Screenshots erlauben</strong> deaktivieren.</p>
            <div class="callout callout-ios">
                <div class="callout-label">// iOS</div>
                iOS erlaubt einer App nicht, Screenshots oder Bildschirmaufnahmen zu blockieren, daher gibt es diese Einstellung nicht. Mit aktiver App-Sperre verdeckt SSHBorg seine Inhalte, sobald die App den Bildschirm verlässt, sodass Hosts und Terminals nicht im App-Umschalter erscheinen.
            </div>
            <h3>Anmeldedatenspeicherung</h3>
            <p>Ist <strong>Sensible Daten verschlüsseln</strong> eingeschaltet (siehe <a href="#ssh-keys">SSH-Schlüssel</a>), werden Passwörter und private Schlüssel verschlüsselt gespeichert, mit einem Schlüssel im <strong>Android Keystore</strong> — ab Android 10 hardware-gestützt — bzw. unter iOS im <strong>Schlüsselbund</strong>, beschränkt auf dieses Gerät. Anmeldedaten werden niemals auf externen Speicher geschrieben oder übertragen.</p>
            <div class="callout callout-warn">
                <div class="callout-label">// HINWEIS ZUM BACKUP</div>
                Da der Verschlüsselungsschlüssel die sichere Hardware des Geräts nie verlässt, lassen sich Schlüssel <strong>nicht aus einem Cloud- oder Geräte-Backup wiederherstellen</strong> und werden nicht automatisch auf ein neues Gerät übertragen. Stelle vor einem Gerätewechsel sicher, dass du einen auf dem neuen Gerät generierten Schlüssel auf allen deinen Servern autorisierst.
            </div>
            <h3>Die sicherste Einrichtung</h3>
            <p>Jeder Baustein oben hilft schon allein. Zusammen sind sie das Sicherste, was die App bietet, und es kostet zwei Minuten:</p>
            <ol>
                <li>Schalte <strong>Einstellungen → Sicherheit → Sensible Daten verschlüsseln</strong> ein.</li>
                <li>Setze die App-Sperre auf <strong>Nur biometrisch</strong> — oder auf <strong>PIN oder Passphrase</strong>, wenn du der Biometrie des Telefons nicht vertrauen willst.</li>
                <li>Setze die Zeitsperre auf <strong>Sofort</strong>, höchstens auf <strong>30 Sekunden</strong>.</li>
                <li>Erzeuge einen neuen Schlüssel in der App, mit einem Namen, der das Gerät benennt.</li>
                <li>Autorisiere diesen Schlüssel auf deinen Servern und nutze ihn statt eines Passworts.</li>
            </ol>
            <p>Ein auf dem Telefon erzeugter Schlüssel hat nie woanders existiert: es gibt keine ältere Kopie, die schon entwichen sein könnte, und nichts, was auf einem anderen Rechner aufzuräumen wäre. Ein Schlüssel pro Gerät heißt auch: ein verlorenes Telefon kostet eine Zeile in <code>authorized_keys</code> — entfernen, und die anderen Geräte laufen weiter. Darum lohnt sich ein guter Name.</p>
            <p>Was nichts davon kann: ist das Telefon selbst kompromittiert, ist dieser Schlüssel es mit ihm, was ihn auf der Platte auch schützt. Auch eine Passphrase würde ihn nicht retten — wer den Speicher der App lesen kann, liest auch mit, was du tippst. Darum verlangt SSHBorg die Passphrase eines Schlüssels einmal, beim Import, und speichert den Schlüssel entsperrt, statt die Passphrase zu behalten (siehe <a href="#ssh-keys">SSH-Schlüssel</a>).</p>`,

  doc_android_tv: `
            <h2>// ANDROID TV</h2>
            <p>SSHBorg läuft auf Android TV und Google TV. Es funktioniert mit dem D-Pad der Fernbedienung, aber da es eine textlastige App ist, macht eine physische Tastatur einen großen Unterschied.</p>
            <h3>Navigation mit der Fernbedienung</h3>
            <ul>
                <li><strong>D-Pad-Pfeile</strong> — bewegen den Fokus zwischen Zeilen und Bedienelementen.</li>
                <li><strong>OK (Mitte)</strong> — die primäre Aktion: mit einem Host verbinden, einen Ordner öffnen, eine Datei herunterladen, eine Gruppe aufklappen. Im Terminal öffnet OK die Bildschirmtastatur.</li>
                <li><strong>Zurück</strong> — eine Ebene höher oder Bildschirm verlassen.</li>
            </ul>
            <h3>Das Menü einer Zeile öffnen</h3>
            <p>Zum Umbenennen, Löschen, Bearbeiten, Duplizieren oder Herunterladen einer Zeile das Menü öffnen: die <strong>Menü-(Optionen-)Taste</strong> der Fernbedienung auf der fokussierten Zeile drücken oder <strong>OK gedrückt halten</strong> (langer Druck). OK allein führt die primäre Aktion aus, nicht das Menü.</p>
            <h3>Tippen: eine physische Tastatur verwenden</h3>
            <p>Eine <strong>physische Tastatur — USB oder Bluetooth</strong> (Android TV unterstützt beide) wird dringend empfohlen und ist für das Terminal praktisch erforderlich. Damit funktionieren Textfelder und die Shell normal.</p>
            <p>Ohne eine solche bewältigt die Bildschirmtastatur trotzdem kurze Eingaben: ein Feld fokussieren, OK drücken, um es zu öffnen, tippen und <strong>OK / Los</strong> auf der Tastatur drücken — bei der Passwortabfrage verbindet dies direkt. Shell-Befehle mit der Bildschirmtastatur einzugeben ist jedoch unpraktisch. Im Terminal wird diese Tastatur mit OK geöffnet und mit Zurück wieder geschlossen.</p>
            <h3>Die App auf einem TV sperren</h3>
            <p>Ein TV hat meist keinen Fingerabdrucksensor und keine Bildschirmsperre — schütze die App daher mit der integrierten <strong>PIN- oder Passphrase-Sperre</strong> (Einstellungen → Sicherheit); sie funktioniert vollständig mit der Fernbedienung oder einer Tastatur. Siehe <a href="#security">App-Sicherheit</a>.</p>`,

  doc_licenses: `
            <h2>// OPEN-SOURCE-LIZENZEN</h2>
            <p>SSHBorg ist freie Software unter der <strong>GNU General Public License v3</strong>. Der Quelltext liegt auf GitHub, für die Android- wie für die iOS-App. Verwendet werden die folgenden Bibliotheken, jede unter ihrer eigenen Lizenz:</p>
            <ul>
                <li><a href="https://github.com/mwiede/jsch" target="_blank" rel="noopener"><strong>mwiede/JSch</strong></a> — das SSH-Protokoll unter Android — Lizenz im BSD-Stil</li>
                <li><a href="https://www.bouncycastle.org" target="_blank" rel="noopener"><strong>Bouncy Castle</strong></a> — die Kryptografie unter Android — Lizenz im MIT-Stil</li>
                <li><a href="https://github.com/Rosemoe/sora-editor" target="_blank" rel="noopener"><strong>sora-editor</strong></a> — das Textbearbeitungs-Widget zum Ändern von Dateien auf dem Server, unter Android — GNU LGPL v2.1</li>
                <li><a href="https://libssh2.org" target="_blank" rel="noopener"><strong>libssh2</strong></a> — das SSH-Protokoll unter iOS — BSD-Lizenz</li>
            </ul>
            <p>Keine davon verbindet sich von sich aus mit irgendetwas: SSHBorg kontaktiert nur die Server, die du angibst, und sshborg.com, wenn du einen Link antippst. Es gibt keine Analyse-Bibliotheken, keine Werbe-Bibliotheken und keinerlei Tracker.</p>`,

  doc_backup: `
            <h2>// KONFIGURATION SICHERN</h2>
            <p>SSHBorg kann Host-Konfigurationen und App-Einstellungen als JSON-Datei exportieren und importieren. Das ermöglicht es, die Serverliste auf ein anderes Gerät zu übertragen oder ein portables Backup der eigenen Einrichtung aufzubewahren.</p>
            <div class="callout callout-warn">
                <div class="callout-label">// WICHTIG</div>
                Das Backup enthält Host-Konfigurationen und App-Einstellungen (Terminal, Darstellung, Verhalten). <strong>Passwörter und SSH-Schlüssel werden niemals exportiert</strong> — das Schlüsselmaterial muss auf einem neuen Gerät neu eingerichtet werden. Das Backup speichert jedoch den <em>Namen</em> des von jedem Host verwendeten Schlüssels: Wenn du vor dem Import einen Schlüssel mit demselben Namen neu erstellst, werden seine Hosts automatisch wieder damit verknüpft. Auch die App-Sperre reist nicht mit: PIN oder Passphrase und die biometrische Einstellung werden auf dem neuen Gerät neu eingerichtet.
            </div>
            <h3>Exportieren</h3>
            <p>Gehe zu <strong>Einstellungen → Backup → Backup exportieren</strong>. Wähle über den Systemdatei-Auswähler aus, wo die Datei gespeichert werden soll. Die Datei heißt standardmäßig <code>sshborg_backup.json</code> (unter iOS <code>sshborg-backup-</code><em>Datum</em><code>.json</code>).</p>
            <h3>Importieren</h3>
            <p>Gehe zu <strong>Einstellungen → Backup → Backup importieren</strong>. Wähle die zuvor exportierte (oder manuell erstellte) <code>.json</code>-Datei aus. SSHBorg führt sie mit der vorhandenen Host-Liste zusammen:</p>
            <ul>
                <li>Hosts, deren <strong>Name</strong> einem vorhandenen Eintrag entspricht, werden <strong>aktualisiert</strong>.</li>
                <li>Hosts mit einem neuen Namen werden <strong>hinzugefügt</strong>.</li>
                <li>Hosts, die nicht in der Datei vorhanden sind, bleiben <strong>unverändert</strong>.</li>
                <li>Ein aktualisierter Host behält gespeichertes Passwort, Schlüssel und akzeptierten Hostschlüssel — die Sicherung enthält sie nie.</li>
                <li>Ein Host ohne Schlüssel wird mit einem Schlüssel verknüpft, dessen Name dem exportierten <code>keyLabel</code> entspricht, sofern vorhanden; andernfalls wird das Feld ignoriert.</li>
                <li>Ein aktualisierter Host behält die Nutzungsdaten, die dieses Gerät bereits hat — letzte Verbindung, Zähler und manuelle Position; die Datei ergänzt nur, was fehlt.</li>
</ul>
            <h3>JSON-Format</h3>
            <p>Die Exportdatei ist ein einfaches JSON-Objekt. Du kannst sie auch manuell erstellen, um eine Serverliste aus einer anderen Quelle massenweise zu importieren.</p>
            <pre><code>{
  "version": 11,
  "exported_at": "2026-05-14T10:00:00Z",
  "groups": [
    { "name": "Produktion", "color": -1754827, "position": 0 }
  ],
  "hosts": [
    {
      "label":           "Mein VPS",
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
      "keyLabel":         "Mein VPS-Schlüssel",
      "group":           "Produktion"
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
            <p>Das optionale Objekt <code>settings</code> enthält deine App-Einstellungen und wird beim Export automatisch geschrieben; beim manuellen Erstellen der Datei kannst du es weglassen.</p>
            <h3>Feldreferenz</h3>
            <ul>
                <li><code>label</code> — in SSHBorg angezeigter Name. Wird beim Import als eindeutiger Schlüssel für die Zusammenführung verwendet. <strong>Pflichtfeld.</strong></li>
                <li><code>hostname</code> — Serveradresse oder IP (IPv4 oder IPv6). <strong>Pflichtfeld.</strong></li>
                <li><code>port</code> — SSH-Port. Standard: <code>22</code>.</li>
                <li><code>username</code> — Anmeldebenutzer. <strong>Pflichtfeld.</strong></li>
                <li><code>agentForwarding</code> — <code>true</code>, um SSH-Agent-Forwarding zu aktivieren. Standard: <code>false</code>.</li>
                <li><code>jumpMode</code> — <code>"simple"</code> (verwendet den <code>jumpHosts</code>-Text) oder <code>"host_list"</code> (verwendet interne SSHBorg-Host-IDs). Verwende <code>"simple"</code> beim manuellen Erstellen.</li>
                <li><code>jumpHosts</code> — kommagetrennte Jump-Hosts im Format <code>[benutzer@]host[:port]</code>. Nur verwendet, wenn <code>jumpMode</code> <code>"simple"</code> ist.</li>
                <li><code>portForwardings</code> — zeilengetrennte Weiterleitungsregeln in SSH-Syntax, <code>-L</code> (Standard) oder <code>-R</code>, z.B. <code>"8080:localhost:8080\\n-R 9000:localhost:3000"</code>.</li>
                <li><code>sftpStartMode</code> — SFTP-Startverzeichnis: <code>"last"</code> (letztes besuchtes merken), <code>"fixed"</code> (immer <code>sftpStartDir</code> verwenden), <code>"home"</code> (Server-Home). Standard: <code>"last"</code>.</li>
                <li><code>sftpStartDir</code> — Pfad, der verwendet wird, wenn <code>sftpStartMode</code> <code>"fixed"</code> ist.</li>
                <li><code>sftpShowHidden</code> — <code>true</code>, um versteckte Dateien (Dotfiles, Namen mit "." am Anfang) im SFTP-Browser dieses Hosts anzuzeigen. Standard <code>false</code>.</li>
                <li><code>allowLegacyCiphers</code> — <code>true</code>, um die oben beschriebenen Legacy-Algorithmen zu aktivieren. Standard: <code>false</code>.</li>
                <li><code>mosh</code> — <code>true</code>, um das Terminal dieses Hosts über mosh zu führen. Benötigt <code>mosh-server</code> auf dem Server. Standard: <code>false</code>.</li>
                <li><code>moshFamily</code> — über welche Adressfamilie die Sitzung aufgebaut wird: <code>"auto"</code>, <code>"ipv4"</code> oder <code>"ipv6"</code>. Eine Sitzung bleibt bei der Familie, in der sie entstanden ist; dieses Feld ist es also, das sie Ihnen zwischen Netzen folgen lässt. Standard: <code>"auto"</code>.</li>
                <li><code>moshPorts</code> — die UDP-Ports, aus denen <code>mosh-server</code> wählen darf, als <code>60001-60999</code> oder als einzelner Port. Ohne Angabe nimmt mosh seinen eigenen Bereich von tausend.</li>
                <li><code>moshCommand</code> — was auf dem Server auszuführen ist, wenn <code>mosh-server</code> nicht das ist, was eine nicht-interaktive Shell im PATH findet.</li>
                <li><code>clipboardWrite</code> — <code>true</code>, damit Programme auf diesem Host Text in die Zwischenablage des Geräts legen dürfen, per <code>OSC 52</code>. Für jeden Host aus, der es nicht sagt, auch für jeden Host in einem Backup, das vor diesem Feld geschrieben wurde: es gewährt einer Maschine etwas, also kann ein Schweigen nur Nein bedeuten.</li>
                <li><code>keyLabel</code> — Name des von diesem Host verwendeten SSH-Schlüssels. Beim Import wird der Host mit einem vorhandenen Schlüssel dieses Namens verknüpft; andernfalls wird das Feld ignoriert. Der Schlüssel selbst ist nie im Backup enthalten.</li>
                <li><code>group</code> — Name der Gruppe, zu der der Host gehört. Gruppen stehen im Array <code>groups</code> auf oberster Ebene, mit <code>name</code> und <code>color</code> (ARGB als vorzeichenbehaftete 32-Bit-Ganzzahl). Verweist ein Host auf eine Gruppe, die im Array fehlt, wird sie automatisch mit einer Standardfarbe angelegt — beim manuellen Erstellen der Datei kannst du das Array also weglassen.</li>
                <li><code>color</code> — optionale Farbe des einzelnen Hosts (ARGB als vorzeichenbehaftete 32-Bit-Ganzzahl). Sie überschreibt die Gruppenfarbe.</li>
                            <li><code>position</code> — Platz des Hosts in der manuellen Reihenfolge, gezählt innerhalb seines Abschnitts (der Block ohne Gruppe oder eine Gruppe). Ohne Angabe wird der Host hinten angehängt. Auch Gruppen haben im Array <code>groups</code> ihre eigene <code>position</code>.</li>
                <li><code>lastConnected</code> — Zeitpunkt der letzten Verbindung, in Millisekunden seit der Unix-Epoche. Speist die Reihenfolge „Zuletzt verwendet".</li>
                <li><code>connectCount</code> — wie viele Terminal-Sitzungen zu diesem Host geöffnet wurden. Speist die Reihenfolge „Am meisten verwendet".</li>
            </ul>
            <div class="callout callout-info">
                <div class="callout-label">// OPTIONALE FELDER</div>
                Alle Felder außer <code>label</code>, <code>hostname</code> und <code>username</code> sind optional. Weggelassene Felder erhalten ihre Standardwerte.
            </div>`,

  // ── changelog.html ─────────────────────────────────────────────────────────
  nav_changelog:               'Änderungsverlauf',
  page_title_changelog:        'SSHBorg – Änderungsverlauf',
  meta_description_changelog:  'Versionsverlauf von SSHBorg für {PLATFORM}: was sich in jeder Version geändert hat.',
  changelog_subtitle:          'Alle veröffentlichten Versionen, neueste zuerst.',
};
