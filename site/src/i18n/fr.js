'use strict';
module.exports = {
  page_title:        'SSHBorg – Client SSH et SFTP pour Android et iOS',
  meta_description:  'SSHBorg est un puissant client SSH et SFTP pour Android, iPhone et iPad. Gérez vos serveurs en toute sécurité depuis votre téléphone avec l\'authentification par clé, le stockage chiffré et le verrouillage biométrique.',

  nav_features:  'Fonctionnalités',
  nav_security:  'Sécurité',
  nav_guide:     'Guide utilisateur',
  nav_support:   'Signalements',
  nav_privacy:   'Confidentialité',
  nav_tip:       'Soutenir le projet',
  nav_contact:   'Contact',

  hero_sub: 'Un puissant client SSH &amp; SFTP pour Android et iOS.<br>Gérez vos serveurs en toute sécurité, directement depuis votre téléphone.',

  badge_no_ads:      'Sans publicité',
  badge_no_tracking: 'Sans traçage',
  badge_no_cloud:    'Sans cloud',
  badge_free:        'Gratuit',
  badge_android:     'Android 9+',
  badge_ios: 'iOS 16+',

  cta_download:   'TÉLÉCHARGER',
  cta_play:       'Google Play',
  cta_appgallery: 'AppGallery',
  cta_fdroid:     'F-Droid',
  cta_appstore: 'App Store',

  features_title: '// FONCTIONNALITÉS',

  feat_terminal_title: 'TERMINAL SSH COMPLET',
  feat_terminal_desc:  'Terminal interactif avec émulation VT100/xterm, support UTF-8 complet et sessions simultanées multiples.',
  feat_mosh_title:     'SESSIONS MOSH',
  feat_mosh_desc:      'Faites passer le terminal d\'un hôte par mosh : la session survit à un changement d\'IP, au passage du Wi-Fi au réseau mobile, à un téléphone resté en veille dans votre poche. Testé avec mosh-server 1.4.0. Expérimental, à activer hôte par hôte.',
  feat_mosh_badge:     'Mosh 1.4.0',
  feat_sftp_title:     'GESTIONNAIRE DE FICHIERS SFTP',
  feat_sftp_desc:      'Parcourez, envoyez, téléchargez, renommez et supprimez des fichiers sur vos serveurs avec un gestionnaire de fichiers intuitif.',
  feat_keys_title:     'AUTH PAR CLÉ SSH',
  feat_keys_desc:      'Générez des clés Ed25519, ECDSA et RSA directement sur votre appareil. Sans mot de passe.',
  feat_jump_title:     'SUPPORT JUMP HOST',
  feat_jump_desc:      'Connectez-vous via un ou plusieurs hôtes bastions avec tunneling transparent. Transfert complet de l\'agent SSH.',
  feat_biometric_title:'VERROUILLAGE DE L\'APP',
  feat_biometric_desc: 'Verrouillez l\'app par biométrie ou par le code de l\'appareil — et sur Android aussi par un PIN ou une phrase secrète intégrés, qui fonctionnent même sur Android TV. Délai configurable.',
  feat_multilingual_title: 'MULTILINGUE',
  feat_multilingual_desc:  'Disponible en anglais, italien, français, allemand, espagnol, portugais, ukrainien, russe, chinois et japonais.',
  feat_theme_title:    'THÈME SOMBRE &amp; CLAIR',
  feat_theme_desc:     'Suit le thème système ou vous laisse choisir. Parfaitement lisible dans toutes les conditions d\'éclairage.',
  feat_sessions_title: 'SESSIONS MULTIPLES',
  feat_sessions_desc:  'Gardez plusieurs sessions SSH et SFTP ouvertes simultanément. Basculez entre elles instantanément.',

  security_title: '// VIE PRIVÉE BY DESIGN',
  security_desc:  'SSHBorg ne collecte jamais vos données. Tout reste sur votre appareil — identifiants, clés, connexions.',

  sec_badge_keystore:   'Chiffrement matériel de l\'appareil',
  sec_badge_analytics:  'Sans analytics',
  sec_badge_sdks:       'Sans SDK tiers',
  sec_badge_screenshots:'Protection du contenu à l\'écran',
  sec_badge_opensource: 'Open source — GPL v3',

  security_pp_link: 'Lire la politique de confidentialité complète &rarr;',

  tip_title:  '// SOUTENIR LE PROJET',
  tip_desc:   'SSHBorg est gratuit, sans publicité et sans traçage. S\'il vous fait gagner du temps, une petite contribution aide à le maintenir.',
  kofi_cta:        'Soutenir le projet sur Ko-fi',
  kofi_hero_cta:   'Soutenir le projet',
  support_title: '// SIGNALEMENTS',
  support_desc: 'Vous avez trouvé un bug ou vous avez une idée ? Ouvrez un ticket dans le dépôt de l\'app que vous utilisez — ou écrivez-moi simplement.',
  support_issues_android: 'Tickets Android',
  support_issues_ios: 'Tickets iOS',

  footer_privacy: 'Confidentialité',
  footer_issues:  'Bugs &amp; Retours',
  footer_source:  'Code source',
  footer_licenses: 'Licences',
  footer_powered: 'Connectivité SSH fournie par',

  page_title_docs:       'SSHBorg – Guide utilisateur',
  meta_description_docs: 'Guide opérationnel SSHBorg pour Android et iOS : clés SSH, jump hosts, transfert d\'agent, suggestions de commandes, tmux et plus encore.',

  nav_home:           'Accueil',
  nav_getting_started:'Premiers pas',
  nav_ssh_keys:       'Clés SSH',
  nav_jump_hosts:     'Jump Hosts',
  nav_sftp:           'SFTP',
  nav_backup:         'Sauvegarde',

  doc_page_title:    '// GUIDE UTILISATEUR',
  doc_page_subtitle: 'Guide opérationnel — quoi faire, étape par étape, pour tirer le meilleur parti de SSHBorg sur Android et iOS. Là où l\'app iOS diffère, une note marquée iOS le signale.',

  toc_title: '// SOMMAIRE',

  doc_toc: `            <li><a href="#adding-host">Ajouter un hôte</a></li>
            <li><a href="#host-groups">Groupes d'hôtes</a></li>
            <li class="sub"><a href="#host-groups">Ordre de la liste</a></li>
            <li><a href="#sftp">Gestionnaire SFTP</a></li>
            <li class="sub"><a href="#sftp">Navigation</a></li>
            <li class="sub"><a href="#sftp">Envoyer et télécharger</a></li>
            <li class="sub"><a href="#sftp">Sélection multiple</a></li>
            <li class="sub"><a href="#sftp">Modifier les fichiers</a></li>
            <li class="sub"><a href="#sftp">Éditeur hexadécimal</a></li>
            <li><a href="#ssh-keys">Clés SSH</a></li>
            <li class="sub"><a href="#ssh-keys">Générer une clé</a></li>
            <li class="sub"><a href="#ssh-keys">Autoriser sur le serveur</a></li>
            <li class="sub"><a href="#ssh-keys">Sécurité des clés</a></li>
            <li><a href="#suggestions">Suggestions de commandes</a></li>
            <li class="sub"><a href="#suggestions">Fonctionnement</a></li>
            <li class="sub"><a href="#suggestions">Résolution de problèmes</a></li>
            <li><a href="#terminal">Gestes du terminal</a></li>
            <li><a href="#terminal-settings">Réglages du terminal</a></li>
            <li><a href="#extra-keys">Touches supplémentaires</a></li>
            <li><a href="#agent-forwarding">Transfert d'agent</a></li>
            <li><a href="#encryption">Chiffrement de la connexion</a></li>
            <li class="sub"><a href="#encryption">Échange de clés post-quantique</a></li>
            <li class="sub"><a href="#encryption">Quels serveurs le font</a></li>
            <li><a href="#legacy-ciphers">Chiffrements legacy</a></li>
            <li><a href="#connection-drops">Coupures de connexion</a></li>
            <li class="sub"><a href="#connection-drops">tmux / screen</a></li>
            <li><a href="#mosh">Mosh (expérimental)</a></li>
            <li class="sub"><a href="#mosh">Ce qu’il faut sur le serveur</a></li>
            <li class="sub"><a href="#mosh">À travers un bastion</a></li>
            <li><a href="#jump-hosts">Jump Hosts</a></li>
            <li class="sub"><a href="#jump-hosts">Chaînes multi-sauts</a></li>
            <li><a href="#sessions">Sessions multiples</a></li>
            <li><a href="#security">Sécurité de l'app</a></li>
            <li class="sub"><a href="#security">La configuration la plus sûre</a></li>
            <li><a href="#backup">Sauvegarde de la configuration</a></li>
            <li><a href="#android-tv">Android TV</a></li>
            <li><a href="#licenses">Licences open source</a></li>`,

  doc_adding_host: `
            <h2>// AJOUTER UN HÔTE</h2>
            <p>Appuyez sur le bouton <strong>+</strong> dans l'écran des hôtes pour ajouter un nouveau serveur (sur iOS, il ouvre un petit menu : choisissez <em>Ajouter un hôte</em>).</p>
            <h3>Champs obligatoires</h3>
            <ul>
                <li><strong>Hostname / IP</strong> — l'adresse ou l'IP du serveur. IPv4 et IPv6 sont tous deux pris en charge.</li>
                <li><strong>Port</strong> — par défaut 22. Modifiez-le si votre serveur utilise un port SSH différent.</li>
                <li><strong>Nom d'utilisateur</strong> — l'utilisateur Unix avec lequel vous souhaitez vous connecter (ex. <code>ubuntu</code>, <code>root</code>, <code>deploy</code>).</li>
                <li><strong>Authentification</strong> — choisissez entre mot de passe ou clé SSH (recommandé).</li>
            </ul>
            <h3>Vérification de l'empreinte de l'hôte</h3>
            <p>Lors de la première connexion, SSHBorg affiche l'empreinte du serveur et vous demande de l'accepter. C'est une vérification de sécurité : elle garantit que vous vous connectez à la bonne machine et non à un imposteur. Vérifiez que l'empreinte correspond à celle fournie par votre administrateur avant d'accepter.</p>
            <p>Une fois acceptée, l'empreinte est stockée localement. Si elle change lors d'une connexion future, SSHBorg vous avertira — cela pourrait indiquer une reconstruction du serveur, une rotation des clés ou une attaque man-in-the-middle.</p>
            <p>Cet avertissement ne laisse aucun doute : une ligne en rouge indiquant que ce n'est pas la clé enregistrée pour cet hôte, l'empreinte de la clé que le serveur vient de présenter, et un bouton <strong>Remplacer la clé</strong> au lieu de <em>Faire confiance</em>. Accepter remplace réellement la clé enregistrée, de sorte que la connexion suivante est de nouveau silencieuse ; un hôte de rebond est interrogé exactement de la même façon. Si vous ne vous attendiez pas à ce changement, n'acceptez pas : demandez d'abord à l'administrateur du serveur.</p>
            <div class="callout callout-info">
                <h3>Le message du serveur avant la connexion</h3>
            <p>Beaucoup de serveurs envoient un message avant de laisser entrer qui que ce soit : une mention légale, une fenêtre de maintenance, un numéro de dossier à rappeler. SSHBorg l'affiche au-dessus de la demande de mot de passe, pour que vous le lisiez avant de taper, et il reste visible si le mot de passe est refusé et redemandé.</p>
            <p>Il apparaît chaque fois que l'application vous demande un mot de passe — dans le terminal et dans le gestionnaire de fichiers. Avec un mot de passe enregistré ou une clé, il n'y a pas de demande, donc rien à afficher. Le message est présenté tel que le serveur l'a dessiné : les lignes ne sont jamais renvoyées à la ligne, afin qu'une bannière mise en colonnes garde sa forme, et le cadre défile vers le bas et sur le côté lorsqu'il ne tient pas. Sur Android TV, le cadre a le focus dès l'ouverture de la boîte de dialogue : faites-le défiler avec le D-pad, et quand il n'y a plus rien à faire défiler, le focus passe au champ du mot de passe.</p>
            <div class="callout-label">// ASTUCE</div>
                Vous pouvez vérifier l'empreinte du serveur à tout moment avec :
                <pre><code>ssh-keygen -lf /etc/ssh/ssh_host_ed25519_key.pub</code></pre>
            </div>`,

  doc_host_groups: `
            <h2>// GROUPES D'HÔTES</h2>
            <p>Quand la liste de serveurs s'allonge, vous pouvez organiser les hôtes en groupes repliables à code couleur — par exemple <em>Production</em>, <em>Labo maison</em>, <em>Clients</em>.</p>
            <h3>Créer un groupe</h3>
            <ol class="steps">
                <li>Ajoutez ou modifiez un hôte et ouvrez le menu déroulant <strong>Groupe</strong>.</li>
                <li>Choisissez <strong>Nouveau groupe…</strong>, saisissez un nom et sélectionnez l'une des couleurs prédéfinies.</li>
                <li>Enregistrez l'hôte — la liste des hôtes affiche désormais le groupe comme une section à part.</li>
            </ol>
            <p>Sur iOS, un groupe peut aussi être créé seul, depuis le bouton <strong>+</strong> → <em>Nouveau groupe</em>.</p>
            <h3>Utiliser les groupes</h3>
            <ul>
                <li><strong>Replier / déplier</strong> — touchez l'en-tête d'un groupe pour le replier ou le rouvrir. L'état est mémorisé, même après un redémarrage de l'appli.</li>
                <li><strong>Couleur</strong> — la couleur du groupe apparaît comme un point dans l'en-tête et comme teinte des icônes des hôtes du groupe.</li>
                <li><strong>Modifier</strong> — appuyez longuement sur l'en-tête et choisissez <em>Modifier</em> pour renommer le groupe ou changer sa couleur.</li>
                <li><strong>Supprimer</strong> — appuyez longuement sur l'en-tête et choisissez <em>Supprimer</em>. Les hôtes du groupe ne sont <em>pas</em> supprimés : ils redeviennent simplement sans groupe.</li>
            </ul>
            <p>Les couleurs se choisissent parmi les pastilles rapides ou, sur Android, librement avec le sélecteur à dégradé — sur iOS, le choix se fait parmi les pastilles. Un hôte peut aussi avoir sa <strong>propre couleur</strong> — définie dans l'éditeur d'hôte, juste sous le groupe — qui prime sur la couleur du groupe et fonctionne aussi pour les hôtes sans groupe.</p>
            <p>Les hôtes sans groupe restent en haut de la liste et, si vous ne créez aucun groupe, la liste garde exactement l'aspect et le comportement d'avant.</p>
            <h3>Ordre de la liste</h3>
            <p>Choisissez la disposition de la liste dans <strong>Paramètres → Ordre de la liste des hôtes</strong> :</p>
            <ul>
                <li><strong>Alphabétique</strong> (par défaut) — groupes par nom, hôtes par libellé dans chacun.</li>
                <li><strong>Utilisés récemment</strong> — l'hôte auquel vous vous êtes connecté en dernier passe en tête ; ceux jamais utilisés restent en bas.</li>
                <li><strong>Les plus utilisés</strong> — d'abord les hôtes ayant le plus de connexions.</li>
                <li><strong>Manuel</strong> — l'ordre que vous définissez vous-même.</li>
            </ul>
            <p>Dans les trois premiers modes les groupes restent alphabétiques : les en-têtes de section ne bougent jamais et seuls les hôtes qu'ils contiennent sont réorganisés. En ordre manuel, les groupes se déplacent aussi.</p>
            <p>Pour réorganiser, choisissez <strong>Manuel</strong>, puis ouvrez le menu d'un hôte ou d'un en-tête de groupe — le bouton <strong>⋮</strong> (<strong>…</strong> sur iOS), un appui long, ou la touche <em>Menu</em> de la télécommande sur Android TV — et utilisez <strong>Monter</strong> / <strong>Descendre</strong>. Un hôte ne se déplace qu'à l'intérieur de sa propre section : pour le placer dans un autre groupe, changez le groupe dans l'éditeur d'hôte. Le passage en manuel conserve exactement l'ordre affiché à cet instant, rien ne saute donc, et les hôtes ajoutés ensuite vont à la fin de leur section.</p>`,

  doc_sftp: `
            <h2>// GESTIONNAIRE DE FICHIERS SFTP</h2>
            <p>Le gestionnaire de fichiers SFTP vous permet de parcourir, envoyer, télécharger, renommer et supprimer des fichiers sur votre serveur directement depuis votre téléphone. Ouvrez-le depuis l'écran des hôtes avec <strong>Fichiers</strong> dans le menu d'un hôte.</p>
            <h3>Navigation</h3>
            <p>Appuyez sur un dossier pour l'ouvrir. Utilisez la flèche de retour ou appuyez sur un segment de la barre de chemin pour remonter dans l'arborescence. Un appui sur un fichier ouvre ce que vous pouvez en faire : télécharger, ouvrir dans l'éditeur, renommer, supprimer.</p>
            <p>Le chemin peut aussi s'écrire : le crayon au bout de la barre le transforme en champ de saisie. Un <code>~</code> en tête est votre dossier personnel, un nom seul part du dossier courant et <code>..</code> remonte d'un niveau, comme dans un shell. Si ce que vous avez écrit n'est pas un dossier, rien ne bouge et la raison est affichée.</p>
            <p>Les liens symboliques sont affichés avec un petit badge en forme de chaîne. Appuyer sur un lien symbolique navigue vers sa cible : s'il pointe vers un répertoire, vous y entrez ; s'il pointe vers un fichier, il se comporte comme un fichier normal.</p>
            <h3>Envoyer des fichiers</h3>
            <p>Appuyez sur le bouton d'<strong>envoi</strong> (↑) pour sélectionner un ou plusieurs fichiers depuis le stockage de votre téléphone. L'envoi commence immédiatement et la progression est affichée en haut de l'écran.</p>
            <h3>Télécharger des fichiers et des dossiers</h3>
            <p>Appuyez sur l'icône de <strong>téléchargement</strong> à droite de la ligne d'un fichier pour le télécharger immédiatement. Pour télécharger un dossier entier, appuyez sur l'icône de <strong>téléchargement</strong> à côté — SSHBorg télécharge toute l'arborescence et la sauvegarde dans le dossier <strong>Téléchargements</strong> de votre téléphone.</p>
            <p>Si un fichier existe déjà à la destination, une boîte de dialogue vous demandera si vous souhaitez <strong>écraser</strong>, <strong>ignorer</strong> le fichier ou <strong>annuler</strong> tout le transfert.</p>
            <div class="callout callout-info">
                <div class="callout-label">// NOTE SUR LES LIENS SYMBOLIQUES</div>
                Lors du téléchargement d'un dossier, les liens symboliques pointant vers des répertoires sont ignorés — seuls les fichiers normaux (y compris les liens vers des fichiers) sont téléchargés. Cela évite les téléchargements récursifs non souhaités.
            </div>
            <h3>Sélection multiple et opérations groupées</h3>
            <p>Appuyez sur <strong>Sélectionner des éléments</strong> dans la barre d'outils pour activer le mode de sélection, puis cochez les éléments voulus. La barre d'outils affiche les actions disponibles :</p>
            <ul>
                <li><strong>Télécharger</strong> — télécharge tous les fichiers et dossiers sélectionnés en une seule fois, avec une boîte de dialogue de progression et la possibilité d'annuler.</li>
                <li><strong>Supprimer</strong> — supprime tous les éléments sélectionnés. La suppression d'un dossier non vide efface tout son contenu de manière récursive. <em>Cette action est irréversible.</em></li>
            </ul>
            <h3>Déplacer des fichiers sur le serveur</h3>
            <p>Choisissez <strong>Couper</strong> dans le menu d'un fichier ou d'un dossier — ou plusieurs à la fois avec <strong>Sélectionner des éléments</strong> — puis ouvrez le dossier de destination et appuyez sur <strong>Coller</strong> dans la barre apparue au-dessus de la liste. Le déplacement est fait par le serveur : rien n'est téléchargé ni envoyé, donc un fichier de n'importe quelle taille se déplace instantanément.</p>
            <p>Si ce nom est déjà pris dans la destination, SSHBorg demande avant de toucher à quoi que ce soit. Un fichier peut être remplacé ou conservé à côté de l'existant ; deux dossiers de même nom ne peuvent que coexister, car aucun serveur SFTP ne sait fusionner des dossiers — <code>mv</code> refuse également. Le déplacement entre deux disques différents du serveur est aussi refusé : un déplacement est un renommage, et un renommage ne traverse pas les systèmes de fichiers. Il faudrait une copie, que SSHBorg ne fait pas encore.</p>
            <h3>Modifier les fichiers</h3>
            <p>Appuyez sur un fichier pour ouvrir son menu et choisissez <strong>Ouvrir dans l'éditeur</strong> pour le modifier directement sur le serveur. Rien n'est conservé sur le téléphone : le fichier est lu en mémoire, modifié, puis réécrit sur le serveur.</p>
            <p>Le fichier repart tel qu'il est arrivé. Son encodage est détecté et réutilisé à l'enregistrement, les fins de ligne LF ou CRLF sont préservées, un fichier qui se terminait sans retour à la ligne le reste, et les droits ne changent pas. Si l'encodage a été mal lu, touchez-le dans la barre en bas de l'éditeur et choisissez-en un autre — la liste ne propose que des encodages capables de reproduire exactement les octets de ce fichier : un mauvais choix peut s'afficher de travers, il ne peut pas abîmer le fichier.</p>
            <p>L'enregistrement écrit un fichier temporaire à côté de l'original puis le renomme à sa place, de sorte qu'une connexion perdue en cours de route ne laisse jamais un fichier à moitié écrit sur le serveur.</p>
            <p>Les fichiers s'ouvrent jusqu'à 4 Mo, quelle que soit leur longueur : seules les lignes à l'écran sont dessinées, donc un fichier de plusieurs mégaoctets défile comme un court. Au-delà, la réponse est le terminal, avec <code>nano</code> ou <code>vi</code>, qui n'a aucune limite.</p>
            <p>Les fichiers de configuration sont colorés — commentaires, chaînes, nombres, clés, en-têtes de section, variables de shell et balises XML — d'après le nom du fichier ou, lorsque le nom ne dit rien, d'après la forme du contenu : scripts shell, directives à la manière de nginx et sshd, INI, YAML, JSON et XML. Le texte libre, les notes et les journaux restent volontairement sans couleur, où elle ne serait que du bruit. La coloration n'est qu'apparence et ne change jamais un octet.</p>
            <h3>Éditeur hexadécimal</h3>
            <p>Un fichier qui n'est pas du texte s'ouvre dans l'éditeur hexadécimal : les décalages à gauche, les octets au milieu, les caractères imprimables à droite, et un pavé pour les chiffres hexadécimaux. Touchez un octet et tapez deux chiffres pour le remplacer. Les valeurs changent, jamais la longueur : chaque position du fichier reste où elle était. <strong>Ouvrir en hexadécimal</strong> dans le menu d'un fichier ouvre ainsi n'importe quel fichier, et un fichier texte pris pour un binaire — avec un octet NUL égaré — peut tout de même être ouvert comme texte depuis la même boîte de dialogue.</p>
            <div class="callout callout-ios">
                <div class="callout-label">// iOS</div>
                <ul>
                    <li><strong>Envoi</strong> — ouvrez le menu <strong>Actions</strong> (⋯) et choisissez <em>Envoyer…</em> ; les fichiers se choisissent avec le navigateur Fichiers du système.</li>
                    <li><strong>Où vont les téléchargements</strong> — dans le dossier propre à SSHBorg, que l'app Fichiers affiche sous <em>Sur mon iPhone → SSHBorg</em> (<em>Sur mon iPad</em> sur un iPad). Un téléchargement n'écrase jamais rien : si le nom est déjà pris, le nouveau fichier reçoit un nom numéroté.</li>
                    <li><strong>Dossiers</strong> — appuyez longuement sur un fichier ou un dossier pour ouvrir son menu : <em>Télécharger</em>, <em>Renommer</em>, <em>Supprimer</em>.</li>
                    <li><strong>Sélection multiple</strong> — choisissez <em>Sélectionner des éléments</em> dans le menu Actions, puis cochez les éléments. Un appui long ouvre plutôt le menu de l'élément.</li>
                    <li><strong>Conflits à l'envoi</strong> — la boîte de dialogue propose <em>Écraser</em>, <em>Conserver les deux</em> (le fichier envoyé reçoit un nouveau nom) ou <em>Annuler</em>.</li>
                    <li><strong>Édition</strong> — l'éditeur et l'éditeur hexadécimal sont là aussi : le menu d'un fichier, par appui long, propose <em>Ouvrir dans l'éditeur</em> et <em>Ouvrir en hexadécimal</em>. Pendant le chargement, le fichier passe par le dossier temporaire de l'app et en est retiré dès qu'il est lu.</li>
                    <li><strong>Enregistrement</strong> — le fichier est écrit directement par-dessus l'original, et non dans un fichier temporaire à côté qui serait ensuite renommé à sa place : une connexion perdue au milieu d'un enregistrement peut donc le laisser à moitié écrit.</li>
                </ul>
            </div>`,

  doc_ssh_keys: `
            <h2>// CLÉS SSH</h2>
            <p>L'authentification par clé est plus sécurisée que les mots de passe et ne nécessite rien à mémoriser ni à saisir après la configuration.</p>
            <h3>Générer une clé</h3>
            <p>Appuyez sur l'icône de <strong>clé</strong> en haut de l'écran des hôtes pour ouvrir <strong>Clés SSH</strong>, puis générez une nouvelle clé. SSHBorg prend en charge :</p>
            <ul>
                <li><strong>Ed25519</strong> — recommandé. Rapide, compact et sécurisé.</li>
                <li><strong>ECDSA (P-256 / P-384)</strong> — bonne compatibilité avec les anciens serveurs.</li>
                <li><strong>RSA (2048 / 4096 bits)</strong> — compatibilité maximale, mais plus lent.</li>
            </ul>
            <p>Donnez à la clé un nom significatif (ex. <em>mon-vps</em> ou <em>serveur-travail</em>) pour la retrouver facilement.</p>
            <div class="callout callout-warn">
                <div class="callout-label">// NOTE DE SÉCURITÉ</div>
                SSHBorg n'autorise intentionnellement pas l'export des clés privées. La clé ne quitte jamais l'appareil. Si vous avez besoin de la même clé sur un autre appareil, générez-en une nouvelle là-bas et autorisez-la séparément sur vos serveurs — c'est l'approche la plus sûre.
            </div>
            <h3>Autoriser la clé sur le serveur</h3>
            <p>Après avoir généré une clé, appuyez dessus pour voir la <strong>clé publique</strong>. Copiez-la et collez-la dans le fichier <code>~/.ssh/authorized_keys</code> du serveur pour l'utilisateur souhaité.</p>
            <ol class="steps">
                <li>Sur votre téléphone, ouvrez SSHBorg → Clés SSH (l'icône de clé dans l'écran des hôtes) → appuyez sur la clé → copiez la clé publique.</li>
                <li>Connectez-vous à votre serveur (avec un mot de passe ou une autre clé déjà disponible).</li>
                <li>Ajoutez la clé publique au fichier des clés autorisées :
                    <pre><code>mkdir -p ~/.ssh
chmod 700 ~/.ssh
echo "ssh-ed25519 AAAA...votreclé..." >> ~/.ssh/authorized_keys
chmod 600 ~/.ssh/authorized_keys</code></pre>
                </li>
                <li>Essayez de vous connecter avec SSHBorg — il devrait se connecter sans demander de mot de passe.</li>
            </ol>
            <div class="callout callout-info">
                <div class="callout-label">// PRÉREQUIS SERVEUR</div>
                Assurez-vous que votre serveur a <code>PubkeyAuthentication yes</code> dans <code>/etc/ssh/sshd_config</code>. C'est la valeur par défaut sur la plupart des distributions, mais certaines images renforcées le désactivent.
            </div>
            <h3>Chiffrer les clés et mots de passe enregistrés</h3>
            <p>Activez <strong>Paramètres → Sécurité → Chiffrer les données sensibles</strong> pour stocker les clés privées et les mots de passe des hôtes chiffrés avec une clé conservée dans le matériel sécurisé de l'appareil — l'Android Keystore, ou le Trousseau sur iOS. L'option reste désactivée tant que vous ne l'activez pas ; le conseil de sécurité affiché au premier lancement la signale.</p>
            <p>Les données chiffrées sont liées à l'appareil et à cette installation de l'app : après désinstallation, les clés enregistrées ne peuvent pas être récupérées, et il faudrait en générer de nouvelles et les autoriser à nouveau sur vos serveurs. Avec un verrouillage de l'app, c'est fortement recommandé si vous gardez des identifiants sensibles sur votre téléphone.</p>
            <p>Une clé protégée par une phrase secrète la demande une seule fois, à l'import, puis elle est conservée déverrouillée : la phrase elle-même n'est jamais écrite sur l'appareil. Une phrase secrète est le plus souvent réutilisée ailleurs, alors qu'une clé privée ne vaut que pour elle-même — et une clé conservée à côté de sa propre phrase n'en serait de toute façon pas protégée. Ici, ce qui la protège, c'est le stockage privé de l'app, <strong>Chiffrer les données sensibles</strong> et le verrou de l'app. Une clé importée par une version antérieure est restée chiffrée et ne peut pas s'authentifier : la liste les signale, et il faut les réimporter.</p>
            <p>Deux formats chiffrés que l'app ne sait pas ouvrir : le conteneur OpenSSL (<code>BEGIN ENCRYPTED PRIVATE KEY</code>) et le <code>.ppk</code> de PuTTY. L'import le dit, plutôt que de prendre la clé à moitié. Déchiffrez-la avec l'outil qui l'a créée et réimportez-la — sur une copie, jamais sur votre seul fichier :</p>
            <pre><code>ssh-keygen -p -N "" -f id_ed25519_copy
openssl pkcs8 -in key.pem -out key_plain.pem</code></pre>
            <p>PuTTYgen convertit un <code>.ppk</code> via <em>Conversions → Export OpenSSH key</em>.</p>
            <div class="callout callout-ios">
                <div class="callout-label">// iOS</div>
                Sur iOS, c'est identique : la phrase secrète est demandée une fois, à l'import, la clé est conservée déverrouillée et la phrase n'est écrite nulle part. iOS refuse un format de plus qu'Android : outre le conteneur OpenSSL et le <code>.ppk</code> de PuTTY, aussi l'ancien chiffrement PEM (<code>Proc-Type: 4,ENCRYPTED</code>), celui que <code>ssh-keygen -m PEM</code> écrit quand on lui donne une phrase secrète. Déchiffrez une telle clé et réimportez-la.
            </div>`,

  doc_suggestions: `
            <h2>// SUGGESTIONS DE COMMANDES</h2>
            <p>SSHBorg affiche une barre de suggestions au-dessus du clavier pendant que vous tapez dans le terminal. Les suggestions proviennent de l'historique du shell de l'utilisateur avec lequel vous êtes connecté.</p>
            <h3>Fonctionnement</h3>
            <p>Lors de l'ouverture d'une session terminal, SSHBorg lit le fichier d'historique du shell sur le serveur distant. Il vérifie les emplacements suivants dans l'ordre :</p>
            <ol>
                <li><code>~/.bash_history</code> — par défaut pour les shells Bash</li>
                <li><code>~/.zsh_history</code> — par défaut pour Zsh (aussi vérifié comme <code>$HISTFILE</code> si défini)</li>
                <li><code>~/.local/share/fish/fish_history</code> — pour les utilisateurs de Fish shell</li>
            </ol>
            <p>Le premier fichier existant et lisible est utilisé. Pendant la saisie, les commandes sont filtrées en temps réel et affichées sous forme de puces dans la barre de suggestions. Appuyez sur une puce pour insérer la commande.</p>
            <h3>Résolution de problèmes</h3>
            <p><strong>Aucune suggestion n'apparaît</strong></p>
            <ul>
                <li>Le fichier d'historique n'existe peut-être pas encore (première connexion ou shell non configuré pour sauvegarder l'historique).</li>
                <li>Assurez-vous que votre shell est configuré pour enregistrer l'historique. Pour Bash, ajoutez à <code>~/.bashrc</code> :
                    <pre><code>HISTFILE=~/.bash_history
HISTSIZE=10000
HISTFILESIZE=20000</code></pre>
                </li>
                <li>Pour Zsh, ajoutez à <code>~/.zshrc</code> :
                    <pre><code>HISTFILE=~/.zsh_history
HISTSIZE=10000
SAVEHIST=10000
setopt APPEND_HISTORY SHARE_HISTORY</code></pre>
                </li>
            </ul>
            <p><strong>Les suggestions appartiennent au mauvais utilisateur</strong></p>
            <div class="callout callout-warn">
                <div class="callout-label">// LIMITATION CONNUE</div>
                Si vous vous connectez en tant qu'un utilisateur puis exécutez <code>sudo su - root</code> (ou changez d'utilisateur avec <code>su</code>), la barre de suggestions affiche toujours l'historique de l'<em>utilisateur de connexion d'origine</em>, pas de <code>root</code>. Cela s'explique par le fait que SSHBorg lit le fichier d'historique avant le démarrage du shell, en utilisant les identifiants de connexion.
                <br><br>
                Pour obtenir les suggestions de l'historique root, ajoutez une entrée d'hôte séparée dans SSHBorg configurée pour se connecter directement en tant que <code>root</code> (si votre serveur le permet).
            </div>`,

  doc_terminal: `
            <h2>// GESTES DU TERMINAL</h2>
            <p>Le terminal répond à quelques gestes tactiles en plus de la frappe :</p>
            <ul>
                <li><strong>Faire défiler l'historique</strong> — glissez vers le haut ou le bas pour parcourir le tampon de défilement du terminal.</li>
                <li><strong>Zoom</strong> — pincez pour augmenter ou réduire la taille du texte.</li>
                <li><strong>Copier du texte</strong> — appuyez longuement n'importe où sur le terminal pour entrer en mode sélection. Faites glisser les poignées pour ajuster la zone sélectionnée, puis appuyez sur <em>Copier la sélection</em> pour le texte surligné, ou <em>Tout copier</em> pour toute la sortie. Appuyez en dehors pour annuler. Sur iOS, un appui long sélectionne le mot sous le doigt et ouvre le menu système avec <em>Copier</em>, <em>Coller</em> et <em>Tout sélectionner</em> ; faites glisser une extrémité de la sélection pour l'étendre.</li>
                <li><strong>Coller</strong> — utilisez le bouton <em>Coller</em> dans la barre de touches supplémentaires (visible lorsque le clavier est ouvert).</li>
            </ul>
            <p><strong>L'hôte peut copier pour vous, si vous l'y autorisez.</strong> Un programme sur le serveur — tmux, vim, un script — peut placer du texte directement dans le presse-papiers de l'appareil en envoyant <code>OSC 52</code>. C'est désactivé pour chaque hôte et s'active un hôte à la fois : <strong>éditeur d'hôte → Écrire dans le presse-papiers</strong>. Par hôte, parce que ce que cela accorde est une confiance en une machine et non un confort : tout ce qui peut écrire dans le terminal peut s'en servir, y compris une ligne d'un journal que vous suivez. Quand cela arrive, l'application le dit, et le message porte un <em>Désactiver</em> pour cet hôte. Le sens inverse — un serveur qui <em>demande</em> qu'on lui donne le presse-papiers, ce que <code>OSC 52</code> permet aussi — n'est pas implémenté et ne le sera pas.</p>
            <p><strong>La barre de titre.</strong> Trois secondes après l'ouverture de la session, la barre du haut se retire et le texte occupe toute la hauteur de l'écran. Un appui n'importe où la ramène pour trois secondes, et elle ne s'en va pas tant qu'un doigt reste posé dessus : vous avez le temps d'atteindre ses boutons. Si vous préférez l'avoir toujours sous les yeux, désactivez <em>Masquer automatiquement la barre de titre</em> dans <strong>Réglages &rarr; Terminal</strong>. Sur un téléviseur, elle ne se masque jamais : il n'y aurait rien à toucher pour la faire revenir.</p>

            <p><strong>Applications plein écran.</strong> Les programmes qui occupent tout l'écran — tmux, vim, nano, less — n'ont pas d'historique propre : pendant leur exécution, la vue reste sur l'écran actif au lieu de glisser dans la sortie du shell située en dessous.</p>
            <p>Pour faire défiler à l'intérieur, c'est à l'application de s'en charger. Dans tmux, ajoutez <code>set -g mouse on</code> à <code>~/.tmux.conf</code> : un glissement parcourt alors l'historique du panneau situé sous votre doigt. Il en va de même pour tout programme acceptant la souris, comme vim avec <code>set mouse=a</code>. Avec <code>screen</code>, vérifiez que <code>altscreen on</code> figure dans <code>~/.screenrc</code> — sur beaucoup de systèmes il est désactivé par défaut, et screen dessine alors par-dessus l'historique normal.</p>
            <p><strong>La souris fonctionne aussi.</strong> Une souris en USB ou Bluetooth est transmise au programme sur le serveur — boutons gauche, milieu et droit, glisser et la molette — dès que ce programme la demande. Rien ne change au toucher : un doigt reste un doigt.</p>
            <p><strong>Et le toucher peut cliquer.</strong> Tant qu’un programme demande la souris, un toucher simple peut lui arriver comme un clic au lieu d’ouvrir le clavier. C’est désactivé tant que vous ne le demandez pas : <strong>Paramètres &rarr; Terminal &rarr; Clics de souris au toucher</strong> décide de l’état au démarrage d’une session, et une touche de la barre de touches l’active et le désactive pour la session en cours. Pendant ce temps, une touche clavier apparaît à gauche de la barre : elle ouvre le clavier et ramène aussi la barre de titre.</p>`,

  doc_terminal_settings: `
            <h2>// RÉGLAGES DU TERMINAL</h2>
            <p>Dans <strong>Réglages → Terminal</strong>, vous pouvez adapter le terminal à vos besoins :</p>
            <ul>
                <li><strong>Couleurs du terminal</strong> — le schéma <em>sombre</em> classique (blanc sur noir), un schéma <em>clair</em> (noir sur blanc) plus lisible en plein jour, ou <em>suivre le thème de l'appli</em>, qui change automatiquement avec le thème de l'appli. Le changement s'applique immédiatement, y compris aux sessions déjà ouvertes.</li>
                <li><strong>Garder l'écran allumé</strong> — empêche l'écran de s'éteindre tant qu'un terminal est ouvert. Pratique pour surveiller des logs ou des commandes longues. Désactivé par défaut.</li>
                <li><strong>Masquer automatiquement la barre de titre</strong> &mdash; la barre escamotable décrite plus haut. Activé par défaut ; désactivé, la barre reste toujours visible.</li>
                <li><strong>Masquer la barre d'état</strong> &mdash; dans le terminal, masque aussi l'horloge et les notifications du système, pour quelques lignes de plus. Balayez depuis le bord supérieur pour la revoir un instant. Désactivé par défaut ; Android uniquement.</li>
                <li><strong>Taille de police par défaut</strong> — la taille du texte au démarrage des nouvelles sessions ; le zoom par pincement reste disponible dans chaque session.</li>
                <li><strong>Scrollback</strong>, <strong>défilement inversé</strong> et <strong>suggestions de commandes</strong> — contrôlent la quantité d'historique conservée, le sens du défilement et la barre de suggestions décrite plus haut.</li>
                <li><strong>Action du double appui</strong> — en option, un double appui sur le terminal envoie <em>Tab</em> (autocomplétion) ou <em>Tab</em> deux fois (liste tous les candidats). Désactivé par défaut. Sur iOS, tant que l'option est désactivée, un double appui sélectionne un mot.</li>
            </ul>
            <p><strong>Un jeu de couleurs sur le serveur peut les fixer.</strong> <code>OSC 4</code>, <code>10</code> et <code>11</code> — la palette et les deux couleurs par défaut — valent tant que dure la session, et un changement de thème de l’appli n’y touche pas. En mosh elles n’arrivent jamais : mosh envoie l’écran, pas les couleurs du terminal.</p>`,

  doc_extra_keys: `
            <h2>// TOUCHES SUPPLÉMENTAIRES</h2>
            <p>Lorsque le clavier virtuel est ouvert, une rangée de boutons de raccourci apparaît au-dessus. Faites défiler la barre latéralement pour atteindre toutes les touches.</p>
            <h3>Touches de modification</h3>
            <p><strong>Ctrl</strong> et <strong>Alt</strong> sont des bascules persistantes — touchez-en une, puis touchez une touche lettre pour envoyer la combinaison. Elles se réinitialisent automatiquement après la prochaine frappe.</p>
            <ul>
                <li><strong>Ctrl+C</strong> — interrompt le processus en cours.</li>
                <li><strong>Ctrl+D</strong> — envoie EOF / ferme le shell.</li>
                <li><strong>Ctrl+Z</strong> — suspend le processus.</li>
                <li><strong>Ctrl+L</strong> — efface l'écran.</li>
            </ul>
            <h3>Mode texte</h3>
            <p>L'icône de vérification orthographique bascule le clavier entre le <em>mode terminal</em> et le <em>mode texte</em>. En mode terminal (par défaut) la correction automatique et les suggestions de mots sont désactivées — idéal pour les commandes et les chemins de fichiers. En mode texte le clavier se comporte comme un champ de texte normal, avec les suggestions et la correction automatique activées. Utile pour taper du langage naturel via SSH, par exemple avec Claude Code ou d'autres outils interactifs.</p>
            <p>Sur Android, le mode texte est aussi ce qui permet la saisie vocale. La touche microphone du clavier a besoin d'un vrai champ de texte où écrire : en mode terminal la dictée ne produit rien — passez en mode texte avant de dicter.</p>
            <h3>Navigation et édition</h3>
            <ul>
                <li><strong>ESC</strong> — touche Échap.</li>
                <li><strong>Tab</strong> — auto-complétion du shell.</li>
                <li><strong>↑ ↓ ← →</strong> — touches fléchées du curseur.</li>
                <li><strong>Home / End</strong> — aller au début ou à la fin de la ligne.</li>
                <li><strong>PgUp / PgDn</strong> — page précédente / page suivante.</li>
                <li><strong>Del</strong> — suppression avant (caractère à droite du curseur).</li>
                <li><strong>Coller</strong> — coller le presse-papiers dans le terminal.</li>
            </ul>
            <h3>Touches de fonction</h3>
            <p>Faites défiler la barre vers la droite pour atteindre les touches <strong>F1 à F12</strong>.</p>
            <h3>Dispositions et barres personnalisées</h3>
            <p>La barre existe en plusieurs dispositions. Touchez la touche <strong>⇄</strong> de la barre pour changer : les touches laissent place à la liste des barres disponibles, touchez-en une et c'est fait — le choix est mémorisé. Vous pouvez aussi choisir et gérer les barres dans <strong>Paramètres → Terminal → Barre de touches → Personnaliser</strong>.</p>
            <ul>
                <li><strong>Standard</strong> — la rangée unique classique, qui défile.</li>
                <li><strong>Naturelle</strong> — une rangée ordonnée par fréquence d'usage, avec <code>/ - | ~</code> et les flèches dans l'ordre du clavier (← ↑ ↓ →).</li>
                <li><strong>Naturelle ×2</strong> — deux rangées qui remplissent la largeur : <code>ESC / - Home ↑ End PgUp</code> au-dessus de <code>Tab Ctrl Alt ← ↓ → PgDn</code>.</li>
                <li><strong>Naturelle ×3</strong> — la même chose plus une troisième rangée avec les touches de fonction.</li>
                <li><strong>Minimale</strong> — seulement ESC, Tab, Ctrl et les flèches, pour les écrans étroits.</li>
            </ul>
            <p>Pour créer la vôtre, dupliquez un préréglage (menu <strong>⋮</strong> à côté, ou un appui long sur iOS) ou créez une nouvelle barre. L'éditeur montre la barre exactement telle qu'elle apparaîtra : touchez une touche pour la sélectionner, puis utilisez les boutons en dessous pour la déplacer à gauche ou à droite, vers une autre rangée, la changer, ajouter une touche après elle ou la retirer. Chaque rangée peut <em>défiler</em> (les touches gardent leur largeur naturelle) ou <em>remplir</em> la largeur de l'écran (jusqu'à environ neuf touches par rangée sur un téléphone). Jusqu'à trois rangées ; la taille des touches est réglable.</p>
            <p>En plus des touches habituelles, une barre personnalisée peut contenir des <strong>touches texte</strong> : n'importe quel texte, envoyé tel quel — un simple <code>|</code>, un préfixe <code>sudo </code> ou une commande entière. Utilisez <code>\\n</code> pour Entrée, <code>\\t</code> pour Tab et <code>\\e</code> pour Échap ; ainsi <code>ls -la\\n</code> devient une macro en une touche. Deux autres touches d'action existent : <strong>épingler</strong> garde la barre visible clavier fermé, <strong>clavier</strong> affiche ou masque le clavier.</p>
            <p>Les barres personnalisées font partie de la sauvegarde des paramètres. Sur Android TV, tout fonctionne à la télécommande : les touches et boutons de l'éditeur sont accessibles au D-pad.</p>`,

  doc_agent_forwarding: `
            <h2>// TRANSFERT D'AGENT</h2>
            <p>Le transfert d'agent SSH permet d'utiliser les clés stockées dans SSHBorg pour authentifier des connexions supplémentaires effectuées <em>depuis</em> le serveur distant — par exemple pour <code>git clone</code> d'un dépôt privé, ou pour rebondir vers une deuxième machine.</p>
            <h3>Activer le transfert dans SSHBorg</h3>
            <p>Lors de l'ajout ou de la modification d'un hôte, activez le commutateur <strong>Transfert d'agent</strong>. SSHBorg agira comme agent SSH pour cette session.</p>
            <h3>Configuration côté serveur</h3>
            <p>Le serveur doit autoriser le transfert d'agent. Vérifiez <code>/etc/ssh/sshd_config</code> :</p>
            <pre><code>AllowAgentForwarding yes</code></pre>
            <p>C'est la valeur par défaut sur la plupart des systèmes. Après modification, redémarrez le démon SSH :</p>
            <pre><code>sudo systemctl restart sshd</code></pre>
            <h3>Configuration client par hôte (optionnel)</h3>
            <p>Si vous vous connectez aussi à ce serveur depuis un ordinateur portable ou de bureau, vous pouvez configurer le transfert de façon permanente dans votre <code>~/.ssh/config</code> local :</p>
            <pre><code>Host myserver
    HostName 203.0.113.42
    User ubuntu
    ForwardAgent yes</code></pre>
            <div class="callout callout-warn">
                <div class="callout-label">// NOTE DE SÉCURITÉ</div>
                Le transfert d'agent donne au serveur distant un accès temporaire à votre socket d'agent SSH. Un utilisateur root (ou un processus compromis) sur ce serveur pourrait utiliser vos clés pour se connecter ailleurs pendant que votre session est active. N'activez le transfert que sur les serveurs de confiance.
            </div>`,

  doc_encryption: `
            <h2>// CHIFFREMENT DE LA CONNEXION</h2>
            <p>Il n'y a rien à régler ici : toute connexion est chiffrée, et les deux bouts conviennent du comment à l'instant où ils se rencontrent. Cette section est là pour quand vous voulez savoir ce dont ils ont convenu — et pourquoi c'est l'ordre dans lequel ils le demandent qui en décide.</p>
            <p>Chaque côté envoie les algorithmes qu'il accepte, dans l'ordre de sa préférence, et le serveur retient le premier nom de la liste du client qu'il connaît lui aussi. L'ordre du client est donc celui que vous obtenez : SSHBorg demande le plus fort d'abord, et on ne descend vers plus ancien que lorsqu'un serveur n'a rien de mieux à proposer.</p>
            <h3>Ce que SSHBorg demande</h3>
            <ul>
                <li><strong>Échange de clés</strong>, dont dérivent les clés qui chiffrent tout le reste : d'abord <code>mlkem768x25519-sha256</code>, puis <code>sntrup761x25519-sha512</code> (aussi sous son ancien nom <code>@openssh.com</code>), puis <code>curve25519-sha256</code> pour un serveur qui n'a ni l'un ni l'autre.</li>
                <li><strong>Clé de l'hôte</strong>, par laquelle le serveur prouve qu'il est bien lui : d'abord Ed25519, puis ECDSA, puis RSA signée avec SHA-2. RSA signée avec SHA-1 (<code>ssh-rsa</code>) n'est jamais proposée.</li>
                <li><strong>Chiffrement</strong> du trafic lui-même : d'abord <code>aes256-gcm@openssh.com</code>, puis <code>aes128-gcm@openssh.com</code>, puis les chiffrements AES-CTR.</li>
                <li><strong>Intégrité</strong> : GCM authentifie ce qu'il chiffre, donc avec l'un ou l'autre des chiffrements GCM il n'y a aucun MAC séparé à négocier. Avec AES-CTR c'est HMAC-SHA2, appliqué au paquet déjà chiffré.</li>
            </ul>
            <p>Ces noms viennent de la bibliothèque SSH sur laquelle l'app est bâtie, une mise à jour de celle-ci peut donc les déplacer. Ce sur quoi une connexion précise s'est arrêtée ne se devine jamais :</p>
            <div class="callout callout-info">
                <div class="callout-label">// OÙ REGARDER</div>
                Dans le terminal, le bouton <strong>&#8942;</strong> de la barre de titre ouvre <strong>Connexion</strong> : l'échange de clés, la clé de l'hôte, le chiffrement et l'intégrité de cette session, chacun avec le nom qui est réellement passé sur le câble. La ligne de l'échange de clés dit aussi s'il était <em>post-quantique</em> ou <em>classique</em>, et <strong>Copier</strong> met le tout dans le presse-papiers — le moyen le plus rapide de répondre à « qu'est-ce qui a été négocié ? » dans un rapport de bug.
            </div>
            <h3>Échange de clés post-quantique</h3>
            <p>Les deux premiers noms ci-dessus sont hybrides : un échange classique X25519 et un échange post-quantique — ML-KEM-768, ou Streamlined NTRU Prime — menés côte à côte, les clés de session étant dérivées des deux. Qui veut ces clés doit casser les deux : l'hybride n'est donc jamais plus faible que l'échange classique qu'il remplace.</p>
            <p>La raison de le vouloir maintenant, et non le jour où les ordinateurs quantiques existeront, c'est que le trafic peut être enregistré aujourd'hui et déchiffré plus tard. Une session capturée ce matin et conservée sur un disque livrera tout ce qu'elle contient le jour où X25519 tombera. La clé de l'hôte est un autre cas : une signature n'a qu'à tenir le temps de la poignée de main, et aucune machine future ne peut rétroactivement avoir été le serveur auquel vous vous êtes connecté l'an dernier. Cette asymétrie explique pourquoi l'échange de clés est hybride alors que la clé de l'hôte reste classique — un choix, pas un oubli.</p>
            <h3>Quels serveurs le font</h3>
            <p>OpenSSH <strong>9.0</strong> et suivants proposent <code>sntrup761x25519-sha512</code>, et par défaut depuis cette version. OpenSSH <strong>9.9</strong> et suivants ajoutent <code>mlkem768x25519-sha256</code>, devenu le premier choix d'OpenSSH lui-même en <strong>10.0</strong>. Rien à activer : un serveur qui en possède un s'en servira.</p>
            <p>Et il n'y a rien à faire non plus sur un serveur qui n'a ni l'un ni l'autre. Il conviendra de <code>curve25519-sha256</code>, l'échange qu'il utilisait déjà — cette connexion n'est pas plus faible qu'hier, elle n'est simplement pas couverte contre une machine qui n'existe pas encore.</p>
            <p>Pour voir ce qu'un serveur propose réellement, lancez dessus, en root, <code>sshd -T | grep -i kexalgorithms</code>. <code>ssh -Q kex</code> énumère autre chose : tout ce que cette compilation d'OpenSSH sait faire, proposé ou non.</p>
            <div class="callout callout-warn">
                <div class="callout-label">// SSHD_CONFIG</div>
                Si <code>KexAlgorithms</code> est fixé explicitement dans <code>sshd_config</code> — par un guide de durcissement, un modèle de conformité ou un outil de gestion de configuration —, le serveur propose cette liste et rien d'autre. Une liste écrite avant que ces algorithmes n'existent les désactive sur un serveur assez récent pour les avoir, et le numéro de version ne le montrera pas.
            </div>`,

  doc_legacy_ciphers: `
            <h2>// CHIFFREMENTS LEGACY</h2>
            <p>Certains serveurs anciens — équipements réseau, appareils embarqués ou systèmes avec des versions obsolètes d'OpenSSH — ne supportent que des algorithmes de chiffrement que les clients SSH modernes n'annoncent plus par défaut.</p>
            <p>En activant le commutateur <strong>Autoriser les chiffrements legacy</strong> dans les paramètres de l'hôte, SSHBorg ajoute les algorithmes suivants à la liste de négociation :</p>
            <h3>Algorithmes ajoutés</h3>
            <ul>
                <li><strong>Chiffrements :</strong> <code>aes128-cbc</code>, <code>aes192-cbc</code>, <code>aes256-cbc</code>, <code>3des-cbc</code></li>
                <li><strong>Échange de clés :</strong> <code>diffie-hellman-group14-sha1</code>, <code>diffie-hellman-group-exchange-sha1</code>, <code>diffie-hellman-group1-sha1</code></li>
                <li><strong>Type de clé hôte :</strong> <code>ssh-dss</code> (DSA 1024-bit)</li>
            </ul>
            <p>Les algorithmes ajoutés vont en fin de liste, et le serveur retient le premier nom de la liste de SSHBorg qu'il prend en charge lui aussi (voir <a href="#encryption">Chiffrement de la connexion</a>) : activer cette option n'affaiblit donc pas les connexions aux serveurs modernes, et l'on ne descend vers les algorithmes legacy que lorsqu'un serveur n'a rien de mieux à proposer.</p>
            <div class="callout callout-ios">
                <div class="callout-label">// iOS</div>
                Sur iOS, les clés d'hôte <code>ssh-dss</code> ne sont pas disponibles : la bibliothèque SSH avec laquelle l'app est compilée n'inclut plus DSA, donc un serveur dont la seule clé d'hôte est DSA reste inaccessible depuis un iPhone ou un iPad, même avec cette option activée.
            </div>
            <div class="callout callout-warn">
                <div class="callout-label">// NOTE DE SÉCURITÉ</div>
                Les algorithmes de cette liste sont considérés comme cryptographiquement faibles. N'activez cette option que pour les serveurs que vous ne pouvez pas mettre à jour.
            </div>`,

  doc_connection_drops: `
            <h2>// COUPURES DE CONNEXION ET MULTIPLEXEURS</h2>
            <p>SSH est une connexion TCP active entre votre téléphone et le serveur. Si la connexion est interrompue — même une seconde — la session et tout ce qui s'y exécutait est perdu.</p>
            <h3>Pourquoi les connexions se coupent sur mobile</h3>
            <p>Les réseaux mobiles sont particulièrement sujets aux coupures de connexion pour plusieurs raisons :</p>
            <ul>
                <li><strong>Changements d'adresse IP</strong> — en voyage ou lors d'un changement d'antenne, votre opérateur peut vous attribuer une nouvelle IP publique. Comme les connexions TCP sont liées à l'adresse IP, la session SSH existante devient immédiatement invalide.</li>
                <li><strong>Basculement Wi-Fi ↔ données mobiles</strong> — passer d'un réseau Wi-Fi aux données mobiles (ou inversement) change votre IP et rompt toute connexion TCP ouverte.</li>
                <li><strong>Délais d'inactivité</strong> — les opérateurs et routeurs NAT ferment souvent les connexions inactives après quelques minutes. Les sessions actives mais silencieuses (surveillance de logs, attente de saisie) sont vulnérables.</li>
                <li><strong>Perte de signal</strong> — tunnels, parkings souterrains ou simplement un signal faible peuvent brièvement interrompre le réseau, ce qui suffit à tuer une session.</li>
                <li><strong>Limites d'arrière-plan d'Android</strong> — tant qu'une session est ouverte, SSHBorg maintient un service de premier plan, avec sa propre notification, de sorte qu'Android n'arrête plus les sessions au bout d'un temps donné : une session laissée ouverte continue de travailler pendant que vous utilisez d'autres apps. Peuvent encore y mettre fin le téléphone qui récupère de la mémoire ou l'économie de batterie que certains fabricants appliquent aux apps en arrière-plan — si vos sessions s'arrêtent d'elles-mêmes, la première chose à essayer est d'exclure SSHBorg de l'optimisation de la batterie. En rouvrant l'app, vous pouvez vous reconnecter.</li>
                <li><strong>iOS suspend les apps en arrière-plan</strong> — environ trente secondes après que SSHBorg a quitté l'écran, iOS la suspend et ses connexions tombent. À votre retour, SSHBorg se reconnecte d'elle-même (en ne demandant le mot de passe que s'il n'est pas enregistré) et marque l'endroit dans la sortie : c'est un nouveau shell, et ce qui tournait dans l'ancien est perdu. Sur iOS, un multiplexeur est le seul moyen de laisser un travail tourner pendant que vous utilisez une autre app.</li>
            </ul>
            <div class="callout callout-warn">
                <div class="callout-label">// IMPORTANT</div>
                Si vous exécutez une longue commande (une compilation, une sauvegarde, une migration de base de données) directement dans le terminal SSH et que la connexion se coupe, la commande est immédiatement interrompue. Tout travail partiel peut se retrouver dans un état incohérent.
            </div>
            <h3>La solution : tmux ou screen</h3>
            <p>Un multiplexeur de terminal exécute une session persistante <em>sur le serveur</em>, complètement indépendante de votre connexion SSH. Si la connexion se coupe, la session et tout ce qu'elle exécute continue. À la reconnexion, vous vous réattachez et trouvez tout exactement comme vous l'avez laissé.</p>
            <p>C'est l'habitude la plus utile pour quiconque gère des serveurs depuis un téléphone.</p>
            <h3>Démarrage rapide avec tmux</h3>
            <p><code>tmux</code> est disponible sur la plupart des distributions Linux modernes et est le choix recommandé.</p>
            <pre><code># Démarrer une nouvelle session nommée
tmux new -s work

# Se détacher de la session (la laisser tourner)
Ctrl+B, puis D

# Lister les sessions en cours
tmux ls

# Se rattacher à une session
tmux attach -t work

# Se rattacher à la session la plus récente
tmux attach</code></pre>
            <h3>Démarrage rapide avec screen</h3>
            <p><code>screen</code> est plus ancien mais disponible sur pratiquement tout système Unix, y compris les images serveur minimales où tmux peut ne pas être installé.</p>
            <pre><code># Démarrer une nouvelle session nommée
screen -S work

# Se détacher de la session
Ctrl+A, puis D

# Lister les sessions en cours
screen -ls

# Se rattacher à une session
screen -r work</code></pre>
            <h3>Flux de travail recommandé sur mobile</h3>
            <ol class="steps">
                <li>Connectez-vous au serveur avec SSHBorg.</li>
                <li>Démarrez ou rattachez-vous immédiatement à une session tmux/screen : <code>tmux attach || tmux new -s main</code></li>
                <li>Exécutez vos commandes dans le multiplexeur.</li>
                <li>Si la connexion se coupe, reconnectez-vous — votre session est toujours là.</li>
            </ol>
            <div class="callout callout-info">
                <div class="callout-label">// ASTUCE</div>
                Vous pouvez ajouter <code>tmux attach || tmux new -s main</code> à votre <code>~/.bashrc</code> ou <code>~/.zshrc</code> sur le serveur pour qu'une session multiplexeur démarre automatiquement à chaque connexion via SSHBorg.
            </div>`,

  doc_mosh: `
            <h2>// MOSH (EXPÉRIMENTAL)</h2>
            <p>Mosh est une seconde façon de transporter le terminal. Au lieu d'envoyer la sortie du serveur par la connexion SSH, il garde le terminal <em>sur le serveur</em> et envoie au téléphone une image de ce à quoi l'écran ressemble, en UDP. Comme plus rien n'est lié à une connexion TCP, la session survit à ce qui normalement y met fin : un changement d'IP, le passage du Wi-Fi aux données mobiles, un tunnel, un téléphone qui a dormi dans une poche. Vous revenez, et la session est simplement là.</p>
            <p>Il y a une limite à connaître avant de compter dessus : une session reste sur la famille d’adresses où elle est née. <code>mosh-server</code> écoute sur la seule adresse par laquelle la connexion SSH est arrivée ; une session faite en IPv6 ne peut donc pas vous suivre sur un réseau sans IPv6, et l’inverse est tout aussi vrai sur un réseau mobile qui n’a que de l’IPv6. Le réglage <strong>IPv4 / IPv6</strong> de la fiche de l’hôte est là pour cela : choisissez la famille que vos réseaux ont en commun et la session pourra passer de l’un à l’autre.</p>
            <p>SSHBorg ne remplace pas SSH par mosh. SSH vous connecte toujours, démarre le serveur mosh et <strong>reste ouvert</strong> : c'est ce qui laisse fonctionner SFTP, la redirection de ports, la redirection d'agent et les suggestions de commandes sur le même hôte pendant que le terminal passe par UDP.</p>
            <p>Cette moitié reste toutefois du SSH ordinaire : elle ne survit pas à ce que mosh survit. Un changement de réseau emporte la connexion SSH, et le SFTP, une redirection de ports ou les suggestions de commandes sur cet hôte cessent de fonctionner jusqu’à ce que vous le rouvriez. Le terminal, lui, continue.</p>
            <h3>Ce qu'il faut sur le serveur</h3>
            <ul>
                <li><strong>mosh installé</strong> — le programme <code>mosh-server</code> doit être présent sur le serveur. Sur la plupart des distributions, le paquet s'appelle <code>mosh</code>.</li>
                <li><strong>Une locale UTF-8</strong> — mosh refuse de démarrer sans elle, car il doit interpréter lui-même le contenu du terminal.</li>
                <li><strong>UDP entrant, ports 60001–60999</strong> — le serveur doit y être joignable depuis votre téléphone. C'est l'exigence que les réseaux d'hôtels, de campus et d'entreprises ont tendance à bloquer.</li>
            </ul>
            <h3>Comment l'activer</h3>
            <p>Ouvrez la fiche de l'hôte et activez <strong>Mosh</strong> : il se trouve avec les interrupteurs de connexion, juste au-dessus de ses trois réglages. C'est par hôte et désactivé par défaut : pour les hôtes que vous laissez tels quels, rien ne change. C'est marqué expérimental parce que c'est récent, pas parce que ce serait inachevé.</p>
            <div class="callout callout-warn">
                <div class="callout-label">// BATTERIE</div>
                Une session mosh envoie un petit paquet environ toutes les trois secondes tant que le serveur répond, et c'est précisément ce qui lui permet de remarquer tout de suite un changement de réseau. Cela fait plus de radio qu'une session SSH ordinaire, et sur un téléphone cela coûte de la batterie. Quand le contact manque, ces paquets s'espacent d'eux-mêmes : une coupure ne coûte donc pas ce que coûte une conversation. Pour les hôtes où vous n'en avez pas besoin, laissez-la désactivée.
            </div>
            <h3>Combien de temps une session survit sans contact</h3>
            <p>Une session mosh ne meurt pas quand le téléphone perd le réseau : elle reste où elle est, sur le serveur, et reprend dès que le téléphone revient. Combien de temps elle attend, c'est à vous de le fixer, dans <strong>Paramètres → Délai d'expiration de la session mosh</strong> : d'une heure, la valeur par défaut, jusqu'à un jour.</p>
            <p>Le chiffre est celui du <strong>serveur</strong> : le temps pendant lequel <code>mosh-server</code> garde la session, et le shell qui s'y trouve, après avoir cessé d'entendre ce téléphone. L'application abandonne cinq minutes plus tôt, car attendre plus longtemps que le serveur revient à espérer une session déjà terminée.</p>
            <p>Le prix d'une longue durée n'est pas la batterie mais le serveur : une session que vous oubliez maintient un <code>mosh-server</code> et son shell, avec ce qui y tournait, pendant tout ce temps. Une heure est le choix prudent ; augmentez-le si vous voulez fermer le téléphone le soir et retrouver la session le matin, en sachant que c'est ce que vous acceptez.</p>
            <p>Tant que le contact manque, les paquets de présence s'espacent d'eux-mêmes — de trois secondes jusqu'à un par minute, à mesure que le silence dure — pour qu'une session autorisée à durer des heures ne coûte pas des heures de radio. Dès que vous tapez quelque chose, ils reprennent aussitôt : le retour n'attend pas le ralentissement.</p>
            <h3>Ce qui change dans le terminal</h3>
            <p><strong>L'historique est partiel, et c'est à cause de mosh.</strong> En SSH, tout ce que le serveur a affiché passe par votre téléphone : on peut donc tout conserver. En mosh, seul l'écran circule, et une ligne n'atteint l'historique que si l'autre bout exprime le changement comme un <em>défilement</em>, ce qu'il sait faire jusqu'à un écran entier d'un coup. Une commande à la fois, c'est exactement ce qui se passe et l'historique se remplit comme on l'attend. Plus vite que cela, et c'est l'écran redessiné qui arrive : le journal d'une compilation, un <code>cat</code> d'un fichier long, un listing long ne laissent rien du tout. Les lignes intermédiaires n'ont jamais atteint le téléphone : aucune application ne peut aller les rechercher. Le geste de défilement n'est pas en cause ; il y a simplement moins au-dessus de l'écran qu'en SSH.</p>
            <p>Pour un historique sur lequel compter en mosh, lancez <strong>tmux</strong> sur le serveur et défilez dans son mode copie : il garde les lignes là où elles sont affichées.</p>
            <p><strong>On ne tape pas plus vite.</strong> Mosh est réputé pour son écho local instantané, que SSHBorg ne fait pas encore : une frappe va toujours jusqu'au serveur et revient. Mesuré sur un téléphone sur le même réseau, taper en mosh va à peu près aussi vite qu'en SSH. Ce que l'on gagne, c'est que la session ne meurt pas.</p>
                        <p><strong>Un programme en plein écran laisse son écran derrière lui.</strong> En SSH, quitter <code>htop</code> ou un éditeur restitue d’un coup ce qui se trouvait dessous : c’est l’écran alternatif du terminal, et mosh ne le transporte pas. En mosh le terminal vit sur le serveur, donc ce que le programme a peint est toujours là quand il se termine, couleurs comprises. <code>clear</code> remet les choses en place.</p>
            <h3>Mosh à travers un bastion</h3>
            <p>Mosh ne peut pas être encapsulé. Un saut est un canal à l'intérieur d'une connexion SSH, et mosh n'a pas de canaux : il transporte l'écran d'un terminal sur UDP et rien d'autre. Un hôte que l'on n'atteint qu'à travers un bastion n'est donc pas joignable en mosh — et pas seulement ici : le client mosh d'origine n'y arrive pas non plus, parce que l'UDP doit circuler directement entre le téléphone et la cible, alors qu'un bastion relaie du TCP.</p>
            <p>SSHBorg renverse donc le montage, ce que recommande d'ailleurs la documentation de mosh : <strong>mosh jusqu'au bastion</strong>, puis une seule commande <code>ssh</code> vers l'intérieur. Le terminal vit alors sur une machine dont le réseau ne change jamais, et votre passage du Wi-Fi au mobile ne touche que le tronçon que mosh protège.</p>
            <p>Il faut deux fiches d'hôte et aucun réglage nouveau :</p>
            <ol class="steps">
                <li>Sur la <strong>fiche du bastion</strong>, activez Mosh.</li>
                <li>Sur la <strong>fiche de la cible</strong>, choisissez ce bastion comme premier saut de la chaîne, exactement comme pour n'importe quelle chaîne.</li>
            </ol>
            <p>L'interrupteur du bastion décide de tout. Le Mosh de la cible reste éteint et indisponible — un hôte avec une chaîne ne peut pas avoir son propre mosh — et la section des hôtes de saut dit ce qui va se passer à la place. À la connexion, le terminal atteint le bastion en mosh et SSHBorg y écrit la ligne <code>ssh</code> : vous voyez la commande à l'écran, comme si vous l'aviez tapée.</p>
            <p>Tout le reste découle du fait que le saut vers l'intérieur est exécuté par le bastion et non par le téléphone :</p>
            <ul>
                <li><strong>Les réglages mosh qui comptent sont ceux du bastion</strong> — sa famille d'adresses, ses ports UDP, sa commande <code>mosh-server</code>. Ceux de la cible ne sont jamais lus, puisqu'aucun serveur mosh n'y est lancé.</li>
                <li><strong>Les mots de passe sont demandés dans le terminal.</strong> On ne peut pas remettre à l'ssh du bastion un mot de passe que SSHBorg détient : il le demande donc lui-même et vous répondez à l'écran. Cela veut dire aussi qu'un saut au-delà du bastion n'a besoin de rien d'enregistré : le sélecteur indique avec quoi chaque hôte se connecte, et un saut sans rien d'enregistré peut quand même y être choisi. Le mot de passe du bastion, lui, est utilisé normalement : ce saut-là, c'est le téléphone qui le compose.</li>
                <li><strong>La clé d'hôte de la cible est vérifiée par le bastion</strong>, contre son <code>known_hosts</code> et non contre celle que SSHBorg avait épinglée. La première fois, sa question apparaît dans le terminal et vous y répondez.</li>
                <li><strong>Le SFTP ne change pas.</strong> L'onglet des fichiers ouvre sa propre session SSH à travers toute la chaîne, exactement comme avant, parce que celle-là peut être encapsulée.</li>
                <li><strong>Les redirections de ports partent du bastion.</strong> Une règle qui nomme une machine l'atteint comme toujours ; une règle qui dit <code>localhost</code> désigne maintenant le bastion, et non l'hôte derrière lui.</li>
            </ul>
            <p>Si mosh ne peut pas démarrer sur le bastion, le choix habituel apparaît — continuer en SSH ou quitter — et en continuant, la chaîne est parcourue de la même façon, simplement sans la protection de mosh.</p>
            <div class="callout callout-info">
                <div class="callout-label">// ASTUCE</div>
                Vous voulez le même bastion des deux façons ? Dupliquez sa fiche et laissez Mosh désactivé sur la copie : une chaîne qui part de la copie est encapsulée comme avant, une chaîne qui part de l'original est parcourue depuis lui en mosh.
            </div>
            <h3>Quand il ne peut pas démarrer</h3>
            <p>SSHBorg ne se replie jamais en silence. Si le serveur mosh ne peut pas démarrer, ou si rien ne revient en UDP, il vous dit lequel des deux cas s'est produit et propose deux choix : continuer en SSH — la connexion est déjà faite, cela ne coûte donc rien — ou quitter. Trois des quatre causes possibles sont sur le serveur, et le message nomme celle que vous avez.</p>
            <div class="callout callout-info">
                <div class="callout-label">// ASTUCE</div>
                Mosh ne remplace pas tmux. Il garde une session en vie à travers les changements de réseau ; tmux garde votre <em>travail</em> en vie à travers tout le reste, y compris la fermeture de l'application ou le redémarrage du téléphone. Les deux ensemble forment l'arrangement le plus solide : mosh pour atteindre le serveur, et tout ce qui est long à l'intérieur de tmux.
            </div>`,

  doc_jump_hosts: `
            <h2>// JUMP HOSTS</h2>
            <p>Un jump host (aussi appelé hôte bastion) est un serveur intermédiaire par lequel vous devez passer pour atteindre un serveur cible non directement accessible depuis internet. SSHBorg prend en charge nativement les chaînes de sauts simples et multi-sauts.</p>
            <h3>Configurer un jump host dans SSHBorg</h3>
            <ol class="steps">
                <li>Ajoutez le serveur bastion comme hôte normal dans SSHBorg (ex. <em>bastion</em>).</li>
                <li>Ajoutez le serveur cible comme autre hôte.</li>
                <li>Dans les paramètres de l'hôte cible, définissez <strong>Jump host</strong> sur le bastion créé.</li>
                <li>Activez <strong>Transfert d'agent</strong> sur l'entrée du bastion — cela permet à votre clé d'être transférée via le bastion pour s'authentifier sur la cible.</li>
            </ol>
            <div class="callout callout-info">
                <div class="callout-label">// FONCTIONNEMENT</div>
                SSHBorg établit d'abord une connexion SSH au bastion, puis ouvre un canal TCP transféré via celui-ci vers le serveur cible. La clé privée ne quitte jamais le téléphone — le bastion ne fait que relayer le flux chiffré.
            </div>
            <h3>Chaînes multi-sauts</h3>
            <p>Si vous devez passer par plusieurs serveurs intermédiaires (ex. internet → bastion → dmz → cible), créez une entrée pour chaque saut et chaînez-les :</p>
            <ul>
                <li><strong>bastion</strong> — pas de jump host, transfert d'agent actif</li>
                <li><strong>dmz</strong> — jump host = bastion, transfert d'agent actif</li>
                <li><strong>target</strong> — jump host = dmz</li>
            </ul>
            <div class="callout callout-warn">
                <div class="callout-label">// IMPORTANT</div>
                Le transfert d'agent doit être activé sur <em>chaque saut intermédiaire</em>, pas seulement le premier. Sans cela, la chaîne d'authentification se rompt et la connexion au serveur final échoue avec une erreur « permission denied ».
            </div>
            <h3>Configuration manuelle équivalente (pour référence)</h3>
            <p>La configuration équivalente dans un <code>~/.ssh/config</code> sur ordinateur ressemble à ceci :</p>
            <pre><code>Host bastion
    HostName bastion.example.com
    User admin
    ForwardAgent yes

Host target
    HostName 10.0.1.50
    User ubuntu
    ProxyJump bastion
    ForwardAgent yes</code></pre>
            <p>Avec cette configuration, <code>ssh target</code> sur votre ordinateur passe de façon transparente par le bastion.</p>
            <h3>Exigences du pare-feu</h3>
            <ul>
                <li>Votre téléphone doit pouvoir atteindre le bastion sur son port SSH (généralement 22).</li>
                <li>Le bastion doit pouvoir atteindre la cible sur son port SSH.</li>
                <li>La cible n'a <em>pas</em> besoin d'être accessible directement depuis votre téléphone.</li>
            </ul>`,

  doc_sessions: `
            <h2>// SESSIONS MULTIPLES</h2>
            <p>SSHBorg vous permet de garder plusieurs sessions de terminal SSH et de gestionnaire de fichiers SFTP ouvertes en même temps, même vers des serveurs différents.</p>
            <ul>
                <li>Appuyez sur un hôte pour ouvrir un terminal, ou choisissez <strong>Fichiers</strong> dans son menu pour ouvrir le gestionnaire de fichiers. Si l'hôte a déjà des sessions ouvertes, le même menu en ouvre d'autres.</li>
                <li>Basculez entre les sessions ouvertes avec les onglets sous le terminal ; un hôte avec plusieurs sessions ouvre un sélecteur numéroté.</li>
                <li>Les sessions restent actives en arrière-plan tant que la connexion réseau tient — sur iOS pendant peu de temps seulement, voir <a href="#connection-drops">Coupures de connexion</a>.</li>
                <li>La liste des hôtes affiche un petit badge à côté de chaque hôte avec le nombre de sessions SSH et SFTP actives, pour voir d'un coup d'œil ce qui est ouvert.</li>
            </ul>
            <div class="callout callout-info">
                <div class="callout-label">// ASTUCE</div>
                Les commandes longues (compilations, sauvegardes, suivi de logs) continuent de s'exécuter même quand vous basculez vers une autre session. Utilisez un multiplexeur de terminal comme <code>tmux</code> ou <code>screen</code> côté serveur si vous souhaitez qu'elles survivent même à une coupure de connexion SSH.
            </div>`,

  doc_security: `
            <h2>// SÉCURITÉ DE L'APP</h2>
            <h3>Verrouillage de l'app</h3>
            <p>Choisissez comment l'app est protégée dans <strong>Paramètres → Sécurité → Verrouillage de l'app</strong> : <strong>Aucun</strong> (par défaut), <strong>Biométrie uniquement</strong> (empreinte digitale ou reconnaissance faciale), <strong>Verrouillage de l'appareil</strong> (le code PIN, le schéma ou le mot de passe de l'appareil, en plus de la biométrie) ou un <strong>PIN ou une phrase secrète</strong> intégrés. Quand un verrouillage est actif, SSHBorg exige une authentification avant d'afficher des hôtes, des identifiants ou des données de session. Si l'authentification est refusée, ou si vous l'annulez, l'app reste sur son propre écran de verrouillage avec un bouton pour réessayer : elle ne se ferme pas, les sessions ouvertes sont donc toujours là au déverrouillage.</p>
            <p>Le <strong>PIN ou la phrase secrète</strong> intégrés fonctionnent sur tout appareil, même sans matériel biométrique ni verrouillage d'écran système — c'est donc le bon choix sur une Android TV. Les modifier ou les supprimer demande d'abord le code actuel. Il n'y a aucun moyen de le récupérer en cas d'oubli : vous devriez effacer les données de l'app ou la réinstaller, alors gardez une sauvegarde de vos hôtes.</p>
            <p>Vous pouvez définir un délai d'inactivité — après ce délai en arrière-plan, l'app se verrouille automatiquement.</p>
            <div class="callout callout-ios">
                <div class="callout-label">// iOS</div>
                Le verrouillage propose <strong>Aucun</strong>, <strong>Biométrie uniquement</strong> (Face ID ou Touch ID) et <strong>Verrouillage de l'appareil</strong> (le code de l'appareil ou la biométrie). Il n'y a pas de PIN ni de phrase secrète intégrés.
            </div>
            <h3>Protection des captures d'écran</h3>
            <p>Par défaut, SSHBorg bloque les captures d'écran et l'enregistrement d'écran pour empêcher le contenu sensible du terminal de fuiter via l'écran des apps récentes ou des outils de capture.</p>
            <p>Si vous devez prendre une capture (ex. pour partager une sortie terminal), vous pouvez désactiver temporairement la protection dans <strong>Paramètres → Sécurité → Autoriser les captures</strong>.</p>
            <div class="callout callout-ios">
                <div class="callout-label">// iOS</div>
                iOS ne permet pas à une app de bloquer les captures ou l'enregistrement d'écran, ce réglage n'existe donc pas. Avec un verrouillage activé, SSHBorg masque son contenu dès qu'elle quitte l'écran, afin que les hôtes et les terminaux n'apparaissent pas dans le sélecteur d'apps.
            </div>
            <h3>Stockage des identifiants</h3>
            <p>Avec <strong>Chiffrer les données sensibles</strong> activé (voir <a href="#ssh-keys">Clés SSH</a>), les mots de passe et les clés privées sont stockés chiffrés avec une clé conservée dans l'<strong>Android Keystore</strong> — matériel sur Android 10+ — ou, sur iOS, dans le <strong>Trousseau</strong>, limitée à cet appareil. Les identifiants ne sont jamais écrits sur un stockage externe ni transmis nulle part.</p>
            <div class="callout callout-warn">
                <div class="callout-label">// NOTE SUR LES SAUVEGARDES</div>
                Comme la clé de chiffrement ne quitte jamais le matériel sécurisé de l'appareil, les clés <strong>ne peuvent pas être restaurées</strong> depuis une sauvegarde cloud ou de l'appareil et ne seront pas transférées automatiquement vers un nouveau téléphone. Avant de changer d'appareil, assurez-vous d'autoriser une nouvelle clé générée sur le nouvel appareil sur tous vos serveurs.
            </div>
            <h3>La configuration la plus sûre</h3>
            <p>Chaque élément ci-dessus est utile en soi. Ensemble, ils constituent le maximum que l'app puisse offrir, et cela prend deux minutes :</p>
            <ol>
                <li>Activez <strong>Réglages → Sécurité → Chiffrer les données sensibles</strong>.</li>
                <li>Mettez le verrou de l'app sur <strong>Biométrie seule</strong> — ou sur <strong>Code ou phrase secrète</strong> si vous préférez ne pas dépendre de la biométrie du téléphone.</li>
                <li>Mettez le délai de verrouillage sur <strong>Immédiatement</strong>, au plus <strong>30 secondes</strong>.</li>
                <li>Générez une nouvelle clé dans l'app, avec un nom qui dise de quel appareil il s'agit.</li>
                <li>Autorisez cette clé sur vos serveurs et utilisez-la à la place du mot de passe.</li>
            </ol>
            <p>Une clé générée sur le téléphone n'a jamais existé ailleurs : pas de copie plus ancienne qui aurait pu fuiter, rien à nettoyer sur une autre machine. Une clé par appareil signifie aussi qu'un téléphone perdu coûte une ligne dans <code>authorized_keys</code> — vous la retirez et vos autres appareils continuent de fonctionner, et c'est pourquoi le nom mérite d'être bien choisi.</p>
            <p>Ce que rien de tout cela ne peut faire : si le téléphone lui-même est compromis, cette clé l'est avec lui, quoi qu'il la protège sur le disque. Une phrase secrète ne la sauverait pas non plus — ce qui peut lire le stockage de l'app peut aussi lire ce que vous tapez. C'est pourquoi SSHBorg demande la phrase secrète d'une clé une seule fois, à l'import, et conserve la clé déverrouillée plutôt que la phrase (voir <a href="#ssh-keys">Clés SSH</a>).</p>`,

  doc_android_tv: `
            <h2>// ANDROID TV</h2>
            <p>SSHBorg fonctionne sur Android TV et Google TV. Il s'utilise avec le pavé directionnel de la télécommande, mais comme c'est une app très axée sur le texte, un clavier physique change tout.</p>
            <h3>Naviguer avec la télécommande</h3>
            <ul>
                <li><strong>Flèches du D-pad</strong> — déplacent le focus entre les lignes et les contrôles.</li>
                <li><strong>OK (centre)</strong> — l'action principale : se connecter à un hôte, ouvrir un dossier, télécharger un fichier, déployer un groupe. Dans le terminal, il ouvre le clavier à l'écran.</li>
                <li><strong>Retour</strong> — remonter d'un niveau ou quitter l'écran.</li>
            </ul>
            <h3>Ouvrir le menu d'une ligne</h3>
            <p>Pour renommer, supprimer, modifier, dupliquer ou télécharger depuis une ligne, ouvrez son menu : appuyez sur la <strong>touche Menu (options)</strong> de la télécommande sur la ligne sélectionnée, ou <strong>maintenez OK</strong> (appui long). OK seul exécute l'action principale, pas le menu.</p>
            <h3>Saisie : utilisez un clavier physique</h3>
            <p>Un <strong>clavier physique — USB ou Bluetooth</strong> (Android TV prend en charge les deux) est fortement recommandé, et pratiquement indispensable pour le terminal. Avec lui, les champs de texte et le shell fonctionnent normalement.</p>
            <p>Sans clavier, le clavier à l'écran gère tout de même les saisies courtes : sélectionnez un champ, appuyez sur OK pour l'ouvrir, tapez, puis appuyez sur <strong>OK / Valider</strong> du clavier pour confirmer — sur l'invite de mot de passe, cela connecte directement. Saisir des commandes shell avec le clavier à l'écran reste toutefois peu pratique. Dans le terminal, ce clavier s'ouvre avec OK et se referme avec Retour.</p>
            <h3>Verrouiller l'app sur un téléviseur</h3>
            <p>Un téléviseur n'a généralement ni lecteur d'empreinte ni verrouillage d'écran : protégez l'app avec le verrouillage intégré par <strong>code PIN ou phrase secrète</strong> (Paramètres → Sécurité) — il fonctionne entièrement à la télécommande ou au clavier. Voir <a href="#security">Sécurité de l'app</a>.</p>`,

  doc_licenses: `
            <h2>// LICENCES OPEN SOURCE</h2>
            <p>SSHBorg est un logiciel libre, publié sous <strong>GNU General Public License v3</strong>. Son code source est sur GitHub, pour l'application Android comme pour celle d'iOS. Il utilise les bibliothèques suivantes, chacune sous sa propre licence :</p>
            <ul>
                <li><a href="https://github.com/mwiede/jsch" target="_blank" rel="noopener"><strong>mwiede/JSch</strong></a> — le protocole SSH sur Android — licence de type BSD</li>
                <li><a href="https://www.bouncycastle.org" target="_blank" rel="noopener"><strong>Bouncy Castle</strong></a> — la cryptographie sur Android — licence de type MIT</li>
                <li><a href="https://github.com/Rosemoe/sora-editor" target="_blank" rel="noopener"><strong>sora-editor</strong></a> — le composant d'édition de texte utilisé pour modifier les fichiers sur le serveur, sur Android — GNU LGPL v2.1</li>
                <li><a href="https://libssh2.org" target="_blank" rel="noopener"><strong>libssh2</strong></a> — le protocole SSH sur iOS — licence BSD</li>
            </ul>
            <p>Aucune ne se connecte à quoi que ce soit d'elle-même : les seules adresses contactées par SSHBorg sont les serveurs que vous lui indiquez, et sshborg.com lorsque vous touchez un lien. Il n'y a aucune bibliothèque d'analyse, aucune régie publicitaire et aucun traceur.</p>`,

  doc_backup: `
            <h2>// SAUVEGARDE DE LA CONFIGURATION</h2>
            <p>SSHBorg peut exporter et importer les configurations des hôtes et les réglages de l'application sous forme de fichier JSON. Cela permet de transférer la liste des serveurs vers un autre appareil ou de conserver une sauvegarde portable de sa configuration.</p>
            <div class="callout callout-warn">
                <div class="callout-label">// IMPORTANT</div>
                La sauvegarde inclut les configurations des hôtes et les réglages de l'application (terminal, apparence, comportement). <strong>Les mots de passe et les clés SSH ne sont jamais exportés</strong> — le contenu de la clé doit être reconfiguré sur un nouvel appareil. La sauvegarde enregistre toutefois le <em>nom</em> de la clé utilisée par chaque hôte : si vous recréez une clé du même nom avant l'importation, ses hôtes y sont automatiquement reliés. Le verrouillage de l'application ne voyage pas non plus : le code PIN ou la phrase secrète et le réglage biométrique se reconfigurent sur le nouvel appareil.
            </div>
            <h3>Exporter</h3>
            <p>Allez dans <strong>Paramètres → Sauvegarde → Exporter la sauvegarde</strong>. Choisissez où enregistrer le fichier via le sélecteur de fichiers système. Le fichier s'appelle <code>sshborg_backup.json</code> (<code>sshborg-backup-</code><em>date</em><code>.json</code> sur iOS) par défaut.</p>
            <h3>Importer</h3>
            <p>Allez dans <strong>Paramètres → Sauvegarde → Importer la sauvegarde</strong>. Sélectionnez le fichier <code>.json</code> précédemment exporté (ou créé manuellement). SSHBorg le fusionnera avec la liste des hôtes existants :</p>
            <ul>
                <li>Les hôtes dont le <strong>nom</strong> correspond à une entrée existante sont <strong>mis à jour</strong>.</li>
                <li>Les hôtes avec un nouveau nom sont <strong>ajoutés</strong>.</li>
                <li>Les hôtes absents du fichier restent <strong>inchangés</strong>.</li>
                <li>Un hôte mis à jour conserve son mot de passe, sa clé et sa clé d'hôte acceptée — la sauvegarde ne les contient jamais.</li>
                <li>Un hôte sans clé est relié à une clé dont le nom correspond au <code>keyLabel</code> exporté, s'il en existe une ; sinon le champ est ignoré.</li>
                <li>Un hôte mis à jour conserve les données d'usage déjà présentes sur cet appareil — dernière connexion, compteur et position manuelle ; le fichier ne comble que ce qui manque.</li>
</ul>
            <h3>Format JSON</h3>
            <p>Le fichier exporté est un objet JSON standard. Vous pouvez également le créer manuellement pour importer en masse une liste de serveurs depuis une autre source.</p>
            <pre><code>{
  "version": 11,
  "exported_at": "2026-05-14T10:00:00Z",
  "groups": [
    { "name": "Production", "color": -1754827, "position": 0 }
  ],
  "hosts": [
    {
      "label":           "Mon VPS",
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
      "keyLabel":         "Clé de mon VPS",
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
            <p>L'objet <code>settings</code> (facultatif) contient les réglages de l'application et est écrit automatiquement à l'exportation ; vous pouvez l'omettre en créant le fichier à la main.</p>
            <h3>Référence des champs</h3>
            <ul>
                <li><code>label</code> — nom affiché dans SSHBorg. Utilisé comme clé unique pour la fusion lors de l'import. <strong>Obligatoire.</strong></li>
                <li><code>hostname</code> — adresse ou IP du serveur (IPv4 ou IPv6). <strong>Obligatoire.</strong></li>
                <li><code>port</code> — port SSH. Par défaut : <code>22</code>.</li>
                <li><code>username</code> — utilisateur de connexion. <strong>Obligatoire.</strong></li>
                <li><code>agentForwarding</code> — <code>true</code> pour activer le transfert de l'agent SSH. Par défaut : <code>false</code>.</li>
                <li><code>jumpMode</code> — <code>"simple"</code> (utilise le texte de <code>jumpHosts</code>) ou <code>"host_list"</code> (utilise les ID internes SSHBorg). Utilisez <code>"simple"</code> lors d'une création manuelle.</li>
                <li><code>jumpHosts</code> — jump hosts séparés par des virgules au format <code>[utilisateur@]hôte[:port]</code>. Utilisé uniquement quand <code>jumpMode</code> est <code>"simple"</code>.</li>
                <li><code>portForwardings</code> — règles de redirection séparées par des sauts de ligne en syntaxe SSH, <code>-L</code> (par défaut) ou <code>-R</code>, ex. <code>"8080:localhost:8080\\n-R 9000:localhost:3000"</code>.</li>
                <li><code>sftpStartMode</code> — répertoire de départ SFTP : <code>"last"</code> (mémoriser le dernier visité), <code>"fixed"</code> (toujours utiliser <code>sftpStartDir</code>), <code>"home"</code> (dossier personnel du serveur). Par défaut : <code>"last"</code>.</li>
                <li><code>sftpStartDir</code> — chemin à utiliser quand <code>sftpStartMode</code> est <code>"fixed"</code>.</li>
                <li><code>sftpShowHidden</code> — <code>true</code> pour afficher les fichiers cachés (dotfiles, noms commençant par ".") dans l'explorateur SFTP de cet hôte. Par défaut <code>false</code>.</li>
                <li><code>allowLegacyCiphers</code> — <code>true</code> pour activer les algorithmes hérités décrits plus haut. Par défaut : <code>false</code>.</li>
                <li><code>mosh</code> — <code>true</code> pour faire passer le terminal de cet hôte par mosh. Nécessite <code>mosh-server</code> sur le serveur. Par défaut : <code>false</code>.</li>
                <li><code>moshFamily</code> — sur quelle famille d'adresses la session est établie : <code>"auto"</code>, <code>"ipv4"</code> ou <code>"ipv6"</code>. Une session reste sur la famille où elle est née ; c'est donc ce champ qui lui permet de vous suivre d'un réseau à l'autre. Par défaut : <code>"auto"</code>.</li>
                <li><code>moshPorts</code> — les ports UDP parmi lesquels <code>mosh-server</code> peut choisir, sous la forme <code>60001-60999</code> ou un port unique. Omis, mosh utilise sa propre plage de mille.</li>
                <li><code>moshCommand</code> — ce qu'il faut lancer sur le serveur quand <code>mosh-server</code> n'est pas ce qu'un shell non interactif trouve dans son PATH.</li>
                <li><code>clipboardWrite</code> — <code>true</code> pour autoriser les programmes de cet hôte à placer du texte dans le presse-papiers de l'appareil, via <code>OSC 52</code>. Désactivé pour tout hôte qui ne le dit pas, y compris ceux d'une sauvegarde écrite avant l'existence de ce champ : cela accorde quelque chose à une machine, donc un silence ne peut vouloir dire que non.</li>
                <li><code>keyLabel</code> — nom de la clé SSH utilisée par cet hôte. À l'import, si une clé de ce nom existe, l'hôte y est relié ; sinon le champ est ignoré. La clé elle-même n'est jamais incluse dans la sauvegarde.</li>
                <li><code>group</code> — nom du groupe auquel appartient l'hôte. Les groupes figurent dans le tableau <code>groups</code> au niveau racine, avec <code>name</code> et <code>color</code> (ARGB en entier 32 bits signé). Si un hôte référence un groupe absent du tableau, celui-ci est créé automatiquement avec une couleur par défaut — vous pouvez donc omettre le tableau en écrivant le fichier à la main.</li>
                <li><code>color</code> — couleur facultative de l'hôte (ARGB en entier 32 bits signé). Elle prime sur la couleur du groupe.</li>
                            <li><code>position</code> — place de l'hôte dans l'ordre manuel, comptée à l'intérieur de sa propre section (le bloc sans groupe, ou un groupe). Sans valeur, l'hôte est ajouté à la fin. Les groupes ont leur propre <code>position</code> dans le tableau <code>groups</code>.</li>
                <li><code>lastConnected</code> — date de la dernière connexion, en millisecondes depuis l'époque Unix. Alimente l'ordre « utilisés récemment ».</li>
                <li><code>connectCount</code> — nombre de sessions de terminal ouvertes vers cet hôte. Alimente l'ordre « les plus utilisés ».</li>
            </ul>
            <div class="callout callout-info">
                <div class="callout-label">// CHAMPS OPTIONNELS</div>
                Tous les champs sauf <code>label</code>, <code>hostname</code> et <code>username</code> sont optionnels. Les champs omis prennent leur valeur par défaut.
            </div>`,

  // ── changelog.html ─────────────────────────────────────────────────────────
  nav_changelog:               'Journal des versions',
  page_title_changelog:        'SSHBorg – Journal des versions',
  meta_description_changelog:  'Historique des versions de SSHBorg pour {PLATFORM} : ce qui a changé dans chacune.',
  changelog_subtitle:          'Toutes les versions publiées, de la plus récente.',
};
