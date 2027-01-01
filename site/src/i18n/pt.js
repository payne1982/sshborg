'use strict';
module.exports = {
  page_title:        'SSHBorg – Cliente SSH e SFTP para Android e iOS',
  meta_description:  'SSHBorg é um poderoso cliente SSH e SFTP para Android, iPhone e iPad. Gira os seus servidores de forma segura a partir do telemóvel com autenticação por chave, armazenamento cifrado e bloqueio biométrico.',

  nav_features:  'Funcionalidades',
  nav_security:  'Segurança',
  nav_guide:     'Guia do utilizador',
  nav_support:   'Problemas',
  nav_privacy:   'Privacidade',
  nav_tip:       'Apoiar o projeto',
  nav_contact:   'Contacto',

  hero_sub: 'Um poderoso cliente SSH &amp; SFTP para Android e iOS.<br>Gira os seus servidores em segurança, diretamente do telemóvel.',

  badge_no_ads:      'Sem publicidade',
  badge_no_tracking: 'Sem rastreamento',
  badge_no_cloud:    'Sem cloud',
  badge_free:        'Gratuito',
  badge_android:     'Android 9+',
  badge_ios: 'iOS 16+',

  cta_download:   'DOWNLOAD',
  cta_play:       'Google Play',
  cta_appgallery: 'AppGallery',
  cta_fdroid:     'F-Droid',
  cta_appstore: 'App Store',

  features_title: '// FUNCIONALIDADES',

  feat_terminal_title: 'TERMINAL SSH COMPLETO',
  feat_terminal_desc:  'Terminal interativo com emulação VT100/xterm, suporte UTF-8 completo e múltiplas sessões simultâneas.',
  feat_mosh_title:     'SESSÕES MOSH',
  feat_mosh_desc:      'Leve o terminal de um host por mosh: a sessão sobrevive a uma mudança de IP, à passagem do Wi-Fi para a rede móvel e a um telefone que ficou a dormir no bolso. Testado com mosh-server 1.4.0. Experimental, liga-se host a host.',
  feat_mosh_badge:     'Mosh 1.4.0',
  feat_sftp_title:     'GESTOR DE FICHEIROS SFTP',
  feat_sftp_desc:      'Navegue, carregue, descarregue, renomeie e elimine ficheiros nos seus servidores com um gestor de ficheiros intuitivo.',
  feat_keys_title:     'AUTENTICAÇÃO POR CHAVE SSH',
  feat_keys_desc:      'Gere chaves Ed25519, ECDSA e RSA diretamente no seu dispositivo. Sem palavras-passe.',
  feat_jump_title:     'SUPORTE JUMP HOST',
  feat_jump_desc:      'Ligue-se através de um ou mais hosts de bastião com tunelamento transparente. Reencaminhamento completo do agente SSH.',
  feat_biometric_title:'BLOQUEIO DA APP',
  feat_biometric_desc: 'Bloqueie a app com biometria ou o código do dispositivo — e no Android também com um PIN ou frase-passe na app, que funciona até na Android TV. Tempo limite configurável.',
  feat_multilingual_title: 'MULTILINGUE',
  feat_multilingual_desc:  'Disponível em inglês, italiano, francês, alemão, espanhol, português, ucraniano, russo, chinês e japonês.',
  feat_theme_title:    'TEMA ESCURO E CLARO',
  feat_theme_desc:     'Segue o tema do sistema ou deixa-o escolher. Perfeitamente legível em qualquer condição de iluminação.',
  feat_sessions_title: 'MÚLTIPLAS SESSÕES',
  feat_sessions_desc:  'Mantenha várias sessões SSH e SFTP abertas simultaneamente. Mude entre elas instantaneamente.',

  security_title: '// PRIVACIDADE BY DESIGN',
  security_desc:  'O SSHBorg nunca recolhe os seus dados. Tudo fica no seu dispositivo — credenciais, chaves, ligações.',

  sec_badge_keystore:   'Cifração por hardware do dispositivo',
  sec_badge_analytics:  'Sem análises',
  sec_badge_sdks:       'Sem SDKs de terceiros',
  sec_badge_screenshots:'Proteção do conteúdo no ecrã',
  sec_badge_opensource: 'Open source — GPL v3',

  security_pp_link: 'Ler a política de privacidade completa &rarr;',

  tip_title:  '// APOIAR O PROJETO',
  tip_desc:   'O SSHBorg é gratuito, sem publicidade e sem rastreamento. Se lhe poupar tempo, uma pequena contribuição ajuda a mantê-lo.',
  kofi_cta:        'Apoiar o projeto no Ko-fi',
  kofi_hero_cta:   'Apoiar o projeto',
  support_title: '// PROBLEMAS',
  support_desc: 'Encontrou um erro ou tem uma ideia? Abra uma issue no repositório da app que usa — ou simplesmente escreva-me.',
  support_issues_android: 'Issues Android',
  support_issues_ios: 'Issues iOS',

  footer_privacy: 'Privacidade',
  footer_issues:  'Erros &amp; Feedback',
  footer_source:  'Código fonte',
  footer_licenses: 'Licenças',
  footer_powered: 'Conectividade SSH fornecida por',

  page_title_docs:       'SSHBorg – Guia do utilizador',
  meta_description_docs: 'Guia operacional do SSHBorg para Android e iOS: chaves SSH, jump hosts, reencaminhamento de agente, sugestões de comandos, tmux e muito mais.',

  nav_home:           'Início',
  nav_getting_started:'Primeiros passos',
  nav_ssh_keys:       'Chaves SSH',
  nav_jump_hosts:     'Jump Hosts',
  nav_sftp:           'SFTP',
  nav_backup:         'Backup',

  doc_page_title:    '// GUIA DO UTILIZADOR',
  doc_page_subtitle: 'Guia operacional — o que fazer, passo a passo, para tirar o máximo partido do SSHBorg no Android e no iOS. Onde a app iOS é diferente, uma nota marcada iOS indica-o.',

  toc_title: '// CONTEÚDO',

  doc_toc: `            <li><a href="#adding-host">Adicionar um host</a></li>
            <li><a href="#host-groups">Grupos de hosts</a></li>
            <li class="sub"><a href="#host-groups">Ordem da lista</a></li>
            <li><a href="#sftp">Gestor de ficheiros SFTP</a></li>
            <li class="sub"><a href="#sftp">Navegação</a></li>
            <li class="sub"><a href="#sftp">Carregar e transferir</a></li>
            <li class="sub"><a href="#sftp">Seleção múltipla</a></li>
            <li class="sub"><a href="#sftp">Editar ficheiros</a></li>
            <li class="sub"><a href="#sftp">Editor hexadecimal</a></li>
            <li><a href="#ssh-keys">Chaves SSH</a></li>
            <li class="sub"><a href="#ssh-keys">Gerar uma chave</a></li>
            <li class="sub"><a href="#ssh-keys">Autorizar no servidor</a></li>
            <li class="sub"><a href="#ssh-keys">Segurança das chaves</a></li>
            <li><a href="#suggestions">Sugestões de comandos</a></li>
            <li class="sub"><a href="#suggestions">Como funciona</a></li>
            <li class="sub"><a href="#suggestions">Resolução de problemas</a></li>
            <li><a href="#terminal">Gestos do terminal</a></li>
            <li><a href="#terminal-settings">Definições do terminal</a></li>
            <li><a href="#extra-keys">Barra de teclas extra</a></li>
            <li><a href="#agent-forwarding">Reencaminhamento de agente</a></li>
            <li><a href="#encryption">Cifragem da ligação</a></li>
            <li class="sub"><a href="#encryption">Troca de chaves pós-quântica</a></li>
            <li class="sub"><a href="#encryption">Que servidores o fazem</a></li>
            <li><a href="#legacy-ciphers">Cifras legadas</a></li>
            <li><a href="#connection-drops">Quedas de ligação</a></li>
            <li class="sub"><a href="#connection-drops">tmux / screen</a></li>
            <li><a href="#mosh">Mosh (experimental)</a></li>
            <li class="sub"><a href="#mosh">O que o servidor precisa</a></li>
            <li class="sub"><a href="#mosh">Através de um bastião</a></li>
            <li><a href="#jump-hosts">Jump Hosts</a></li>
            <li class="sub"><a href="#jump-hosts">Cadeias multi-salto</a></li>
            <li><a href="#sessions">Sessões múltiplas</a></li>
            <li><a href="#security">Segurança da app</a></li>
            <li class="sub"><a href="#security">A configuração mais segura</a></li>
            <li><a href="#backup">Backup de configuração</a></li>
            <li><a href="#android-tv">Android TV</a></li>
            <li><a href="#licenses">Licenças open source</a></li>`,

  doc_adding_host: `
            <h2>// ADICIONAR UM HOST</h2>
            <p>Toque no botão <strong>+</strong> no ecrã de hosts para adicionar um novo servidor (no iOS abre um pequeno menu: escolha <em>Adicionar Host</em>).</p>
            <h3>Campos obrigatórios</h3>
            <ul>
                <li><strong>Hostname / IP</strong> — o endereço ou IP do servidor. São suportados IPv4 e IPv6.</li>
                <li><strong>Porta</strong> — predefinido como 22. Altere se o seu servidor usa uma porta SSH diferente.</li>
                <li><strong>Nome de utilizador</strong> — o utilizador Unix com que quer iniciar sessão (ex. <code>ubuntu</code>, <code>root</code>, <code>deploy</code>).</li>
                <li><strong>Autenticação</strong> — escolha entre palavra-passe ou chave SSH (recomendado).</li>
            </ul>
            <h3>Verificação da impressão digital do host</h3>
            <p>Na primeira ligação, o SSHBorg mostra a impressão digital do servidor e pede que a aceite. É uma verificação de segurança: garante que está a ligar à máquina correta e não a um impostor. Verifique se a impressão digital corresponde à fornecida pelo administrador do servidor antes de aceitar.</p>
            <p>Uma vez aceite, a impressão digital é guardada localmente. Se mudar numa ligação futura, o SSHBorg avisá-lo-á — pode indicar uma reconstrução do servidor, uma rotação de chaves ou um ataque man-in-the-middle.</p>
            <p>O aviso é inequívoco: uma linha em vermelho a dizer que esta não é a chave guardada para este host, a impressão digital da chave que o servidor acabou de apresentar e um botão que diz <strong>Substituir chave</strong> em vez de <em>Confiar</em>. Ao aceitar, a chave guardada é realmente substituída, pelo que a ligação seguinte volta a ser silenciosa; a um host de salto a pergunta é exatamente a mesma. Se não estava à espera da mudança, não aceite: pergunte primeiro a quem administra o servidor.</p>
            <div class="callout callout-info">
                <h3>A mensagem do servidor antes do início de sessão</h3>
            <p>Muitos servidores enviam uma mensagem antes de deixar entrar quem seja: um aviso legal, uma janela de manutenção, um número de referência a citar. O SSHBorg mostra-a acima do pedido de palavra-passe, para a poder ler antes de escrever, e fica à vista se a palavra-passe for recusada e pedida de novo.</p>
            <p>Aparece sempre que a aplicação lhe pede uma palavra-passe — no terminal e no gestor de ficheiros. Com a palavra-passe guardada ou com uma chave não há pedido, portanto não há nada para mostrar. A mensagem é apresentada tal como o servidor a desenhou: as linhas nunca são quebradas, pelo que um banner composto em colunas mantém a sua forma, e a caixa desloca-se para baixo e para o lado quando não cabe. No Android TV a caixa tem o foco assim que a janela abre — desloque-a com o D-pad e, quando não restar nada para deslocar, o foco passa ao campo da palavra-passe.</p>
            <div class="callout-label">// DICA</div>
                Pode verificar a impressão digital do servidor a qualquer momento com:
                <pre><code>ssh-keygen -lf /etc/ssh/ssh_host_ed25519_key.pub</code></pre>
            </div>`,

  doc_host_groups: `
            <h2>// GRUPOS DE HOSTS</h2>
            <p>Quando a lista de servidores cresce, pode organizar os hosts em grupos recolhíveis com cores — por exemplo <em>Produção</em>, <em>Lab de casa</em>, <em>Clientes</em>.</p>
            <h3>Criar um grupo</h3>
            <ol class="steps">
                <li>Adicione ou edite um host e abra o menu <strong>Grupo</strong>.</li>
                <li>Escolha <strong>Novo grupo…</strong>, escreva um nome e selecione uma das cores predefinidas.</li>
                <li>Guarde o host — a lista de hosts passa a mostrar o grupo como uma secção própria.</li>
            </ol>
            <p>No iOS também é possível criar um grupo sozinho, a partir do botão <strong>+</strong> → <em>Novo grupo</em>.</p>
            <h3>Trabalhar com grupos</h3>
            <ul>
                <li><strong>Recolher / expandir</strong> — toque no cabeçalho de um grupo para o recolher ou reabrir. O estado é lembrado, mesmo depois de reiniciar a app.</li>
                <li><strong>Cor</strong> — a cor do grupo aparece como um ponto no cabeçalho e como tonalidade dos ícones dos hosts do grupo.</li>
                <li><strong>Editar</strong> — mantenha premido o cabeçalho e escolha <em>Editar</em> para renomear o grupo ou mudar a cor.</li>
                <li><strong>Eliminar</strong> — mantenha premido o cabeçalho e escolha <em>Eliminar</em>. Os hosts do grupo <em>não</em> são apagados: ficam simplesmente sem grupo.</li>
            </ul>
            <p>As cores escolhem-se das amostras rápidas ou, no Android, livremente com o seletor de gradiente — no iOS a escolha é entre as amostras. Um host também pode ter uma <strong>cor própria</strong> — definida no editor do host, logo abaixo do grupo — que prevalece sobre a cor do grupo e funciona também para hosts sem grupo.</p>
            <p>Os hosts sem grupo permanecem no topo da lista e, se nunca criar um grupo, a lista mantém exatamente o aspeto e o comportamento de sempre.</p>
            <h3>Ordem da lista</h3>
            <p>Escolha como a lista é disposta em <strong>Definições → Ordem da lista de hosts</strong>:</p>
            <ul>
                <li><strong>Alfabética</strong> (predefinição) — grupos por nome e hosts por etiqueta dentro de cada um.</li>
                <li><strong>Usados recentemente</strong> — em cima o host a que se ligou por último; os nunca usados ficam no fim.</li>
                <li><strong>Mais usados</strong> — primeiro os hosts com mais ligações.</li>
                <li><strong>Manual</strong> — a ordem que define à mão.</li>
            </ul>
            <p>Nos três primeiros modos os grupos mantêm-se por ordem alfabética, por isso os cabeçalhos de secção nunca se movem e só os hosts lá dentro são reorganizados. Na ordem manual também se podem mover os grupos.</p>
            <p>Para reordenar escolha <strong>Manual</strong> e abra o menu de um host ou de um cabeçalho de grupo — o botão <strong>⋮</strong> (<strong>…</strong> no iOS), um toque longo ou a tecla <em>Menu</em> do comando na Android TV — e use <strong>Mover para cima</strong> / <strong>Mover para baixo</strong>. Um host só se move dentro da sua própria secção: para o pôr noutro grupo, altere o grupo no editor do host. Ao mudar para manual mantém-se exatamente a ordem que estava no ecrã nesse momento, por isso nada salta, e os hosts adicionados depois vão para o fim da sua secção.</p>`,

  doc_sftp: `
            <h2>// GESTOR DE FICHEIROS SFTP</h2>
            <p>O gestor de ficheiros SFTP permite-lhe explorar, carregar, transferir, renomear e eliminar ficheiros no servidor diretamente a partir do telemóvel. Abra-o no ecrã de hosts com <strong>Ficheiros</strong> no menu de um host.</p>
            <h3>Navegação</h3>
            <p>Toque numa pasta para a abrir. Use a seta de retrocesso ou toque em qualquer segmento da barra de caminho para subir na árvore de diretórios. Tocar num ficheiro abre o que pode fazer com ele: transferir, abrir no editor, renomear, eliminar.</p>
            <p>O caminho também se pode escrever: o lápis no fim da barra transforma-o num campo. Um <code>~</code> inicial é a sua pasta pessoal, um nome sozinho parte da pasta atual e <code>..</code> sobe um nível, como numa shell. Se o que escreveu não for uma pasta, nada se move e o motivo é mostrado.</p>
            <p>As ligações simbólicas são apresentadas com um pequeno crachá em forma de corrente. Tocar numa ligação simbólica navega para o seu destino: se apontar para um diretório, entra nele; se apontar para um ficheiro, comporta-se como um ficheiro normal.</p>
            <h3>Carregar ficheiros</h3>
            <p>Toque no botão de <strong>carregamento</strong> (↑) para selecionar um ou mais ficheiros do armazenamento do telemóvel. O carregamento começa imediatamente e o progresso é mostrado no topo do ecrã.</p>
            <h3>Transferir ficheiros e pastas</h3>
            <p>Toque no ícone de <strong>transferência</strong> à direita da linha de um ficheiro para o transferir imediatamente. Para transferir uma pasta inteira, toque no ícone de <strong>transferência</strong> junto a ela — o SSHBorg transfere toda a árvore de diretórios e guarda-a na pasta <strong>Downloads</strong> do telemóvel.</p>
            <p>Se um ficheiro já existir no destino, uma caixa de diálogo perguntará se pretende <strong>substituir</strong>, <strong>ignorar</strong> o ficheiro ou <strong>cancelar</strong> toda a transferência.</p>
            <div class="callout callout-info">
                <div class="callout-label">// NOTA SOBRE LIGAÇÕES SIMBÓLICAS</div>
                Durante a transferência de uma pasta, as ligações simbólicas que apontam para diretórios são ignoradas — apenas os ficheiros normais (incluindo ligações para ficheiros) são transferidos. Isto evita transferências recursivas não intencionais.
            </div>
            <h3>Seleção múltipla e operações em lote</h3>
            <p>Toque em <strong>Selecionar itens</strong> na barra superior para entrar no modo de seleção e marque os itens que quiser. A barra de ferramentas mostra as ações disponíveis:</p>
            <ul>
                <li><strong>Transferir</strong> — transfere todos os ficheiros e pastas selecionados de uma só vez, com uma caixa de diálogo de progresso e possibilidade de cancelamento.</li>
                <li><strong>Eliminar</strong> — elimina todos os itens selecionados. Eliminar uma pasta não vazia remove todo o seu conteúdo de forma recursiva. <em>Esta ação não pode ser desfeita.</em></li>
            </ul>
            <h3>Mover ficheiros no servidor</h3>
            <p>Escolha <strong>Cortar</strong> no menu de um ficheiro ou de uma pasta — ou vários ao mesmo tempo com <strong>Selecionar itens</strong> — depois abra a pasta de destino e toque em <strong>Colar</strong> na barra que aparece acima da lista. A movimentação é feita pelo servidor: nada é transferido para o telefone nem para o servidor, por isso um ficheiro de qualquer tamanho move-se instantaneamente.</p>
            <p>Se esse nome já estiver ocupado no destino, o SSHBorg pergunta antes de mexer em nada. Um ficheiro pode ser substituído ou mantido ao lado do existente; duas pastas com o mesmo nome só podem ficar lado a lado, porque nenhum servidor SFTP sabe fundir pastas — o <code>mv</code> também recusa. Mover entre dois discos diferentes do servidor é igualmente recusado: mover é renomear, e renomear não atravessa sistemas de ficheiros. Para isso é precisa uma cópia, que o SSHBorg ainda não faz.</p>
            <h3>Editar ficheiros</h3>
            <p>Toque num ficheiro para abrir o seu menu e escolha <strong>Abrir no editor</strong> para o alterar diretamente no servidor. No telemóvel não fica nada: o ficheiro é lido para memória, editado e escrito de volta.</p>
            <p>O ficheiro volta como chegou. A codificação é detetada e reutilizada ao guardar, os fins de linha LF ou CRLF mantêm-se, um ficheiro que acabava sem mudança de linha continua assim, e as permissões ficam iguais. Se a codificação foi lida mal, toque nela na barra ao fundo do editor e escolha outra — a lista só oferece codificações capazes de reproduzir exatamente os bytes daquele ficheiro, por isso uma escolha errada pode parecer errada no ecrã mas não danifica nada.</p>
            <p>Ao guardar, é escrito um ficheiro temporário ao lado do original e depois renomeado para o lugar dele, de modo que uma ligação perdida a meio não deixa um ficheiro escrito pela metade no servidor.</p>
            <p>Os ficheiros abrem até 4 MB, seja qual for o seu tamanho: só são desenhadas as linhas no ecrã, por isso um ficheiro de megabytes desliza como um curto. Acima disso a resposta é o terminal, com <code>nano</code> ou <code>vi</code>, que não tem limite nenhum.</p>
            <p>Os ficheiros de configuração são coloridos — comentários, cadeias, números, chaves, cabeçalhos de secção, variáveis de shell e etiquetas XML — a partir do nome do ficheiro ou, quando o nome nada diz, da forma do conteúdo: scripts de shell, diretivas ao estilo do nginx e do sshd, INI, YAML, JSON e XML. O texto livre, as notas e os registos ficam de propósito sem cor, onde seria apenas ruído. A coloração é só aparência e nunca muda um byte.</p>
            <h3>Editor hexadecimal</h3>
            <p>Um ficheiro que não é texto abre no editor hexadecimal: os deslocamentos à esquerda, os bytes ao centro, os caracteres imprimíveis à direita e um teclado para os dígitos hexadecimais. Toque num byte e escreva dois dígitos para o substituir. Os valores mudam mas o tamanho nunca, por isso cada posição do ficheiro fica onde estava. <strong>Abrir em hexadecimal</strong> no menu de um ficheiro abre assim qualquer ficheiro, e um ficheiro de texto tomado por binário — com um byte NUL perdido lá dentro — ainda pode ser aberto como texto na mesma caixa.</p>
            <div class="callout callout-ios">
                <div class="callout-label">// iOS</div>
                <ul>
                    <li><strong>Enviar</strong> — abra o menu <strong>Ações</strong> (⋯) e escolha <em>Enviar…</em>; os ficheiros escolhem-se com o navegador Ficheiros do sistema.</li>
                    <li><strong>Para onde vão as transferências</strong> — para a pasta própria do SSHBorg, que a app Ficheiros mostra em <em>No meu iPhone → SSHBorg</em> (<em>No meu iPad</em> num iPad). Uma transferência nunca substitui nada: se o nome já existir, o novo ficheiro recebe um nome numerado.</li>
                    <li><strong>Pastas</strong> — toque longamente num ficheiro ou numa pasta para abrir o respetivo menu: <em>Transferir</em>, <em>Renomear</em>, <em>Eliminar</em>.</li>
                    <li><strong>Seleção múltipla</strong> — escolha <em>Selecionar itens</em> no menu Ações e depois marque os itens. Um toque longo abre antes o menu do item.</li>
                    <li><strong>Conflitos ao enviar</strong> — a caixa de diálogo oferece <em>Substituir</em>, <em>Manter ambos</em> (o ficheiro enviado recebe um novo nome) ou <em>Cancelar</em>.</li>
                    <li><strong>Edição</strong> — o editor e o hexadecimal também existem aqui: o menu de um ficheiro, com uma pressão longa, oferece <em>Abrir no editor</em> e <em>Abrir em hexadecimal</em>. Enquanto carrega, o ficheiro passa pela pasta temporária da app e é removido assim que é lido.</li>
                    <li><strong>Gravação</strong> — o ficheiro é escrito diretamente sobre o original, não num ficheiro temporário ao lado que depois é renomeado para o seu lugar, pelo que uma ligação perdida a meio da gravação pode deixá-lo escrito a meio.</li>
                </ul>
            </div>`,

  doc_ssh_keys: `
            <h2>// CHAVES SSH</h2>
            <p>A autenticação por chave é mais segura do que as palavras-passe e, após a configuração, não requer memorizar nem digitar nada.</p>
            <h3>Gerar uma chave</h3>
            <p>Toque no ícone da <strong>chave</strong> no topo do ecrã de hosts para abrir <strong>Chaves SSH</strong> e depois gere uma nova chave. O SSHBorg suporta:</p>
            <ul>
                <li><strong>Ed25519</strong> — recomendado. Rápido, compacto e seguro.</li>
                <li><strong>ECDSA (P-256 / P-384)</strong> — boa compatibilidade com servidores mais antigos.</li>
                <li><strong>RSA (2048 / 4096 bits)</strong> — compatibilidade máxima, mas mais lento.</li>
            </ul>
            <p>Dê à chave um nome significativo (ex. <em>meu-vps</em> ou <em>servidor-trabalho</em>) para a identificar mais tarde.</p>
            <div class="callout callout-warn">
                <div class="callout-label">// NOTA DE SEGURANÇA</div>
                O SSHBorg não permite intencionalmente a exportação de chaves privadas. A chave nunca sai do dispositivo. Se precisar da mesma chave noutro dispositivo, gere uma nova lá e autorize-a separadamente nos seus servidores — é a abordagem mais segura.
            </div>
            <h3>Autorizar a chave no servidor</h3>
            <p>Após gerar uma chave, toque nela para ver a <strong>chave pública</strong>. Copie-a e cole-a no ficheiro <code>~/.ssh/authorized_keys</code> do servidor para o utilizador pretendido.</p>
            <ol class="steps">
                <li>No telemóvel, abra SSHBorg → Chaves SSH (o ícone da chave no ecrã de hosts) → toque na chave → copie a chave pública.</li>
                <li>Inicie sessão no servidor (com palavra-passe ou com outra chave já disponível).</li>
                <li>Adicione a chave pública ao ficheiro de chaves autorizadas:
                    <pre><code>mkdir -p ~/.ssh
chmod 700 ~/.ssh
echo "ssh-ed25519 AAAA...suachavecopiada..." >> ~/.ssh/authorized_keys
chmod 600 ~/.ssh/authorized_keys</code></pre>
                </li>
                <li>Tente ligar com o SSHBorg — deverá iniciar sessão sem pedir palavra-passe.</li>
            </ol>
            <div class="callout callout-info">
                <div class="callout-label">// REQUISITO DO SERVIDOR</div>
                Certifique-se de que o servidor tem <code>PubkeyAuthentication yes</code> em <code>/etc/ssh/sshd_config</code>. É o predefinido na maioria das distribuições, mas algumas imagens reforçadas desativam-no.
            </div>
            <h3>Cifrar chaves e palavras-passe guardadas</h3>
            <p>Ative <strong>Definições → Segurança → Cifrar dados sensíveis</strong> para guardar as chaves privadas e as palavras-passe dos hosts cifradas com uma chave protegida pelo hardware seguro do dispositivo — o Android Keystore ou, no iOS, o Porta-chaves. Fica desativado até o ativar; a dica de segurança mostrada no primeiro arranque aponta para ele.</p>
            <p>Os dados cifrados ficam ligados ao dispositivo e a esta instalação da app: depois de a desinstalar, as chaves guardadas não podem ser recuperadas, e teria de gerar novas e autorizá-las de novo nos servidores. Juntamente com um bloqueio da app, é fortemente recomendado se guarda credenciais sensíveis no telemóvel.</p>
            <p>Uma chave protegida por frase-passe pede-a uma única vez, ao importá-la, e depois é guardada aberta: a frase-passe nunca é escrita no dispositivo. Uma frase-passe costuma ser reutilizada noutro sítio, enquanto uma chave privada só vale por si — e uma chave guardada ao lado da própria frase-passe não estaria protegida por ela de qualquer forma. Aqui protegem-na o armazenamento privado da app, <strong>Cifrar dados sensíveis</strong> e o bloqueio da app. Uma chave importada por uma versão anterior ficou cifrada e não consegue autenticar-se; a lista assinala-as e têm de ser importadas de novo.</p>
            <p>Dois formatos cifrados que a app não consegue abrir: o contentor do OpenSSL (<code>BEGIN ENCRYPTED PRIVATE KEY</code>) e o <code>.ppk</code> do PuTTY. A importação di-lo, em vez de aceitar a chave a meio. Decifre-a com a ferramenta que a criou e importe-a de novo — numa cópia, nunca no único ficheiro que tem:</p>
            <pre><code>ssh-keygen -p -N "" -f id_ed25519_copy
openssl pkcs8 -in key.pem -out key_plain.pem</code></pre>
            <p>O PuTTYgen converte um <code>.ppk</code> em <em>Conversions → Export OpenSSH key</em>.</p>
            <div class="callout callout-ios">
                <div class="callout-label">// iOS</div>
                No iOS funciona da mesma forma: a frase-passe é pedida uma única vez, ao importar, a chave fica guardada aberta e a frase-passe não é escrita em lado nenhum. Recusa um formato a mais do que o Android: além do contentor do OpenSSL e do <code>.ppk</code> do PuTTY, também a cifragem PEM antiga (<code>Proc-Type: 4,ENCRYPTED</code>), a que o <code>ssh-keygen -m PEM</code> escreve quando lhe damos uma frase-passe. Decifre uma chave dessas e importe-a de novo.
            </div>`,

  doc_suggestions: `
            <h2>// SUGESTÕES DE COMANDOS</h2>
            <p>O SSHBorg mostra uma barra de sugestões acima do teclado enquanto digita no terminal. As sugestões provêm do histórico de shell do utilizador com que se ligou.</p>
            <h3>Como funciona</h3>
            <p>Quando uma sessão terminal é aberta, o SSHBorg lê o ficheiro de histórico de shell no servidor remoto. Verifica as seguintes localizações por ordem:</p>
            <ol>
                <li><code>~/.bash_history</code> — predefinido para shells Bash</li>
                <li><code>~/.zsh_history</code> — predefinido para Zsh (também verificado como <code>$HISTFILE</code> se definido)</li>
                <li><code>~/.local/share/fish/fish_history</code> — para utilizadores de Fish shell</li>
            </ol>
            <p>O primeiro ficheiro que existe e é legível é utilizado. Enquanto digita, os comandos são filtrados em tempo real e mostrados como chips na barra de sugestões. Toque num chip para inserir o comando.</p>
            <h3>Resolução de problemas</h3>
            <p><strong>Não aparecem sugestões</strong></p>
            <ul>
                <li>O ficheiro de histórico pode ainda não existir (primeiro início de sessão ou shell não configurado para guardar o histórico).</li>
                <li>Certifique-se de que o shell está configurado para guardar o histórico. Para Bash, adicione ao <code>~/.bashrc</code>:
                    <pre><code>HISTFILE=~/.bash_history
HISTSIZE=10000
HISTFILESIZE=20000</code></pre>
                </li>
                <li>Para Zsh, adicione ao <code>~/.zshrc</code>:
                    <pre><code>HISTFILE=~/.zsh_history
HISTSIZE=10000
SAVEHIST=10000
setopt APPEND_HISTORY SHARE_HISTORY</code></pre>
                </li>
            </ul>
            <p><strong>As sugestões pertencem ao utilizador errado</strong></p>
            <div class="callout callout-warn">
                <div class="callout-label">// LIMITAÇÃO CONHECIDA</div>
                Se se ligar como um utilizador e depois executar <code>sudo su - root</code> (ou mudar para outro utilizador com <code>su</code>), a barra de sugestões continua a mostrar o histórico do <em>utilizador de início de sessão original</em>, não de <code>root</code>. Isto porque o SSHBorg lê o ficheiro de histórico antes de o shell iniciar, usando as credenciais de ligação.
                <br><br>
                Para obter sugestões do histórico de root, adicione uma entrada de host separada no SSHBorg configurada para iniciar sessão diretamente como <code>root</code> (se o servidor permitir).
            </div>`,

  doc_terminal: `
            <h2>// GESTOS DO TERMINAL</h2>
            <p>O terminal responde a alguns gestos tácteis além da digitação:</p>
            <ul>
                <li><strong>Rolar o histórico</strong> — deslize para cima ou para baixo para navegar pelo buffer de scrollback do terminal.</li>
                <li><strong>Zoom</strong> — faça pinça para aumentar ou diminuir o tamanho do texto.</li>
                <li><strong>Copiar texto</strong> — pressione longamente em qualquer lugar do terminal para entrar no modo de seleção. Arraste as alças para ajustar a área selecionada, depois toque em <em>Copiar seleção</em> para o texto destacado, ou <em>Copiar tudo</em> para toda a saída. Toque fora para cancelar. No iOS, um toque longo seleciona a palavra sob o dedo e abre o menu do sistema com <em>Copiar</em>, <em>Colar</em> e <em>Selecionar tudo</em>; arraste a partir de uma das extremidades da seleção para a alargar.</li>
                <li><strong>Colar</strong> — use o botão <em>Colar</em> na barra de teclas adicionais (visível quando o teclado está aberto).</li>
            </ul>
            <p><strong>O host pode copiar por você, se lhe permitir.</strong> Um programa no servidor — tmux, vim, um script — pode colocar texto diretamente na área de transferência do dispositivo enviando <code>OSC 52</code>. Está desligado em todos os hosts e liga-se um host de cada vez: <strong>editor do host → Escrever na área de transferência</strong>. Por host, porque o que concede é confiança numa máquina e não uma comodidade: pode usá-lo qualquer coisa capaz de escrever no terminal, incluindo uma linha de um registo que esteja a seguir. Quando acontece, a aplicação di-lo, e a mensagem traz um <em>Desativar</em> para esse host. O sentido inverso — um servidor que <em>pede</em> que lhe seja dada a área de transferência, o que o <code>OSC 52</code> também permite — não está implementado nem o será.</p>
            <p><strong>A barra de título.</strong> Três segundos depois de a sessão ficar aberta, a barra do topo recolhe e o texto passa a ocupar toda a altura do ecrã. Um toque em qualquer ponto traz a barra de volta por outros três segundos, e ela não desaparece enquanto mantiver o dedo sobre ela, pelo que há tempo para chegar aos seus botões. Se preferir tê-la sempre à vista, desligue <em>Ocultar a barra de título automaticamente</em> em <strong>Definições &rarr; Terminal</strong>. Num televisor nunca se oculta: não haveria nada para tocar para a fazer voltar.</p>

            <p><strong>Aplicações de ecrã inteiro.</strong> Os programas que ocupam todo o ecrã — tmux, vim, nano, less — não têm histórico próprio, por isso enquanto estão em execução a vista permanece no ecrã ativo em vez de deslizar para a saída da shell que está por baixo.</p>
            <p>Para rolar dentro deles, é a aplicação que tem de tratar disso. No tmux, adicione <code>set -g mouse on</code> ao <code>~/.tmux.conf</code>: deslizar percorre então o histórico do painel sob o seu dedo. O mesmo se aplica a qualquer programa que aceite entrada do rato, como o vim com <code>set mouse=a</code>. Com o <code>screen</code>, verifique se <code>altscreen on</code> está em <code>~/.screenrc</code> — em muitos sistemas está desativado por omissão, e o screen desenha por cima do histórico normal.</p>
            <p><strong>O rato também funciona.</strong> Um rato por USB ou Bluetooth é comunicado ao programa no servidor — botão esquerdo, central e direito, arrastar e a roda — sempre que esse programa o pedir. No toque não muda nada: um dedo continua a ser um dedo.</p>
            <p><strong>E o toque pode clicar.</strong> Enquanto um programa pede o rato, um toque simples pode chegar-lhe como clique em vez de abrir o teclado. Está desligado até o pedir: <strong>Definições &rarr; Terminal &rarr; Cliques do rato com o toque</strong> decide como arranca uma sessão, e uma tecla da barra de teclas extra liga-o e desliga-o para a sessão atual. Enquanto está ligado, à esquerda da barra aparece uma tecla de teclado: essa abre o teclado e traz também a barra de título de volta.</p>`,

  doc_terminal_settings: `
            <h2>// DEFINIÇÕES DO TERMINAL</h2>
            <p>Em <strong>Definições → Terminal</strong> pode adaptar o terminal às suas necessidades:</p>
            <ul>
                <li><strong>Cores do terminal</strong> — o clássico esquema <em>escuro</em> (branco sobre preto), um esquema <em>claro</em> (preto sobre branco) mais legível à luz do dia, ou <em>seguir o tema da app</em>, que muda automaticamente com o tema da app. A alteração aplica-se de imediato, incluindo às sessões já abertas.</li>
                <li><strong>Manter o ecrã ligado</strong> — impede que o ecrã se desligue enquanto um terminal está aberto. Útil ao acompanhar logs ou comandos demorados. Desativado por predefinição.</li>
                <li><strong>Ocultar a barra de título automaticamente</strong> &mdash; a barra que recolhe, descrita acima. Ligado por predefinição; desligado, a barra fica sempre visível.</li>
                <li><strong>Ocultar a barra de estado</strong> &mdash; no terminal, oculta também o relógio e as notificações do sistema, para mais algumas linhas. Arraste a partir da margem superior para a ver por um momento. Desativado por predefinição; apenas no Android.</li>
                <li><strong>Tamanho de letra predefinido</strong> — o tamanho do texto com que as novas sessões começam; continua a poder fazer zoom com dois dedos em cada sessão.</li>
                <li><strong>Scrollback</strong>, <strong>deslocamento invertido</strong> e <strong>sugestões de comandos</strong> — controlam quanto histórico de saída é mantido, a direção do deslocamento e a barra de sugestões descrita acima.</li>
                <li><strong>Ação de toque duplo</strong> — se quiser, um toque duplo no terminal envia <em>Tab</em> (conclusão automática) ou <em>Tab</em> duas vezes (lista todos os candidatos). Desativado por predefinição. No iOS, enquanto está desativado, um toque duplo seleciona uma palavra.</li>
            </ul>
            <p><strong>Um esquema de cores no servidor pode defini-las.</strong> <code>OSC 4</code>, <code>10</code> e <code>11</code> — a paleta e as duas cores predefinidas — valem enquanto durar a sessão, e uma mudança de tema da app não lhes toca. Por mosh nunca chegam: o mosh envia o ecrã, não as cores do terminal.</p>`,

  doc_extra_keys: `
            <h2>// BARRA DE TECLAS EXTRA</h2>
            <p>Quando o teclado virtual está aberto, aparece acima dele uma fila de botões de atalho. Deslize a barra lateralmente para aceder a todas as teclas.</p>
            <h3>Teclas modificadoras</h3>
            <p><strong>Ctrl</strong> e <strong>Alt</strong> são alternâncias persistentes — toque numa e depois toque numa tecla de letra para enviar a combinação. Repõem-se automaticamente após o próximo toque.</p>
            <ul>
                <li><strong>Ctrl+C</strong> — interrompe o processo em execução.</li>
                <li><strong>Ctrl+D</strong> — envia EOF / fecha a shell.</li>
                <li><strong>Ctrl+Z</strong> — suspende o processo.</li>
                <li><strong>Ctrl+L</strong> — limpa o ecrã.</li>
            </ul>
            <h3>Modo palavra</h3>
            <p>O ícone de verificação ortográfica alterna o teclado entre o <em>modo terminal</em> e o <em>modo palavra</em>. No modo terminal (predefinido) a autocorreção e as sugestões de palavras estão desativadas — ideal para comandos e caminhos de ficheiros. No modo palavra o teclado comporta-se como um campo de texto normal, com sugestões e autocorreção ativadas. Útil ao escrever linguagem natural via SSH, por exemplo com Claude Code ou outras ferramentas interativas.</p>
            <p>No Android, o modo palavra é também o que faz funcionar o ditado por voz. A tecla de microfone do teclado precisa de um campo de texto real onde escrever, por isso no modo terminal o ditado não produz nada — mude para o modo palavra antes de ditar.</p>
            <h3>Navegação e edição</h3>
            <ul>
                <li><strong>ESC</strong> — tecla Escape.</li>
                <li><strong>Tab</strong> — autocompletar da shell.</li>
                <li><strong>↑ ↓ ← →</strong> — teclas de seta do cursor.</li>
                <li><strong>Home / End</strong> — salta para o início ou fim da linha.</li>
                <li><strong>PgUp / PgDn</strong> — página acima / página abaixo.</li>
                <li><strong>Del</strong> — eliminar para a frente (carácter à direita do cursor).</li>
                <li><strong>Colar</strong> — cola a área de transferência no terminal.</li>
            </ul>
            <h3>Teclas de função</h3>
            <p>Deslize a barra para a direita para aceder às teclas <strong>F1 a F12</strong>.</p>
            <h3>Disposições e barras personalizadas</h3>
            <p>A barra existe em várias disposições. Toque na tecla <strong>⇄</strong> da barra para mudar: as teclas dão lugar à lista de barras disponíveis, toque numa e está feito — a escolha fica guardada. Também pode escolher e gerir as barras em <strong>Definições → Terminal → Barra de teclas extra → Personalizar</strong>.</p>
            <ul>
                <li><strong>Padrão</strong> — a clássica linha única com deslocamento.</li>
                <li><strong>Natural</strong> — uma linha ordenada por frequência de uso, com <code>/ - | ~</code> e as setas na ordem do teclado (← ↑ ↓ →).</li>
                <li><strong>Natural ×2</strong> — duas linhas que preenchem a largura: <code>ESC / - Home ↑ End PgUp</code> sobre <code>Tab Ctrl Alt ← ↓ → PgDn</code>.</li>
                <li><strong>Natural ×3</strong> — o mesmo mais uma terceira linha com as teclas de função.</li>
                <li><strong>Mínima</strong> — apenas ESC, Tab, Ctrl e as setas, para ecrãs estreitos.</li>
            </ul>
            <p>Para criar a sua, duplique uma predefinição (menu <strong>⋮</strong> ao lado, ou um toque longo no iOS) ou crie uma barra nova. O editor mostra a barra exatamente como vai ficar: toque numa tecla para a selecionar e use os botões abaixo para a mover para a esquerda ou direita, para outra linha, alterá-la, adicionar uma tecla a seguir ou removê-la. Cada linha pode <em>deslocar-se</em> (as teclas mantêm a largura natural) ou <em>preencher</em> a largura do ecrã (até cerca de nove teclas por linha num telemóvel). Até três linhas; o tamanho das teclas é ajustável.</p>
            <p>Além das teclas habituais, uma barra personalizada pode ter <strong>teclas de texto</strong>: qualquer texto, enviado tal como está — um simples <code>|</code>, um prefixo <code>sudo </code> ou um comando inteiro. Use <code>\\n</code> para Enter, <code>\\t</code> para Tab e <code>\\e</code> para Escape; assim <code>ls -la\\n</code> torna-se uma macro de um toque. Há mais duas teclas de ação: <strong>fixar</strong> mantém a barra visível com o teclado fechado e <strong>teclado</strong> mostra ou oculta o teclado.</p>
            <p>As barras personalizadas fazem parte da cópia de segurança das definições. Na Android TV tudo funciona com o comando: as teclas e botões do editor são acessíveis com o D-pad.</p>`,

  doc_agent_forwarding: `
            <h2>// REENCAMINHAMENTO DE AGENTE</h2>
            <p>O reencaminhamento de agente SSH permite usar as chaves guardadas no SSHBorg para autenticar ligações adicionais feitas <em>a partir de dentro</em> do servidor remoto — por exemplo, para <code>git clone</code> de um repositório privado, ou para saltar para uma segunda máquina.</p>
            <h3>Ativar o reencaminhamento no SSHBorg</h3>
            <p>Ao adicionar ou editar um host, ative o interruptor <strong>Reencaminhamento de agente</strong>. O SSHBorg atuará como agente SSH para essa sessão.</p>
            <h3>Configuração no servidor</h3>
            <p>O servidor tem de permitir o reencaminhamento de agente. Verifique <code>/etc/ssh/sshd_config</code>:</p>
            <pre><code>AllowAgentForwarding yes</code></pre>
            <p>Este é o predefinido na maioria dos sistemas. Após alteração, reinicie o daemon SSH:</p>
            <pre><code>sudo systemctl restart sshd</code></pre>
            <h3>Configuração de cliente por host (opcional)</h3>
            <p>Se também se liga a este servidor a partir de um portátil ou computador de secretária, pode configurar o reencaminhamento de forma permanente no seu <code>~/.ssh/config</code> local:</p>
            <pre><code>Host myserver
    HostName 203.0.113.42
    User ubuntu
    ForwardAgent yes</code></pre>
            <div class="callout callout-warn">
                <div class="callout-label">// NOTA DE SEGURANÇA</div>
                O reencaminhamento de agente dá ao servidor remoto acesso temporário ao socket do seu agente SSH. Um utilizador root (ou um processo comprometido) nesse servidor poderia usar as suas chaves para se ligar a outros sítios enquanto a sessão está ativa. Ative o reencaminhamento apenas em servidores de confiança.
            </div>`,

  doc_encryption: `
            <h2>// CIFRAGEM DA LIGAÇÃO</h2>
            <p>Aqui não há nada para configurar: todas as ligações são cifradas, e as duas pontas acordam como no momento em que se encontram. Esta secção serve para quando quiser saber o que acordaram — e porque é a ordem pela qual o pedem que o decide.</p>
            <p>Cada lado envia os algoritmos que aceita, pela ordem que prefere, e o servidor fica com o primeiro nome da lista do cliente que também conhece. A ordem do cliente é, portanto, a ordem que obtém: o SSHBorg pede primeiro o mais forte, e só se desce a algo mais antigo quando um servidor não tem nada melhor para oferecer.</p>
            <h3>O que o SSHBorg pede</h3>
            <ul>
                <li><strong>Troca de chaves</strong>, de onde derivam as chaves que cifram tudo o resto: primeiro <code>mlkem768x25519-sha256</code>, depois <code>sntrup761x25519-sha512</code> (também com o seu nome antigo <code>@openssh.com</code>) e depois <code>curve25519-sha256</code> para um servidor que não tenha nenhum dos dois.</li>
                <li><strong>Chave do host</strong>, com que o servidor prova ser ele próprio: primeiro Ed25519, depois ECDSA, depois RSA assinada com SHA-2. RSA assinada com SHA-1 (<code>ssh-rsa</code>) nunca é oferecida.</li>
                <li><strong>Cifragem</strong> do próprio tráfego: primeiro <code>aes256-gcm@openssh.com</code>, depois <code>aes128-gcm@openssh.com</code> e depois as cifras AES-CTR.</li>
                <li><strong>Integridade</strong>: o GCM autentica aquilo que cifra, por isso com qualquer das duas cifras GCM não há MAC separado para acordar. Com AES-CTR é HMAC-SHA2, aplicado ao pacote já cifrado.</li>
            </ul>
            <p>Estes nomes vêm da biblioteca SSH sobre a qual a app é construída, pelo que uma atualização dela os pode mudar de lugar. Aquilo em que uma ligação concreta ficou nunca é para adivinhar:</p>
            <div class="callout callout-info">
                <div class="callout-label">// ONDE VER</div>
                No terminal, o botão <strong>&#8942;</strong> na barra de título abre <strong>Ligação</strong>: a troca de chaves, a chave do host, a cifragem e a integridade desta sessão, cada uma com o nome que passou mesmo pelo cabo. A linha da troca de chaves diz ainda se foi <em>pós-quântica</em> ou <em>clássica</em>, e <strong>Copiar</strong> põe tudo na área de transferência — a forma mais rápida de responder a "o que é que negociou?" num relatório de erro.
            </div>
            <h3>Troca de chaves pós-quântica</h3>
            <p>Os dois primeiros nomes acima são híbridos: uma troca clássica X25519 e uma pós-quântica — ML-KEM-768, ou Streamlined NTRU Prime — feitas lado a lado, com as chaves da sessão derivadas de ambas. Quem quiser essas chaves tem de quebrar as duas, por isso o híbrido nunca é mais fraco do que a troca clássica que substitui.</p>
            <p>A razão para o querer agora, e não quando existirem computadores quânticos, é que o tráfego pode ser gravado hoje e decifrado mais tarde. Uma sessão capturada esta manhã e guardada num disco entrega tudo o que tem lá dentro no dia em que o X25519 cair. A chave do host é outro caso: a uma assinatura basta aguentar enquanto dura o aperto de mão, e nenhuma máquina futura pode retroativamente ter sido o servidor a que se ligou no ano passado. É essa assimetria que explica porque a troca de chaves é híbrida e a chave do host continua clássica — uma escolha, não um esquecimento.</p>
            <h3>Que servidores o fazem</h3>
            <p>O OpenSSH <strong>9.0</strong> e posteriores oferecem <code>sntrup761x25519-sha512</code>, e por omissão desde essa versão. O OpenSSH <strong>9.9</strong> e posteriores acrescentam <code>mlkem768x25519-sha256</code>, que passou a ser a primeira escolha do próprio OpenSSH na <strong>10.0</strong>. Não há nada para ligar: um servidor que tenha um deles usa-o.</p>
            <p>E também não há nada a fazer a um servidor que não tenha nenhum. Acorda <code>curve25519-sha256</code>, a mesma troca que já usava — essa ligação não está mais fraca do que ontem, apenas não está coberta contra uma máquina que ainda não existe.</p>
            <p>Para ver o que um servidor oferece mesmo, corra nele, como root, <code>sshd -T | grep -i kexalgorithms</code>. O <code>ssh -Q kex</code> lista outra coisa: tudo o que aquela compilação do OpenSSH sabe fazer, ofereça-o ou não.</p>
            <div class="callout callout-warn">
                <div class="callout-label">// SSHD_CONFIG</div>
                Se <code>KexAlgorithms</code> estiver definido explicitamente no <code>sshd_config</code> — por um guia de endurecimento, um modelo de conformidade ou uma ferramenta de gestão de configuração —, o servidor oferece essa lista e mais nada. Uma lista escrita antes de estes algoritmos existirem desliga-os num servidor suficientemente recente para os ter, e o número de versão não o mostra.
            </div>`,

  doc_legacy_ciphers: `
            <h2>// SUPORTE A CIFRAS LEGADAS</h2>
            <p>Alguns servidores mais antigos — equipamentos de rede, dispositivos embebidos ou sistemas com versões obsoletas do OpenSSH — suportam apenas algoritmos de cifra que os clientes SSH modernos já não anunciam por predefinição.</p>
            <p>Ao ativar o interruptor <strong>Permitir cifras legadas</strong> nas definições do host, o SSHBorg adiciona os seguintes algoritmos à lista de negociação:</p>
            <h3>Algoritmos adicionados</h3>
            <ul>
                <li><strong>Cifras:</strong> <code>aes128-cbc</code>, <code>aes192-cbc</code>, <code>aes256-cbc</code>, <code>3des-cbc</code></li>
                <li><strong>Troca de chaves:</strong> <code>diffie-hellman-group14-sha1</code>, <code>diffie-hellman-group-exchange-sha1</code>, <code>diffie-hellman-group1-sha1</code></li>
                <li><strong>Tipo de chave de host:</strong> <code>ssh-dss</code> (DSA 1024-bit)</li>
            </ul>
            <p>Os algoritmos acrescentados vão para o fim da lista, e o servidor fica com o primeiro nome da lista do SSHBorg que também suporta (ver <a href="#encryption">Cifragem da ligação</a>), pelo que ativar esta opção não enfraquece as ligações a servidores modernos: só se chega às cifras legadas quando o servidor não tem nada melhor para oferecer.</p>
            <div class="callout callout-ios">
                <div class="callout-label">// iOS</div>
                No iOS as chaves de host <code>ssh-dss</code> não estão disponíveis: a biblioteca SSH com que a app é compilada já não inclui DSA, por isso um servidor cuja única chave de host seja DSA não é acessível a partir de um iPhone ou iPad, nem com esta opção ativada.
            </div>
            <div class="callout callout-warn">
                <div class="callout-label">// NOTA DE SEGURANÇA</div>
                Os algoritmos desta lista são considerados criptograficamente fracos. Ative esta opção apenas para servidores que não pode atualizar.
            </div>`,

  doc_connection_drops: `
            <h2>// QUEDAS DE LIGAÇÃO E MULTIPLEXADORES</h2>
            <p>O SSH é uma ligação TCP ativa entre o seu telemóvel e o servidor. Se a ligação for interrompida — mesmo por um segundo — a sessão e tudo o que estava a correr nela perde-se.</p>
            <h3>Porque caem as ligações no móvel</h3>
            <p>As redes móveis são particularmente propensas a quedas de ligação por várias razões:</p>
            <ul>
                <li><strong>Mudanças de endereço IP</strong> — ao viajar ou mudar de antena, o seu operador pode atribuir-lhe um novo IP público. Como as ligações TCP estão ligadas ao endereço IP, a sessão SSH existente torna-se imediatamente inválida.</li>
                <li><strong>Mudança Wi-Fi ↔ dados móveis</strong> — mudar entre uma rede Wi-Fi e dados móveis (ou vice-versa) altera o seu IP e quebra qualquer ligação TCP aberta.</li>
                <li><strong>Tempos limite de inatividade</strong> — operadores e routers NAT encerram frequentemente ligações inativas após alguns minutos. As sessões ativas mas silenciosas (observar logs, aguardar entrada) são vulneráveis.</li>
                <li><strong>Perda de sinal</strong> — túneis, parques de estacionamento subterrâneos ou simplesmente um sinal fraco podem interromper brevemente a rede, o que é suficiente para terminar uma sessão.</li>
                <li><strong>Limites do Android em segundo plano</strong> — enquanto há uma sessão aberta, o SSHBorg mantém um serviço em primeiro plano, com a sua própria notificação, pelo que o Android já não interrompe as sessões ao fim de um tempo fixo: uma sessão deixada aberta continua a trabalhar enquanto usa outras apps. Ainda podem terminá-la o telefone a recuperar memória ou a poupança de bateria que alguns fabricantes aplicam às apps em segundo plano — se as suas sessões pararem sozinhas, a primeira coisa a tentar é excluir o SSHBorg da otimização da bateria. Ao reabrir a app pode voltar a ligar-se.</li>
                <li><strong>O iOS suspende as apps em segundo plano</strong> — cerca de trinta segundos depois de o SSHBorg sair do ecrã, o iOS suspende-o e as ligações caem. Quando volta, o SSHBorg volta a ligar-se sozinho (pedindo a palavra-passe apenas se não houver nenhuma guardada) e marca o ponto na saída: é uma nova shell, e o que estava a correr na anterior perdeu-se. No iOS, um multiplexador é a única forma de manter trabalho a correr enquanto usa outra app.</li>
            </ul>
            <div class="callout callout-warn">
                <div class="callout-label">// IMPORTANTE</div>
                Se estiver a executar um comando longo (uma compilação, uma cópia de segurança, uma migração de base de dados) diretamente no terminal SSH e a ligação cair, o comando é interrompido imediatamente. Qualquer trabalho parcial pode ficar num estado inconsistente.
            </div>
            <h3>A solução: tmux ou screen</h3>
            <p>Um multiplexador de terminal executa uma sessão persistente <em>no servidor</em>, completamente independente da sua ligação SSH. Se a ligação cair, a sessão e tudo o que está a correr continua. Ao religar, reincorpora-se e encontra tudo exatamente como deixou.</p>
            <p>É o hábito mais útil para quem gere servidores a partir do telemóvel.</p>
            <h3>Início rápido com tmux</h3>
            <p><code>tmux</code> está disponível na maioria das distribuições Linux modernas e é a escolha recomendada.</p>
            <pre><code># Iniciar uma nova sessão com nome
tmux new -s work

# Desligar da sessão (deixá-la a correr)
Ctrl+B, depois D

# Listar sessões em execução
tmux ls

# Religar a uma sessão
tmux attach -t work

# Religar à sessão mais recente
tmux attach</code></pre>
            <h3>Início rápido com screen</h3>
            <p><code>screen</code> é mais antigo mas disponível em praticamente qualquer sistema Unix, incluindo imagens mínimas onde tmux pode não estar instalado.</p>
            <pre><code># Iniciar uma nova sessão com nome
screen -S work

# Desligar da sessão
Ctrl+A, depois D

# Listar sessões em execução
screen -ls

# Religar a uma sessão
screen -r work</code></pre>
            <h3>Fluxo de trabalho recomendado no móvel</h3>
            <ol class="steps">
                <li>Ligue ao servidor com o SSHBorg.</li>
                <li>Inicie ou reincorpore-se imediatamente a uma sessão tmux/screen: <code>tmux attach || tmux new -s main</code></li>
                <li>Execute os seus comandos dentro do multiplexador.</li>
                <li>Se a ligação cair, basta religar — a sessão ainda está lá.</li>
            </ol>
            <div class="callout callout-info">
                <div class="callout-label">// DICA</div>
                Pode adicionar <code>tmux attach || tmux new -s main</code> ao seu <code>~/.bashrc</code> ou <code>~/.zshrc</code> no servidor para que uma sessão de multiplexador inicie automaticamente sempre que iniciar sessão via SSHBorg.
            </div>`,

  doc_mosh: `
            <h2>// MOSH (EXPERIMENTAL)</h2>
            <p>O mosh é uma segunda forma de transportar o terminal. Em vez de enviar a saída do servidor pela ligação SSH, mantém o terminal <em>no servidor</em> e envia ao telefone uma imagem do aspeto do ecrã, por UDP. Como já nada está preso a uma ligação TCP, a sessão sobrevive àquilo que normalmente lhe põe fim: uma mudança de IP, a passagem do Wi-Fi para os dados móveis, um túnel, um telefone que ficou a dormir no bolso. Volta e a sessão está simplesmente lá.</p>
            <p>Há um limite que vale a pena conhecer antes de contar com isto: uma sessão fica na família de endereços em que nasceu. O <code>mosh-server</code> escuta no único endereço por onde chegou a ligação SSH, pelo que uma sessão feita por IPv6 não o pode seguir para uma rede sem IPv6, e o mesmo vale ao contrário numa rede móvel que só tenha IPv6. A opção <strong>IPv4 / IPv6</strong> na ficha do host existe exatamente para isto: escolha a família que as suas redes têm em comum e a sessão poderá passar de uma para a outra.</p>
            <p>O SSHBorg não substitui o SSH por mosh. O SSH continua a fazer a autenticação, arranca o servidor mosh e <strong>fica aberto</strong> — é isso que mantém a funcionar o SFTP, o encaminhamento de portas, o encaminhamento do agente e as sugestões de comandos no mesmo host enquanto o terminal viaja por UDP.</p>
            <p>Essa metade é, no entanto, SSH normal, pelo que não sobrevive àquilo a que o mosh sobrevive: uma mudança de rede leva a ligação SSH consigo, e o SFTP, um encaminhamento de portas ou as sugestões de comandos nesse host deixam de funcionar até o abrir de novo. O terminal continua.</p>
            <h3>O que o servidor precisa</h3>
            <ul>
                <li><strong>mosh instalado</strong> — o programa <code>mosh-server</code> tem de estar no servidor. Na maioria das distribuições o pacote chama-se <code>mosh</code>.</li>
                <li><strong>Uma configuração regional UTF-8</strong> — o mosh recusa-se a arrancar sem ela, porque tem de interpretar ele próprio o conteúdo do terminal.</li>
                <li><strong>UDP de entrada, portas 60001–60999</strong> — o servidor tem de estar alcançável nelas a partir do telefone. É o requisito que as redes de hotéis, campus e empresas costumam bloquear.</li>
            </ul>
            <h3>Como ligar</h3>
            <p>Abra a ficha do host e ligue o <strong>Mosh</strong>: está com os interruptores de ligação, logo acima das suas três opções. É por host e está desligado por predefinição: nos hosts que deixar como estão nada muda. Está marcado como experimental porque é recente, não porque esteja incompleto.</p>
            <div class="callout callout-warn">
                <div class="callout-label">// BATERIA</div>
                Uma sessão mosh envia um pacote pequeno mais ou menos a cada três segundos enquanto o servidor responder, e é isso que lhe permite dar-se conta de imediato de uma mudança de rede. É mais rádio do que uma sessão SSH normal usa e, num telefone, custa bateria. Enquanto não há contacto, esses pacotes espaçam-se sozinhos, por isso uma interrupção não custa o que custa uma conversa. Nos hosts onde não precisar, deixe-a desligada.
            </div>
            <h3>Quanto dura uma sessão sem contacto</h3>
            <p>Uma sessão mosh não morre quando o telefone perde a rede: fica onde está, no servidor, e retoma quando o telefone volta. Quanto espera é você que decide, em <strong>Configurações → Tempo limite da sessão mosh</strong>: de uma hora, o valor por omissão, até um dia.</p>
            <p>O valor é o do <strong>servidor</strong>: quanto tempo o <code>mosh-server</code> mantém a sessão, e a shell que está dentro dela, depois de deixar de ouvir este telefone. A aplicação desiste cinco minutos antes, porque esperar mais do que o servidor seria esperar por uma sessão que já terminou.</p>
            <p>O preço de uma duração longa não é a bateria mas o servidor: uma sessão que se esquece mantém de pé um <code>mosh-server</code> e a sua shell, com aquilo que lá estava a correr, durante todo esse tempo. Uma hora é a escolha prudente; aumente-a se quiser fechar o telefone à noite e encontrar a sessão de manhã, sabendo que é isso que está a aceitar.</p>
            <p>Enquanto falta o contacto, os pacotes de presença espaçam-se sozinhos — de três segundos até um por minuto, quanto mais durar o silêncio — para que uma sessão que pode durar horas não custe horas de rádio. Assim que escrever algo, voltam logo: o regresso não espera pelo abrandamento.</p>
            <h3>O que muda no terminal</h3>
            <p><strong>O histórico é parcial, e a razão é o mosh.</strong> Com o SSH, tudo o que o servidor imprimiu passa pelo telefone, pelo que pode ser todo guardado. Com o mosh viaja apenas o ecrã, e uma linha chega ao histórico apenas quando a outra ponta exprime a mudança como um <em>deslizamento</em>, o que consegue fazer até um ecrã inteiro de cada vez. Um comando de cada vez é exactamente isso, e o histórico enche-se como se espera. Mais depressa do que isso e o que chega é o ecrã redesenhado: o registo de uma compilação, um <code>cat</code> de um ficheiro longo, uma listagem longa não deixam nada. As linhas intermédias nunca chegaram ao telefone, pelo que nenhuma aplicação as pode ir buscar. O gesto de deslizar não é o problema; há apenas menos acima do ecrã do que com o SSH.</p>
            <p>Para um histórico em que possa confiar sobre o mosh, use <strong>tmux</strong> no servidor e deslize no seu modo de cópia: guarda as linhas onde são impressas.</p>
            <p><strong>Não se escreve mais depressa.</strong> O mosh é conhecido pelo eco local instantâneo, que o SSHBorg ainda não faz: uma tecla continua a ir ao servidor e a voltar. Medido num telefone na mesma rede, escrever com mosh é mais ou menos tão rápido como com SSH. O que se ganha é a sessão não morrer.</p>
                        <p><strong>Um programa em ecrã inteiro deixa o ecrã como estava.</strong> Por SSH, sair do <code>htop</code> ou de um editor repõe de uma vez o que estava por baixo: é o ecrã alternativo do terminal, e o mosh não o transporta. Por mosh o terminal vive no servidor, por isso o que o programa pintou continua lá quando ele sai, cores incluídas. <code>clear</code> resolve.</p>
            <h3>Mosh através de um bastião</h3>
            <p>O mosh não pode ser encapsulado. Um salto é um canal dentro de uma ligação SSH, e o mosh não tem canais: leva o ecrã de um terminal por UDP e mais nada. Um host a que só se chega através de um bastião não pode, portanto, ser alcançado por mosh — e não é só aqui: o cliente mosh original também não consegue, porque o UDP tem de viajar directamente entre o telefone e o destino, enquanto um bastião reencaminha TCP.</p>
            <p>Por isso o SSHBorg inverte o arranjo, que é o que a própria documentação do mosh recomenda: <strong>mosh até ao bastião</strong> e, daí para dentro, um único comando <code>ssh</code>. O terminal passa a viver numa máquina cuja rede nunca muda, e a sua passagem do Wi-Fi para os dados só toca o trecho que o mosh protege.</p>
            <p>São precisas duas fichas de host e nenhuma opção nova:</p>
            <ol class="steps">
                <li>Na <strong>ficha do bastião</strong>, ligue o Mosh.</li>
                <li>Na <strong>ficha do destino</strong>, escolha esse bastião como primeiro salto da cadeia, exactamente como em qualquer cadeia.</li>
            </ol>
            <p>O interruptor do bastião é toda a decisão. O Mosh do destino fica desligado e indisponível — um host com cadeia não pode ter mosh próprio — e a secção dos hosts de salto diz o que vai acontecer em vez disso. Ao ligar, o terminal chega ao bastião por mosh e o SSHBorg escreve-lhe a linha <code>ssh</code> lá dentro: vê o comando no ecrã, como se o tivesse escrito.</p>
            <p>Tudo o resto decorre de o salto para dentro ser executado pelo bastião e não pelo telefone:</p>
            <ul>
                <li><strong>As opções de mosh que contam são as do bastião</strong> — a sua família de endereços, as suas portas UDP, o seu comando <code>mosh-server</code>. As do destino nunca são lidas, porque lá não arranca servidor mosh nenhum.</li>
                <li><strong>As palavras-passe são pedidas no terminal.</strong> Ao ssh do bastião não se pode entregar uma palavra-passe que o SSHBorg guarda, por isso pede-a ele e você responde no ecrã. Significa também que um salto depois do bastião não precisa de nada guardado: o selector mostra com o que cada host entra, e um salto sem nada guardado pode ser escolhido de qualquer forma. A palavra-passe do próprio bastião continua a ser usada normalmente: esse salto é o telefone que o faz.</li>
                <li><strong>A chave de host do destino é verificada pelo bastião</strong>, contra o seu <code>known_hosts</code> e não contra a que o SSHBorg tinha fixado. Da primeira vez a pergunta dele aparece no terminal e você responde ali.</li>
                <li><strong>O SFTP não muda.</strong> O separador dos ficheiros abre uma sessão SSH própria por toda a cadeia, exactamente como antes, porque essa pode ser encapsulada.</li>
                <li><strong>O encaminhamento de portas parte do bastião.</strong> Uma regra que nomeia uma máquina alcança-a como sempre; uma regra que diz <code>localhost</code> passa a significar o bastião, e não o host que está por trás.</li>
            </ul>
            <p>Se o mosh não conseguir arrancar no bastião aparece a escolha de sempre — continuar com SSH ou sair — e continuando, a cadeia é percorrida da mesma maneira, apenas sem a protecção do mosh.</p>
            <div class="callout callout-info">
                <div class="callout-label">// DICA</div>
                Quer o mesmo bastião das duas maneiras? Duplique a ficha dele e deixe o Mosh desligado na cópia: uma cadeia que começa na cópia é encapsulada como sempre, e uma que começa no original é percorrida a partir dele por mosh.
            </div>
            <h3>Quando não consegue arrancar</h3>
            <p>O SSHBorg nunca recorre ao SSH em silêncio. Se o servidor mosh não arrancar, ou se por UDP não voltar nada, diz-lhe qual das duas coisas aconteceu e oferece duas escolhas: continuar com SSH — a autenticação já está feita, portanto não custa nada — ou sair. Três das quatro causas possíveis estão no servidor, e a mensagem nomeia aquela que tem.</p>
            <div class="callout callout-info">
                <div class="callout-label">// DICA</div>
                O mosh não substitui o tmux. Mantém uma sessão viva através das mudanças de rede; o tmux mantém o seu <em>trabalho</em> vivo através de tudo o resto, incluindo a aplicação ser fechada ou o telefone reiniciado. Os dois juntos são o arranjo mais sólido: mosh para chegar ao servidor, e dentro do tmux tudo o que for longo.
            </div>`,

  doc_jump_hosts: `
            <h2>// JUMP HOSTS</h2>
            <p>Um jump host (também chamado bastion host) é um servidor intermédio pelo qual tem de passar para alcançar um servidor alvo não diretamente acessível a partir da internet. O SSHBorg suporta nativamente cadeias de salto simples e multi-salto.</p>
            <h3>Configurar um jump host no SSHBorg</h3>
            <ol class="steps">
                <li>Adicione o servidor bastião como host normal no SSHBorg (ex. <em>bastion</em>).</li>
                <li>Adicione o servidor alvo como outro host.</li>
                <li>Nas definições do host alvo, defina <strong>Jump host</strong> para o bastião criado.</li>
                <li>Ative <strong>Reencaminhamento de agente</strong> na entrada do bastião — isto permite que a sua chave seja reencaminhada através do bastião para autenticação no alvo.</li>
            </ol>
            <div class="callout callout-info">
                <div class="callout-label">// COMO FUNCIONA</div>
                O SSHBorg estabelece primeiro uma ligação SSH ao bastião e depois abre um canal TCP reencaminhado através dele para o servidor alvo. A chave privada nunca sai do telemóvel — o bastião apenas faz proxy do fluxo cifrado.
            </div>
            <h3>Cadeias multi-salto</h3>
            <p>Se precisar de saltar por mais de um servidor intermédio (ex. internet → bastião → dmz → alvo), crie uma entrada para cada salto e encadeie-as:</p>
            <ul>
                <li><strong>bastion</strong> — sem jump host, reencaminhamento de agente ativo</li>
                <li><strong>dmz</strong> — jump host = bastion, reencaminhamento de agente ativo</li>
                <li><strong>target</strong> — jump host = dmz</li>
            </ul>
            <div class="callout callout-warn">
                <div class="callout-label">// IMPORTANTE</div>
                O reencaminhamento de agente tem de estar ativo em <em>cada salto intermédio</em>, não apenas no primeiro. Sem isso, a cadeia de autenticação quebra e a ligação ao servidor final falhará com um erro "permission denied".
            </div>
            <h3>Configuração manual equivalente (para referência)</h3>
            <p>A configuração equivalente num <code>~/.ssh/config</code> de computador tem este aspeto:</p>
            <pre><code>Host bastion
    HostName bastion.example.com
    User admin
    ForwardAgent yes

Host target
    HostName 10.0.1.50
    User ubuntu
    ProxyJump bastion
    ForwardAgent yes</code></pre>
            <p>Com esta configuração, <code>ssh target</code> no seu computador salta transparentemente pelo bastião.</p>
            <h3>Requisitos de firewall</h3>
            <ul>
                <li>O telemóvel tem de conseguir alcançar o bastião na sua porta SSH (normalmente 22).</li>
                <li>O bastião tem de conseguir alcançar o alvo na sua porta SSH.</li>
                <li>O alvo <em>não</em> precisa de ser alcançável diretamente a partir do telemóvel.</li>
            </ul>`,

  doc_sessions: `
            <h2>// SESSÕES MÚLTIPLAS</h2>
            <p>O SSHBorg permite manter várias sessões de terminal SSH e gestor de ficheiros SFTP abertas ao mesmo tempo, mesmo para servidores diferentes.</p>
            <ul>
                <li>Toque num host para abrir um terminal, ou escolha <strong>Ficheiros</strong> no respetivo menu para abrir o gestor de ficheiros. Se o host já tiver sessões abertas, o mesmo menu abre outras.</li>
                <li>Mude entre sessões abertas com os separadores por baixo do terminal; um host com várias sessões abre um seletor numerado.</li>
                <li>As sessões permanecem ativas em segundo plano enquanto a ligação de rede se mantiver — no iOS apenas durante pouco tempo, veja <a href="#connection-drops">Quedas de ligação</a>.</li>
                <li>A lista de hosts mostra um pequeno distintivo junto a cada host com o número de sessões SSH e SFTP ativas, para ver de relance o que está aberto.</li>
            </ul>
            <div class="callout callout-info">
                <div class="callout-label">// DICA</div>
                Comandos de longa duração (compilações, cópias de segurança, seguimento de logs) continuam a correr mesmo quando muda para outra sessão. Use um multiplexador de terminal como <code>tmux</code> ou <code>screen</code> no servidor se quiser que sobrevivam mesmo a uma queda de ligação SSH.
            </div>`,

  doc_security: `
            <h2>// SEGURANÇA DA APP</h2>
            <h3>Bloqueio da app</h3>
            <p>Escolha como a app é protegida em <strong>Definições → Segurança → Bloqueio da app</strong>: <strong>Nenhum</strong> (predefinido), <strong>Apenas biométrico</strong> (impressão digital ou reconhecimento facial), <strong>Bloqueio do dispositivo</strong> (o PIN, o padrão ou a palavra-passe do dispositivo, além da biometria) ou um <strong>PIN ou frase-passe</strong> na app. Quando um bloqueio está ativo, o SSHBorg exige autenticação antes de mostrar qualquer host, credencial ou dados de sessão. Se a autenticação for recusada, ou se a cancelar, a app permanece no seu próprio ecrã de bloqueio com um botão para tentar de novo: não fecha, pelo que as sessões que tinha abertas continuam lá quando desbloquear.</p>
            <p>O <strong>PIN ou frase-passe</strong> na app funciona em qualquer dispositivo, mesmo sem hardware biométrico ou um bloqueio de ecrã do sistema — o que o torna a escolha certa numa Android TV. Alterá-lo ou removê-lo pede primeiro o atual. Não é recuperável se for esquecido: teria de limpar os dados da app ou reinstalá-la, por isso mantenha uma cópia de segurança dos seus hosts.</p>
            <p>Pode definir um tempo limite de inatividade — após esse tempo em segundo plano, a app bloqueia automaticamente.</p>
            <div class="callout callout-ios">
                <div class="callout-label">// iOS</div>
                O bloqueio oferece <strong>Nenhum</strong>, <strong>Apenas biométrico</strong> (Face ID ou Touch ID) e <strong>Bloqueio do dispositivo</strong> (o código do dispositivo ou a biometria). Não há PIN nem frase-passe na app.
            </div>
            <h3>Proteção de capturas de ecrã</h3>
            <p>Por predefinição, o SSHBorg bloqueia capturas de ecrã e gravação de ecrã para evitar que conteúdo sensível do terminal vaze através do ecrã de apps recentes ou ferramentas de captura.</p>
            <p>Se precisar de fazer uma captura (ex. para partilhar uma saída do terminal), pode desativar temporariamente a proteção em <strong>Definições → Segurança → Permitir capturas</strong>.</p>
            <div class="callout callout-ios">
                <div class="callout-label">// iOS</div>
                O iOS não permite que uma app bloqueie capturas ou gravações de ecrã, por isso esta definição não existe. Com um bloqueio da app ativo, o SSHBorg tapa o seu conteúdo assim que sai do ecrã, para que hosts e terminais não apareçam no seletor de apps.
            </div>
            <h3>Armazenamento de credenciais</h3>
            <p>Com <strong>Cifrar dados sensíveis</strong> ativado (veja <a href="#ssh-keys">Chaves SSH</a>), as palavras-passe e as chaves privadas são guardadas cifradas com uma chave protegida no <strong>Android Keystore</strong> — baseado em hardware no Android 10+ — ou, no iOS, no <strong>Porta-chaves</strong>, restrita a este dispositivo. As credenciais nunca são escritas em armazenamento externo nem transmitidas para lado nenhum.</p>
            <div class="callout callout-warn">
                <div class="callout-label">// NOTA SOBRE CÓPIAS DE SEGURANÇA</div>
                Como a chave de cifração nunca sai do hardware seguro do dispositivo, as chaves <strong>não podem ser restauradas</strong> a partir de uma cópia de segurança na cloud ou do dispositivo e não serão transferidas automaticamente para um novo telemóvel. Antes de mudar de dispositivo, certifique-se de autorizar uma nova chave gerada no novo dispositivo em todos os seus servidores.
            </div>
            <h3>A configuração mais segura</h3>
            <p>Cada peça acima já serve por si. Juntas são o mais seguro que a app oferece, e são dois minutos:</p>
            <ol>
                <li>Ative <strong>Definições → Segurança → Cifrar dados sensíveis</strong>.</li>
                <li>Ponha o bloqueio da app em <strong>Apenas biométrico</strong> — ou em <strong>PIN ou frase-passe</strong> se preferir não depender da biometria do telefone.</li>
                <li>Ponha o tempo de bloqueio em <strong>Imediatamente</strong>, ou no máximo <strong>30 segundos</strong>.</li>
                <li>Gere uma chave nova na app, com um nome que diga de que dispositivo é.</li>
                <li>Autorize essa chave nos seus servidores e use-a em vez da palavra-passe.</li>
            </ol>
            <p>Uma chave gerada no telefone nunca existiu noutro lugar: não há uma cópia mais antiga que possa já ter escapado, nem nada a limpar noutra máquina. Uma chave por dispositivo também significa que perder o telefone custa uma linha no <code>authorized_keys</code> — remove-a e os outros dispositivos continuam a funcionar, e é por isso que vale a pena escolher bem o nome.</p>
            <p>O que nada disto consegue fazer: se o telefone estiver comprometido, essa chave está comprometida com ele, seja o que for que a proteja no disco. Uma frase-passe também não a salvaria — quem consegue ler o armazenamento da app também lê o que escreve. É por isso que o SSHBorg pede a frase-passe de uma chave uma única vez, ao importá-la, e guarda a chave aberta em vez de guardar a frase (ver <a href="#ssh-keys">Chaves SSH</a>).</p>`,

  doc_android_tv: `
            <h2>// ANDROID TV</h2>
            <p>O SSHBorg funciona em Android TV e Google TV. Usa-se com o D-pad do comando, mas por ser uma app muito baseada em texto, um teclado físico faz uma grande diferença.</p>
            <h3>Navegar com o comando</h3>
            <ul>
                <li><strong>Setas do D-pad</strong> — movem o foco entre linhas e controlos.</li>
                <li><strong>OK (centro)</strong> — a ação principal: ligar a um host, abrir uma pasta, transferir um ficheiro, expandir um grupo. No terminal, abre o teclado no ecrã.</li>
                <li><strong>Voltar</strong> — subir um nível ou sair do ecrã.</li>
            </ul>
            <h3>Abrir o menu de uma linha</h3>
            <p>Para renomear, eliminar, editar, duplicar ou transferir a partir de uma linha, abra o seu menu: prima a <strong>tecla Menu (opções)</strong> do comando na linha focada, ou <strong>mantenha OK premido</strong> (pressão longa). O OK sozinho executa a ação principal, não o menu.</p>
            <h3>Escrever: use um teclado físico</h3>
            <p>Um <strong>teclado físico — USB ou Bluetooth</strong> (o Android TV suporta ambos) é fortemente recomendado e praticamente indispensável para o terminal. Com ele, os campos de texto e a shell funcionam normalmente.</p>
            <p>Sem um, o teclado no ecrã ainda serve para entradas curtas: foque um campo, prima OK para o abrir, escreva e prima <strong>OK / Ir</strong> no teclado para confirmar — no pedido de palavra-passe isto liga diretamente. Introduzir comandos da shell com o teclado no ecrã é, no entanto, pouco prático. No terminal, esse teclado abre-se com OK e fecha-se com Voltar.</p>
            <h3>Bloquear a app numa TV</h3>
            <p>Uma TV normalmente não tem leitor de impressões nem bloqueio de ecrã, por isso proteja a app com o bloqueio integrado por <strong>PIN ou frase-passe</strong> (Definições → Segurança) — funciona totalmente com o comando ou um teclado. Ver <a href="#security">Segurança da app</a>.</p>`,

  doc_licenses: `
            <h2>// LICENÇAS OPEN SOURCE</h2>
            <p>O SSHBorg é software livre, publicado sob a <strong>GNU General Public License v3</strong>. O código-fonte está no GitHub, tanto para a app Android como para a de iOS. Usa as seguintes bibliotecas, cada uma com a sua licença:</p>
            <ul>
                <li><a href="https://github.com/mwiede/jsch" target="_blank" rel="noopener"><strong>mwiede/JSch</strong></a> — o protocolo SSH no Android — licença ao estilo BSD</li>
                <li><a href="https://www.bouncycastle.org" target="_blank" rel="noopener"><strong>Bouncy Castle</strong></a> — a criptografia no Android — licença ao estilo MIT</li>
                <li><a href="https://github.com/Rosemoe/sora-editor" target="_blank" rel="noopener"><strong>sora-editor</strong></a> — o componente de edição de texto usado para alterar ficheiros no servidor, no Android — GNU LGPL v2.1</li>
                <li><a href="https://libssh2.org" target="_blank" rel="noopener"><strong>libssh2</strong></a> — o protocolo SSH no iOS — licença BSD</li>
            </ul>
            <p>Nenhuma delas se liga a nada por conta própria: os únicos endereços que o SSHBorg contacta são os servidores que lhe indicar, e sshborg.com quando toca num link. Não há bibliotecas de estatísticas, de publicidade nem rastreadores de qualquer tipo.</p>`,

  doc_backup: `
            <h2>// BACKUP DE CONFIGURAÇÃO</h2>
            <p>O SSHBorg pode exportar e importar configurações de hosts e definições da aplicação como ficheiro JSON. Isto permite transferir a lista de servidores para outro dispositivo ou manter uma cópia de segurança portátil da sua configuração.</p>
            <div class="callout callout-warn">
                <div class="callout-label">// IMPORTANTE</div>
                O backup inclui as configurações dos hosts e as definições da aplicação (terminal, aparência, comportamento). <strong>Palavras-passe e chaves SSH nunca são exportadas</strong> — o material da chave tem de ser reconfigurado num novo dispositivo. Porém, a cópia regista o <em>nome</em> da chave que cada host usa: se recriar uma chave com o mesmo nome antes de importar, os seus hosts voltam a ser associados automaticamente. O bloqueio da aplicação também não viaja: o PIN ou a frase-passe e a opção biométrica configuram-se de novo no novo dispositivo.
            </div>
            <h3>Exportar</h3>
            <p>Aceda a <strong>Definições → Backup → Exportar cópia</strong>. Escolha onde guardar o ficheiro através do seletor de ficheiros do sistema. O ficheiro chama-se <code>sshborg_backup.json</code> (<code>sshborg-backup-</code><em>data</em><code>.json</code> no iOS) por predefinição.</p>
            <h3>Importar</h3>
            <p>Aceda a <strong>Definições → Backup → Importar cópia</strong>. Selecione o ficheiro <code>.json</code> previamente exportado (ou criado manualmente). O SSHBorg irá fundi-lo com a lista de hosts existente:</p>
            <ul>
                <li>Os hosts cujo <strong>nome</strong> corresponde a uma entrada existente são <strong>atualizados</strong>.</li>
                <li>Os hosts com um novo nome são <strong>adicionados</strong>.</li>
                <li>Os hosts não presentes no ficheiro ficam <strong>inalterados</strong>.</li>
                <li>Um host atualizado mantém a palavra-passe, a chave e a chave de host aceite guardadas — a cópia nunca as contém.</li>
                <li>Um host sem chave é associado a uma chave cujo nome corresponde ao <code>keyLabel</code> exportado, se existir; caso contrário, o campo é ignorado.</li>
                <li>Um host atualizado mantém os dados de utilização que este dispositivo já tem — última ligação, contador e posição manual; o ficheiro só preenche o que falta.</li>
</ul>
            <h3>Formato JSON</h3>
            <p>O ficheiro exportado é um objeto JSON simples. Também pode criá-lo manualmente para importar em bloco uma lista de servidores de outra fonte.</p>
            <pre><code>{
  "version": 11,
  "exported_at": "2026-05-14T10:00:00Z",
  "groups": [
    { "name": "Produção", "color": -1754827, "position": 0 }
  ],
  "hosts": [
    {
      "label":           "O meu VPS",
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
      "keyLabel":         "Chave do meu VPS",
      "group":           "Produção"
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
            <p>O objeto <code>settings</code> (opcional) contém as definições da aplicação e é escrito automaticamente ao exportar; pode omiti-lo ao criar o ficheiro manualmente.</p>
            <h3>Referência de campos</h3>
            <ul>
                <li><code>label</code> — nome mostrado no SSHBorg. Usado como chave única para a fusão na importação. <strong>Obrigatório.</strong></li>
                <li><code>hostname</code> — endereço ou IP do servidor (IPv4 ou IPv6). <strong>Obrigatório.</strong></li>
                <li><code>port</code> — porta SSH. Predefinição: <code>22</code>.</li>
                <li><code>username</code> — utilizador de login. <strong>Obrigatório.</strong></li>
                <li><code>agentForwarding</code> — <code>true</code> para ativar o reencaminhamento do agente SSH. Predefinição: <code>false</code>.</li>
                <li><code>jumpMode</code> — <code>"simple"</code> (usa o texto de <code>jumpHosts</code>) ou <code>"host_list"</code> (usa IDs internos do SSHBorg). Use <code>"simple"</code> ao criar o ficheiro manualmente.</li>
                <li><code>jumpHosts</code> — jump hosts separados por vírgula no formato <code>[utilizador@]host[:porta]</code>. Apenas usado quando <code>jumpMode</code> é <code>"simple"</code>.</li>
                <li><code>portForwardings</code> — regras de reencaminhamento separadas por nova linha em sintaxe SSH, <code>-L</code> (predefinido) ou <code>-R</code>, ex. <code>"8080:localhost:8080\\n-R 9000:localhost:3000"</code>.</li>
                <li><code>sftpStartMode</code> — diretório inicial SFTP: <code>"last"</code> (lembrar o último visitado), <code>"fixed"</code> (usar sempre <code>sftpStartDir</code>), <code>"home"</code> (diretório pessoal do servidor). Predefinição: <code>"last"</code>.</li>
                <li><code>sftpStartDir</code> — caminho a usar quando <code>sftpStartMode</code> é <code>"fixed"</code>.</li>
                <li><code>sftpShowHidden</code> — <code>true</code> para mostrar os ficheiros ocultos (dotfiles, nomes começados por ".") no explorador SFTP deste anfitrião. Predefinição <code>false</code>.</li>
                <li><code>allowLegacyCiphers</code> — <code>true</code> para ativar os algoritmos legados descritos acima. Predefinição: <code>false</code>.</li>
                <li><code>mosh</code> — <code>true</code> para levar o terminal deste host por mosh. Precisa de <code>mosh-server</code> no servidor. Por omissão: <code>false</code>.</li>
                <li><code>moshFamily</code> — sobre que família de endereços a sessão é feita: <code>"auto"</code>, <code>"ipv4"</code> ou <code>"ipv6"</code>. Uma sessão fica na família onde nasceu, por isso é este campo que lhe permite segui-lo entre redes. Por omissão: <code>"auto"</code>.</li>
                <li><code>moshPorts</code> — as portas UDP entre as quais o <code>mosh-server</code> pode escolher, como <code>60001-60999</code> ou uma porta única. Omitido, o mosh usa o seu próprio intervalo de mil.</li>
                <li><code>moshCommand</code> — o que executar no servidor quando <code>mosh-server</code> não é o que uma shell não interativa encontra no PATH.</li>
                <li><code>clipboardWrite</code> — <code>true</code> para permitir que programas neste host coloquem texto na área de transferência do dispositivo, com <code>OSC 52</code>. Desligado em todos os hosts que não o digam, incluindo os de uma cópia escrita antes de este campo existir: concede algo a uma máquina, pelo que um silêncio só pode significar não.</li>
                <li><code>keyLabel</code> — nome da chave SSH que este host usa. Ao importar, se existir uma chave com este nome, é associada ao host; caso contrário, o campo é ignorado. A própria chave nunca é incluída na cópia.</li>
                <li><code>group</code> — nome do grupo a que o host pertence. Os grupos estão no array <code>groups</code> de nível superior, com <code>name</code> e <code>color</code> (ARGB como inteiro de 32 bits com sinal). Se um host referir um grupo ausente do array, este é criado automaticamente com uma cor predefinida — ao escrever o ficheiro à mão pode omitir o array.</li>
                <li><code>color</code> — cor opcional do host (ARGB como inteiro de 32 bits com sinal). Prevalece sobre a cor do grupo.</li>
                            <li><code>position</code> — lugar do host na ordem manual, contado dentro da sua própria secção (o bloco sem grupo ou um grupo). Se omitido, o host é acrescentado no fim. Os grupos têm a sua própria <code>position</code> no array <code>groups</code>.</li>
                <li><code>lastConnected</code> — momento da última ligação, em milissegundos desde a época Unix. Alimenta a ordem "usados recentemente".</li>
                <li><code>connectCount</code> — quantas sessões de terminal foram abertas para este host. Alimenta a ordem "mais usados".</li>
            </ul>
            <div class="callout callout-info">
                <div class="callout-label">// CAMPOS OPCIONAIS</div>
                Todos os campos exceto <code>label</code>, <code>hostname</code> e <code>username</code> são opcionais. Os campos omitidos assumem os seus valores predefinidos.
            </div>`,

  // ── changelog.html ─────────────────────────────────────────────────────────
  nav_changelog:               'Histórico de versões',
  page_title_changelog:        'SSHBorg – Histórico de versões',
  meta_description_changelog:  'Histórico de versões do SSHBorg para {PLATFORM}: o que mudou em cada versão.',
  changelog_subtitle:          'Todas as versões publicadas, da mais recente.',
};
