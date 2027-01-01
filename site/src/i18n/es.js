'use strict';
module.exports = {
  page_title:        'SSHBorg – Cliente SSH y SFTP para Android e iOS',
  meta_description:  'SSHBorg es un potente cliente SSH y SFTP para Android, iPhone y iPad. Gestiona tus servidores de forma segura desde tu teléfono con autenticación por clave, almacenamiento cifrado y bloqueo biométrico.',

  nav_features:  'Funciones',
  nav_security:  'Seguridad',
  nav_guide:     'Guía de usuario',
  nav_support:   'Incidencias',
  nav_privacy:   'Privacidad',
  nav_tip:       'Apoya el proyecto',
  nav_contact:   'Contacto',

  hero_sub: 'Un potente cliente SSH &amp; SFTP para Android e iOS.<br>Gestiona tus servidores de forma segura, directamente desde tu teléfono.',

  badge_no_ads:      'Sin publicidad',
  badge_no_tracking: 'Sin seguimiento',
  badge_no_cloud:    'Sin nube',
  badge_free:        'Gratis',
  badge_android:     'Android 9+',
  badge_ios: 'iOS 16+',

  cta_download:   'DESCARGAR',
  cta_play:       'Google Play',
  cta_appgallery: 'AppGallery',
  cta_fdroid:     'F-Droid',
  cta_appstore: 'App Store',

  features_title: '// FUNCIONES',

  feat_terminal_title: 'TERMINAL SSH COMPLETO',
  feat_terminal_desc:  'Terminal interactivo con emulación VT100/xterm, soporte UTF-8 completo y múltiples sesiones simultáneas.',
  feat_mosh_title:     'SESIONES MOSH',
  feat_mosh_desc:      'Lleva el terminal de un host por mosh: la sesión sobrevive a un cambio de IP, al salto del Wi-Fi a la red móvil y a un teléfono que estaba dormido en el bolsillo. Probado con mosh-server 1.4.0. Experimental, se activa host por host.',
  feat_mosh_badge:     'Mosh 1.4.0',
  feat_sftp_title:     'GESTOR DE ARCHIVOS SFTP',
  feat_sftp_desc:      'Navega, sube, descarga, renombra y elimina archivos en tus servidores con un gestor de archivos intuitivo.',
  feat_keys_title:     'AUTENTICACIÓN POR CLAVE SSH',
  feat_keys_desc:      'Genera claves Ed25519, ECDSA y RSA directamente en tu dispositivo. Sin contraseñas.',
  feat_jump_title:     'SOPORTE PARA JUMP HOST',
  feat_jump_desc:      'Conéctate a través de uno o más bastiones con túnel transparente. Reenvío completo del agente SSH.',
  feat_biometric_title:'BLOQUEO DE LA APP',
  feat_biometric_desc: 'Bloquea la app con biometría o el código del dispositivo — y en Android también con un PIN o frase de contraseña en la app, que funciona incluso en Android TV. Tiempo de espera configurable.',
  feat_multilingual_title: 'MULTIIDIOMA',
  feat_multilingual_desc:  'Disponible en inglés, italiano, francés, alemán, español, portugués, ucraniano, ruso, chino y japonés.',
  feat_theme_title:    'TEMA OSCURO Y CLARO',
  feat_theme_desc:     'Sigue el tema del sistema o déjate elegir. Perfectamente legible en cualquier condición de iluminación.',
  feat_sessions_title: 'MÚLTIPLES SESIONES',
  feat_sessions_desc:  'Mantén varias sesiones SSH y SFTP abiertas simultáneamente. Cambia entre ellas al instante.',

  security_title: '// PRIVACIDAD BY DESIGN',
  security_desc:  'SSHBorg nunca recopila tus datos. Todo permanece en tu dispositivo — credenciales, claves, conexiones.',

  sec_badge_keystore:   'Cifrado por hardware del dispositivo',
  sec_badge_analytics:  'Sin analíticas',
  sec_badge_sdks:       'Sin SDKs de terceros',
  sec_badge_screenshots:'Protección del contenido en pantalla',
  sec_badge_opensource: 'Código abierto — GPL v3',

  security_pp_link: 'Leer la política de privacidad completa &rarr;',

  tip_title:  '// APOYA EL PROYECTO',
  tip_desc:   'SSHBorg es gratuito, sin publicidad y sin seguimiento. Si te ahorra tiempo, una pequeña aportación ayuda a mantenerlo.',
  kofi_cta:        'Apoya el proyecto en Ko-fi',
  kofi_hero_cta:   'Apoya el proyecto',
  support_title: '// INCIDENCIAS',
  support_desc: '¿Has encontrado un error o tienes una idea? Abre una incidencia en el repositorio de la app que usas — o simplemente escríbeme.',
  support_issues_android: 'Incidencias Android',
  support_issues_ios: 'Incidencias iOS',

  footer_privacy: 'Privacidad',
  footer_issues:  'Errores &amp; Comentarios',
  footer_source:  'Código fuente',
  footer_licenses: 'Licencias',
  footer_powered: 'Conectividad SSH proporcionada por',

  page_title_docs:       'SSHBorg – Guía de usuario',
  meta_description_docs: 'Guía operativa de SSHBorg para Android e iOS: claves SSH, jump hosts, reenvío de agente, sugerencias de comandos, tmux y más.',

  nav_home:           'Inicio',
  nav_getting_started:'Primeros pasos',
  nav_ssh_keys:       'Claves SSH',
  nav_jump_hosts:     'Jump Hosts',
  nav_sftp:           'SFTP',
  nav_backup:         'Copia de seguridad',

  doc_page_title:    '// GUÍA DE USUARIO',
  doc_page_subtitle: 'Guía operativa — qué hacer, paso a paso, para sacar el máximo partido a SSHBorg en Android e iOS. Donde la app de iOS es distinta, lo indica una nota marcada iOS.',

  toc_title: '// CONTENIDO',

  doc_toc: `            <li><a href="#adding-host">Añadir un host</a></li>
            <li><a href="#host-groups">Grupos de hosts</a></li>
            <li class="sub"><a href="#host-groups">Orden de la lista</a></li>
            <li><a href="#sftp">Gestor de archivos SFTP</a></li>
            <li class="sub"><a href="#sftp">Navegación</a></li>
            <li class="sub"><a href="#sftp">Subir y descargar</a></li>
            <li class="sub"><a href="#sftp">Selección múltiple</a></li>
            <li class="sub"><a href="#sftp">Editar archivos</a></li>
            <li class="sub"><a href="#sftp">Editor hexadecimal</a></li>
            <li><a href="#ssh-keys">Claves SSH</a></li>
            <li class="sub"><a href="#ssh-keys">Generar una clave</a></li>
            <li class="sub"><a href="#ssh-keys">Autorizar en el servidor</a></li>
            <li class="sub"><a href="#ssh-keys">Seguridad de las claves</a></li>
            <li><a href="#suggestions">Sugerencias de comandos</a></li>
            <li class="sub"><a href="#suggestions">Cómo funciona</a></li>
            <li class="sub"><a href="#suggestions">Solución de problemas</a></li>
            <li><a href="#terminal">Gestos del terminal</a></li>
            <li><a href="#terminal-settings">Ajustes del terminal</a></li>
            <li><a href="#extra-keys">Barra de teclas extra</a></li>
            <li><a href="#agent-forwarding">Reenvío de agente</a></li>
            <li><a href="#encryption">Cifrado de la conexión</a></li>
            <li class="sub"><a href="#encryption">Intercambio de claves poscuántico</a></li>
            <li class="sub"><a href="#encryption">Qué servidores lo hacen</a></li>
            <li><a href="#legacy-ciphers">Cifrados heredados</a></li>
            <li><a href="#connection-drops">Caídas de conexión</a></li>
            <li class="sub"><a href="#connection-drops">tmux / screen</a></li>
            <li><a href="#mosh">Mosh (experimental)</a></li>
            <li class="sub"><a href="#mosh">Qué necesita el servidor</a></li>
            <li class="sub"><a href="#mosh">A través de un bastión</a></li>
            <li><a href="#jump-hosts">Jump Hosts</a></li>
            <li class="sub"><a href="#jump-hosts">Cadenas multi-salto</a></li>
            <li><a href="#sessions">Sesiones múltiples</a></li>
            <li><a href="#security">Seguridad de la app</a></li>
            <li class="sub"><a href="#security">La configuración más segura</a></li>
            <li><a href="#backup">Copia de seguridad</a></li>
            <li><a href="#android-tv">Android TV</a></li>
            <li><a href="#licenses">Licencias de código abierto</a></li>`,

  doc_adding_host: `
            <h2>// AÑADIR UN HOST</h2>
            <p>Pulsa el botón <strong>+</strong> en la pantalla de hosts para añadir un nuevo servidor (en iOS abre un pequeño menú: elige <em>Añadir Host</em>).</p>
            <h3>Campos obligatorios</h3>
            <ul>
                <li><strong>Hostname / IP</strong> — la dirección o IP del servidor. Se admiten tanto IPv4 como IPv6.</li>
                <li><strong>Puerto</strong> — valor predeterminado: 22. Cámbialo si tu servidor usa un puerto SSH diferente.</li>
                <li><strong>Nombre de usuario</strong> — el usuario Unix con el que quieres iniciar sesión (p. ej. <code>ubuntu</code>, <code>root</code>, <code>deploy</code>).</li>
                <li><strong>Autenticación</strong> — elige entre contraseña o clave SSH (recomendado).</li>
            </ul>
            <h3>Verificación de la huella del host</h3>
            <p>En la primera conexión, SSHBorg muestra la huella del servidor y te pide que la aceptes. Es una comprobación de seguridad: garantiza que te estás conectando a la máquina correcta y no a un impostor. Verifica que la huella coincida con la que te proporcionó el administrador del servidor antes de aceptarla.</p>
            <p>Una vez aceptada, la huella se almacena localmente. Si cambia en una conexión futura, SSHBorg te avisará — podría indicar una reinstalación del servidor, una rotación de claves o un ataque man-in-the-middle.</p>
            <p>El aviso es inconfundible: una línea en rojo que dice que esta no es la clave guardada para este host, la huella de la clave que el servidor acaba de ofrecer y un botón que dice <strong>Sustituir clave</strong> en lugar de <em>Confiar</em>. Al aceptar, la clave guardada se sustituye de verdad, así que la siguiente conexión vuelve a ser silenciosa; a un host de salto se le pregunta exactamente igual. Si no esperabas el cambio, no lo aceptes: pregunta primero a quien administra el servidor.</p>
            <div class="callout callout-info">
                <h3>El mensaje del servidor antes de iniciar sesión</h3>
            <p>Muchos servidores envían un mensaje antes de dejar entrar a nadie: un aviso legal, una ventana de mantenimiento, un número de referencia que citar. SSHBorg lo muestra sobre la petición de contraseña, así lo lees antes de escribir, y se queda a la vista si la contraseña se rechaza y se vuelve a pedir.</p>
            <p>Aparece siempre que la app te pide una contraseña — en el terminal y en el gestor de archivos. Con la contraseña guardada o con una clave no hay petición, así que no hay nada que mostrar. El mensaje se muestra tal como lo dibujó el servidor: las líneas nunca se parten, de modo que un banner maquetado en columnas conserva su forma, y el cuadro se desplaza hacia abajo y hacia los lados cuando no cabe. En Android TV el cuadro tiene el foco en cuanto se abre el diálogo: desplázalo con el D-pad, y cuando no queda nada por desplazar el foco pasa al campo de la contraseña.</p>
            <div class="callout-label">// CONSEJO</div>
                Puedes comprobar la huella del servidor en cualquier momento con:
                <pre><code>ssh-keygen -lf /etc/ssh/ssh_host_ed25519_key.pub</code></pre>
            </div>`,

  doc_host_groups: `
            <h2>// GRUPOS DE HOSTS</h2>
            <p>Cuando la lista de servidores crece, puedes organizar los hosts en grupos plegables con códigos de color — por ejemplo <em>Producción</em>, <em>Laboratorio</em>, <em>Clientes</em>.</p>
            <h3>Crear un grupo</h3>
            <ol class="steps">
                <li>Añade o edita un host y abre el desplegable <strong>Grupo</strong>.</li>
                <li>Elige <strong>Nuevo grupo…</strong>, escribe un nombre y selecciona uno de los colores predefinidos.</li>
                <li>Guarda el host — la lista de hosts mostrará el grupo como una sección propia.</li>
            </ol>
            <p>En iOS también se puede crear un grupo por sí solo, desde el botón <strong>+</strong> → <em>Nuevo grupo</em>.</p>
            <h3>Trabajar con grupos</h3>
            <ul>
                <li><strong>Plegar / desplegar</strong> — toca la cabecera de un grupo para plegarlo o volver a abrirlo. El estado se recuerda, incluso tras reiniciar la app.</li>
                <li><strong>Color</strong> — el color del grupo aparece como un punto en la cabecera y como tinte de los iconos de los hosts del grupo.</li>
                <li><strong>Editar</strong> — mantén pulsada la cabecera y elige <em>Editar</em> para renombrar el grupo o cambiar su color.</li>
                <li><strong>Eliminar</strong> — mantén pulsada la cabecera y elige <em>Eliminar</em>. Los hosts del grupo <em>no</em> se borran: simplemente quedan sin grupo.</li>
            </ul>
            <p>Los colores se eligen de las muestras rápidas o, en Android, libremente con el selector de degradado — en iOS se elige entre las muestras. Un host también puede tener un <strong>color propio</strong> — se define en el editor del host, justo debajo del grupo — que prevalece sobre el color del grupo y funciona también para hosts sin grupo.</p>
            <p>Los hosts sin grupo permanecen al principio de la lista y, si no creas ningún grupo, la lista se ve y se comporta exactamente como antes.</p>
            <h3>Orden de la lista</h3>
            <p>Elige cómo se ordena la lista en <strong>Ajustes → Orden de la lista de hosts</strong>:</p>
            <ul>
                <li><strong>Alfabético</strong> (predeterminado) — grupos por nombre y hosts por etiqueta dentro de cada uno.</li>
                <li><strong>Usados recientemente</strong> — arriba el host al que te conectaste por última vez; los nunca usados quedan al final.</li>
                <li><strong>Más usados</strong> — primero los hosts con más conexiones.</li>
                <li><strong>Manual</strong> — el orden que estableces tú.</li>
            </ul>
            <p>En los tres primeros modos los grupos siguen en orden alfabético, así que las cabeceras de sección nunca se mueven y solo se reorganizan los hosts que contienen. En el orden manual también se pueden mover los grupos.</p>
            <p>Para reordenar elige <strong>Manual</strong> y abre el menú de un host o de una cabecera de grupo — el botón <strong>⋮</strong> (<strong>…</strong> en iOS), una pulsación larga o la tecla <em>Menú</em> del mando en Android TV — y usa <strong>Subir</strong> / <strong>Bajar</strong>. Un host solo se mueve dentro de su propia sección: para ponerlo en otro grupo, cambia el grupo en el editor del host. Al pasar a manual se conserva exactamente el orden que había en pantalla en ese momento, así que nada se descoloca, y los hosts añadidos después van al final de su sección.</p>`,

  doc_sftp: `
            <h2>// GESTOR DE ARCHIVOS SFTP</h2>
            <p>El gestor de archivos SFTP te permite explorar, subir, descargar, renombrar y eliminar archivos en tu servidor directamente desde el teléfono. Ábrelo desde la pantalla de hosts con <strong>Archivos</strong> en el menú de un host.</p>
            <h3>Navegación</h3>
            <p>Toca una carpeta para abrirla. Usa la flecha de retroceso o toca cualquier segmento de la barra de ruta para subir en el árbol de directorios. Al tocar un archivo se abre lo que puedes hacer con él: descargar, abrir en el editor, renombrar, eliminar.</p>
            <p>La ruta también se puede escribir: el lápiz al final de la barra la convierte en un campo. Una <code>~</code> inicial es tu carpeta personal, un nombre suelto parte de la carpeta actual y <code>..</code> sube un nivel, como en un shell. Si lo que has escrito no es una carpeta, no se mueve nada y se muestra el motivo.</p>
            <p>Los enlaces simbólicos se muestran con un pequeño distintivo de cadena. Al tocar un enlace simbólico se navega a su destino: si apunta a un directorio se entra en él; si apunta a un archivo se comporta como un archivo normal.</p>
            <h3>Subir archivos</h3>
            <p>Toca el botón de <strong>subida</strong> (↑) para seleccionar uno o varios archivos del almacenamiento del teléfono. La subida comienza de inmediato y el progreso se muestra en la parte superior de la pantalla.</p>
            <h3>Descargar archivos y carpetas</h3>
            <p>Toca el icono de <strong>descarga</strong> a la derecha de la fila de un archivo para descargarlo de inmediato. Para descargar una carpeta completa, toca el icono de <strong>descarga</strong> que aparece junto a ella — SSHBorg descargará todo el árbol de directorios y lo guardará en la carpeta <strong>Descargas</strong> del teléfono.</p>
            <p>Si un archivo ya existe en el destino, un diálogo te preguntará si deseas <strong>sobrescribir</strong>, <strong>omitir</strong> el archivo o <strong>cancelar</strong> toda la transferencia.</p>
            <div class="callout callout-info">
                <div class="callout-label">// NOTA SOBRE ENLACES SIMBÓLICOS</div>
                Durante la descarga de una carpeta, los enlaces simbólicos que apuntan a directorios se omiten — solo se descargan los archivos normales (incluidos los enlaces a archivos). Esto evita descargas recursivas no deseadas.
            </div>
            <h3>Selección múltiple y operaciones por lotes</h3>
            <p>Toca <strong>Seleccionar elementos</strong> en la barra superior para entrar en el modo de selección y marca los elementos que quieras. La barra de herramientas muestra las acciones disponibles:</p>
            <ul>
                <li><strong>Descargar</strong> — descarga todos los archivos y carpetas seleccionados de una vez, con un diálogo de progreso y opción de cancelación.</li>
                <li><strong>Eliminar</strong> — elimina todos los elementos seleccionados. Eliminar una carpeta no vacía borra todo su contenido de forma recursiva. <em>Esta acción no se puede deshacer.</em></li>
            </ul>
            <h3>Mover archivos en el servidor</h3>
            <p>Elige <strong>Cortar</strong> en el menú de un archivo o de una carpeta — o varios a la vez con <strong>Seleccionar elementos</strong> — luego abre la carpeta de destino y toca <strong>Pegar</strong> en la barra que aparece sobre la lista. El movimiento lo hace el servidor: no se descarga ni se sube nada, así que un archivo de cualquier tamaño se mueve al instante.</p>
            <p>Si en el destino ese nombre ya está ocupado, SSHBorg pregunta antes de tocar nada. Un archivo puede sustituirse o conservarse junto al existente; dos carpetas con el mismo nombre solo pueden quedar una al lado de la otra, porque ningún servidor SFTP sabe fusionar carpetas — <code>mv</code> también se niega. Mover entre dos discos distintos del servidor también se rechaza: mover es renombrar, y renombrar no cruza sistemas de archivos. Para eso hace falta una copia, que SSHBorg todavía no hace.</p>
            <h3>Editar archivos</h3>
            <p>Toca un archivo para abrir su menú y elige <strong>Abrir en el editor</strong> para modificarlo directamente en el servidor. En el teléfono no queda nada: el archivo se lee en memoria, se edita y se escribe de vuelta.</p>
            <p>El archivo vuelve tal como llegó. Su codificación se detecta y se usa de nuevo al guardar, los finales de línea LF o CRLF se conservan, un archivo que terminaba sin salto de línea sigue igual, y los permisos no cambian. Si la codificación se leyó mal, tócala en la barra inferior del editor y elige otra — la lista solo ofrece codificaciones capaces de reproducir exactamente los bytes de ese archivo, así que una elección equivocada puede verse mal pero no puede dañarlo.</p>
            <p>Al guardar se escribe un archivo temporal junto al original y luego se renombra en su lugar, de modo que una conexión cortada a medias no puede dejar un archivo escrito a medias en el servidor.</p>
            <p>Los archivos se abren hasta 4 MB, sea cual sea su longitud: solo se dibujan las líneas en pantalla, así que un archivo de megabytes se desplaza como uno corto. Por encima de eso la respuesta es el terminal, con <code>nano</code> o <code>vi</code>, que no tiene límite alguno.</p>
            <p>Los archivos de configuración se colorean — comentarios, cadenas, números, claves, encabezados de sección, variables de shell y etiquetas XML — según el nombre del archivo o, cuando el nombre no dice nada, según la forma del contenido: guiones de shell, directivas al estilo de nginx y sshd, INI, YAML, JSON y XML. El texto libre, las notas y los registros se dejan a propósito sin color, donde solo sería ruido. El coloreado es solo apariencia y nunca cambia un byte.</p>
            <h3>Editor hexadecimal</h3>
            <p>Un archivo que no es texto se abre en el editor hexadecimal: los desplazamientos a la izquierda, los bytes en el centro, los caracteres imprimibles a la derecha y un teclado para los dígitos hexadecimales. Toca un byte y escribe dos dígitos para sustituirlo. Los valores cambian pero la longitud nunca, así que cada posición del archivo sigue donde estaba. <strong>Abrir en hexadecimal</strong> en el menú de un archivo abre así cualquier archivo, y un archivo de texto tomado por binario — con un byte NUL perdido dentro — todavía puede abrirse como texto desde el mismo diálogo.</p>
            <div class="callout callout-ios">
                <div class="callout-label">// iOS</div>
                <ul>
                    <li><strong>Subir</strong> — abre el menú <strong>Acciones</strong> (⋯) y elige <em>Subir…</em>; los archivos se eligen con el explorador Archivos del sistema.</li>
                    <li><strong>Dónde van las descargas</strong> — a la carpeta propia de SSHBorg, que la app Archivos muestra en <em>En mi iPhone → SSHBorg</em> (<em>En mi iPad</em> en un iPad). Una descarga nunca sobrescribe nada: si el nombre ya existe, el nuevo archivo recibe un nombre numerado.</li>
                    <li><strong>Carpetas</strong> — mantén pulsado un archivo o una carpeta para ver su menú: <em>Descargar</em>, <em>Renombrar</em>, <em>Eliminar</em>.</li>
                    <li><strong>Selección múltiple</strong> — elige <em>Seleccionar elementos</em> en el menú Acciones y marca los elementos. Una pulsación larga abre en cambio el menú del elemento.</li>
                    <li><strong>Conflictos al subir</strong> — el diálogo ofrece <em>Sobrescribir</em>, <em>Guardar ambos</em> (el archivo subido recibe un nombre nuevo) o <em>Cancelar</em>.</li>
                    <li><strong>Edición</strong> — el editor y el hexadecimal también están aquí: el menú de un archivo, con una pulsación larga, ofrece <em>Abrir en el editor</em> y <em>Abrir en hexadecimal</em>. Mientras se carga, el archivo pasa por la carpeta temporal de la app y se elimina en cuanto se ha leído.</li>
                    <li><strong>Guardado</strong> — el archivo se escribe directamente sobre el original, no en un archivo temporal al lado que luego se renombra en su lugar, así que una conexión perdida a mitad del guardado puede dejarlo escrito a medias.</li>
                </ul>
            </div>`,

  doc_ssh_keys: `
            <h2>// CLAVES SSH</h2>
            <p>La autenticación por clave es más segura que las contraseñas y, una vez configurada, no requiere recordar ni escribir nada.</p>
            <h3>Generar una clave</h3>
            <p>Toca el icono de la <strong>llave</strong> en la parte superior de la pantalla de hosts para abrir <strong>Claves SSH</strong> y genera una nueva clave. SSHBorg admite:</p>
            <ul>
                <li><strong>Ed25519</strong> — recomendado. Rápido, compacto y seguro.</li>
                <li><strong>ECDSA (P-256 / P-384)</strong> — buena compatibilidad con servidores más antiguos.</li>
                <li><strong>RSA (2048 / 4096 bits)</strong> — máxima compatibilidad, pero más lento.</li>
            </ul>
            <p>Ponle un nombre significativo a la clave (p. ej. <em>mi-vps</em> o <em>servidor-trabajo</em>) para identificarla más adelante.</p>
            <div class="callout callout-warn">
                <div class="callout-label">// NOTA DE SEGURIDAD</div>
                SSHBorg no permite intencionalmente exportar claves privadas. La clave nunca sale del dispositivo. Si necesitas la misma clave en otro dispositivo, genera una nueva allí y autorízala por separado en tus servidores — es el enfoque más seguro.
            </div>
            <h3>Autorizar la clave en el servidor</h3>
            <p>Tras generar una clave, pulsa sobre ella para ver la <strong>clave pública</strong>. Cópiala y pégala en el archivo <code>~/.ssh/authorized_keys</code> del servidor para el usuario con el que quieres iniciar sesión.</p>
            <ol class="steps">
                <li>En tu teléfono, abre SSHBorg → Claves SSH (el icono de la llave en la pantalla de hosts) → pulsa la clave → copia la clave pública.</li>
                <li>Inicia sesión en tu servidor (con contraseña o con otra clave que ya tengas).</li>
                <li>Añade la clave pública al archivo de claves autorizadas:
                    <pre><code>mkdir -p ~/.ssh
chmod 700 ~/.ssh
echo "ssh-ed25519 AAAA...tuclavecopiada..." >> ~/.ssh/authorized_keys
chmod 600 ~/.ssh/authorized_keys</code></pre>
                </li>
                <li>Intenta conectarte con SSHBorg — debería iniciar sesión sin pedir contraseña.</li>
            </ol>
            <div class="callout callout-info">
                <div class="callout-label">// REQUISITO DEL SERVIDOR</div>
                Asegúrate de que tu servidor tenga <code>PubkeyAuthentication yes</code> en <code>/etc/ssh/sshd_config</code>. Es el valor predeterminado en la mayoría de distribuciones, pero algunas imágenes reforzadas lo deshabilitan.
            </div>
            <h3>Cifrar claves y contraseñas guardadas</h3>
            <p>Activa <strong>Ajustes → Seguridad → Cifrar datos sensibles</strong> para guardar las claves privadas y las contraseñas de los hosts cifradas con una clave protegida por el hardware seguro del dispositivo — el Android Keystore o, en iOS, el Llavero. Permanece desactivado hasta que lo actives; el consejo de seguridad del primer inicio lo recuerda.</p>
            <p>Los datos cifrados quedan ligados al dispositivo y a esta instalación de la app: tras desinstalarla, las claves guardadas no se pueden recuperar y tendrías que generar otras nuevas y autorizarlas de nuevo en tus servidores. Junto con un bloqueo de la app, es muy recomendable si guardas credenciales sensibles en el teléfono.</p>
            <p>Una clave protegida con frase de contraseña la pide una sola vez, al importarla, y luego se guarda abierta: la frase nunca se escribe en el dispositivo. Una frase de contraseña suele reutilizarse en otros sitios, mientras que una clave privada solo vale para sí misma — y una clave guardada junto a su propia frase no estaría protegida por ella de todos modos. Aquí la protegen el almacenamiento privado de la app, <strong>Cifrar datos sensibles</strong> y el bloqueo de la app. Una clave importada con una versión anterior quedó cifrada y no puede autenticarse; la lista las señala y hay que importarlas de nuevo.</p>
            <p>Dos formatos cifrados que la app no puede abrir: el contenedor de OpenSSL (<code>BEGIN ENCRYPTED PRIVATE KEY</code>) y el <code>.ppk</code> de PuTTY. La importación lo dice, en vez de tomar la clave a medias. Descífrala con la herramienta que la creó e impórtala de nuevo, trabajando sobre una copia y no sobre tu único archivo:</p>
            <pre><code>ssh-keygen -p -N "" -f id_ed25519_copy
openssl pkcs8 -in key.pem -out key_plain.pem</code></pre>
            <p>PuTTYgen convierte un <code>.ppk</code> desde <em>Conversions → Export OpenSSH key</em>.</p>
            <div class="callout callout-ios">
                <div class="callout-label">// iOS</div>
                En iOS funciona igual: la frase de contraseña se pide una sola vez, al importar, la clave se guarda abierta y la frase no se escribe en ningún sitio. Rechaza un formato más que Android: además del contenedor de OpenSSL y del <code>.ppk</code> de PuTTY, también el cifrado PEM antiguo (<code>Proc-Type: 4,ENCRYPTED</code>), el que escribe <code>ssh-keygen -m PEM</code> con una frase de contraseña. Descifra una clave así e impórtala de nuevo.
            </div>`,

  doc_suggestions: `
            <h2>// SUGERENCIAS DE COMANDOS</h2>
            <p>SSHBorg muestra una barra de sugerencias sobre el teclado mientras escribes en el terminal. Las sugerencias provienen del historial de shell del usuario con el que te conectaste.</p>
            <h3>Cómo funciona</h3>
            <p>Al abrir una sesión de terminal, SSHBorg lee el archivo de historial de shell del servidor remoto. Comprueba las siguientes ubicaciones en orden:</p>
            <ol>
                <li><code>~/.bash_history</code> — predeterminado para shells Bash</li>
                <li><code>~/.zsh_history</code> — predeterminado para Zsh (también comprobado como <code>$HISTFILE</code> si está configurado)</li>
                <li><code>~/.local/share/fish/fish_history</code> — para usuarios de Fish shell</li>
            </ol>
            <p>Se usa el primer archivo que existe y es legible. Mientras escribes, los comandos se filtran en tiempo real y se muestran como chips en la barra de sugerencias. Pulsa un chip para insertar el comando.</p>
            <h3>Solución de problemas</h3>
            <p><strong>No aparecen sugerencias</strong></p>
            <ul>
                <li>El archivo de historial puede que aún no exista (primer inicio de sesión o shell no configurada para guardar el historial).</li>
                <li>Asegúrate de que tu shell esté configurada para guardar el historial. Para Bash, añade a <code>~/.bashrc</code>:
                    <pre><code>HISTFILE=~/.bash_history
HISTSIZE=10000
HISTFILESIZE=20000</code></pre>
                </li>
                <li>Para Zsh, añade a <code>~/.zshrc</code>:
                    <pre><code>HISTFILE=~/.zsh_history
HISTSIZE=10000
SAVEHIST=10000
setopt APPEND_HISTORY SHARE_HISTORY</code></pre>
                </li>
            </ul>
            <p><strong>Las sugerencias pertenecen al usuario equivocado</strong></p>
            <div class="callout callout-warn">
                <div class="callout-label">// LIMITACIÓN CONOCIDA</div>
                Si te conectas como un usuario y luego ejecutas <code>sudo su - root</code> (o cambias a otro usuario con <code>su</code>), la barra de sugerencias sigue mostrando el historial del <em>usuario de inicio de sesión original</em>, no de <code>root</code>. Esto es porque SSHBorg lee el archivo de historial antes de que arranque el shell, usando las credenciales con las que te conectaste.
                <br><br>
                Para obtener sugerencias del historial de root, añade una entrada de host separada en SSHBorg configurada para iniciar sesión directamente como <code>root</code> (si tu servidor lo permite).
            </div>`,

  doc_terminal: `
            <h2>// GESTOS DEL TERMINAL</h2>
            <p>El terminal responde a algunos gestos táctiles además de la escritura:</p>
            <ul>
                <li><strong>Desplazar el historial</strong> — desliza hacia arriba o abajo para navegar por el buffer de desplazamiento del terminal.</li>
                <li><strong>Zoom</strong> — pellizca para aumentar o reducir el tamaño del texto.</li>
                <li><strong>Copiar texto</strong> — mantén pulsado en cualquier lugar del terminal para entrar en modo selección. Arrastra los controladores para ajustar el área seleccionada, luego toca <em>Copiar selección</em> para copiar solo el texto resaltado, o <em>Copiar todo</em> para copiar toda la salida. Toca fuera para cancelar. En iOS, una pulsación larga selecciona la palabra bajo el dedo y abre el menú del sistema con <em>Copiar</em>, <em>Pegar</em> y <em>Seleccionar todo</em>; arrastra desde un extremo de la selección para ampliarla.</li>
                <li><strong>Pegar</strong> — usa el botón <em>Pegar</em> en la barra de teclas adicionales (visible cuando el teclado está abierto).</li>
            </ul>
            <p><strong>El host puede copiar por ti, si se lo permites.</strong> Un programa del servidor — tmux, vim, un script — puede poner texto directamente en el portapapeles del dispositivo enviando <code>OSC 52</code>. Está desactivado en todos los hosts y se activa de uno en uno: <strong>editor del host → Escribir en el portapapeles</strong>. Por host, porque lo que concede es confianza en una máquina y no una comodidad: puede usarlo cualquier cosa capaz de escribir en el terminal, incluida una línea de un registro que estés siguiendo. Cuando ocurre, la aplicación lo dice, y el mensaje lleva un <em>Desactivar</em> para ese host. La dirección contraria — un servidor que <em>pide</em> que se le dé el portapapeles, algo que <code>OSC 52</code> también permite — no está implementada ni lo estará.</p>
            <p><strong>La barra de título.</strong> Tres segundos después de que la sesión esté abierta, la barra superior se retira y el texto ocupa todo el alto de la pantalla. Un toque en cualquier punto la trae de vuelta otros tres segundos, y no se va mientras mantienes el dedo sobre ella, así que hay tiempo para llegar a sus botones. Si prefieres tenerla siempre a la vista, desactiva <em>Ocultar la barra de título automáticamente</em> en <strong>Ajustes &rarr; Terminal</strong>. En un televisor nunca se oculta: no habría nada que tocar para recuperarla.</p>

            <p><strong>Aplicaciones a pantalla completa.</strong> Los programas que ocupan toda la pantalla — tmux, vim, nano, less — no tienen historial propio, así que mientras están en ejecución la vista permanece en la pantalla activa en lugar de deslizarse hacia la salida de la shell que hay debajo.</p>
            <p>Para desplazarse dentro de ellos, la aplicación debe encargarse del desplazamiento. En tmux, añade <code>set -g mouse on</code> a <code>~/.tmux.conf</code>: al deslizar se recorre el historial del panel que hay bajo tu dedo. Lo mismo vale para cualquier programa que acepte entrada de ratón, como vim con <code>set mouse=a</code>. Con <code>screen</code>, comprueba que en <code>~/.screenrc</code> esté <code>altscreen on</code>: en muchos sistemas está desactivado por defecto y screen dibuja sobre el historial normal.</p>
            <p><strong>El ratón también funciona.</strong> Un ratón por USB o Bluetooth se comunica al programa del servidor — botón izquierdo, central y derecho, arrastrar y la rueda — siempre que ese programa lo pida. Del toque no cambia nada: un dedo sigue siendo un dedo.</p>
            <p><strong>Y el toque puede hacer clic.</strong> Mientras un programa pide el ratón, un toque simple puede llegarle como clic en vez de abrir el teclado. Está desactivado hasta que lo pidas: <strong>Ajustes &rarr; Terminal &rarr; Clics de ratón con el toque</strong> decide con qué arranca una sesión, y una tecla de la barra de teclas extra lo activa y desactiva para la sesión actual. Mientras está activo, a la izquierda de la barra aparece una tecla de teclado: esa abre el teclado y devuelve también la barra de título.</p>`,

  doc_terminal_settings: `
            <h2>// AJUSTES DEL TERMINAL</h2>
            <p>En <strong>Ajustes → Terminal</strong> puedes adaptar el terminal a tus necesidades:</p>
            <ul>
                <li><strong>Colores del terminal</strong> — el clásico esquema <em>oscuro</em> (blanco sobre negro), un esquema <em>claro</em> (negro sobre blanco) más legible a plena luz, o <em>seguir el tema de la app</em>, que cambia automáticamente junto con el tema de la app. El cambio se aplica al instante, incluso a las sesiones ya abiertas.</li>
                <li><strong>Mantener la pantalla encendida</strong> — evita que la pantalla se apague mientras un terminal está abierto. Útil al vigilar logs o comandos de larga duración. Desactivado por defecto.</li>
                <li><strong>Ocultar la barra de título automáticamente</strong> &mdash; la barra que se retira, descrita arriba. Activado por defecto; al desactivarlo la barra queda siempre visible.</li>
                <li><strong>Ocultar la barra de estado</strong> &mdash; en el terminal oculta también el reloj y las notificaciones del sistema, para un par de líneas más. Desliza desde el borde superior para verla un momento. Desactivado por defecto; solo en Android.</li>
                <li><strong>Tamaño de letra predeterminado</strong> — el tamaño del texto con el que arrancan las nuevas sesiones; siempre puedes hacer zoom con dos dedos en cada sesión.</li>
                <li><strong>Scrollback</strong>, <strong>desplazamiento invertido</strong> y <strong>sugerencias de comandos</strong> — controlan cuánto historial de salida se conserva, la dirección del desplazamiento y la barra de sugerencias descrita más arriba.</li>
                <li><strong>Acción de doble toque</strong> — si quieres, un doble toque en el terminal envía <em>Tab</em> (autocompletado) o <em>Tab</em> dos veces (lista todos los candidatos). Desactivado de forma predeterminada. En iOS, mientras está desactivado, un doble toque selecciona una palabra.</li>
            </ul>
            <p><strong>Puede fijarlos un esquema de colores del servidor.</strong> <code>OSC 4</code>, <code>10</code> y <code>11</code> — la paleta y los dos colores por defecto — valen mientras dure la sesión, y un cambio de tema de la app no los toca. Por mosh no llegan nunca: mosh envía la pantalla, no los colores del terminal.</p>`,

  doc_extra_keys: `
            <h2>// BARRA DE TECLAS EXTRA</h2>
            <p>Cuando el teclado virtual está abierto, aparece sobre él una fila de botones de acceso rápido. Desplaza la barra lateralmente para acceder a todas las teclas.</p>
            <h3>Teclas modificadoras</h3>
            <p><strong>Ctrl</strong> y <strong>Alt</strong> son conmutadores persistentes — toca uno y luego toca una tecla de letra para enviar la combinación. Se resetean automáticamente tras la siguiente pulsación.</p>
            <ul>
                <li><strong>Ctrl+C</strong> — interrumpe el proceso en ejecución.</li>
                <li><strong>Ctrl+D</strong> — envía EOF / cierra la shell.</li>
                <li><strong>Ctrl+Z</strong> — suspende el proceso.</li>
                <li><strong>Ctrl+L</strong> — limpia la pantalla.</li>
            </ul>
            <h3>Modo palabra</h3>
            <p>El icono de corrección ortográfica alterna el teclado entre <em>modo terminal</em> y <em>modo palabra</em>. En modo terminal (predeterminado) la autocorrección y las sugerencias de palabras están desactivadas — ideal para comandos y rutas de archivo. En modo palabra el teclado funciona como un campo de texto normal, con sugerencias y autocorrección activadas. Útil cuando se escribe lenguaje natural por SSH, por ejemplo con Claude Code u otras herramientas interactivas.</p>
            <p>En Android, el modo palabra es también lo que hace funcionar el dictado por voz. La tecla de micrófono del teclado necesita un campo de texto real donde escribir, así que en modo terminal el dictado no produce nada — cambia al modo palabra antes de dictar.</p>
            <h3>Navegación y edición</h3>
            <ul>
                <li><strong>ESC</strong> — tecla Escape.</li>
                <li><strong>Tab</strong> — autocompletado de la shell.</li>
                <li><strong>↑ ↓ ← →</strong> — teclas de flecha del cursor.</li>
                <li><strong>Home / End</strong> — salta al inicio o al final de la línea.</li>
                <li><strong>PgUp / PgDn</strong> — página arriba / página abajo.</li>
                <li><strong>Del</strong> — eliminar hacia adelante (carácter a la derecha del cursor).</li>
                <li><strong>Pegar</strong> — pega el portapapeles en el terminal.</li>
            </ul>
            <h3>Teclas de función</h3>
            <p>Desplaza la barra hacia la derecha para acceder a las teclas <strong>F1 a F12</strong>.</p>
            <h3>Diseños y barras personalizadas</h3>
            <p>La barra tiene varios diseños. Toca la tecla <strong>⇄</strong> de la barra para cambiar: las teclas dejan sitio a la lista de barras disponibles, tocas una y listo — la elección se recuerda. También puedes elegir y gestionar las barras en <strong>Ajustes → Terminal → Barra de teclas extra → Personalizar</strong>.</p>
            <ul>
                <li><strong>Estándar</strong> — la clásica fila única con desplazamiento.</li>
                <li><strong>Natural</strong> — una fila ordenada por frecuencia de uso, con <code>/ - | ~</code> y las flechas en el orden del teclado (← ↑ ↓ →).</li>
                <li><strong>Natural ×2</strong> — dos filas que ocupan todo el ancho: <code>ESC / - Home ↑ End PgUp</code> sobre <code>Tab Ctrl Alt ← ↓ → PgDn</code>.</li>
                <li><strong>Natural ×3</strong> — lo mismo más una tercera fila con las teclas de función.</li>
                <li><strong>Mínimo</strong> — solo ESC, Tab, Ctrl y las flechas, para pantallas estrechas.</li>
            </ul>
            <p>Para crear la tuya, duplica un preajuste (menú <strong>⋮</strong> junto a él, o una pulsación larga en iOS) o crea una barra nueva. El editor muestra la barra exactamente como se verá: toca una tecla para seleccionarla y usa los botones de abajo para moverla a la izquierda o a la derecha, a otra fila, cambiarla, añadir una tecla después o quitarla. Cada fila puede <em>desplazarse</em> (las teclas conservan su ancho natural) o <em>rellenar</em> el ancho de la pantalla (hasta unas nueve teclas por fila en un teléfono). Hasta tres filas; el tamaño de las teclas es ajustable.</p>
            <p>Además de las teclas habituales, una barra personalizada puede tener <strong>teclas de texto</strong>: cualquier texto, enviado tal cual — un simple <code>|</code>, un prefijo <code>sudo </code> o un comando completo. Usa <code>\\n</code> para Intro, <code>\\t</code> para Tab y <code>\\e</code> para Escape; así <code>ls -la\\n</code> se convierte en una macro de un toque. Hay dos teclas de acción más: <strong>fijar</strong> mantiene la barra visible con el teclado cerrado y <strong>teclado</strong> muestra u oculta el teclado.</p>
            <p>Las barras personalizadas se incluyen en la copia de seguridad de los ajustes. En Android TV todo funciona con el mando: las teclas y botones del editor son accesibles con el D-pad.</p>`,

  doc_agent_forwarding: `
            <h2>// REENVÍO DE AGENTE</h2>
            <p>El reenvío del agente SSH permite usar las claves almacenadas en SSHBorg para autenticar conexiones adicionales realizadas <em>desde dentro</em> del servidor remoto — por ejemplo, para <code>git clone</code> de un repo privado, o para saltar a una segunda máquina.</p>
            <h3>Activar el reenvío en SSHBorg</h3>
            <p>Al añadir o editar un host, activa el interruptor <strong>Reenvío de agente</strong>. SSHBorg actuará como agente SSH para esa sesión.</p>
            <h3>Configuración en el servidor</h3>
            <p>El servidor debe permitir el reenvío de agente. Comprueba <code>/etc/ssh/sshd_config</code>:</p>
            <pre><code>AllowAgentForwarding yes</code></pre>
            <p>Este es el valor predeterminado en la mayoría de sistemas. Después de modificarlo, reinicia el demonio SSH:</p>
            <pre><code>sudo systemctl restart sshd</code></pre>
            <h3>Configuración de cliente por host (opcional)</h3>
            <p>Si también te conectas a este servidor desde un portátil o escritorio, puedes configurar el reenvío de forma permanente en tu <code>~/.ssh/config</code> local:</p>
            <pre><code>Host myserver
    HostName 203.0.113.42
    User ubuntu
    ForwardAgent yes</code></pre>
            <div class="callout callout-warn">
                <div class="callout-label">// NOTA DE SEGURIDAD</div>
                El reenvío de agente da al servidor remoto acceso temporal al socket de tu agente SSH. Un usuario root (o un proceso comprometido) en ese servidor podría usar tus claves para conectarse a otros sitios mientras tu sesión está activa. Activa el reenvío solo en servidores de confianza.
            </div>`,

  doc_encryption: `
            <h2>// CIFRADO DE LA CONEXIÓN</h2>
            <p>Aquí no hay nada que configurar: toda conexión va cifrada, y los dos extremos acuerdan cómo en el momento en que se encuentran. Esta sección es para cuando quieras saber qué acordaron — y por qué lo decide el orden en que lo piden.</p>
            <p>Cada lado envía los algoritmos que acepta, en el orden en que los prefiere, y el servidor toma el primer nombre de la lista del cliente que también conoce. El orden del cliente es, por tanto, el orden que obtienes: SSHBorg pide primero el más fuerte, y solo se llega a algo más antiguo cuando un servidor no tiene nada mejor que ofrecer.</p>
            <h3>Qué pide SSHBorg</h3>
            <ul>
                <li><strong>Intercambio de claves</strong>, del que se derivan las claves que cifran todo lo demás: primero <code>mlkem768x25519-sha256</code>, luego <code>sntrup761x25519-sha512</code> (también con su nombre antiguo <code>@openssh.com</code>) y luego <code>curve25519-sha256</code> para un servidor que no tenga ninguno de los dos.</li>
                <li><strong>Clave del host</strong>, con la que el servidor demuestra que es él: primero Ed25519, luego ECDSA, luego RSA firmada con SHA-2. RSA firmada con SHA-1 (<code>ssh-rsa</code>) no se ofrece nunca.</li>
                <li><strong>Cifrado</strong> del tráfico en sí: primero <code>aes256-gcm@openssh.com</code>, luego <code>aes128-gcm@openssh.com</code> y luego los cifrados AES-CTR.</li>
                <li><strong>Integridad</strong>: GCM autentica lo que cifra, así que con cualquiera de los dos cifrados GCM no hay ningún MAC aparte que acordar. Con AES-CTR es HMAC-SHA2, aplicado al paquete ya cifrado.</li>
            </ul>
            <p>Estos nombres vienen de la biblioteca SSH sobre la que está construida la app, así que una actualización suya puede moverlos. Lo que acordó una conexión concreta nunca hay que adivinarlo:</p>
            <div class="callout callout-info">
                <div class="callout-label">// DÓNDE MIRARLO</div>
                En el terminal, el botón <strong>&#8942;</strong> de la barra de título abre <strong>Conexión</strong>: el intercambio de claves, la clave del host, el cifrado y la integridad de esta sesión, cada uno con el nombre que pasó de verdad por el cable. La línea del intercambio de claves dice además si fue <em>poscuántico</em> o <em>clásico</em>, y <strong>Copiar</strong> lo pone todo en el portapapeles — la forma más rápida de responder a "¿qué negoció?" en un informe de error.
            </div>
            <h3>Intercambio de claves poscuántico</h3>
            <p>Los dos primeros nombres de arriba son híbridos: un intercambio clásico X25519 y uno poscuántico — ML-KEM-768 o Streamlined NTRU Prime — realizados en paralelo, con las claves de sesión derivadas de ambos. Quien quiera esas claves tiene que romper los dos, así que el híbrido nunca es más débil que el intercambio clásico al que sustituye.</p>
            <p>La razón para quererlo ahora, y no cuando existan los ordenadores cuánticos, es que el tráfico se puede grabar hoy y descifrar mañana. Una sesión capturada esta mañana y guardada en un disco entrega todo lo que contiene el día en que X25519 caiga. La clave del host es otro caso: a una firma le basta con aguantar mientras dura el saludo inicial, y ninguna máquina futura puede haber sido retroactivamente el servidor al que te conectaste el año pasado. Esa asimetría es la razón de que el intercambio de claves sea híbrido y la clave del host siga siendo clásica — una decisión, no un olvido.</p>
            <h3>Qué servidores lo hacen</h3>
            <p>OpenSSH <strong>9.0</strong> y posteriores ofrecen <code>sntrup761x25519-sha512</code>, y lo hacen de forma predeterminada desde esa versión. OpenSSH <strong>9.9</strong> y posteriores añaden <code>mlkem768x25519-sha256</code>, que pasó a ser la primera opción del propio OpenSSH en la <strong>10.0</strong>. No hay que activar nada: un servidor que tenga uno lo usará.</p>
            <p>Y a un servidor que no tenga ninguno tampoco hay que hacerle nada. Acordará <code>curve25519-sha256</code>, el mismo intercambio que ya usaba — esa conexión no es más débil que ayer, simplemente no está cubierta frente a una máquina que todavía no existe.</p>
            <p>Para ver qué ofrece realmente un servidor, ejecuta en él, como root, <code>sshd -T | grep -i kexalgorithms</code>. <code>ssh -Q kex</code> enumera otra cosa: todo lo que esa compilación de OpenSSH sabe hacer, lo ofrezca o no.</p>
            <div class="callout callout-warn">
                <div class="callout-label">// SSHD_CONFIG</div>
                Si <code>KexAlgorithms</code> está fijado explícitamente en <code>sshd_config</code> — por una guía de fortificación, una plantilla de cumplimiento o una herramienta de gestión de configuración —, el servidor ofrece esa lista y nada más. Una lista escrita antes de que estos algoritmos existieran los desactiva en un servidor lo bastante nuevo como para tenerlos, y el número de versión no lo muestra.
            </div>`,

  doc_legacy_ciphers: `
            <h2>// CIFRADOS HEREDADOS</h2>
            <p>Algunos servidores más antiguos — equipos de red, dispositivos embebidos o sistemas con versiones obsoletas de OpenSSH — solo soportan algoritmos de cifrado que los clientes SSH modernos ya no anuncian por defecto.</p>
            <p>Al activar el interruptor <strong>Permitir cifrados heredados</strong> en la configuración del host, SSHBorg añade los siguientes algoritmos a la lista de negociación:</p>
            <h3>Algoritmos añadidos</h3>
            <ul>
                <li><strong>Cifrados:</strong> <code>aes128-cbc</code>, <code>aes192-cbc</code>, <code>aes256-cbc</code>, <code>3des-cbc</code></li>
                <li><strong>Intercambio de claves:</strong> <code>diffie-hellman-group14-sha1</code>, <code>diffie-hellman-group-exchange-sha1</code>, <code>diffie-hellman-group1-sha1</code></li>
                <li><strong>Tipo de clave de host:</strong> <code>ssh-dss</code> (DSA 1024-bit)</li>
            </ul>
            <p>Los algoritmos añadidos van al final de la lista, y el servidor toma el primer nombre de la lista de SSHBorg que también soporta (véase <a href="#encryption">Cifrado de la conexión</a>), así que activar esta opción no debilita las conexiones a servidores modernos: solo se llega a los algoritmos heredados cuando el servidor no puede ofrecer nada mejor.</p>
            <div class="callout callout-ios">
                <div class="callout-label">// iOS</div>
                En iOS las claves de host <code>ssh-dss</code> no están disponibles: la biblioteca SSH con la que se compila la app ya no incluye DSA, así que un servidor cuya única clave de host sea DSA no se puede alcanzar desde un iPhone o iPad, ni siquiera con esta opción activada.
            </div>
            <div class="callout callout-warn">
                <div class="callout-label">// NOTA DE SEGURIDAD</div>
                Los algoritmos de esta lista se consideran criptográficamente débiles. Active esta opción solo para servidores que no pueda actualizar.
            </div>`,

  doc_connection_drops: `
            <h2>// CAÍDAS DE CONEXIÓN Y MULTIPLEXORES DE TERMINAL</h2>
            <p>SSH es una conexión TCP activa entre tu teléfono y el servidor. Si la conexión se interrumpe — aunque sea por un segundo — la sesión y todo lo que se ejecutaba en ella se pierde.</p>
            <h3>Por qué caen las conexiones en móvil</h3>
            <p>Las redes móviles son especialmente propensas a las caídas de conexión por varias razones:</p>
            <ul>
                <li><strong>Cambios de dirección IP</strong> — al viajar o cambiar de antena, tu operador puede asignarte una nueva IP pública. Como las conexiones TCP están vinculadas a la dirección IP, la sesión SSH existente se invalida inmediatamente.</li>
                <li><strong>Cambio Wi-Fi ↔ datos móviles</strong> — cambiar entre una red Wi-Fi y datos móviles (o viceversa) cambia tu IP y rompe cualquier conexión TCP abierta.</li>
                <li><strong>Tiempos de espera por inactividad</strong> — los operadores y routers NAT suelen cerrar las conexiones inactivas tras unos minutos. Las sesiones activas pero silenciosas (observar logs, esperar entrada) son vulnerables.</li>
                <li><strong>Pérdida de señal</strong> — túneles, aparcamientos subterráneos o simplemente una señal débil pueden interrumpir brevemente la red, lo que es suficiente para matar una sesión.</li>
                <li><strong>Límites de Android en segundo plano</strong> — mientras hay una sesión abierta, SSHBorg mantiene un servicio en primer plano, con su propia notificación, así que Android ya no detiene las sesiones al cabo de un tiempo fijo: una sesión que dejas abierta sigue trabajando mientras usas otras apps. Todavía pueden terminarla el teléfono al recuperar memoria o el ahorro de batería que algunos fabricantes aplican a las apps en segundo plano — si tus sesiones se detienen solas, lo primero que conviene probar es excluir SSHBorg de la optimización de batería. Volviendo a abrir la app puedes reconectarte.</li>
                <li><strong>iOS suspende las apps en segundo plano</strong> — unos treinta segundos después de que SSHBorg sale de la pantalla, iOS la suspende y sus conexiones se cortan. Al volver, SSHBorg se reconecta sola (pidiendo la contraseña solo si no hay una guardada) y marca el punto en la salida: es una shell nueva, y lo que se ejecutaba en la anterior se ha perdido. En iOS, un multiplexor es la única forma de mantener un trabajo en marcha mientras usas otra app.</li>
            </ul>
            <div class="callout callout-warn">
                <div class="callout-label">// IMPORTANTE</div>
                Si estás ejecutando un comando largo (una compilación, una copia de seguridad, una migración de base de datos) directamente en el terminal SSH y la conexión cae, el comando se interrumpe inmediatamente. Cualquier trabajo parcial puede quedar en un estado inconsistente.
            </div>
            <h3>La solución: tmux o screen</h3>
            <p>Un multiplexor de terminal ejecuta una sesión persistente <em>en el servidor</em>, completamente independiente de tu conexión SSH. Si la conexión cae, la sesión y todo lo que ejecuta sigue funcionando. Al reconectarte, te reincorporas y encuentras todo exactamente como lo dejaste.</p>
            <p>Es el hábito más útil para quien gestiona servidores desde el teléfono.</p>
            <h3>Inicio rápido con tmux</h3>
            <p><code>tmux</code> está disponible en la mayoría de distribuciones Linux modernas y es la opción recomendada.</p>
            <pre><code># Iniciar una nueva sesión con nombre
tmux new -s work

# Desconectarse de la sesión (dejarla en ejecución)
Ctrl+B, luego D

# Listar sesiones en ejecución
tmux ls

# Reconectarse a una sesión
tmux attach -t work

# Reconectarse a la sesión más reciente
tmux attach</code></pre>
            <h3>Inicio rápido con screen</h3>
            <p><code>screen</code> es más antiguo pero disponible en prácticamente cualquier sistema Unix, incluyendo imágenes mínimas donde tmux puede no estar instalado.</p>
            <pre><code># Iniciar una nueva sesión con nombre
screen -S work

# Desconectarse de la sesión
Ctrl+A, luego D

# Listar sesiones en ejecución
screen -ls

# Reconectarse a una sesión
screen -r work</code></pre>
            <h3>Flujo de trabajo recomendado en móvil</h3>
            <ol class="steps">
                <li>Conéctate al servidor con SSHBorg.</li>
                <li>Inicia o reconéctate inmediatamente a una sesión tmux/screen: <code>tmux attach || tmux new -s main</code></li>
                <li>Ejecuta tus comandos dentro del multiplexor.</li>
                <li>Si la conexión cae, simplemente vuelve a conectarte — tu sesión sigue ahí.</li>
            </ol>
            <div class="callout callout-info">
                <div class="callout-label">// CONSEJO</div>
                Puedes añadir <code>tmux attach || tmux new -s main</code> a tu <code>~/.bashrc</code> o <code>~/.zshrc</code> en el servidor para que una sesión de multiplexor se inicie automáticamente cada vez que inicies sesión a través de SSHBorg.
            </div>`,

  doc_mosh: `
            <h2>// MOSH (EXPERIMENTAL)</h2>
            <p>Mosh es una segunda forma de transportar el terminal. En lugar de enviar la salida del servidor por la conexión SSH, mantiene el terminal <em>en el servidor</em> y envía al teléfono una imagen de cómo se ve la pantalla, por UDP. Como ya nada está atado a una conexión TCP, la sesión sobrevive a lo que normalmente la termina: un cambio de IP, el paso de Wi-Fi a datos móviles, un túnel, un teléfono que se quedó dormido en el bolsillo. Vuelves y la sesión simplemente está ahí.</p>
            <p>Hay un límite que conviene conocer antes de confiar en esto: una sesión se queda en la familia de direcciones con la que nació. <code>mosh-server</code> escucha en la única dirección por la que llegó la conexión SSH, así que una sesión hecha por IPv6 no puede seguirte a una red sin IPv6, y lo mismo vale al contrario en una red móvil que solo tiene IPv6. El ajuste <strong>IPv4 / IPv6</strong> del editor de hosts está precisamente para esto: elige la familia que tus redes tienen en común y la sesión podrá pasar de una a otra.</p>
            <p>SSHBorg no sustituye SSH por mosh. SSH sigue iniciando la sesión, arranca el servidor mosh y <strong>se queda abierto</strong>, que es lo que mantiene funcionando SFTP, el reenvío de puertos, el reenvío del agente y las sugerencias de comandos en el mismo host mientras el terminal viaja por UDP.</p>
            <p>Esa mitad, eso sí, es SSH normal, así que no sobrevive a lo que sobrevive mosh: un cambio de red se lleva la conexión SSH, y el SFTP, un reenvío de puertos o las sugerencias de comandos en ese host dejan de funcionar hasta que lo vuelvas a abrir. El terminal sigue.</p>
            <h3>Qué necesita el servidor</h3>
            <ul>
                <li><strong>mosh instalado</strong> — el programa <code>mosh-server</code> debe estar en el servidor. En casi todas las distribuciones el paquete se llama <code>mosh</code>.</li>
                <li><strong>Una configuración regional UTF-8</strong> — mosh se niega a arrancar sin ella, porque tiene que interpretar él mismo el contenido del terminal.</li>
                <li><strong>UDP entrante, puertos 60001–60999</strong> — el servidor debe ser alcanzable en ellos desde tu teléfono. Es el requisito que las redes de hoteles, campus y empresas suelen bloquear.</li>
            </ul>
            <h3>Cómo activarlo</h3>
            <p>Abre el editor del host y activa <strong>Mosh</strong>: está con los interruptores de conexión, justo encima de sus tres ajustes. Es por host y está desactivado por defecto: en los hosts que dejes como están no cambia nada. Está marcado como experimental porque es nuevo, no porque esté sin terminar.</p>
            <div class="callout callout-warn">
                <div class="callout-label">// BATERÍA</div>
                Una sesión mosh envía un paquete pequeño cada tres segundos aproximadamente mientras el servidor responde, y es eso lo que le permite notar al instante un cambio de red. Es más radio de la que usa una sesión SSH normal, y en un teléfono cuesta batería. Mientras no hay contacto esos paquetes se espacian por sí solos, así que un corte no cuesta lo que cuesta una conversación. Para los hosts donde no lo necesites, déjalo desactivado.
            </div>
            <h3>Cuánto sobrevive una sesión sin contacto</h3>
            <p>Una sesión mosh no muere cuando el teléfono pierde la red: se queda donde está, en el servidor, y continúa cuando el teléfono vuelve. Cuánto espera lo decides tú, en <strong>Ajustes → Tiempo de espera de la sesión mosh</strong>: desde una hora, el valor por omisión, hasta un día.</p>
            <p>La cifra es la del <strong>servidor</strong>: cuánto mantiene <code>mosh-server</code> la sesión, y el shell que hay dentro, después de dejar de oír este teléfono. La aplicación se rinde cinco minutos antes, porque esperar más que el servidor sería esperar una sesión que ya ha terminado.</p>
            <p>El precio de una duración larga no es la batería sino el servidor: una sesión que olvidas mantiene en pie un <code>mosh-server</code> y su shell, con lo que estuviera ejecutándose dentro, todo ese tiempo. Una hora es la elección prudente; súbela si quieres cerrar el teléfono por la noche y encontrar la sesión por la mañana, sabiendo que eso es lo que aceptas.</p>
            <p>Mientras falta el contacto, los paquetes de presencia se espacian por sí solos — de tres segundos a uno por minuto, cuanto más dura el silencio — así que una sesión que puede durar horas no cuesta horas de radio. En cuanto escribes algo vuelven a empezar: la vuelta no espera a la ralentización.</p>
            <h3>Qué cambia en el terminal</h3>
            <p><strong>El historial es parcial, y el motivo es mosh.</strong> Con SSH, todo lo que el servidor ha impreso pasa por tu teléfono, así que puede guardarse por completo. Con mosh solo viaja la pantalla, y una línea llega al historial únicamente cuando el otro extremo expresa el cambio como un <em>desplazamiento</em>, algo que sabe hacer hasta de una pantalla entera de una vez. Un comando a la vez es exactamente eso, y el historial se llena como cabría esperar. Más rápido que eso y lo que llega es la pantalla redibujada: el registro de una compilación, un <code>cat</code> de un archivo largo, un listado largo no dejan nada. Las líneas intermedias nunca llegaron al teléfono, así que ninguna aplicación puede ir a buscarlas. El gesto de desplazamiento no es el problema; simplemente hay menos por encima de la pantalla que con SSH.</p>
            <p>Para un historial con el que contar sobre mosh, usa <strong>tmux</strong> en el servidor y desplázate en su modo de copia: guarda las líneas donde se imprimen.</p>
            <p><strong>No se escribe más rápido.</strong> Mosh es famoso por su eco local instantáneo, que SSHBorg todavía no hace: una tecla sigue yendo al servidor y volviendo. Medido en un teléfono en la misma red, escribir con mosh es más o menos igual de rápido que con SSH. Lo que se gana es que la sesión no muere.</p>
                        <p><strong>Un programa a pantalla completa deja su pantalla ahí.</strong> Por SSH, salir de <code>htop</code> o de un editor devuelve de golpe lo que había debajo: es la pantalla alternativa del terminal, y mosh no la transporta. Por mosh el terminal vive en el servidor, así que lo que el programa pintó sigue ahí al salir, colores incluidos. <code>clear</code> lo arregla.</p>
            <h3>Mosh a través de un bastión</h3>
            <p>Mosh no se puede encapsular. Un salto es un canal dentro de una conexión SSH, y mosh no tiene canales: lleva la pantalla de un terminal por UDP y nada más. Un host al que solo se llega a través de un bastión, por tanto, no se puede alcanzar por mosh — y no solo aquí: tampoco puede el cliente original de mosh, porque el UDP tiene que viajar directamente entre el teléfono y el destino, mientras un bastión reenvía TCP.</p>
            <p>Así que SSHBorg da la vuelta al planteamiento, que es lo que recomienda la propia documentación de mosh: <strong>mosh hasta el bastión</strong> y, desde ahí, un único comando <code>ssh</code> hacia dentro. El terminal vive entonces en una máquina cuya red no cambia nunca, y tu paso del Wi-Fi a los datos solo toca el tramo que mosh protege.</p>
            <p>Hacen falta dos fichas de host y ningún ajuste nuevo:</p>
            <ol class="steps">
                <li>En la <strong>ficha del bastión</strong>, activa Mosh.</li>
                <li>En la <strong>ficha del destino</strong>, elige ese bastión como primer salto de la cadena, igual que en cualquier cadena.</li>
            </ol>
            <p>El interruptor del bastión es toda la decisión. El Mosh del destino queda desactivado y no disponible — un host con cadena no puede tener mosh propio — y la sección de hosts de salto dice qué va a ocurrir en su lugar. Al conectar, el terminal llega al bastión por mosh y SSHBorg escribe dentro la línea <code>ssh</code>: ves el comando en pantalla, como si lo hubieras escrito tú.</p>
            <p>Todo lo demás se deriva de que el salto hacia dentro lo ejecuta el bastión y no el teléfono:</p>
            <ul>
                <li><strong>Los ajustes de mosh que cuentan son los del bastión</strong>: su familia de direcciones, sus puertos UDP, su comando <code>mosh-server</code>. Los del destino no se leen nunca, porque allí no se arranca ningún servidor mosh.</li>
                <li><strong>Las contraseñas se piden en el terminal.</strong> Al ssh del bastión no se le puede pasar una contraseña que guarda SSHBorg, así que la pide él y tú respondes en pantalla. También significa que un salto más allá del bastión no necesita nada guardado: el selector muestra con qué entra cada host, y un salto sin nada guardado se puede elegir igualmente. La contraseña del propio bastión sí se usa con normalidad: ese salto lo marca el teléfono.</li>
                <li><strong>La clave de host del destino la comprueba el bastión</strong>, contra su <code>known_hosts</code> y no contra la que SSHBorg había fijado. La primera vez su pregunta aparece en el terminal y respondes ahí.</li>
                <li><strong>El SFTP no cambia.</strong> La pestaña de archivos abre su propia sesión SSH por toda la cadena, exactamente como antes, porque esa sí se puede encapsular.</li>
                <li><strong>La redirección de puertos sale del bastión.</strong> Una regla que nombra una máquina la alcanza como siempre; una regla que dice <code>localhost</code> ahora significa el bastión, no el host que hay detrás.</li>
            </ul>
            <p>Si mosh no puede arrancar en el bastión aparece la elección de siempre — seguir por SSH o salir — y al seguir la cadena se recorre igual, solo sin la protección de mosh.</p>
            <div class="callout callout-info">
                <div class="callout-label">// CONSEJO</div>
                ¿Quieres el mismo bastión de las dos maneras? Duplica su ficha y deja Mosh desactivado en la copia: una cadena que empieza en la copia se encapsula como siempre, y una que empieza en el original se recorre desde él por mosh.
            </div>
            <h3>Cuando no puede arrancar</h3>
            <p>SSHBorg nunca recurre a SSH en silencio. Si el servidor mosh no puede arrancar, o si por UDP no vuelve nada, te dice cuál de las dos cosas ha pasado y ofrece dos opciones: continuar con SSH — el inicio de sesión ya está hecho, así que no cuesta nada — o salir. Tres de las cuatro causas posibles están en el servidor, y el mensaje nombra la que tienes.</p>
            <div class="callout callout-info">
                <div class="callout-label">// CONSEJO</div>
                Mosh no sustituye a tmux. Mantiene viva una sesión a través de los cambios de red; tmux mantiene vivo tu <em>trabajo</em> a través de todo lo demás, incluido el cierre de la aplicación o el reinicio del teléfono. Juntos son la disposición más sólida: mosh para llegar al servidor, y dentro de tmux todo lo que sea largo.
            </div>`,

  doc_jump_hosts: `
            <h2>// JUMP HOSTS</h2>
            <p>Un jump host (también llamado bastion host) es un servidor intermedio a través del cual debes pasar para llegar a un servidor de destino no accesible directamente desde internet. SSHBorg admite cadenas de salto simples y multi-salto de forma nativa.</p>
            <h3>Configurar un jump host en SSHBorg</h3>
            <ol class="steps">
                <li>Añade el servidor bastión como host normal en SSHBorg (p. ej. <em>bastion</em>).</li>
                <li>Añade el servidor de destino como otro host.</li>
                <li>En los ajustes del host de destino, establece <strong>Jump host</strong> en el bastión creado.</li>
                <li>Activa <strong>Reenvío de agente</strong> en la entrada del bastión — esto permite que tu clave se reenvíe a través del bastión para autenticarse en el destino.</li>
            </ol>
            <div class="callout callout-info">
                <div class="callout-label">// CÓMO FUNCIONA</div>
                SSHBorg establece primero una conexión SSH al bastión y luego abre un canal TCP reenviado a través de él hacia el servidor de destino. La clave privada nunca sale del teléfono — el bastión solo actúa como proxy del flujo cifrado.
            </div>
            <h3>Cadenas multi-salto</h3>
            <p>Si necesitas saltar a través de más de un servidor intermedio (p. ej. internet → bastión → dmz → destino), crea una entrada para cada salto y encadénalas:</p>
            <ul>
                <li><strong>bastion</strong> — sin jump host, reenvío de agente activo</li>
                <li><strong>dmz</strong> — jump host = bastion, reenvío de agente activo</li>
                <li><strong>target</strong> — jump host = dmz</li>
            </ul>
            <div class="callout callout-warn">
                <div class="callout-label">// IMPORTANTE</div>
                El reenvío de agente debe estar activado en <em>cada salto intermedio</em>, no solo en el primero. Sin él, la cadena de autenticación se rompe y la conexión al servidor final fallará con un error "permission denied".
            </div>
            <h3>Configuración manual equivalente (como referencia)</h3>
            <p>La configuración equivalente en un <code>~/.ssh/config</code> de escritorio tiene este aspecto:</p>
            <pre><code>Host bastion
    HostName bastion.example.com
    User admin
    ForwardAgent yes

Host target
    HostName 10.0.1.50
    User ubuntu
    ProxyJump bastion
    ForwardAgent yes</code></pre>
            <p>Con esta configuración, <code>ssh target</code> en tu portátil salta de forma transparente a través del bastión.</p>
            <h3>Requisitos del cortafuegos</h3>
            <ul>
                <li>Tu teléfono debe poder llegar al bastión en su puerto SSH (normalmente el 22).</li>
                <li>El bastión debe poder llegar al destino en su puerto SSH.</li>
                <li>El destino <em>no</em> necesita ser accesible directamente desde tu teléfono.</li>
            </ul>`,

  doc_sessions: `
            <h2>// SESIONES MÚLTIPLES</h2>
            <p>SSHBorg te permite mantener abiertas varias sesiones de terminal SSH y gestor de archivos SFTP al mismo tiempo, incluso hacia servidores diferentes.</p>
            <ul>
                <li>Pulsa un host para abrir un terminal, o elige <strong>Archivos</strong> en su menú para abrir el gestor de archivos. Si el host ya tiene sesiones abiertas, el mismo menú abre otras nuevas.</li>
                <li>Cambia entre sesiones abiertas con las pestañas bajo el terminal; un host con varias sesiones abre un selector numerado.</li>
                <li>Las sesiones permanecen activas en segundo plano mientras se mantenga la conexión de red — en iOS solo durante poco tiempo, consulta <a href="#connection-drops">Caídas de conexión</a>.</li>
                <li>La lista de hosts muestra un pequeño indicador junto a cada host con el número de sesiones SSH y SFTP activas, para ver de un vistazo qué está abierto.</li>
            </ul>
            <div class="callout callout-info">
                <div class="callout-label">// CONSEJO</div>
                Los comandos de larga duración (compilaciones, copias de seguridad, seguimiento de logs) siguen ejecutándose aunque cambies a otra sesión. Usa un multiplexor de terminal como <code>tmux</code> o <code>screen</code> en el servidor si quieres que sobrevivan incluso a una caída de la conexión SSH.
            </div>`,

  doc_security: `
            <h2>// SEGURIDAD DE LA APP</h2>
            <h3>Bloqueo de la app</h3>
            <p>Elige cómo se protege la app en <strong>Ajustes → Seguridad → Bloqueo de la app</strong>: <strong>Ninguno</strong> (predeterminado), <strong>Solo biométrico</strong> (huella dactilar o reconocimiento facial), <strong>Bloqueo del dispositivo</strong> (el PIN, el patrón o la contraseña del dispositivo, además de la biometría) o un <strong>PIN o frase de contraseña</strong> en la app. Cuando hay un bloqueo activo, SSHBorg requiere autenticación antes de mostrar cualquier host, credencial o dato de sesión. Si la autenticación se rechaza, o la cancelas, la app permanece en su propia pantalla de bloqueo con un botón para volver a intentarlo: no se cierra, así que las sesiones que tenías abiertas siguen ahí al desbloquear.</p>
            <p>El <strong>PIN o frase de contraseña</strong> en la app funciona en cualquier dispositivo, incluso sin hardware biométrico ni un bloqueo de pantalla del sistema, por lo que es la opción adecuada en una Android TV. Para cambiarlo o quitarlo se pide primero el actual. No se puede recuperar si se olvida: tendrías que borrar los datos de la app o reinstalarla, así que guarda una copia de seguridad de tus hosts.</p>
            <p>Puedes establecer un tiempo de espera por inactividad — tras ese tiempo en segundo plano, la app se bloquea automáticamente.</p>
            <div class="callout callout-ios">
                <div class="callout-label">// iOS</div>
                El bloqueo ofrece <strong>Ninguno</strong>, <strong>Solo biométrico</strong> (Face ID o Touch ID) y <strong>Bloqueo del dispositivo</strong> (el código del dispositivo o la biometría). No hay PIN ni frase de contraseña en la app.
            </div>
            <h3>Protección de capturas de pantalla</h3>
            <p>Por defecto, SSHBorg bloquea las capturas de pantalla y la grabación de pantalla para evitar que el contenido sensible del terminal se filtre a través de la pantalla de apps recientes o herramientas de captura.</p>
            <p>Si necesitas hacer una captura (p. ej. para compartir una salida del terminal), puedes desactivar temporalmente la protección en <strong>Ajustes → Seguridad → Permitir capturas</strong>.</p>
            <div class="callout callout-ios">
                <div class="callout-label">// iOS</div>
                iOS no permite que una app bloquee capturas ni grabaciones de pantalla, así que este ajuste no existe. Con un bloqueo de la app activado, SSHBorg cubre su contenido en cuanto sale de la pantalla, de modo que hosts y terminales no aparecen en el selector de apps.
            </div>
            <h3>Almacenamiento de credenciales</h3>
            <p>Con <strong>Cifrar datos sensibles</strong> activado (consulta <a href="#ssh-keys">Claves SSH</a>), las contraseñas y las claves privadas se guardan cifradas con una clave protegida en el <strong>Android Keystore</strong> — respaldado por hardware en Android 10+ — o, en iOS, en el <strong>Llavero</strong>, restringida a este dispositivo. Las credenciales nunca se escriben en almacenamiento externo ni se transmiten a ningún lugar.</p>
            <div class="callout callout-warn">
                <div class="callout-label">// NOTA SOBRE COPIAS DE SEGURIDAD</div>
                Como la clave de cifrado nunca sale del hardware seguro del dispositivo, las claves <strong>no se pueden restaurar</strong> desde una copia de seguridad en la nube o del dispositivo y no se transferirán automáticamente a un nuevo teléfono. Antes de cambiar de dispositivo, asegúrate de autorizar una nueva clave generada en el nuevo dispositivo en todos tus servidores.
            </div>
            <h3>La configuración más segura</h3>
            <p>Cada pieza anterior sirve por sí sola. Juntas son lo más seguro que ofrece la app, y son dos minutos:</p>
            <ol>
                <li>Activa <strong>Ajustes → Seguridad → Cifrar datos sensibles</strong>.</li>
                <li>Pon el bloqueo de la app en <strong>Solo biométrico</strong> — o en <strong>PIN o contraseña</strong> si prefieres no depender de la biometría del teléfono.</li>
                <li>Pon el tiempo de espera del bloqueo en <strong>Inmediatamente</strong>, o como máximo <strong>30 segundos</strong>.</li>
                <li>Genera una clave nueva en la app, con un nombre que diga de qué dispositivo es.</li>
                <li>Autoriza esa clave en tus servidores y úsala en lugar de la contraseña.</li>
            </ol>
            <p>Una clave generada en el teléfono nunca ha existido en otro sitio: no hay una copia más antigua que pudiera haberse filtrado, ni nada que limpiar en otra máquina. Una clave por dispositivo también significa que perder el teléfono cuesta una línea en <code>authorized_keys</code> — la quitas y los demás dispositivos siguen funcionando, y por eso conviene elegir bien el nombre.</p>
            <p>Lo que nada de esto puede hacer: si el teléfono está comprometido, esa clave lo está con él, sea lo que sea lo que la proteja en el disco. Tampoco la salvaría una frase de contraseña — quien puede leer el almacenamiento de la app también puede leer lo que escribes. Por eso SSHBorg pide la frase de una clave una sola vez, al importarla, y guarda la clave abierta en lugar de conservar la frase (véase <a href="#ssh-keys">Claves SSH</a>).</p>`,

  doc_android_tv: `
            <h2>// ANDROID TV</h2>
            <p>SSHBorg funciona en Android TV y Google TV. Se maneja con el D-pad del mando, pero al ser una app con mucho texto, un teclado físico marca una gran diferencia.</p>
            <h3>Navegar con el mando</h3>
            <ul>
                <li><strong>Flechas del D-pad</strong> — mueven el foco entre filas y controles.</li>
                <li><strong>OK (centro)</strong> — la acción principal: conectar a un host, abrir una carpeta, descargar un archivo, expandir un grupo. En el terminal abre el teclado en pantalla.</li>
                <li><strong>Atrás</strong> — subir un nivel o salir de la pantalla.</li>
            </ul>
            <h3>Abrir el menú de una fila</h3>
            <p>Para renombrar, eliminar, editar, duplicar o descargar desde una fila, abre su menú: pulsa la <strong>tecla Menú (opciones)</strong> del mando sobre la fila enfocada, o <strong>mantén pulsado OK</strong> (pulsación larga). OK por sí solo ejecuta la acción principal, no el menú.</p>
            <h3>Escribir: usa un teclado físico</h3>
            <p>Se recomienda encarecidamente un <strong>teclado físico — USB o Bluetooth</strong> (Android TV admite ambos), y es prácticamente imprescindible para el terminal. Con él, los campos de texto y la shell funcionan con normalidad.</p>
            <p>Sin él, el teclado en pantalla sirve para entradas cortas: enfoca un campo, pulsa OK para abrirlo, escribe y pulsa <strong>OK / Ir</strong> en el teclado para confirmar — en la solicitud de contraseña esto conecta directamente. Escribir comandos de shell con el teclado en pantalla, sin embargo, es poco práctico. En el terminal ese teclado se abre con OK y se cierra con Atrás.</p>
            <h3>Bloquear la app en un TV</h3>
            <p>Un TV normalmente no tiene lector de huellas ni bloqueo de pantalla, así que protege la app con el bloqueo integrado por <strong>PIN o frase de contraseña</strong> (Ajustes → Seguridad) — funciona por completo con el mando o un teclado. Consulta <a href="#security">Seguridad de la app</a>.</p>`,

  doc_licenses: `
            <h2>// LICENCIAS DE CÓDIGO ABIERTO</h2>
            <p>SSHBorg es software libre, publicado bajo la <strong>GNU General Public License v3</strong>. Su código fuente está en GitHub, tanto para la app de Android como para la de iOS. Utiliza las siguientes bibliotecas, cada una con su propia licencia:</p>
            <ul>
                <li><a href="https://github.com/mwiede/jsch" target="_blank" rel="noopener"><strong>mwiede/JSch</strong></a> — el protocolo SSH en Android — licencia tipo BSD</li>
                <li><a href="https://www.bouncycastle.org" target="_blank" rel="noopener"><strong>Bouncy Castle</strong></a> — la criptografía en Android — licencia tipo MIT</li>
                <li><a href="https://github.com/Rosemoe/sora-editor" target="_blank" rel="noopener"><strong>sora-editor</strong></a> — el componente de edición de texto para modificar archivos en el servidor, en Android — GNU LGPL v2.1</li>
                <li><a href="https://libssh2.org" target="_blank" rel="noopener"><strong>libssh2</strong></a> — el protocolo SSH en iOS — licencia BSD</li>
            </ul>
            <p>Ninguna se conecta a nada por su cuenta: las únicas direcciones que contacta SSHBorg son los servidores que tú le indicas, y sshborg.com cuando pulsas un enlace. No hay bibliotecas de analítica, ni de publicidad, ni rastreadores de ningún tipo.</p>`,

  doc_backup: `
            <h2>// COPIA DE SEGURIDAD DE LA CONFIGURACIÓN</h2>
            <p>SSHBorg puede exportar e importar configuraciones de hosts y ajustes de la app como archivo JSON. Esto permite transferir la lista de servidores a otro dispositivo o conservar una copia de seguridad portátil de tu configuración.</p>
            <div class="callout callout-warn">
                <div class="callout-label">// IMPORTANTE</div>
                La copia de seguridad incluye las configuraciones de los hosts y los ajustes de la app (terminal, apariencia, comportamiento). <strong>Las contraseñas y las claves SSH nunca se exportan</strong> — el material de la clave debe configurarse de nuevo en un dispositivo nuevo. No obstante, la copia registra el <em>nombre</em> de la clave que usa cada host: si vuelves a crear una clave con el mismo nombre antes de importar, sus hosts se vuelven a vincular automáticamente. El bloqueo de la aplicación tampoco viaja: el PIN o la frase de contraseña y el ajuste biométrico se configuran de nuevo en el dispositivo nuevo.
            </div>
            <h3>Exportar</h3>
            <p>Ve a <strong>Ajustes → Copia de seguridad → Exportar copia</strong>. Elige dónde guardar el archivo usando el selector de archivos del sistema. El archivo se llama <code>sshborg_backup.json</code> (<code>sshborg-backup-</code><em>fecha</em><code>.json</code> en iOS) por defecto.</p>
            <h3>Importar</h3>
            <p>Ve a <strong>Ajustes → Copia de seguridad → Importar copia</strong>. Selecciona el archivo <code>.json</code> exportado previamente (o creado manualmente). SSHBorg lo fusionará con la lista de hosts existente:</p>
            <ul>
                <li>Los hosts cuyo <strong>nombre</strong> coincide con una entrada existente se <strong>actualizan</strong>.</li>
                <li>Los hosts con un nombre nuevo se <strong>añaden</strong>.</li>
                <li>Los hosts no presentes en el archivo permanecen <strong>sin cambios</strong>.</li>
                <li>Un host actualizado conserva su contraseña, clave y clave de host aceptada — la copia nunca las contiene.</li>
                <li>Un host sin clave se vincula a una clave cuyo nombre coincide con el <code>keyLabel</code> exportado, si existe; de lo contrario, el campo se ignora.</li>
                <li>Un host actualizado conserva los datos de uso que ya tiene este dispositivo — última conexión, contador y posición manual; el archivo solo rellena lo que falta.</li>
</ul>
            <h3>Formato JSON</h3>
            <p>El archivo exportado es un objeto JSON estándar. También puedes crearlo manualmente para importar en bloque una lista de servidores desde otra fuente.</p>
            <pre><code>{
  "version": 11,
  "exported_at": "2026-05-14T10:00:00Z",
  "groups": [
    { "name": "Producción", "color": -1754827, "position": 0 }
  ],
  "hosts": [
    {
      "label":           "Mi VPS",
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
      "keyLabel":         "Clave de mi VPS",
      "group":           "Producción"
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
            <p>El objeto <code>settings</code> (opcional) contiene los ajustes de la app y se escribe automáticamente al exportar; puedes omitirlo si creas el archivo a mano.</p>
            <h3>Referencia de campos</h3>
            <ul>
                <li><code>label</code> — nombre mostrado en SSHBorg. Se usa como clave única para la fusión al importar. <strong>Obligatorio.</strong></li>
                <li><code>hostname</code> — dirección o IP del servidor (IPv4 o IPv6). <strong>Obligatorio.</strong></li>
                <li><code>port</code> — puerto SSH. Por defecto: <code>22</code>.</li>
                <li><code>username</code> — usuario de inicio de sesión. <strong>Obligatorio.</strong></li>
                <li><code>agentForwarding</code> — <code>true</code> para habilitar el reenvío del agente SSH. Por defecto: <code>false</code>.</li>
                <li><code>jumpMode</code> — <code>"simple"</code> (usa el texto de <code>jumpHosts</code>) o <code>"host_list"</code> (usa IDs internos de SSHBorg). Usa <code>"simple"</code> al crear el archivo manualmente.</li>
                <li><code>jumpHosts</code> — jump hosts separados por comas en formato <code>[usuario@]host[:puerto]</code>. Solo se usa cuando <code>jumpMode</code> es <code>"simple"</code>.</li>
                <li><code>portForwardings</code> — reglas de reenvío separadas por saltos de línea en sintaxis SSH, <code>-L</code> (por defecto) o <code>-R</code>, p. ej. <code>"8080:localhost:8080\\n-R 9000:localhost:3000"</code>.</li>
                <li><code>sftpStartMode</code> — directorio de inicio SFTP: <code>"last"</code> (recordar el último visitado), <code>"fixed"</code> (usar siempre <code>sftpStartDir</code>), <code>"home"</code> (directorio principal del servidor). Por defecto: <code>"last"</code>.</li>
                <li><code>sftpStartDir</code> — ruta a usar cuando <code>sftpStartMode</code> es <code>"fixed"</code>.</li>
                <li><code>sftpShowHidden</code> — <code>true</code> para mostrar los archivos ocultos (dotfiles, nombres que empiezan por ".") en el explorador SFTP de este host. Predeterminado <code>false</code>.</li>
                <li><code>allowLegacyCiphers</code> — <code>true</code> para habilitar los algoritmos heredados descritos más arriba. Por defecto <code>false</code>.</li>
                <li><code>mosh</code> — <code>true</code> para llevar el terminal de este host por mosh. Necesita <code>mosh-server</code> en el servidor. Predeterminado: <code>false</code>.</li>
                <li><code>moshFamily</code> — sobre qué familia de direcciones se hace la sesión: <code>"auto"</code>, <code>"ipv4"</code> o <code>"ipv6"</code>. Una sesión se queda en la familia en la que nació, así que es este campo el que le permite seguirte entre redes. Predeterminado: <code>"auto"</code>.</li>
                <li><code>moshPorts</code> — los puertos UDP entre los que <code>mosh-server</code> puede elegir, como <code>60001-60999</code> o un puerto único. Si se omite, mosh usa su propio rango de mil.</li>
                <li><code>moshCommand</code> — qué ejecutar en el servidor cuando <code>mosh-server</code> no es lo que una shell no interactiva encuentra en su PATH.</li>
                <li><code>clipboardWrite</code> — <code>true</code> para permitir que los programas de este host pongan texto en el portapapeles del dispositivo, con <code>OSC 52</code>. Desactivado en todo host que no lo diga, incluidos los de una copia escrita antes de que este campo existiera: concede algo a una máquina, así que un silencio solo puede significar no.</li>
                <li><code>keyLabel</code> — nombre de la clave SSH que usa este host. Al importar, si existe una clave con este nombre se vincula al host; de lo contrario, el campo se ignora. La clave en sí nunca se incluye en la copia.</li>
                <li><code>group</code> — nombre del grupo al que pertenece el host. Los grupos se listan en el array <code>groups</code> del nivel superior, con <code>name</code> y <code>color</code> (ARGB como entero de 32 bits con signo). Si un host hace referencia a un grupo que no está en el array, se crea automáticamente con un color por defecto — al escribir el archivo a mano puedes omitir el array.</li>
                <li><code>color</code> — color opcional del host (ARGB como entero de 32 bits con signo). Prevalece sobre el color del grupo.</li>
                            <li><code>position</code> — lugar del host en el orden manual, contado dentro de su propia sección (el bloque sin grupo o un grupo). Si se omite, el host se añade al final. Los grupos tienen su propia <code>position</code> en el array <code>groups</code>.</li>
                <li><code>lastConnected</code> — momento de la última conexión, en milisegundos desde la época Unix. Alimenta el orden «usados recientemente».</li>
                <li><code>connectCount</code> — cuántas sesiones de terminal se abrieron hacia este host. Alimenta el orden «más usados».</li>
            </ul>
            <div class="callout callout-info">
                <div class="callout-label">// CAMPOS OPCIONALES</div>
                Todos los campos excepto <code>label</code>, <code>hostname</code> y <code>username</code> son opcionales. Los campos omitidos adoptan sus valores por defecto.
            </div>`,

  // ── changelog.html ─────────────────────────────────────────────────────────
  nav_changelog:               'Historial de versiones',
  page_title_changelog:        'SSHBorg – Historial de versiones',
  meta_description_changelog:  'Historial de versiones de SSHBorg para {PLATFORM}: qué cambió en cada versión.',
  changelog_subtitle:          'Todas las versiones publicadas, de la más reciente.',
};
