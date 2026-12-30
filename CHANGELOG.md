## 0.7.21+1.21.4 — O NeoBridge passa para o Minecraft 1.21.4

- Este ramo e so para o Minecraft 1.21.4. O 1.21.1 continua no ramo main.
- Licencas em ordem: o codigo do NeoForge e do Forge que vai no jar esta identificado como LGPL-2.1, com os autores, os textos das licencas e um zip com as fontes. O codigo proprio do NeoBridge continua MIT.
- Experimentado num servidor dedicado com 20 mods Forge e NeoForge verdadeiros ligados ao mesmo tempo (Biomes O' Plenty, Waystones, Jade, JEI, Iron Chest, JourneyMap, Xaero's Minimap, GeckoLib, TerraBlender, Collective e outros), sem erros no log.
- A API que o NeoForge 21.4 mudou foi refeita: modelos de item, ouvintes de recarga, receitas enviadas ao cliente, dicas dos itens, armaduras.
- Forge: mais API (de 66% para cerca de 73% dos membros publicos do 54.1.22). Entram a pancada antes da armadura (LivingHurtEvent), os eventos de dormir, de apanhar itens, do balde e do nome por cima das entidades, as camadas de ecra (AddGuiOverlayLayersEvent), as tarefas de entrada no servidor, os registos criados por mods (RegistryBuilder/makeRegistry do Forge) e o ForgeChunkManager.
- Forge: as 339 listas de etiquetas `forge:` (minerios, lingotes, vidros...) e 105 constantes de Tags. Faltavam todas, e as receitas que as pedem ficavam vazias.
- Forge: chamadas a classes que num lado sao interface e no outro nao (Lazy) deixam de ser recusadas pelo Java.
- Forge: ShulkerBoxTooltip e XaeroPlus faziam cair o arranque, e o aviso de um metodo em falta dado cedo de mais (Inventory Profiles Next) tambem.
- Forge: os construtores com fornecedores (baldes, baldes com peixe, liquidos), as configuracoes do Iceberg e os canais de rede usados antes de o jogador entrar (GlitchCore) funcionam. Sem o ultimo, o jogador ficava preso a entrar no mundo.
- Mods que procuram classes, campos e metodos do jogo pelo nome oficial, escrito em texto, passam a encontra-los (os mapas do Xaero deitavam a ligacao abaixo ao entrar no mundo).
- Forge: um @SubscribeEvent para AttachCapabilitiesEvent<BlockEntity> so recebe blocos. Recebia tambem entidades, e o Balm para Forge caia.
- Forge: abrir um menu de um mod que usa o Balm para Forge fazia cair o jogo.
- Um jar para varios carregadores posto em neoforge-mods/ ou forge-mods/ carrega como mod dessa pasta. Antes era mandado para a mods/ so por trazer um fabric.mod.json, e ha mods (JourneyMap) que so o trazem para avisar que se enganaram no carregador.
- Os mixins dos mods declaram o nivel do Mixin que o NeoForge traz. Sem isso o Fabric tratava-os como se fossem de hoje, e um aviso no NeoForge parava aqui o jogo.
- Um mixin que conte com um campo ou metodo que so existe no Minecraft do NeoForge ja nao fecha o jogo.
- O ServerStartingEvent dispara com os mundos ja carregados, como no NeoForge. Saia antes, e um mod que olhasse para o mundo nessa altura deitava o servidor abaixo.
- Os mods Forge que dizem ser so de cliente ficam de fora num servidor dedicado, como no Forge.
- Os access transformers dos mods Forge com nomes SRG passam a valer. Sem isso o Biomes O' Plenty deitava o servidor abaixo a gerar a primeira arvore.
- Mods muito maiores a correr ao mesmo tempo, no servidor e no cliente: EvilCraft, Integrated Dynamics e Tunnels, Alex's Mobs, Energized Power, Sophisticated Storage e Backpacks, Modular Routers, Tom's Storage, Reliquary, Accessories, Curios, Better Combat, Traveler's Backpack, Simple Voice Chat, Rechiseled, Moving Elevators, Oh The Biomes We've Gone, Storage Drawers, Colossal Chests, Pipez, Modonomicon, Jade, JEI e outros, mais de quarenta de uma vez.
- Cerca de cem eventos do NeoForge que ninguem disparava passam a disparar, e perto de quarenta e cinco interfaces de extensao passam a estar ligadas as classes do jogo.
- Os menus que levam dados do servidor para o cliente recebem-nos sempre. Abrir o livro do EvilCraft desligava o jogador.
- Os cabos, os blocos disfarcados, os armarios e os barris desenham-se com os dados do proprio bloco e nas camadas que o mod pede; as texturas ligadas do Fusion juntam-se bem.
- Um modelo com render_type que herda tudo de outro deixa de ficar invisivel (as folhas do Oh The Biomes We've Gone).
- As condicoes dos ficheiros de dados sao avaliadas com as etiquetas verdadeiras: tag_empty respondia sempre "vazia" e apagava receitas que deviam existir.
- Os fluidos dos mods tem fisica propria, e a velocidade de nado do NeoForge conta para todas as criaturas.
- Os mods que mantem chunks carregados passam a consegui-lo, e a conta fica gravada no mundo.
- Os modificadores de bioma e de estrutura de tipos proprios dos mods aplicam-se, com as suas condicoes.
- O getExistingData funciona nas entidades, nos mundos e nos chunks. Dava AbstractMethodError a quem lhe tocasse.
- Uma classe que seja ao mesmo tempo inventario e entrada de receita funciona. Os dois getItem tem nomes diferentes no Fabric e um deles ficava por fazer (Environmental Accumulator do EvilCraft).
- Um metodo de um mod que nao e publico e coincide com um das interfaces do NeoForge ja nao para o servidor (as criaturas a procurar caminho junto dos arbustos do Oh The Biomes We've Gone).
- As criaturas que calculam o caminho a parte (Alex's Mobs, por via do Citadel) voltam a andar. O LogicalSidedProvider nunca sabia qual era o servidor.
- As condicoes de receitas dos mods Forge (Balm) sao avaliadas. Davam AbstractMethodError por o Forge as chamar com mais um argumento.
- O UsernameCache guarda os nomes dos jogadores, e o FluidSpriteCache da as texturas dos fluidos em vez de null.
- Os ficheiros de idioma com textos formatados sao lidos. Um so texto desses deitava fora o ficheiro inteiro.
- Os mods traduzidos em disco sao refeitos sempre que o jar do NeoBridge muda, mesmo que a versao seja a mesma.
- Caca aos defeitos visuais, com o NeoForge 21.4.157 verdadeiro ao lado: os mesmos 43 mods, todos os blocos, itens, criaturas e menus fotografados nos dois e comparados. Saiu dai:
  - As pecas de modelos que os mods pedem a parte (RegisterAdditional) chegam-lhes no BakingCompleted. A Fabric API esvaziava essa lista um instante antes, e a ponta que mostra um cano do Pipez a extrair nao aparecia.
  - As texturas dos mods deixam de ter costuras e manchas ao longe, e os modelos sem camada declarada usam a que o NeoForge lhes daria.
  - Os liquidos semitransparentes dos mods desenham-se semitransparentes.
  - O feixe do farol, o ceu, as nuvens e a chuva dos mods, os simbolos no mapa, os icones de efeitos, a altura das barras do ecra e o nome do item na mao seguem o que o mod pede.
  - Os mods que precisam de stencil no ecra principal passam a te-lo.
  - Com a camara noutra entidade (cameras de vigilancia) o jogador ve-se a si proprio.
  - Abrir um mundo com mods ja nao mostra sempre o aviso de "definicoes experimentais". Os dados de cada mod passam a ter o nome que o jogo espera.
  - Os menus que levam os dados pelo proprio bloco (writeClientSideData) abrem. O do Block Pocket Manager do SecurityCraft expulsava o jogador do mundo.
  - Um bloco de um mod feito a partir de um bloco do jogo (a mina Creaking Heart do SecurityCraft) ja nao rebenta por o tipo ser outro.
  - Os liquidos de mods que usam o tipo da agua ou da lava dao as texturas e a cor certas.
  - Por baixo dos itens do jogo aparece "Minecraft" e nao "minecraft", e as dicas mostram os atributos que o item define em codigo.
- Um mundo vindo do NeoForge mantem os dados dos mods (getPersistentData e attachments) em jogadores, criaturas, blocos, chunks e dimensoes. Antes desapareciam ao abri-lo.
- O leite como liquido existe quando um mod o pede.
- O fogo pegava e queimava com os dois valores trocados nos blocos dos mods.
- Mais de vinte ganchos de blocos e criaturas que ninguem chamava passam a contar: camas, escadas, carris, slime, redstone, terra lavrada, coral e betao, escudos, armaduras, renascimento, mo e reparacao.
- As configs gravam-se quando o mod o pede, recarregam quando se mexe no ficheiro com o jogo aberto (ModConfigEvent.Reloading), e as de servidor sao enviadas a quem entra. Ao sair, os valores do servidor nao ficam para o mundo seguinte.
- Os comandos /neoforge (tps, track, entity, generate, dimensions, mods, tags, dump, data_components) e /config showfile existem.
- Um comando que comece por um nome de cliente mas seja do servidor segue para o servidor em vez de dar erro.
- A duracao do dia muda (/neoforge day e os mods que a mudam), e as prioridades de receitas contam.
- Os blocos com luz propria que varia de sitio para sitio iluminam mesmo, e a luz mantem-se ao reabrir o mundo.
- Cada item no chao dura o tempo que o mod diz (lifespan), e as criaturas sabem como nasceram. Os dois ficam gravados, e leem-se de um mundo do NeoForge.
- Bambu, trepadeiras, chorus, cogumelos e fungos gigantes perguntam aos mods antes de crescer.
- Um attachment com dados que nao se conseguem gravar ja nao estraga o resto, e as copias ao morrer e ao voltar do End seguem as regras do NeoForge.
- Os separadores do criativo ficam pela ordem que os mods pedem, e os que pedem barra de procura tem-na (Oh The Biomes We've Gone).
- Os carris dos mods contam: a forma que o carril diz ao carrinho (getRailDirection), os eletricos e os ativadores proprios, nos carrinhos antigos e nos novos.
- As flags de funcionalidades dos mods (featureFlags no neoforge.mods.toml) existem, ficam gravadas no mundo e chegam ao cliente.
- Um tipo novo de livro de receitas guarda se esta aberto e filtrado, e as abas de procura dos mods estao sempre a vista.
- Os mods podem ler o seu proprio neoforge.mods.toml (getConfig, propriedades, logotipo, pagina). Vinha tudo vazio.
- O isRemotePresent dos canais do Forge diz a verdade. Respondia sempre que sim.
- O dano passa pelos passos do NeoForge com um so contentor (escudo, armadura, resistencia, encantamentos, absorcao): os mods podem mexer em cada um. O LivingDamageEvent.Pre vinha antes da armadura.
- Os escudos dos mods que so dizem que travam (ItemAbilities.SHIELD_BLOCK) travam mesmo.
- Os mods podem juntar blocos a block entities do jogo (BlockEntityTypeAddBlocksEvent); as cabecas dos mods desenham-se.
- Eventos que nunca disparavam: pistoes, avisos aos vizinhos, teleporte do enderman, do shulker e da perola, acabar de usar um item, item largado em cima de outro, chao das arvores grandes, fogo e pedra da lava, coracoes, distancia da camara, rato, pausa; e do Forge o LivingTickEvent e o LivingDamageEvent.
- As funcoes de dificuldade e de mensagem de morte dos tipos de dano dos mods sao usadas.
- Portas, camas e plantas altas avisam os mods com todos os blocos de uma vez (EntityMultiPlaceEvent); recusar repoe tudo, incluindo o item. Os blocos postos por qualquer item (isqueiro, machado) tambem avisam.
- O mundo guarda a lista de mods e avisa (log e ModMismatchEvent) quando um mod mudou de versao ou falta.
- Permissoes: um mod pode trazer o seu tratador (opcao permissionHandler) e ha o no neoforge.use_entity_selectors.
- Estruturas de mods em mundos antigos (RegisterStructureConversionsEvent), fases de desenho dos mods (RegisterStageEvent) e block entities fora da vista deixam de ser desenhados.
- Comparacao das alteracoes que o NeoForge faz ao jogo, uma a uma. Vieram as receitas, etiquetas, tabelas de saque e progressos que faltavam: tesouras, arcos, bestas, escudos e canas de mods servem agora onde o jogo so aceitava os seus.
- Configs dos mods com as regras do NeoForge: um valor fora dos limites e corrigido, uma lista estragada volta ao valor de origem, um ficheiro ilegivel fica guardado como .bak. Um ficheiro gravado com a marca invisivel do Bloco de Notas (BOM) le-se bem e nao perde as escolhas. O ecra de configuracoes do NeoForge passa a existir, e os configs do proprio NeoForge (neoforge-server.toml e outros) sao lidos.
- API do NeoForge completa: cerca de 300 metodos e classes que faltavam, e que deitavam abaixo o mod que os usasse (FluidInteractionRegistry com condicao, dependencias em IModInfo, Sheets.addWoodType, Button com Builder, objetivos de arco para qualquer criatura, efeitos com curva por nivel).
- Criaturas com arcos e bestas de mods, e dispensadores com tesouras e isqueiros nos blocos e bichos de mods.
- O FinalizeSpawnEvent diz de que gerador vem a criatura, o MobSplitEvent sai antes de os filhos entrarem no mundo e o FluidPlaceBlockEvent tambem sai quando a agua toca na lava.
- Os progressos com muitos separadores tem paginas. As sugestoes dos comandos acham os itens dos mods so pelo nome.
- Os datapacks dos mods com o "remove" das etiquetas, os conjuntos neoforge:any, and, or e not, as condicoes dentro das tabelas de saque, as receitas sem forma com mais de nove ingredientes e as pastas a mais do pack.mcmeta (overlays e neoforge:overlays) passam a ser lidos.
- O raio do farol, a outra metade de um bau duplo e os estandartes ja nao desaparecem quando o bloco deles sai do ecra: era um engano desta mesma versao.
- Os bichos boiam nos fluidos dos mods, e o LivingChangeTargetEvent tambem sai para os que escolhem o alvo pelo cerebro (piglins, axolotes, wardens).
- Os baus dos mods que mudam a textura com getMaterial aparecem com ela.
- Um servidor dedicado aparece sozinho na lista de quem esta na mesma rede (advertiseDedicatedServerToLan), e removeErroringEntities e removeErroringBlockEntities passam a funcionar.
- Os chapeus, capas e botas dos mods desenham-se com a forma deles. O chapeu de bruxa do Reliquary, por exemplo, saia com a forma de um capacete do jogo. Voltam tambem os tipos de letra, as poses de braco e as sobreposicoes de ecra que os itens dos mods registam.
- A pesquisa do modo criativo volta a mostrar os livros encantados todos. Faltavam os de nivel maximo.
- O raio do farol, e os raios e efeitos grandes dos mods, ja nao desaparecem em certos angulos da camara.
- A mensagem de desmontar e o nome do item ja nao ficam por cima dos coracoes da montada.
- O que um mod larga no chao pode ser uma entidade dele (hasCustomEntity): a mochila do Traveler's Backpack e a do Sophisticated Backpacks com o melhoramento eterno ficam outra vez protegidas.
- Os itens que decidem o golpe (onLeftClickEntity), os que se transformam ao serem encantados, a terra de cultivo dos mods, os blocos partidos por pistoes e os liquidos e blocos que os bichos devem evitar passam a ser ouvidos.
- Um golpe recusado por um mod no cliente chega na mesma ao servidor, como no NeoForge.
- Um mapa ainda sem numero segura-se aberto na mao, e os mapas proprios dos mods dao os seus dados na mao e nas molduras.
- O Puzzles Lib, o Iceberg, o Resourceful Config, o Galosphere e o Visuality ja carregam.
- Um mixin de um mod que usa um campo, um argumento ou uma variavel que so o NeoForge tem ja nao para o jogo.
- Os mixins dos mods chegam aos metodos que o NeoForge acrescenta: casas do inventario, dicas, barras do HUD, particulas.
- Um liquido que evapora no Nether deita fumo.
- Mais 62 mods NeoForge abrem e jogam-se ao mesmo tempo (Puzzles Lib e os mods dele, os Macaw's, Waystones, Biomes O' Plenty, Galosphere, Subtle Effects, BetterF3, Inventory HUD e outros), com itens, blocos, menus e HUD comparados imagem a imagem com o NeoForge.
- Mods em Kotlin: o Kotlin for Forge carrega, e os mods que dependem dele (Fzzy Config, Subtle Effects) tambem.
- Cada parte do HUD do jogo (coracoes, efeitos, chat, titulo...) e uma camada do NeoForge: um mod pode esconde-la, troca-la, ou desenhar a dele por baixo ou por cima.
- As plantas em cruz, e tudo o que tem faces rodadas, tem na mao e no inventario a mesma luz que no NeoForge; ficavam escuras.
- Um mod pode juntar grupos a uma tabela de saque quando ela carrega, criar blocos quando os outros se registam (Easy Anvils) e perguntar pelo servidor nos modificadores de bioma. Cada uma destas impedia o mundo de abrir.
- Mais de 90 mods NeoForge novos abrem e jogam-se ao mesmo tempo (Xaero's World Map, Puzzles Lib, Curios, YUNG's, Easy Villagers, Butchery, Inventory Profiles Next, FancyMenu e outros).
- No ecra dos pacotes de recursos ha uma so linha para todos os mods, "Mod Resources", como no NeoForge, e os pacotes do jogador ficam por cima dela mesmo quando se junta um mod novo. Um pacote que um mod esconde (Pack.hidden) nao aparece.
- Os mods arrancam a parte do cliente quando ja ha recursos (FMLClientSetupEvent), e registam os pacotes de rede depois de tudo carregado. O Xaero's World Map parava o jogo e o XaeroLib nao arrancava.
- Uma espada criada so com as propriedades (new SwordItem(properties)) funciona.
- Os mods que trazem la dentro a Fabric API convertida para NeoForge usam a verdadeira. O jogador nao conseguia entrar no mundo.
- O Inventory Profiles Next, e outros mods em Kotlin, ja nao falham a cada instante com VerifyError.
- Um bloco de um mod que e ao mesmo tempo uma arca e a entrada de uma receita (o alto-forno do Ultimate Car Mod, o talho do Butchery) ja nao rebenta com AbstractMethodError ao ser pousado nem desliga o jogador ao abrir o menu.
- O ecra dos controlos abre quando um mod usa uma categoria de teclas que o jogo nao conhece, e o Controlling guarda as teclas com Ctrl, Shift e Alt.
- O botao "Mods" do NeoForge esta no titulo e na pausa, com o ecra dele: a lista dos mods, os dados de cada um e o botao de configurar. Com o Mod Menu instalado fica so o do Mod Menu.
- Os mods que se prendem ao desenho dos ecras (drawScreen) voltam a faze-lo: a barra do FancyMenu nao aparecia.
- Os itens planos com "render_type" translucido desenham-se translucidos.
- As particulas opacas veem-se atraves da agua, como no NeoForge (MC-161917).
- As mensagens do FML (FMLTranslations) saem traduzidas em vez de mostrarem o nome da chave.
- Os pacotes de texturas que um mod traz dentro de si aparecem na lista de pacotes: o aviso saia antes de os mods existirem.
- O jogo e o NeoForge tambem tem ficheiro em getModFileById. O Inventory Profiles Next procurava-os e, sem eles, nao ligava nenhum dos seus mixins.
- O que os mods desenham entre as barras de vida, armadura e comida fica no sitio certo: a saturacao do AppleSkin saia uma linha acima.
- Os mods que mexem no desenho de cada casa do inventario (renderSlotContents) ou da barra de itens (renderHotbar) funcionam como no NeoForge: Item Borders, Inventory Profiles Next.
- ScreenEvent.Render.Pre e Post saem no mesmo ponto do NeoForge, e cancelar o Pre impede o desenho. O JEI ja nao fica por cima da barra do FancyMenu.
- Os mixins de mods que se prendem ao processBlockInfos do NeoForge (Structure Gel) sao aplicados.
- O REI volta a listar todas as variantes do mesmo item (pocoes, livros encantados, quadros): o metodo do NeoForge com que ele le os separadores criativos nao existia, e ficava so uma de cada.
- As regras de acesso (AT) dos mods com pontos nos tipos sao lidas: o ecra dos avancos do Paginated Advancements fechava o jogo.
- O martelo do Just Hammers parte a area toda tambem em modo criativo.
- Os mods que se prendem ao desenho do braco recebem o jogador; vinha vazio e a HammerLib fechava o jogo ao entrar no mundo. O brilho colorido dela tambem e aplicado.
- Level.addFreshBlockEntities, FMLLoader.versionInfo, SidedThreadGroup.newThread e o BusBuilder (barramentos de eventos feitos pelos mods) existem.
- O arranque comum dos mods (FMLCommonSetupEvent) corre no cliente ja com o jogo pronto, na primeira recarga, como no NeoForge.
- Um registo de um mod sem o valor por omissao avisa em vez de fechar o jogo.
- Os modificadores de saque respeitam as condicoes (neoforge:conditions) e a ordem do NeoForge, e o LootModifierManager existe.
- O motor de JavaScript que o NeoForge traz (Nashorn) vem no jar, com a licenca dele.
- Contornado um defeito da Fabric API que impedia o mundo de abrir quando um mod comparava ingredientes proprios.
- O Universal Mod Core volta a registar as receitas dele: abre um campo do NeoForge que aqui era privado.

## 0.7.16 — Os configs de servidor vinham do sitio errado, e dois enganos meus do 0.7.15

- As afinacoes que um modpack traz para os mods nao chegavam a valer nada. Os configs de servidor do NeoForge nao vivem na pasta config/ do jogo: vivem dentro do mundo, em serverconfig/, e o NeoForge copia-os de defaultconfigs/ quando o mundo nasce. E assim que um modpack afina os mods, e e por isso que cada mundo pode ter afinacoes suas. O NeoBridge lia-os todos da pasta config/, e portanto quem mexesse no serverconfig do mundo, ou quem instalasse um modpack com afinacoes, nao via diferenca nenhuma. Agora sao lidos de dentro do mundo quando ele abre, vindos de defaultconfigs/ a primeira vez, e os mods sao avisados (ModConfigEvent.Loading e Unloading). Testado com um mod feito para isso: ao arrancar le 7, que e o valor do proprio mod, e mal o mundo abre passa a ler 42, que e o do modpack.
- Um mod com registo proprio por datapack deixava de arrancar. No 0.7.15 pus o DataPackRegistryEvent a ser postado sem reparar que ja o era, dentro do runRegistration, desde sempre. O Fabric recusa o segundo com "has already been registered!", e o jogo ia abaixo no arranque. Ficou so o que ja la estava, que e no momento certo.
- Os packs que os mods trazem dentro do jar apareciam a dobrar. O AddPackFindersEvent tambem ja era postado desde o 0.7.4, pelo PackRepositoryMixin, que alias deduz melhor o tipo do pack do que o meu. O mixin novo perguntava aos mods uma segunda vez e juntava tudo outra vez a lista.

## 0.7.15 — Mods assinados que nao carregavam, ids antigos que se perdiam, e eventos que nunca disparavam

- Os mods Forge assinados passam a carregar. Mal se toca numa classe, a assinatura do jar deixa de bater certo; o NeoBridge ja deitava fora os ficheiros de assinatura nos jars NeoForge, mas nao na traducao dos jars Forge, e o mod ia ser lido outra vez a frente com a assinatura partida. Resultado: SecurityException e o mod inteiro ficava de fora.
- Os packs que os mods trazem dentro do jar passam a existir. O AddPackFindersEvent estava todo escrito e nunca era postado, por isso um resource pack ou um data pack embutido num mod (texturas alternativas, receitas de compatibilidade) nao aparecia ao jogador. Pergunta-se agora aos mods a cada repositorio de packs que o jogo cria, como faz o NeoForge.
- Os registos por datapack dos mods passam a ser declarados. O DataPackRegistryEvent.NewRegistry tambem estava escrito e nunca era postado: um mod cujo conteudo venha em JSON num registo so dele ficava sem esse registo, e o conteudo nao existia para o jogo. Tem de ser dito enquanto os mods arrancam, que e a unica altura em que o Fabric os aceita.
- O addAlias passa a valer. E assim que um mod muda o id de um bloco ou de um item sem que os mundos ja gravados percam o que la esta: diz ao jogo que o id antigo aponta para o novo. Era um metodo vazio, e o que o jogador tivesse com o id antigo virava ar. Agora, quando o registo nao encontra um id, experimenta o alias antes de desistir, e isso chega a tempo mesmo nos registos com valor por omissao, que sao os dos blocos e dos itens.
- O ItemAttributeModifierEvent, que existia mas nunca disparava, passa a disparar. E dos mais usados que ha: e por ele que um mod muda o dano, a velocidade de ataque ou a armadura de um item, incluindo os itens do proprio jogo. Apanham-se as duas formas de percorrer os modificadores e, dentro de cada uma, tanto o caminho do componente do item como o dos modificadores de origem.
- O FinalizeSpawnEvent, que existia mas nunca disparava, passa a disparar. E por ele que os mods mudam o que um bicho traz vestido, a dificuldade com que nasce, ou recusam o nascimento.
- O ItemExpireEvent, que existia mas nunca disparava, passa a disparar, e passa a ser cancelavel como no NeoForge: um mod que o cancelasse levava com um erro de metodo em falta. Serve para deixar um item ficar no chao mais tempo, ou para sempre.
- O LevelEvent.Load e o LevelEvent.Unload passam a ser anunciados tambem do lado do cliente. So saiam do lado do servidor, e um mod que so trate do que se ve (mapas, HUDs, texturas por dimensao) nunca sabia que o mundo tinha mudado.
- O IForgeRegistry ganhou o register, o getCodec, o getDefaultKey e o isEmpty, que faltavam: um mod Forge que registasse coisas em cima do proprio registo nao encontrava metodo nenhum.

## 0.7.14 — Mais quinze bugs graves: mixins de mods que fechavam o jogo, handlers herdados que nunca corriam e eventos que nunca chegavam a disparar

- Os mixins dos mods em classes internas deixam de fechar o jogo. O campo por onde uma classe interna chega a de fora chama-se this$0 no NeoForge, mas no Fabric tem nome mapeado (field_24240 no Font$StringRenderOutput), porque os mapeamentos oficiais nao dao nome a campos sinteticos. O @Shadow nao encontrava campo nenhum, o mixin rebentava a aplicar e levava o jogo todo atras: era o caso do Jade, que e dos mods mais instalados que ha. Agora o NeoBridge le a classe alvo, descobre como o campo se chama de verdade e poe esse nome como alias do @Shadow.
- Os access transformers com wildcard passam a valer. O * (todos os campos de uma classe) e o *() (todos os metodos) eram deitados fora, porque o Access Widener do Fabric nao tem wildcard: um mod que conte com eles levava IllegalAccessError a primeira vez que tocasse num membro privado. Cada uma dessas linhas e aberta agora numa entrada por membro, lida dos mapeamentos.
- O bus de eventos do Forge passa a ver os @SubscribeEvent herdados. So olhava para os metodos declarados na propria classe, por isso um mod cujos handlers estao numa classe base nao recebia nada; e pior, logo a seguir rebentava com "nao tem metodos @SubscribeEvent", desligando o mod inteiro por causa disso. Agora percorre a hierarquia toda (sem contar duas vezes um metodo redefinido) e, quando mesmo assim nao ha handlers, limita-se a avisar no log, como faz o bus do Forge.
- Um mod desativado deixa de continuar a correr. Os @SubscribeEvent dele ficavam no bus depois de o mod ser desligado: corriam a cada evento e rebentavam outra vez, muitas vezes levando o jogo atras. Cada listener passa a saber de que mod veio e sai do bus quando esse mod e desativado.
- O EntityJoinLevelEvent passou para antes de a entidade entrar no mundo, que e o unico sitio onde cancela-lo faz alguma coisa: o aviso do Fabric so chega depois de ela ja la estar e nao deixa recusar nada. Tambem passa a dizer a verdade sobre se a entidade vinha do disco, que antes ia sempre a false. Os jogadores continuam a ser so anunciados, porque entram por outro caminho.
- O addGenericListener do Forge existe. E assim que um mod Forge pendura capabilities sem ser por @SubscribeEvent, e como o metodo nao existia a chamada nao encontrava nada: as capabilities desse mod nunca chegavam a existir.
- Faltavam dezasseis chaves nas ForgeRegistries.Keys (atributos, encantamentos, pocoes, tipos de receita, particulas, biomas e outras). Uma chave em falta e um NoSuchFieldError a ler a classe, ou seja o mod morre logo no arranque.
- O RegistryObject do Forge recuperou os metodos que lhe faltavam: isPresent, ifPresent, map, filter, orElse, orElseGet, orElseThrow, stream e lazyMap. Um mod pergunta isPresent() antes de usar o que registou, e como o metodo nao existia via o objeto como ausente para sempre.
- O makeRegistry passa a existir, nas varias formas que teve entre versoes. E assim que um mod cria um registo so dele, e sem isto ficava sem ele e rebentava na primeira vez que lhe tocasse.
- O LivingDeathEvent dispara agora dentro do die, como no Forge, e nao antes do totem da imortalidade: a entidade era dada como morta e o evento disparava na mesma, mesmo quando o totem a salvava a seguir.
- O inventario do jogador entra finalmente no LivingDropsEvent. A captura de drops so apanhava o que passa pelo spawnAtLocation, e o inventario vai para o mundo por outro caminho: um mod de tumulos, de mochilas ou um encantamento que guarda os itens nao via nada do que o jogador trazia.
- Tres eventos que estavam declarados mas nunca disparavam passam a disparar: o ItemTossEvent (largar um item), o BonemealEvent (po de osso nas plantas dos mods) e o LivingExperienceDropEvent (a experiencia que um mob larga).
- O level() do TooltipContext deixa de arrastar uma classe de cliente. O TooltipContext e comum e os mods chamam-no de codigo comum: num servidor dedicado a primeira vez que um mod pedisse o mundo do tooltip rebentava com NoClassDefFoundError e levava o servidor atras.
- Um mod desativado a meio do registo deixa de rebentar o jogo todo. Os objetos que ja tinham pedido holder mas nunca chegaram a ser registados faziam o freeze do registo rebentar com "Some intrusive holders were not registered", por causa de um mod que ja estava desligado.
- O enqueueWork deixa de engolir erros. O trabalho que rebentava ia para um CompletableFuture falhado que ninguem olha (o padrao normal e chamar e esquecer), por isso o mod ficava meio registado e sem uma linha no log a dizer porque. O mesmo nos handlers de pacotes, que agora escrevem o erro no log em vez de o perderem.

## 0.7.13 — Doze bugs apanhados a ler o codigo: dados que se perdiam, comboios que partiam a ligacao, eventos que nao chegavam a ninguem e os modelos dos mods ignorados

- O CompositeModel passa a filtrar por camada quando lhe perguntam por uma: cada pedaco so da as faces da camada pedida, e o conjunto diz todas as camadas que os seus pedacos pedem. Antes dava sempre tudo, e quem perguntasse camada a camada desenhava o conjunto inteiro em cada uma. So o codigo dos mods pergunta assim, porque a construcao normal de chunks no Fabric nao passa camada nenhuma: ai nada muda.
- As capabilities do Forge deixam de se perder na gravacao. O NBT lido do save ficava a espera de alguem perguntar por elas, e se o chunk recarregasse e voltasse a gravar sem ninguem lhe tocar os dados iam-se para sempre.
- Os attachments que se gravam recebem o dono verdadeiro em vez de null. Um mod que use o dono no construtor ou no serializer rebentava a ler, e a gravacao seguinte escrevia por cima com o valor por omissao.
- Os chunks forcados contam agora quem os pediu: cada pedido guarda o controlador e o dono, numa conta por mundo e por chunk. Tirar um de dois chunk loaders do mesmo chunk descarregava-o debaixo do outro, e dois controladores com o mesmo dono contavam como um so. A conta e so desta sessao e nao distingue um /forceload posto a mao, como ja acontecia antes.
- Os global loot modifiers passam a ser lidos no primeiro loot, com os registos do datapack. Em 1.21.1 os encantamentos sao um desses registos, e um modifier com match_tool de silk touch ou de fortune nao se conseguia ler: os seus drops nunca aconteciam.
- Os canais do Forge dao um RegistryFriendlyByteBuf sempre que ha mundo, a enviar e a receber. Em 1.21.1 e o unico buffer que escreve ou le um ItemStack e os mods contam com ele; antes um mod que sincronizasse inventario levava ClassCastException.
- Os pacotes dos canais do Forge vao para o sitio certo nos dois sentidos. Para uma ligacao que ja saiu da lista, o pacote caia no envio para o servidor, o que num servidor dedicado dava IllegalStateException no meio do tick; e do lado do cliente a ligacao do contexto vem sempre a null, por isso decidir so por ela deitava fora tudo o que um mod mandasse do cliente para o servidor.
- Os comboios do Create deixam de partir a ligacao. Os serializadores de dados de entidade que os mods registam nao estavam ligados ao EntityDataSerializers do vanilla, que e quem le e escreve esses dados: um serializador desconhecido vale id -1 e desliga o jogador com "Unknown serializer type".
- Os eventos proprios dos mods Forge voltam a chegar a quem os ouve. No Forge o post devolve se o evento ficou cancelado e aqui devolvia o evento, por isso a chamada nao encontrava metodo nenhum e era ignorada em silencio, a responder sempre "nao cancelado": era assim que um addon falava com o mod principal.
- O AddReloadListenerEvent passa a trazer os registos e os recursos do reload em vez de dois nulls. Um mod que pedisse os registos para ler os seus dados levava NPE e deitava abaixo o reload de datapacks, e com ele a abertura do mundo.
- Os modelos dos mods voltam a ser ouvidos quando a classe deles nao e publica. O NeoBridge ligava-se aos metodos deles com um lookup publico, que recusa uma classe nao publica ainda que o metodo o seja: quase todos os modelos do AE2 sao assim, e as camadas e as transformacoes que pediam eram deitadas fora sem erro nenhum.
- Um servidor dedicado deixa de ir abaixo a perguntar getModelData. A tabela de redirecionamentos mandava essa chamada para uma classe so-cliente nos dois lados, e o getAppearance do AE2 e do Create, que corre no servidor, dava NoClassDefFoundError.

Tudo isto foi encontrado a ler o codigo, nao em jogo: nenhum destes bugs foi visto a acontecer e nenhuma destas correcoes foi testada no jogo. Nao houve 0.7.11 nem 0.7.12 publicadas: ficaram so no disco, e as suas correcoes vao aqui dentro. Por fazer: o StructureModifier a aplicar estruturas, as capabilities do ItemStack, os jars Forge assinados (as assinaturas sao copiadas e depois falham a verificacao), as bibliotecas Forge embutidas sem mods.toml, o SimpleChannel sem send(Object, Connection) nem isRemotePresent, o PacketDistributor.NEAR, o MessageBuilder.codec, e as tres coisas grandes que faltam no desenho do lado do cliente: as trocas de modelo do ModifyBakingResult nao chegam aos blocos postos, a construcao de chunks nunca pede o getModelData (cabos do AE2 invisiveis) e o getQuads de cinco argumentos nao e chamado ai.

## 0.7.10 — A rede antiga do Forge passa a existir: canais e mensagens, nao so chamadas que caem

Os mods do Forge falam pela rede por canais que o NeoForge ja nao tem: o `ChannelBuilder`, o `SimpleChannel`, o `EventNetworkChannel` e o velho `NetworkRegistry`. Nada disso existia aqui, e um mod que mandasse um pacote caia na rede de seguranca — a chamada devolvia um valor seguro, ficava um aviso no log e o pacote nunca saia. Agora os canais sao mesmo canais, por cima da rede do Fabric.

- **Canais do Forge por cima do Fabric.** O Forge da ao mod um canal com um id e deixa-o mandar bytes crus la dentro; o Fabric quer um tipo de pacote registado. Ha agora um tipo por canal, registado nos dois sentidos assim que o canal nasce, e os bytes chegam a quem o canal mandar. Um mod que rebente a tratar um pacote deixa o erro no log em vez de levar o jogo com ele.
- **As duas geracoes da API ao mesmo tempo.** O Forge 1.21.1 ainda traz a API velha, a do `NetworkRegistry.newSimpleChannel` — que e a que a documentacao dele mostra —, ao lado da nova, a do `ChannelBuilder.named(...)`. As duas entram pelo mesmo sitio. O que quem trata a mensagem recebe como segundo argumento mudou de uma geracao para a outra, e como os genericos se apagam nao da para ter os dois metodos; entao entrega-se um objeto que e as duas coisas ao mesmo tempo, e cada mod ve o que espera ver.
- **O `PacketDistributor` do Forge separado do do NeoForge.** Tem o mesmo nome e nao e a mesma coisa: no Forge e um objeto com constantes e um `with(...)`, no NeoForge sao metodos estaticos. Ficam em classes diferentes, e a tabela de nomes manda cada mod para a sua. Os alvos resolvem-se na hora de enviar, por isso um alvo guardado pode ser reutilizado, como no Forge.

Nao ha negociacao de versao de protocolo: o canal existe sempre, que e o comportamento de um canal opcional do Forge e o unico que faz sentido quando do outro lado pode estar um servidor que nem sabe o que isto e. O `Channel.VersionTest` ficou de fora.

Por fazer: a filtragem por render type no `CompositeModel`, o `StructureModifier` a aplicar estruturas e as capabilities do ItemStack.

## 0.7.9 — Os ovos de spawn e as particulas voltam a funcionar, nao so a existir

A 0.7.8 fez as classes que faltavam deixarem de ser conchas vazias. Esta trata do passo seguinte: tres sitios onde a classe ja estava la, mas nada a ligava ao jogo.

- **Cores dos ovos de spawn dos mods.** O NeoForge regista-as num `@EventBusSubscriber` do lado dele, que aqui nao corre, porque as classes do proprio NeoBridge nao sao varridas por anotacoes. E a vanilla tambem nao chegava la: ela da a tinta aos ovos que estao no mapa `BY_ID`, e como os ovos adiados entram todos com a chave nula, so o ultimo la ficava. Os ovos dos mods sairam por tingir ate agora. Passam a ser registados um a um no arranque do cliente.
- **Dispensers com ovos de spawn dos mods.** Faltava por completo a `DispenseItemBehavior` que o NeoForge regista no common setup. Um dispenser carregado com um ovo de um mod limitava-se a cuspir o item em vez de criar a criatura.
- **ModelDataManager a responder a serio.** O `level.getModelDataManager().getAt(pos)` devolvia sempre vazio, enquanto o caminho irmao, o `BlockAndTintGetter.getModelData(pos)`, ja ia buscar os dados ao block entity. Quem passasse pelo gestor — as particulas da CodeChickenLib, por exemplo — ficava sem os dados do seu proprio bloco. O `requestRefresh` passa tambem a mandar redesenhar o bloco, para a mudanca aparecer.

Por fazer: o `SimpleChannel`, a filtragem por render type no `CompositeModel`, o `StructureModifier` a aplicar estruturas e as capabilities do ItemStack.

## 0.7.8 — As classes que faltavam aos mods deixam de ser conchas vazias

O NeoBridge ia resolvendo sozinho as classes do NeoForge que nao tinha: punha uma concha vazia no lugar para o mod
poder carregar e seguia em frente. Servia para nada rebentar, mas o que estava la dentro nao fazia nada. As onze que
os mods deste modpack ainda pediam passam a existir a serio.

As que mudam alguma coisa em jogo:

- `AnyHolderSet`, o conjunto "todos os blocos deste registo": o Mekanism mete-o na regra de mineracao da Meka-Tool, e
  era a unica peca que faltava para a ferramenta saber o que pode partir. Em vez de percorrer todos os ids do registo,
  como o NeoForge faz, pergunta-se ao registo de uma vez, que isto e chamado a cada bloco partido.
- `DeferredSpawnEggItem`, os ovos de spawn cujo mob so se sabe depois do registo, usado pelo Mekanism e pelo
  Registrate. No NeoForge assenta num gancho que o jogo recebe por patch e que aqui nao existe; apanhou-se pelo
  `getType`, por onde passam o `useOn`, o `use` e o `spawnsEntity` da vanilla.
- `DataPackRegistriesHooks`, a lista dos registos que vem dos datapacks, que o guideme pede ao arrancar. No Fabric
  quem guarda essa lista e o `DynamicRegistries`, e ela ja traz os da vanilla e os que os mods acrescentaram.
- `ModelDataManager`, mais o `Level.getModelDataManager()` que o NeoForge mete no `Level` por patch: sem ele as
  particulas da CodeChickenLib chamavam um metodo que nao existia.
- `CompositeModel.Baked`, o modelo feito de varios modelos por baixo, que a CodeChickenLib constroi para os modelos
  de itens dela.
- `IWithData`, que o `ChemicalStack` do Mekanism implementa.

As de datagen, `ModelBuilder.TransformsBuilder` e `BlockStateProvider.ConfiguredModelList`, ficam conchas como o
resto do datagen, que nao corre em jogo. O `StructureModifier` tambem: existe para o registo que o Mekanism lhe abre,
mas as alteracoes a estruturas continuam sem ser aplicadas.

### Por fazer
- O `SimpleChannel` (a rede dos mods Forge mais antigos) continua a ser o maior buraco que resta num servidor.
- Os dados por bloco dos modelos dinamicos nao sao seguidos: o `ModelDataManager` responde sempre vazio, e cada
  pedaco de um `CompositeModel` recebe os dados do conjunto em vez dos seus.
- O `CompositeModel` nao filtra as faces por render type. So interessa a modelos de blocos, e a CodeChickenLib usa-o
  em itens.
- As cores dos ovos de spawn: o mapa da vanilla guarda todos estes ovos na mesma chave, por isso o jogo so as da ao
  ultimo que foi registado.
- O `StructureModifier` nao chega a mexer nas estruturas, pela razao acima.
- As capabilities em ItemStack, de proposito: na 1.21 nao ha NBT livre e o unico sitio onde cabiam entra na
  comparacao que decide se dois itens empilham.

# NeoBridge — Changelog

## 0.7.7 — O que os mods penduram nas entidades deixa de se perder

As capabilities que um mod Forge pendura numa entidade pelo `AttachCapabilitiesEvent` ja respondiam em jogo, mas nunca
chegavam ao save: bastava o chunk ser descarregado para voltarem vazias. Era o primeiro ponto da lista de por fazer
desde a 0.7.4. Passam a ser guardadas debaixo de "ForgeCaps" na NBT da entidade e lidas de volta, como no Forge, pelo
mesmo caminho que os BlockEntity ja usavam — o armazem do NeoBridge ja era generico e guardava as entidades na mesma,
so lhe faltava o gancho do save.

Os ItemStack continuam de fora, de proposito. Na 1.21 um ItemStack ja nao tem NBT livre, so data components, e o unico
sitio onde isto caberia (`CUSTOM_DATA`) entra na comparacao que decide se dois itens empilham: guardar la as
capabilities fazia com que itens iguais deixassem de se juntar.

### Por fazer
- O `SimpleChannel` (a rede dos mods Forge mais antigos) continua a ser o maior buraco que resta num servidor.
- `CompositeModel` e `ModelDataManager` (CodeChickenLib) e `DeferredSpawnEggItem` (Mekanism) continuam sem emulacao.
- As capabilities em ItemStack, pela razao acima.

## 0.7.6 — A fase de configuracao deixa de rebentar a entrada, e os ecras com slots voltam a ter desenhos

A fase de configuracao que entrou na 0.7.4 arrancava ela propria a primeira tarefa do mod. So que o Fabric avisa
mesmo antes de o jogo encher a fila, e logo a seguir o jogo tambem manda arrancar: encontrava a tarefa do mod a meio e
ia abaixo com `Task ... has not finished yet`, com o jogador a entrar. Agora as tarefas so sao postas na fila, pelo
`addTask` do proprio Fabric, e quem as arranca e o jogo, uma de cada vez. O atalho que mexia na fila por dentro
(`ConfigurationTasksAccessor`) deixou de ser preciso e saiu.

O `ContainerScreenEvent` nao existia de todo, e os mods que desenham por cima ou por baixo dos itens num ecra com
slots (bau, fornalha, mesa de trabalho) ficavam com os listeners mortos: no modpack de teste eram tres, do
sols_itemrarity, e as cores de raridade nunca apareciam. Passa a ser disparado nos mesmos dois sitios do NeoForge, a
seguir ao fundo (`Background`) e a seguir as etiquetas (`Foreground`).

O `enqueueWork` dos pacotes de configuracao corria o trabalho na thread da rede, onde o pacote chega. Passa para a
thread do servidor, como no NeoForge e como ja fazia o contexto da fase de jogo.

## 0.7.5 — A ficha do mod passa a falar de Forge

So muda a descricao que aparece no menu de mods do Fabric. O `fabric.mod.json`
ainda dizia que o NeoBridge carrega mods NeoForge e so falava da pasta
`neoforge-mods`, como se os mods Forge e a pasta `forge-mods` que entraram na
0.7.4 nao existissem — quem lesse a ficha ficava a pensar que o Forge nao era
suportado. O codigo nao mudou nada nesta versao.

## 0.7.4 — A fase de configuracao, pasta propria para o Forge e traducao em paralelo

### A fase de configuracao passa a funcionar
Era o maior buraco que restava do lado da rede. Entre o jogador carregar em "entrar" e o mundo aparecer ha uma fase em
que o servidor manda dados ao cliente, e o NeoBridge ignorava-a por completo. No teu log de 17 de dezembro viam-se
quatro mods a perder o que mandavam: `brandonscore:network`, `codechickenlib:internal`, `draconicevolution:network` e
`mekanism:batch_security`.

- O `RegisterConfigurationTasksEvent` e o `ICustomConfigurationTask` passam a existir com as assinaturas certas. A do
  `register` e `register(ConfigurationTask)`, a interface da vanilla, e nao `ICustomConfigurationTask` — foi preciso
  confirmar isso no bytecode dos proprios mods, porque com o tipo errado os mods apanhavam `NoSuchMethodError`.
- As tarefas dos mods vao para a **fila da vanilla**, em vez de serem corridas por fora. So assim e a vanilla que poe o
  `currentTask`, e o `finishCurrentTask` que as tarefas chamam no fim deixa de rebentar.
- Um payload que o cliente nao tenha registado nao sai: um cliente sem o mod cairia da ligacao ao receber um
  desconhecido.

### Mods Forge em pasta propria
Ha agora uma pasta `forge-mods`, ao lado da `neoforge-mods`. Quem decide se um jar e Forge continua a ser o conteudo
dele, nao a pasta — a pasta e so arrumacao, e um mod Forge posto na `neoforge-mods` continua a funcionar na mesma.

### Traducao em paralelo
Os jars passam a ser traduzidos ate 4 ao mesmo tempo, em vez de um de cada vez. Nao foi preciso mexer em mais nada: o
`JarPatcher`, o `ApiIndex` e o `MixinTargets` ja guardavam tudo o que e por-jar em `ThreadLocal` ou em
`ConcurrentHashMap`. Ficou travado nas 4 de proposito, porque cada jar em traducao tem as classes dele em memoria e um
modpack grande traz dezenas.

### Bugs apanhados pelo caminho
- **O NeoBridge estava a estragar o Porting Lib Loot.** Os metodos `LootPool.getName()` e `LootPool.Builder.name()` eram
  stubs do NeoBridge que devolviam `null`, e o Mixin dava-lhes a vitoria sobre os do Porting Lib Loot, que implementa os
  nomes de pool a serio (`Method overwrite conflict for getName ... Skipping method`). Resultado: ninguem conseguia ler
  nomes de pools de loot. Agora os metodos vivem como `default` de interface, por isso quem os implementar de verdade
  ganha, e sem Porting Lib continuam a devolver `null` como antes.
- O `MixinTargets.MOD` ficava com o modId do jar anterior se a traducao de um jar rebentasse. Passa a ser limpo num
  `finally` — obrigatorio agora que as threads do pool sao reaproveitadas.
- Se um jar falhasse a traducao, os outros ficavam a meio da escrita enquanto a pasta de trabalho era apagada, e o erro
  da limpeza tapava o erro verdadeiro. Agora espera-se que parem.

### Testado
- Servidor dedicado + cliente a ligar-se de verdade: **2 tarefas de configuracao na fila**, zero erros dos dois lados,
  `joined the game`. Antes da correcao da fila, as mesmas duas tarefas corriam mas rebentavam com
  `IllegalStateException: Unexpected request for task finish, current task: null`.
- Os dois mods Forge do teste (Better Advancements e Clumps) na pasta `forge-mods` nova: detetados e construidos.
- **Modpack completo, 183 mods Fabric + 20 NeoForge**, ate ao ecra inicial: os mesmos 22 mods construidos que no jogo a
  serio, lista identica, nenhum `overwrite conflict` do NeoBridge, nenhum payload de configuracao perdido.

### Nao e do NeoBridge (verificado)
- Os 64 erros `Incomplete recipe` / `Empty tag` do Mekanism sao receitas de compatibilidade
  `mekanism:compat/biomeswevegone/dye/*` que pedem tags `biomeswevegone:dye/makes_*_dye`. Essas tags so existem na
  versao Forge do Biomes We've Gone; a versao Fabric nao as traz, por isso a receita e descartada.
- O aviso de que o pack `neobridge/arlib` desliga o "font atlas resizing" e o "HUD batching": o arlib mete mesmo *core
  shaders* da vanilla em `assets/minecraft/shaders/core/`, por isso o aviso esta certo.
- O `net.neoforged.bus.EventBus` que falta ao Brandon's Core e usado so no comando de debug `dumpevents`
  (`BCUtilCommands.dumpBus`). Nao se perde listener nenhum.

### Por fazer
- As capabilities penduradas em entidades e em ItemStack continuam sem se guardar; so as dos BlockEntity.
- O `SimpleChannel` (a rede dos mods Forge mais antigos) continua a ser o maior buraco que resta num servidor.
- `CompositeModel` e `ModelDataManager` (CodeChickenLib) e `DeferredSpawnEggItem` (Mekanism) continuam sem emulacao.

## 0.7.3 — Servidor dedicado e capabilities que ficam guardadas

### Servidor dedicado
Testado pela primeira vez a serio: um **servidor dedicado** com mods Forge. Boa noticia — ja funcionava. Os mods
carregam e constroem, o `TickEvent` dispara (`ServerTickEvent` e `LevelTickEvent`, nas duas fases) e as capabilities
respondem do lado do servidor. As interfaces so-de-cliente que um mod de interface arrasta (o Better Advancements
arrasta duas) recebem versoes vazias, como ja acontecia com os mods NeoForge, e o servidor arranca na mesma.

### As capabilities penduradas passam a ficar no save
Era o buraco conhecido do 0.7.2: o que um mod pendurava num objeto com o `AttachCapabilitiesEvent` voltava vazio
quando o mundo recarregava. Agora um provider que implemente `ICapabilitySerializable` e guardado no NBT do
BlockEntity, debaixo de `ForgeCaps`, como o Forge faz, e lido de volta quando o objeto volta a existir.

- O que vem do save fica a espera ate as capabilities desse objeto serem criadas (sao criadas quando alguem pergunta
  por elas pela primeira vez), e so entao e aplicado.
- Enquanto nenhum mod pendurar nada, o save de cada BlockEntity nao paga nada por isto: uma leitura de um valor
  booleano e segue.

### Testado
- Servidor dedicado (Minecraft 1.21.1 oficial + Fabric) com o Better Advancements e o Clumps, os dois em Forge: arranca
  limpo, 143 ticks de servidor e 429 de nivel contados no `TickEvent`, e um bau deu `IItemHandler` com 27 espacos e
  aceitou 6 diamantes.
- Persistencia: escrevi 9 lingotes de ouro numa capability pendurada num barril, **parei o servidor e voltei a
  arranca-lo**, e la estavam. Repetido depois da otimizacao, com o mesmo resultado.
- O save e o load de BlockEntity sao o mesmo codigo num servidor dedicado e num mundo de um jogador so (que corre um
  servidor por dentro), por isso este teste cobre os dois.

### Por fazer
- As capabilities penduradas em **entidades e em ItemStack** ainda nao se guardam; so as dos BlockEntity.
- Capabilities de Level e de Chunk, e o `SimpleChannel` (a rede dos mods Forge mais antigos), continuam por fazer. Num
  servidor o `SimpleChannel` e o que falta mais: sem ele, os mods Forge antigos nao sincronizam nada com o cliente.

## 0.7.2 — As capabilities do Forge

O maior buraco que faltava. As *capabilities* sao a forma como os mods Forge trocam itens, fluidos e energia entre si:
sem elas, um mod Forge carregava mas as maquinas, os tubos e as baterias dele nao falavam com ninguem.

O NeoForge deitou fora esta API e fez outra de raiz, por isso nao havia nome nenhum para onde apontar. O que foi feito
foi escrever a API do Forge por cima do modelo do NeoForge, que o NeoBridge ja liga a Transfer API do Fabric. O
resultado e que os tres lados se entendem.

### O que passa a existir
- `Capability`, `CapabilityToken`, `CapabilityManager`, `ICapabilityProvider`, `ICapabilitySerializable`,
  `AutoRegisterCapability`, o `RegisterCapabilitiesEvent` do Forge e o `ForgeCapabilities` (ITEM_HANDLER,
  FLUID_HANDLER, FLUID_HANDLER_ITEM, ENERGY).
- O **`getCapability`** nos BlockEntity, ItemStack e Entity do jogo, como o Forge faz com os seus patches. Um mod que o
  sobreponha no seu bloco continua a chamar `super` e cai no caminho do NeoBridge.
- O **`AttachCapabilitiesEvent`**, para pendurar capabilities em objetos de outros (um bau vanilla, um item de outro
  mod). E disparado a primeira vez que alguem pergunta por esse objeto.
- O caminho de volta: os blocos e itens dos mods Forge sao registados nas capabilities do NeoForge, e dai o
  `FabricExports` leva-os a Transfer API do Fabric.

### Corrigido
- O 0.7.1 mandava `net.minecraftforge.common.capabilities` para as capabilities do NeoForge. Tem os mesmos nomes mas
  outros metodos: um mod ficaria a implementar metodos que ninguem chama. Agora a API do Forge tem o seu proprio lugar.

### Testado
Com um mod Forge escrito de proposito para isto, com um bloco e um inventario a serio. Os tres caminhos:
- **Um mod Forge a ler o resto do jogo:** leu um bau vanilla (27 espacos) e **inseriu-lhe 5 esmeraldas**.
- **`AttachCapabilitiesEvent`:** pendurou um inventario de 3 espacos num barril e leu-o de volta (7 diamantes).
- **O resto do jogo a ler um mod Forge:** a Transfer API do Fabric encontrou o bloco do mod Forge, **leu as 3 macas que
  la estavam e inseriu-lhe 4 diamantes**.
- Copia do modpack do utilizador (335 mods): 26 mods construidos, sem erros novos (os "Incomplete recipe" do Mekanism
  ja apareciam no jogo antes disto: 64 no log de novembro, 64 agora) e o jogo fecha limpo.

### Por fazer
- As capabilities penduradas **nao se guardam no save** (`ICapabilitySerializable`): voltam vazias quando o mundo
  recarrega.
- Capabilities de Level e de Chunk, e o `SimpleChannel` (a rede dos mods Forge mais antigos), continuam por fazer.
- No pack completo o teste das capabilities nao chegou a correr (as tarefas do servidor nao executaram antes de o teste
  fechar o jogo); a prova veio do jogo de teste pequeno.

## 0.7.1 — A API Forge toda

A tradução de Forge deixou de ser um punhado de nomes escolhidos à mão. Comparei as **1201 classes do Forge
1.21.1** com as do NeoForge 21.1, uma a uma, e tratei tudo o que dá para tratar.

**Em números:** das referências que os mods Forge reais fazem à API, **96% já funcionam** (68 de 71, medido em quatro
mods). Contando as 1201 classes do Forge em bruto — incluindo as peças internas que mod nenhum usa — o NeoBridge dá
38%, outras 34% existem no NeoForge mas ainda não estão emuladas, e 28% não têm equivalente nenhum.

### Em vez de nomes soltos, regras
- **As interfaces que o Forge põe nas classes do jogo** (`IForgeBlock`, `IForgeItem`, `IForgeItemStack`, `IForgeEntity`,
  `IForgeLevel`, `IForgePlayer`, ... cerca de 30) chamam-se `IBlockExtension`, `IItemExtension` e assim por diante no
  NeoForge — que é exatamente o que o NeoBridge já emula nos seus mixins. Passam todas por uma regra.
- Pacotes que o NeoForge arrumou noutro sítio: `common/crafting/conditions` → `common/conditions`,
  `common/crafting/ingredients` → `common/crafting`, `common/capabilities` → `capabilities`.

### Nomes novos
`ToolAction`/`ToolActions` → `ItemAbility`/`ItemAbilities`, `ForgeTier` → `SimpleTier`, `IForgeShearable` →
`IShearable`, `ForgeSpawnEggItem` → `DeferredSpawnEggItem`, `ForgeHooksClient` → `ClientHooks`, `ForgeConfig`,
`ForgeRenderTypes`, `ForgeBiomeModifiers`, `ForgeGameTestHooks`, `LivingAttackEvent` → `LivingIncomingDamageEvent`,
`ShieldBlockEvent` → `LivingShieldBlockEvent`, entre outros.

### Coisas que o NeoForge não tem, escritas de raiz
- **`TickEvent`** (`PlayerTickEvent`, `ServerTickEvent`, `LevelTickEvent`, `ClientTickEvent`, `RenderTickEvent`), dos
  eventos mais usados que há nos mods Forge. O NeoForge partiu-o em eventos separados com Pre/Post; o NeoBridge volta a
  juntá-lo, com o campo `phase` (START/END), por cima dos eventos que já dispara. Só se cria quando algum mod o ouve.
- **`LazyOptional`**, com os listeners e o `invalidate()`, e os tipos `NonNullSupplier`, `NonNullConsumer`,
  `NonNullFunction`, `NonNullPredicate` e `NonNullLazy`.

### Outras correções
- A cache dos jars traduzidos passa a contar com a versão do NeoBridge: uma versão nova traduz tudo de novo, em vez de
  reaproveitar uma tradução feita com a tabela antiga.

### Testado
- O `TickEvent` dispara mesmo, nas duas fases e nos quatro tipos (contados num mundo a correr: 188 ticks de jogador,
  179 do cliente, 406 do nível, 493 de desenho, cada um com START e END).
- Os três mods Forge continuam a arrancar e o Better Advancements continua a substituir o ecrã de conquistas.
- Cópia do modpack (335 mods): 25 mods construídos, sem erros novos, o jogo fecha limpo.
- **Por fazer:** as *capabilities* do Forge (`Capability`, `CapabilityManager`, `AttachCapabilitiesEvent`) e o
  `SimpleChannel` (a rede dos mods Forge mais antigos) não têm equivalente no NeoForge e precisam de ser escritos de
  raiz — não chega mudar nomes. Também ficam de fora o `LivingHurtEvent` (o evento equivalente do NeoForge tem outros
  métodos, e mapeá-lo faria os mods lerem valores errados), o `ObjectHolder` e o `IPlantable`.

## 0.7.0 — Mods Forge

O NeoBridge passa a carregar também **mods Forge** (`net.minecraftforge`), e não só mods NeoForge.

O NeoForge nasceu do Forge no 1.20.1 e, no 1.21.1, as duas APIs ainda são quase a mesma: outro pacote e alguns nomes
trocados. Um mod Forge passa agora por uma tradução de nomes (`net.minecraftforge` → `net.neoforged`) e, daí em
diante, segue exatamente o mesmo caminho dos mods NeoForge — mixins, access transformers, eventos, registos e a
resolução em tempo real do que falta. Os mods Forge do 1.21.1 já usam os nomes Mojang do jogo (não os SRG antigos),
por isso não foi preciso mais nenhum mapeamento.

- Os jars traduzidos ficam em `.neobridge/forge` e são reaproveitados enquanto o mod não mudar.
- Funciona na pasta `neoforge-mods` e também na `mods`, como os mods NeoForge.
- No log e no Mod Menu dizem "Forge".

### O que foi preciso emular à parte
- `MinecraftForge` → `NeoForge`, `ForgeConfigSpec` → `ModConfigSpec`, `RegistryObject` → `DeferredHolder`,
  `@Mod.EventBusSubscriber` → `@EventBusSubscriber`, `ForgeEventFactory` → `EventHooks`, entre outros.
- **`FMLJavaModLoadingContext`**, que o NeoForge já não tem: é daqui que um mod Forge tira o seu bus de eventos.
- **`ForgeRegistries`** (ITEMS, BLOCKS, ...) e `IForgeRegistry`, apontados aos registos do próprio jogo, mais o
  `DeferredRegister.create(ForgeRegistries.ITEMS, "modid")`.
- **`ModLoadingContext.registerConfig`**: no Forge a configuração regista-se aí; no NeoForge passou para o
  `ModContainer`. Sem isto nenhum mod Forge escrevia o seu ficheiro de configuração.
- **`Event.isCanceled()`/`setCanceled()`**: no Forge estão na classe base dos eventos; no NeoForge foram para a
  interface `ICancellableEvent`.
- `Bus.FORGE`, o nome do Forge para o bus do jogo.

### Testado
- Com três mods Forge a sério: **Better Advancements** 0.4.3.21, **Clumps** 19.0.0.1 e **Mouse Tweaks** 2.26. Os três
  arrancam, os mixins deles entram e as configurações são escritas.
- O Better Advancements substitui mesmo o ecrã de conquistas do jogo pelo dele (@Mod → @EventBusSubscriber → evento
  de ecrã → substituição), e os access transformers dele são traduzidos (4 entradas).
- Cópia do modpack do utilizador (335 mods): 25 mods construídos (os 22 NeoForge de sempre mais os 3 Forge), sem
  erros novos e o jogo fecha limpo.
- Por testar: mods Forge grandes (com capabilities, fluidos, energia). As capabilities do Forge (`LazyOptional`,
  `ICapabilityProvider`) não têm equivalente no NeoForge e ficam sem emulação — o mod carrega, mas essa parte dele
  não funciona. O arrastar do rato do Mouse Tweaks usa o `ScreenEvent.MouseDragged`, que o NeoBridge ainda não dispara.

## 0.6.18 — Meka-Tool visível e som dos aldeões

### Erros corrigidos
- **Meka-Tool invisível:** faltava o carregador de modelos `neoforge:separate_transforms`, e o item ficava com o JSON de
  fora, que não tem texturas. Passa a existir o `SeparateTransformsModel` do NeoForge, com os nomes de classe e de campos
  que o Mekanism procura para dar luz própria a cada vista. A mão direita usa o modelo OBJ base e a esquerda o modelo
  espelhado (`mekatool_left`).
- **Itens de mods NeoForge rodados e deslocados duas vezes com o Porting Lib:** o Porting Lib (Fabric, embutido no
  Mowzie's Mobs) volta a aplicar o `getTransforms` do modelo depois de o NeoBridge o posicionar pelo `applyTransform`. A
  Meka-Tool aparecia aos pés do jogador e fora do ecrã na primeira pessoa. Agora a transformação aplica-se uma vez só.
- **Modelos NeoForge embrulhados por mods Fabric:** o Continuity embrulha os modelos dos itens (`EmissiveBakedModel`). O
  `applyTransform` passa a chegar ao modelo de dentro, e durante o `ModelEvent.ModifyBakingResult` os mods veem o
  `SeparateTransformsModel.Baked` sem esse wrapper, que volta a ser posto no fim do evento.

### Novos eventos
- `PlayLevelSoundEvent` (`AtPosition` e `AtEntity`), disparado no servidor e no cliente como no NeoForge, e os ganchos
  `EventHooks.onPlaySoundAtPosition` e `onPlaySoundAtEntity`. Só se cria o evento quando algum mod o ouve. A opção `volume`
  do Easy Villagers (`easy_villagers-client.toml`) passa a funcionar.

### Testado
- Cópia do modpack do utilizador (335 mods, Fabric Loader 0.20.1) com um mod de teste novo, que cria um mundo plano, toca
  sons, segura a Meka-Tool, tira screenshots e fecha o jogo.
- Com o volume do Easy Villagers em 0.25, os sons de aldeão da categoria Blocos (os aldeões dentro dos blocos do mod)
  passaram de 1.0 para 0.25 no servidor e no cliente. O bloco de notas e os aldeões soltos ficaram em 1.0, que é o que o
  Easy Villagers faz.
- Meka-Tool: a matriz aplicada é igual à do JSON, uma vez só. A mão esquerda usa o modelo `mekatool_left` (102 quads). Vê-se
  na primeira pessoa, na terceira pessoa e no inventário.
- Sem erros de mixin, e o jogo fecha sem erro.
- Por testar: outros itens NeoForge que se posicionam com `applyTransform` (Draconic, Create), agora sem a segunda
  transformação do Porting Lib. O `neoforge:item_layers` continua por emular: o Portable QIO Dashboard aparece, mas o LED
  não brilha.

## 0.6.17 — Mods complexos a funcionar a sério

Até aqui o Mekanism, o Pipez e os DynamiDucts abriam, mas partes deles caíam em silêncio no "valor seguro". As referências
em falta desceram de 76 para 13 no Mekanism, de 5 para 0 no Pipez e de 7 para 1 no Orespawn.

### Erros corrigidos
- **Tubos de fluido do Pipez:** não transferiam nada, porque faltava o `FluidUtil.tryFluidTransfer`. O `FluidUtil` passa a
  ter transferência, `getFluidHandler`, encher e esvaziar recipientes.
- **Químicos do Mekanism:** os data maps não chegavam aos químicos, por isso não havia radioatividade, combustível nem
  refrigerantes. Falta de `DataMapsUpdatedEvent` e de `getData` nas subclasses de `DeferredHolder`. Sem isto, a densidade
  de energia do hidrogénio dava erro no Electrolytic Separator.
- **DynamiDucts invisíveis no mundo:** o `AddSectionGeometryEvent` passa a funcionar, com Sodium (pelo gancho que o
  próprio Sodium traz) e sem ele.
- **Baldes do Mekanism invisíveis:** novo carregador `neoforge:fluid_container`, com a cor de cada fluido. O modelo pai
  vinha do Porting Lib, com texturas que o jogo normal ignora.
- **Sons das máquinas do Mekanism:** paravam ao fim de um ou dois segundos. Faltavam `PlaySoundEvent`,
  `SoundEngineLoadEvent` e `ClientHooks.playSound`.
- **HUD:** a barra de energia da MekaSuit e os avisos do Mekanism usavam `Gui.leftHeight`/`rightHeight`, que não existiam
  e subiam sem parar. A cor do texto dos widgets (`packedFGColor`) e a cor do slot (`slotColor`) vinham a zero.
- **Elytra de mods:** a HDPE Elytra e a MekaSuit com asas passam a voar (`canElytraFly`, `elytraFlightTick`).
- **Unidade Hidrostática da MekaSuit:** `getMaxHeightFluidType` dava erro ao nadar.

### Novos eventos e métodos
- `ChunkTicketLevelUpdatedEvent` (redes de cabos do Mekanism), `ChunkDataEvent.Load/Save`, `LevelEvent.PotentialSpawns`
  (spawns do Orespawn), `LivingShieldBlockEvent`, `ClientPlayerNetworkEvent.Clone`, `ViewportEvent.RenderFog.getType`.
- `Slot.setBackground` (ícones dos slots vazios), `Item.Properties.setNoRepair`, `FluidStack.getTags`,
  `EntityType.getTags`, `Block.shouldCheckWeakPower`, `FluidState.getExplosionResistance`, `LevelRenderer.getTicks`,
  `ParticleEngine.addBlockHitEffects`.

### Testado
- Medido na cópia do modpack: 12 000 FE passaram do Energy Cube por cabos até à Enrichment Chamber, que ficou cheia e
  gastou minério. O Pipez moveu 8000 mB entre tanques e o tubo mecânico do Mekanism moveu 4000 mB.
- A HDPE Elytra voa, a MekaSuit aparece vestida, os DynamiDucts aparecem com e sem Sodium e os baldes têm a cor do fluido.
- Cópia completa do modpack: 320 passos sem crash. Servidor: 12/12, 766 blocos e 1178 itens.
- Por testar: multiblocos do Mekanism (caldeira, reator), módulos da MekaSuit, spawns do Orespawn no mundo aberto.
- Em servidores dedicados os data maps não são enviados ao cliente: os químicos só têm atributos no lado do servidor.
- Ainda sem efeito: `RegisterConfigurationTasksEvent` (dados de segurança do Mekanism ao entrar) e os relâmpagos da
  MekaTool. `neoforge:separate_transforms` e `neoforge:item_layers` continuam por emular.

## 0.6.16 — Mekanism

O **Mekanism 10.7.19** passa a carregar. Faltavam 83 coisas do NeoForge; as que ele usa mesmo foram emuladas:
- **Modelos:** `ObjModel`/`ObjLoader` com partes que se escondem (cabos, tubos, MekaSuit), `ElementsModel`,
  `StandaloneGeometryBakingContext`, `RenderTypeGroup`, `DynamicFluidContainerModel.Colors`, o `customData` do
  `BlockModel` e o acesso ao `ModelBakery` depois de cozido.
- **Receitas e dados:** `SizedIngredient`, `CompoundFluidIngredient`, `FluidStackLinkedSet`, `NeoForgeExtraCodecs.xor`
  e `dispatchMapOrElse`, `NeoForgeStreamCodecs.lazy`, `TriPredicate`, `FriendlyByteBufUtil`, e o
  `ModifyDefaultComponentsEvent`: é dele que as máquinas recebem a energia e a configuração dos lados.
- **Fluidos:** as texturas de `registerFluidType` passam para o Fabric, e os métodos de colocação do `FluidType`.
- **Teclas:** subclasses de `KeyMapping` com construtores do NeoForge.

### Erros corrigidos (valem para todos os mods)
- **Menus com dados extra** passam a mandar os dados num pacote próprio, antes de o menu abrir. Antes só funcionava com
  o tipo de menu do NeoBridge, e os mods com a sua subclasse de `MenuType` paravam com "Non-extended screen handler".
- **Interfaces de mods implementadas por métodos do jogo** (`getLevel()` numa interface do Mekanism e no `BlockEntity`)
  recebem o nome de execução certo. Antes dava `AbstractMethodError` quando a máquina trabalhava.

### Testado
- Cópia do modpack do utilizador com o Mekanism: arranca, entra no mundo, 544 itens na aba, máquinas e cabos com
  modelos. Abrem as GUIs do Metallurgic Infuser, do Energy Cube, do Crusher e da Enrichment Chamber. Uma câmara pousada
  pelo jogador recebe a configuração dos lados e o funil enche-lhe a entrada.
- Por testar: máquinas a trabalhar com energia, cabos a transportar, MekaSuit vestida, fluidos do Mekanism no mundo.
- O EMI não mostra as receitas das máquinas do Mekanism: o plugin dele é só para o EMI do NeoForge.

## 0.6.15 — DOT's Dynamos, DynamiDucts, e o Mekanism fica de fora

### Erros corrigidos
- **O jogo crashava ao arrancar com o Mekanism** e levava consigo o CodeChickenLib, o Draconic, o AE2 e o Create
  ("Could not locate method metadata for method_22712"). O access transformer do Mekanism torna público um método
  privado do `LevelRenderer`, o `renderHitOutline`. O Mixin lê a classe sem essa alteração e não encontrava o método
  para o `@ModifyVariable` de outro mod. Enquanto os mixins correm, o método volta a privado; no fim fica público.

### Mekanism
- O **Mekanism fica de fora** por agora, com o motivo no `/neobridge mods` e no Mod Menu. Usa muitas APIs do NeoForge
  que o NeoBridge ainda não tem (`ObjModel`, `SizedIngredient`, modelos de fluidos). A meio carregado, ficava desativado
  com blocos registados e os pacotes dele expulsavam o jogador ao entrar no mundo.

### Testado
- Cópia do modpack do utilizador, com os 3 mods: sem crash. O jogador entra no mundo, o DOT's Dynamos e o DynamiDucts
  ficam [ok] e as abas deles aparecem (12 e 71 itens). Os blocos deles não foram postos no mundo no teste.

## 0.6.14 — itens repetidos nas abas do criativo

### Erros corrigidos
- **Abrir o inventário crashava o jogo com o Orespawn Revived** ("Accidentally adding the same item stack twice
  [Portal Gun]"). O mod põe na aba duas Portal Guns iguais, porque corta o nome do canal. No vanilla isso é erro; no
  NeoForge, o mesmo item com os mesmos componentes fica só uma vez na aba. O NeoBridge passa a fazer como o NeoForge.

### Testado
- Cópia do modpack do utilizador: inventário e todas as abas abrem, a aba Portal Gun tem 7 itens, sem crash.

## 0.6.13 — Orespawn Revived

### Erros corrigidos
- **O jogo não arrancava com o Orespawn Revived** ("Objeto ainda nao registrado: orespawn:bertha"). O `SimpleTier` do
  NeoForge, que as ferramentas do Orespawn usam, era uma classe vazia que não implementava `Tier`, e por isso os itens
  do mod não se registavam. Agora existe, igual à do NeoForge.
- Um mod que falhe ao registar as extensões de cliente dos itens fica desativado, em vez de parar o jogo todo.

### Testado
- Cópia do modpack do utilizador com o Orespawn: arranca, cria o mundo com as dimensões do Orespawn e mostra as 9 abas
  dele com texturas, sem crash. A aba da Portal Gun dá um aviso no EMI porque o próprio mod junta 3 pistolas iguais
  (corta os nomes dos canais); no NeoForge seria igual.

## 0.6.12 — Better Pipes, ARLib, More Armor+ e mods desativados sem crash

### Erros corrigidos
- **Itens do Better Pipes roxos e pretos.** O Better Fluid Pipes 3.0.7 precisa do **ARLib** e do **Age of Steam**, mas
  não os declara no `neoforge.mods.toml`. Sem eles, o registo dos tubos falhava e o mod ficava desativado sem modelos.
  O NeoBridge dizia "Objeto ainda nao registrado" e escondia a causa. Agora diz o que falta, por exemplo
  `ARLib.network.INetworkTagReceiver, de outro mod que nao esta instalado`.
- **O ARLib parava o jogo.** O ARLib tem um mixin nos shaders do Minecraft que recebe os argumentos do construtor que
  só o NeoForge tem (`ShaderInstance` com `ResourceLocation`). No Fabric, o Mixin recusava-o e o jogo não arrancava. O
  NeoBridge passa a gerar uma ponte para o construtor do vanilla, que converte o nome. O mixin do ARLib corre nos 4
  shaders de entidades.
- **Crash ao entrar no mundo com o ARLib** (`IncompatibleClassChangeError`). O `DirectionalPayloadHandler` do NeoForge
  (um handler para cada sentido do pacote) era uma classe vazia. Agora existe e escolhe o handler pelo sentido.
- **Armaduras do More Armor+ (MCreator) sem material.** Os tooltips davam `NullPointerException` e o EMI não as
  conseguia indexar. Vesti-las chama o mesmo código, que parava o jogo. O NeoForge regista os atributos, os componentes
  de dados e os materiais de armadura antes dos itens, e os mods do MCreator contam com isso. O NeoBridge usava a ordem
  do vanilla, com os itens primeiro. Agora usa a mesma ordem do NeoForge.
- **Pipez:** o `FMLConfig.defaultConfigPath()` passou a existir (`defaultconfigs`), tal como no NeoForge.

### Mods desativados
- Ao entrar num mundo, o chat diz que mods NeoForge o NeoBridge desativou e porquê (uma vez por arranque). Antes, os
  blocos e itens deles apareciam roxos e pretos sem explicação.
- Os itens de um mod desativado já não se usam nem se pousam: aparece o motivo na barra de ação. Antes, pousar um tubo
  do Better Pipes sem o ARLib criava um bloco cuja classe não carrega, e o jogo crashava.
- Um bloco de um mod desativado, posto por comando ou guardado no mundo, fica sem entidade de bloco em vez de crashar.

### Testado
- Cópia do modpack do utilizador, com o Better Pipes, o ARLib 1.0.33, o Age of Steam 1.0.25, o Pipez e o More Armor+:
  sem crash. Tubos, tanques e máquinas do Age of Steam aparecem com texturas. Um tubo pousado pelo jogador liga-se ao
  tanque ao lado. O mixin do ARLib corre nos 4 shaders de entidades e as entidades continuam com a luz normal. A
  armadura de ametista do More Armor+ vestida dá 9 de proteção.
- Better Pipes sem o ARLib, no corpus de teste: o chat diz o que falta, o tubo na mão não se pousa, e o tubo e o
  tanque postos por `/setblock` ficam sem entidade de bloco. O servidor continua a responder.
- Servidor (cenários e teste de fumo), com a nova ordem de registo: igual à 0.6.11. O Create e o AE2 trabalham, há 763
  blocos e 1178 itens sem crash, e os 12 testes do mod de teste passam.

## 0.6.11 — jogo encravado com o Waystones e jars de outros carregadores

### Erros corrigidos
- **O jogo encravava ao carregar uma waystone.** O servidor ficava parado mais de um minuto, e o watchdog do ModernFix
  escrevia "A single server tick has taken 40001 ms". O NeoBridge chamava o `onLoad()` do NeoForge a todos os blocos com
  entidade, no momento em que o chunk carregava. O Waystones é um mod Fabric feito com o Balm, que tem esse método para
  o NeoForge, e pedia aí um chunk ao mundo. Ficava à espera do próprio chunk que estava a carregar. Agora é como no
  NeoForge: o `onLoad()` só é chamado aos blocos de mods NeoForge e no início do tick seguinte. O `onChunkUnloaded()`
  também deixou de ser chamado a mods Fabric.

### Jars de outros carregadores
O NeoBridge traduz mods NeoForge do Minecraft 1.21.1. Mods de outras versões do Minecraft não podem funcionar, com
nenhum carregador: o código do jogo é outro. Até aqui o Fabric ignorava-os sem dizer nada, ou nem arrancava. Agora o
NeoBridge reconhece-os e diz no `/neobridge mods` e no Mod Menu o que são e o que fazer:
- mods Fabric de outra versão do Minecraft postos em `neoforge-mods/`, como os do **Babric** e do **Better Than
  Adventure** (Minecraft Beta 1.7.3). Usa o próprio verificador de versões do Fabric. Na pasta `mods/` é o Fabric que
  se recusa a arrancar;
- mods **LiteLoader** (`.litemod` ou `litemod.json`; o LiteLoader acabou no 1.12.2);
- mods **Forge antigos** (`mcmod.info`, 1.12.2 e anteriores);
- **java agents** (`Premain-Class` no MANIFEST): carregam-se com `-javaagent` nos argumentos da JVM do launcher, não por
  uma pasta de mods;
- mods **só de Quilt** e mods do **ModLoader** antigo.

### Testado
- O encravamento reproduziu-se com a 0.6.10, com o mesmo rasto do jogo do utilizador: uma waystone longe do spawn, o
  chunk descarrega e volta a carregar, e o servidor nunca mais responde. Com a 0.6.11 o servidor responde logo.
- Servidor (cenários e teste de fumo): igual à 0.6.10. A rede do AE2 forma-se e guarda os itens, e as máquinas do
  Create trabalham, com o `onLoad()` já adiado.
- Cópia do modpack do utilizador (com o Waystones e o GuideME) e corpus de teste: sem crash, e jars de teste de cada
  carregador (Babric, BTA, LiteLoader, Forge antigo, java agent, Quilt) reconhecidos com o motivo certo.

## 0.6.10 — menos RAM, menos lixo, AE2 com GuideME e erros corrigidos

### Erros corrigidos
- **Mods desativados sem razão no arranque**, com `ClassCastException: null` e sem mais nada no log. Apareceu ao juntar
  o GuideME, que o AE2 precisa: o Create falhava no "common setup", o AE2 a registar capabilities e o jogo fechava.
  Quando um mod regista um ouvinte de eventos sem dizer o tipo, o NeoBridge descobre-o entregando-lhe os eventos e
  reconhecendo o `ClassCastException` de "não é para este" pelo rasto da exceção. A JVM tira mensagem e rasto às
  exceções que se repetem em código já compilado (vem ligado por omissão). Esse `ClassCastException` sem rasto contava
  como erro do mod, que era desativado. Podia acontecer a qualquer mod, mais vezes em packs grandes. Agora uma
  exceção sem rasto conta como ouvinte de outro tipo, e o mod continua.
- **Cabos e peças do AE2 sem sincronizar** (`IndexOutOfBoundsException` em `CableBusContainer.readFromStream`). O
  `writeByte(byte)` que o NeoForge acrescenta ao `FriendlyByteBuf` não existia. A resolução em tempo real devolvia o
  buffer sem escrever o byte, e o cliente lia os dados dos cabos, do ponto de acesso sem fios, da ponte quântica e da
  animação do montador desalinhados.
- **Efeitos do Brandon's Core e do Draconic que nunca apareciam**: `ClientHooks.isBlockEntityRendererVisible` dava
  sempre "não está à vista". Agora usa o campo de visão e a caixa que o renderer do mod declara
  (`getRenderBoundingBox`, que também era ignorado).
- O aviso "ficam com a forma do JSON" já não aparece para carregadores de modelos de mods Fabric (Sophisticated Core,
  Avaritia), que são do Porting Lib.

### RAM e CPU
Medido com o Java Flight Recorder numa cópia do modpack do utilizador (107 mods): com o mundo aberto, o NeoBridge gasta
cerca de 1% da CPU do jogo. O que pesava:
- **Mapeamentos do jogo presos na memória**: a primeira reflexão de um mod (ou o primeiro item desenhado) carregava a
  árvore de nomes do jogo inteiro, dezenas de MB, e nunca a largava. Agora os nomes já vistos ficam numa cache pequena
  e a árvore é libertada quando a memória aperta. Desenhar itens já não a carrega, e com isso foi-se também o soluço no
  primeiro item.
- **Lixo a cada frame**: ao desenhar itens e modelos de mods, cada chamada criava objetos novos para procurar os métodos
  do NeoForge. Agora a procura é preparada uma vez. Os métodos `@SubscribeEvent` dos mods são chamados por
  `MethodHandle`, sem criar um array a cada evento, e as decorações de itens já não criam um iterador por item e por
  frame. Com o mundo aberto, o NeoBridge passou de cerca de 140 MB de lixo em 4 minutos para 12 MB.
- Quando o método de um mod (modelo ou renderer) chama a versão padrão do NeoForge (`super`), recebe a versão padrão,
  em vez de a chamada voltar ao método do mod em ciclo até fechar o jogo (`StackOverflowError`).

### AE2 com o GuideME
- Com os dois instalados, o AE2 arranca, as máquinas e os ecrãs funcionam, o guia abre (`/guideme open @s ae2:guide` ou
  `/guidemec ae2:guide open`, com cenas 3D) e os cristais de quartzo desenham-se recortados.

## 0.6.9 — modelos 3D do Create, camadas dos blocos e avisos de mods Forge

### Blocos e itens invisíveis ou com fundo preto
- **Modelos `.obj` (`neoforge:obj`)**, o carregador de modelos 3D que o NeoForge traz. O Create faz assim as rodas
  trituradoras, as rodas de água (normal e grande), o queimador blaze, o volante, as manivelas das válvulas, o rolo
  mecânico, o transportador de corrente e os carris dos comboios (43 modelos). Ficavam invisíveis. Agora desenham-se
  como no NeoForge: faces de 3 e 4 vértices, materiais do `.mtl`, `flip_v` e corte das faces encostadas a outros blocos.
- **Modelos compostos (`neoforge:composite`)**: um modelo feito de vários modelos, como o display link do Create.
  Também ficavam invisíveis. Entra também o `neoforge:empty`, o último carregador do NeoForge que faltava.
- **Camada dos blocos (`render_type`)**: é assim que os mods NeoForge dizem que um bloco é recortado (cutout) ou
  translúcido, no JSON do modelo ou no modelo feito em código. O NeoBridge ignorava-o e esses blocos ficavam opacos,
  com o fundo transparente das texturas a preto: os rebentos de quartzo do AE2, o dreadlamp do Torchmaster, peças do
  Create. Agora cada bloco fica na camada que os seus modelos pedem, a não ser que o mod já tenha escolhido outra.
- **Texturas erradas em quads montados por mods**: o `QuadBakingVertexConsumer` escrevia o "overlay" por cima da
  coordenada V da textura. Um mod que montasse quads com o `addVertex` completo ficava com a textura esticada.

### Mods Forge e jars que não são para aqui
- Um mod **Forge** (só `META-INF/mods.toml`) não é NeoForge: usa outra API (`net.minecraftforge`) que o NeoBridge não
  traduz. Antes desaparecia sem explicação. Agora aparece no `/neobridge mods` e no Mod Menu como desativado, com o que
  fazer: procurar a versão NeoForge 1.21.1 ou a versão Fabric. O mesmo para mods NeoForge antigos (antes do 1.20.5).
- Mods NeoForge **feitos para outra versão do Minecraft** (pelo `versionRange` do `minecraft`, como o NeoForge faz)
  ficam de fora com o motivo, em vez de falharem a meio do arranque. Os do 1.21 continuam a carregar.
- Um **mod Fabric posto em `neoforge-mods/`** aparece com o aviso de que tem de ir para a pasta `mods/`. O
  **instalador do NeoForge** posto na pasta é reconhecido; o log só avisa que não faz falta.

### Outras
- `ResourceLocation.compareNamespaced`, que o NeoForge acrescenta (ordena por namespace e depois por caminho).

### Testado
- Servidor (cenários e teste de fumo): igual à 0.6.8. As máquinas do Create e do AE2 trabalham, 766 blocos e 1178
  itens passam sem crash e os 12 testes do mod de teste passam.
- Cliente: as rodas trituradoras, as rodas de água, os queimadores blaze, o volante, a manivela, o rolo mecânico, o
  transportador de corrente, o display link e os carris aparecem no mundo e no inventário. Jars de teste (Forge,
  NeoForge 1.21.4, Fabric na pasta errada, instalador) ficam de fora com o motivo no `/neobridge mods` e no Mod Menu.
- Cópia do modpack do utilizador (107 mods, com Sodium): sem crash, com menos erros no log que na 0.6.8 e os mesmos
  modelos visíveis com o Sodium.

## 0.6.8 — mods NeoForge no Mod Menu

- Com o Mod Menu instalado, os mods NeoForge aparecem na lista como os Fabric: nome, versão, descrição, autores,
  licença, logótipo e a insígnia "Forge". Os que o NeoBridge deixou de fora (repetidos ou incompatíveis) também
  aparecem, com o motivo na descrição. Se o mesmo mod está instalado na versão Fabric, só aparece essa.
- O botão de configurar funciona nos mods NeoForge que registam um ecrã de configuração. Até aqui o NeoBridge
  ignorava esse registo.
- Sem o Mod Menu nada muda.

## 0.6.7 — o jogo fechava quando um mob morria

- **Crash ao morrer um mob** ("Ticking entity", `NullPointerException: "drops" is null`, no Porting Lib). O Porting Lib
  vem dentro de mods Fabric como o Mowzie's Mobs e o Sophisticated Core. Captura os drops dos mobs pelo mesmo
  `captureDrops` da entidade que o NeoBridge usa para o `LivingDropsEvent` do NeoForge. No fim da morte, o NeoBridge
  tirava sempre a captura, mesmo a do Porting Lib, e o Porting Lib recebia `null`. Agora o NeoBridge só começa uma
  captura se ninguém a começou, e só tira a sua. Os mods NeoForge continuam a receber o evento com os drops, e os do
  Porting Lib também.
- O teste automático passa a fazer aparecer e morrer vários mobs, coisa que antes não fazia.

## 0.6.6 — Draconic Evolution

O Draconic Evolution "não lia": o NeoBridge encontrava-o, mas desativava-o porque faltavam duas bibliotecas, o
**Brandon's Core** e o **CodeChickenLib** (versões NeoForge). Com elas instaladas apareceram outros problemas, que estão
todos corrigidos.

### Correções
- **Crash da JVM ao abrir o jogo** (`EXCEPTION_ACCESS_VIOLATION` em `lwjgl_opengl.dll`, sem relatório de crash). Os mods
  NeoForge são construídos quando os mods Fabric iniciam, antes de haver janela. O Brandon's Core cria aí um atlas de
  texturas do CodeChickenLib, que pergunta ao OpenGL o tamanho máximo de textura sem haver contexto. Agora essa pergunta
  recebe um limite seguro até a janela abrir; depois o jogo mede o valor real, como sempre.
- **Shaders do CodeChickenLib** (os efeitos do Brandon's Core e do Draconic). O `CCShaderInstance` usa o construtor de
  shaders com namespace do NeoForge, que não existe no vanilla. Passa a usar o construtor vanilla, que agora aceita
  namespaces como no NeoForge. O CodeChickenLib compila os seus programas por um desvio no construtor, e esse desvio
  passa a apontar para o construtor certo.
- **Access transformers que alargam métodos privados.** No NeoForge, isso deixa os mods sobreporem esses métodos (é assim
  que o CodeChickenLib cria os seus uniforms). No Fabric ficavam `public final` e o método do mod nunca era chamado: 17
  `ClassCastException` e os shaders do Brandon's Core e do Draconic falhavam. Agora ficam sem `final` e os métodos dos
  mods recebem o nome certo (12 entre o Draconic, o Brandon's Core e o CodeChickenLib).
- **Mods traduzidos em separado.** Um mod juntado a um jogo com outros já traduzidos era traduzido sem os outros à
  vista. As classes que estendem as de outro mod (o Draconic estende o Brandon's Core e o CodeChickenLib) ficavam com
  métodos mal traduzidos. Agora, se algum mod NeoForge mudar, são todos traduzidos juntos.
- **Ingredientes personalizados de mods** (`draconicevolution:stack`): as receitas que os usam falhavam com "Unknown
  custom ingredient serializer". Os serializadores passam a existir logo a seguir aos registos.
- **Mixins declarados no MANIFEST** (`MixinConfigs`, a forma antiga que o NeoForge ainda aceita): o NeoBridge só lia os
  do `neoforge.mods.toml`, por isso os mixins do CodeChickenLib, do Brandon's Core e do Draconic nunca eram aplicados.
- **Mixins com alvo só do NeoForge e o nome da classe no seletor** (`Lnet/minecraft/...;metodo(...)`): ficavam com o
  nome Mojang e o Mixin parava com erro grave, mesmo marcados como opcionais. Com o Draconic, o jogador não entrava no
  mundo. Agora esses mixins ficam apenas inativos, como os outros com alvo em falta.
- **`PlayerContainerEvent`** (abrir e fechar menus): o Brandon's Core segue assim os menus abertos. Passa a ser
  disparado como no NeoForge.
- **Aviso falso** "DeferredRegister ... não será registrado" para os registos que os mods criam, como os módulos do
  Draconic. Os registos sempre foram criados; o aviso só aparece agora se o registo não existir mesmo.

### Itens invisíveis (de qualquer mod NeoForge)
- **Carregadores de geometria** (`"loader"` no JSON do modelo): o NeoBridge aceitava-os e ignorava-os. As ferramentas,
  as armaduras e outros itens do Draconic (feitos pelo carregador do CodeChickenLib) ficavam invisíveis. Agora o
  carregador do mod lê a sua geometria e é ela que faz o modelo, como no NeoForge.
- Os modelos de itens gerados pelo CodeChickenLib usam ajudas do NeoForge (`UnbakedGeometryHelper`,
  `SimpleModelState`, `ConcatenatedListView`) que não existiam e devolviam listas vazias. Passam a existir.
- **Posição dos itens na mão e no inventário**: o NeoForge posiciona os itens pelo `applyTransform` do modelo, e os
  modelos dos mods contam com isso. Alguns nem têm `getTransforms`, que no NeoForge tem um valor por omissão. O jogo
  fechava com `AbstractMethodError` ao desenhar um cristal de energia do Draconic. O `ItemRenderer` faz agora como o
  NeoForge para esses modelos; os outros ficam como estavam.

### Testes
| Teste | Resultado |
|---|---|
| Modpack real com o Draconic 3.1.3, Brandon's Core e CodeChickenLib | abre, 60 abas de mods, GUIs do gerador, do moedor e do núcleo de energia abrem, sem crash |
| Cenários do servidor e teste de fumo (com o Draconic) | 0 exceções; 16 dos 18 mods NeoForge a funcionar (os outros 2 são esperados) |
| Cliente com o conjunto de teste | sem erros; ferramentas e armaduras do Draconic visíveis |
| Flywheel, backends `indirect` e `instancing` | 0 erros |

### Limites conhecidos
- Três cristais de energia do Draconic aparecem pretos no inventário (o efeito do cristal é um shader).
- Alguns itens animados do Create (por exemplo, as rodas de água) continuam invisíveis no inventário. Já acontecia
  antes desta versão e fica para a próxima.
- Os carregadores de modelos próprios do NeoForge (`neoforge:obj`, `neoforge:composite`) ainda não existem: esses
  modelos ficam como estavam. Os carregadores registados pelos mods (como os do CodeChickenLib) já funcionam.

## 0.6.5 — um modpack real: mods Fabric e NeoForge na mesma pasta

Até aqui os testes usavam um conjunto de mods escolhido. Esta versão foi testada com um modpack real: 101 mods Fabric e
9 jars NeoForge, todos na pasta `mods`, com o Fabric Loader 0.19.5 do launcher. Apareceram problemas que só surgem com
muitos mods Fabric juntos. Estão corrigidos.

### Mods NeoForge na pasta `mods`
- Os mods NeoForge podem ficar na pasta `mods`, junto dos mods Fabric. O NeoBridge carrega-os de lá, como os de
  `neoforge-mods` (que continua a funcionar). O Fabric Loader avisa no log que não são dele: é normal. Os jars
  multiloader (com `fabric.mod.json`) continuam a ser carregados pelo Fabric.
- **Mods repetidos**: o mesmo mod em duas cópias (`appliedenergistics2-19.2.18.jar` e `… (1).jar`), ou em versão
  Fabric e NeoForge ao mesmo tempo (ex.: Just Enough Resources, Sophisticated Backpacks). Fica a versão Fabric, ou a
  primeira cópia, e o log diz qual ficou de fora. Antes, os dois registavam o mesmo conteúdo.

### Mods Fabric que trazem classes do NeoForge
O Forge Config API Port, a biblioteca de eventos do NeoForge (`net_neoforged_bus`), o CreativeCore e o Yumi MC Core são
mods Fabric. Trazem classes com os nomes verdadeiros do NeoForge (`ModConfig`, `IEventBus`, `Dist`/`OnlyIn`), ou mixins
que esperam pelo NeoForge. Como o mesmo nome tinha dois donos, ganhava a versão do mod Fabric. O Create, o Flywheel, o
Ponder, o Torchmaster e o Kleiders Custom Renderer falhavam ao arrancar (`ModConfig.<init>`). Agora as classes NeoForge
do NeoBridge vivem num pacote só dele (`dev.neobridge.nf.net.neoforged…`). Os mods NeoForge traduzidos apontam para
elas e os mods Fabric continuam com as suas. Nas mensagens os nomes aparecem como no NeoForge.

### Create e Flywheel com o Sodium e o Continuity
- **Erros do Flywheel e crash do Create** (`only supports putBulkData!`) com o Sodium e o Continuity, ou outro mod
  Fabric com modelos FRAPI. O Create e o Flywheel desenham os blocos para os seus buffers (contraptions, peças
  animadas, caixas de ferramentas, caixas de correio) e só aceitam quads inteiros. O NeoBridge passava pelo
  `tesselateBlock` vanilla, onde o Sodium desvia os modelos FRAPI para um caminho que escreve vértice a vértice. Agora
  segue o caminho do NeoForge, direto ao desenho do bloco.

### Mods Fabric com a sua própria versão de APIs do NeoForge
- O Alex's Mobs para Fabric tem a sua própria versão da API de cliente dos itens do NeoForge. Os seus itens deixavam
  26 avisos com `ClassCastException` no arranque. Agora o NeoBridge deixa esses objetos com o mod, que os trata
  sozinho.
- **Global Loot Modifiers**: o Porting Lib (dentro de mods como o Mowzie's Mobs e o Sophisticated Core) e o Actually
  Additions para Fabric têm o seu próprio sistema de loot modifiers e leem o mesmo índice de dados que o NeoForge. O
  NeoBridge dava um erro por cada entrada deles. Agora deixa-as para esses sistemas e só aplica as dos mods NeoForge,
  por isso nenhuma é aplicada duas vezes.

### Arranque
- **Mods incompatíveis com um mod Fabric** ficam de fora com a explicação, em vez de o jogo fechar. O primeiro caso é o
  Controlify com o Powah (ver abaixo). O `/neobridge mods` mostra agora também os mods que ficaram de fora (repetidos
  ou incompatíveis) e porquê.
- **Fabric Loader 0.17 ou mais recente**: os access transformers dos mods NeoForge falhavam, porque o Fabric Loader
  trocou os access wideners por "class tweakers". O NeoBridge passa a usar a API nova, e a antiga nas versões mais
  velhas.
- **Sem internet**: os mapeamentos da Mojang eram descarregados no primeiro arranque e, sem ligação, nenhum mod NeoForge
  carregava. Agora o NeoBridge usa a cópia que o instalador do NeoForge deixa na pasta `.minecraft`, verificada pelo
  SHA-1. Só descarrega se não a encontrar. Se não houver cópia nem internet, o log explica o que falta, em vez de uma
  exceção.
- **"Conflicting default methods"**: quando um mod Fabric junta a uma classe do jogo uma interface com um método
  `default` igual a um das extensões do NeoForge, a JVM recusava a classe. O NeoBridge põe esse método na própria
  classe, a chamar a versão do NeoForge.

### Limites conhecidos (do modpack testado)
- **Powah (Fabric) + Controlify**: o Powah cria um ecrã de chat enquanto os mods Fabric iniciam, antes de o jogo ter
  as opções, e o Controlify precisa delas. O jogo fechava no arranque. O código que falha é o mesmo na versão Fabric do
  Controlify, por isso não é um problema de tradução. Com os dois, o NeoBridge deixa o Controlify de fora e diz porquê.
  Para usar o Controlify, tira o Powah.
- **AE2 19.x no cliente** precisa do GuideME, que não estava no modpack. Sem ele, o AE2 fica desativado no cliente e o
  resto do jogo continua.

### Testes
| Teste | Resultado |
|---|---|
| Modpack real (tudo na pasta `mods`, Fabric Loader 0.19.5, Sodium + Continuity) | abre, cria o mundo, 57 abas de mods, sem crash; Create, Flywheel, Ponder, Torchmaster, Kleiders e FPS Optimizer a funcionar |
| Cenários do servidor e teste de fumo | 0 exceções |
| Cliente com o conjunto de teste (763 blocos, máquinas, GUIs, abas) | igual à 0.6.4 |
| Flywheel, backends `indirect` e `instancing` | 0 erros |

## 0.6.4 — Flywheel verificado a fundo e contraptions do Create visíveis

O erro do Flywheel ("100 erros por segundo") ficou corrigido na 0.6.3. Agora foi verificado com um teste dedicado ao
render acelerado do Create, no cliente:

| Teste | Resultado |
|---|---|
| 400 eixos e engrenagens a rodar, backend `flywheel:indirect` | 0 erros |
| O mesmo no backend `flywheel:instancing` (o das placas sem compute shaders) | 0 erros |
| Telhado de 880 blocos posto e tirado 20 vezes, para forçar a leitura da luz do céu (o caminho que dava os erros) | 0 erros |
| Verificação estática de todos os mixins dos mods traduzidos contra o jogo real | 0 alvos em falta que parem o jogo |

O teste apanhou um bug maior, agora corrigido:
- **Contraptions do Create invisíveis no cliente**: moinhos, brocas, elevadores, comboios e Super Glue. O NeoBridge não
  enviava os dados extra de spawn das entidades (`IEntityWithComplexSpawn`), por isso o cliente recebia a contraption sem
  a estrutura e ela desaparecia. Agora, como no NeoForge, esses dados seguem no mesmo pacote que o spawn
  (`AdvancedAddEntityPayload`). O `IEntityExtension.sendPairingData` também passa a funcionar para os mods que o usam.
- **Ambient occlusion nas malhas do Flywheel**: os blocos das contraptions ficavam sempre sem o sombreamento suave dos
  cantos. Agora segue a mesma regra do NeoForge.

Sem regressões: o teste completo do cliente, os cenários do servidor, o reinício e o teste de fumo dão os mesmos
resultados da 0.6.3, com 0 exceções.

## 0.6.3 — o jogo no cliente (janela) com os mods complexos

Até aqui só o servidor dedicado era testado. Agora há também um teste automático do **cliente**, a janela do jogo como
no launcher, com Fabric Loader e nomes intermediários. O teste abre um mundo local e põe os 763 blocos dos mods. Liga as
máquinas e tira capturas de vários ângulos. Depois percorre as abas criativas, abre GUIs de mods e sai sozinho. Encontrou
**7 bugs que impediam o Create de abrir no cliente**. Estão todos corrigidos.

### Bugs corrigidos no cliente
- **Crash ao arrancar com o Create (Flywheel).** O NeoForge recompila o Minecraft, por isso os lambdas têm outra
  numeração: o `lambda$new$8` do NeoForge é o `lambda$new$6` da Mojang. Os mixins de mods NeoForge apontavam para um
  lambda que não existe. Pior: às vezes o número coincide com **outro** lambda, que seria alterado sem erro nenhum. O
  NeoBridge traz agora a tabela dos 663 lambdas que o NeoForge renumera ou acrescenta. Foi gerada a comparar o Minecraft
  do NeoForge 21.1 com o vanilla, e o NeoBridge usa-a para traduzir os alvos.
- **Crash no accessor do Ponder.** O NeoForge mudou o tipo de `ParticleEngine.providers` (`Map` em vez de
  `Int2ObjectMap`). O Ponder recebe agora uma vista com o tipo que espera, ligada ao mapa vanilla.
- **Crash ao registar as extensões de cliente.** Os registos do cliente (extensões de itens, cores, partículas,
  renderers, menus, HUD, tooltips…) corriam cedo demais, quando o jogo ainda não tinha Gui nem histórico de comandos. O
  Create rebentava ao criar o overlay da armadura de cartão. Passam a correr no mesmo ponto do arranque que no NeoForge.
- **Jogo parado no ecrã da Mojang, a ~90%.** O shader `create:glowing_shader` falhava, porque o construtor vanilla não
  aceita outro namespace, e o carregamento de recursos nunca acabava. Agora usa o `FabricShaderProgram` da Fabric API.
  Além disso, um shader ou modelo de um mod que falhe já não bloqueia o carregamento: fica no log e o resto continua.
- **Texturas ligadas e modelos especiais do Create desligados** (`NoSuchMethodError: Registry.containsValue`). O índice
  de APIs não conhecia as bibliotecas do jogo (DataFixerUpper, Brigadier, fastutil…). Por isso a hierarquia do `Registry`
  ficava "desconhecida" e os métodos que o NeoForge acrescenta não eram traduzidos. Agora conhece-as, e `containsValue`,
  `getId`, `resolve`, `getMaxId`, `doesSync` e `addAlias` têm o comportamento certo.
- **Flywheel com 100 erros por segundo** quando o render acelerado do Create ligava. Um alvo de mixin estava escrito com
  `.` em vez de `$` (classe interna) e não era encontrado. O NeoBridge passa a corrigir esses nomes.
- **Mundo não abria com um mod desativado** (ex.: o AE2 no cliente sem o GuideME). Os mixins de um mod que não arranca
  ficam inertes, em vez de procurarem conteúdo que não foi carregado (a dimensão `ae2:spatial_storage`).

### Mixins mais seguros, para qualquer mod
- Uma injeção cujo alvo só existe no NeoForge deixa de ser obrigatória, com aviso no log, em vez de parar o jogo.
- Um accessor ou invoker sem alvo passa a ser resolvido em tempo real. Liga ao membro se existir e, se não, dá um valor
  seguro.
- Os idiomas dos mods (`en_us`) ficam disponíveis desde o arranque, como no NeoForge.

### Resultados
| Teste | Resultado |
|---|---|
| Cliente: arranque com os mods NeoForge (Create, Flywheel, Ponder, Jade, Iron Chests, Torchmaster…) | chega ao menu, sem crash |
| Cliente: mundo local com os 763 blocos dos mods | tudo com texturas e modelos; Jade mostra os blocos |
| Cliente: máquinas no mundo local | prensa → chapa de ferro; chute → 7 esmeraldas no baú |
| Cliente: abas criativas, GUIs (Toolbox do Create, Iron Chest…), tooltips com Ponder, `/neobridge` no chat | ok |
| Servidor: cenários complexos, reinício e teste de fumo | iguais à 0.6.2, 0 exceções |

### Limites conhecidos
- **AE2 no cliente precisa do GuideME**, que no NeoForge também é obrigatório: põe-no em `neoforge-mods`. Sem ele, o AE2
  fica desligado na janela do jogo; no servidor dedicado funciona.
- Ficam desligadas 3 injeções em assinaturas que só o NeoForge tem:
  - render da armadura de cartão do Create;
  - projéteis contra entidades em contraptions do Create;
  - pairing data do Draconic.
- O Controlify não entrou no teste do cliente, porque descarrega bibliotecas SDL da internet na primeira vez.
- O FPS Optimizer mostra `fpsoptimizer.config.default_idle_message` na mensagem de inatividade. É assim no próprio mod
  (o valor por defeito é a chave de tradução, desenhada como texto). Muda-se em `config/fpsoptimizer-client.toml`.

## 0.6.2 — mods complexos com mods Fabric + comando `/neobridge`

Novos **cenários complexos** num servidor Fabric real: máquinas de mods NeoForge ligadas por funis vanilla (que usam a
Transfer API da Fabric), sem nada configurado à mão.

| Cenário | Resultado |
|---|---|
| Create: motor → Prensa Mecânica → Depot; um funil mete 1 lingote de ferro | sai **1 chapa de ferro** |
| AE2: célula de energia criativa + controlador + ME Drive + ME Interface; funis metem uma célula 1k e 16 diamantes | a célula entra no Drive com os **16 diamantes guardados** |
| Create + AE2: a Millstone mói Sky Stone do AE2 (receita de compatibilidade com condições) | sai **Sky Dust** |
| Funil → Chute do Create → baú vanilla | as **7 esmeraldas** chegam ao baú |
| Reiniciar o servidor com o mesmo mundo | tudo continua lá e a rede cinética do Create volta a formar-se |

**0 exceções e 0 crashes.** O teste de fumo (763 blocos, 1178 itens, `/reload`, partir tudo) e os 12 casos do mod de
teste continuam limpos.

### Novo: comando `/neobridge`
- `/neobridge`: resumo com a versão, quantos mods NeoForge estão a funcionar ou desativados, as ligações em tempo real
  (a membros que existem / com valor seguro) e o que foi exportado para a Transfer API da Fabric (blocos com
  inventário, tanques, itens com fluido e energia).
- `/neobridge mods`: cada mod com `[ok]`, `[aviso]` ou `[desativado]` e o motivo (dependência em falta, mod só de
  cliente, API não emulada…), mais quantos membros em falta já usou.
- `/neobridge tempo-real [mod]`: os membros que não existem neste ambiente e já foram usados, que mod os pediu e o
  valor seguro que receberam. No jogo mostra 12 linhas (o nome completo aparece ao passar o rato); na consola mostra
  tudo.
- É só de leitura. No mundo local qualquer jogador o pode usar; num servidor dedicado, só operadores (nível 2).

### Mensagens mais claras
- Os avisos de tempo real dizem que mod pediu o membro: *"Tempo real: …BlockState.foo não existe neste ambiente
  (pedido por meumod); método inexistente; devolve false"*.
- Nomes Mojang em vez dos intermediários de produção: `net.minecraft.client.gui.screens.Screen` em vez de
  `net.minecraft.class_437`, `Item$Properties` em vez de `class_1792$class_1793`. Vale para os avisos de tempo real,
  os mods desativados e os listeners desligados.
- "precisa de X, Y, que não estão instalados": o plural passou a estar certo.

### Limites conhecidos
- Injeções de mixin em assinaturas que só o NeoForge tem (ex.: `ServerEntity.sendPairingData` do Draconic) ainda não
  são traduzidas: essa parte do mod fica desligada.
- Os testes cobrem o servidor dedicado. O cliente (janela do jogo) não foi testado.

## 0.6.1 — caça aos bugs

Novo **teste de fumo** num servidor Fabric real: põe no mundo os **763 blocos** e larga os **1178 itens** de todos os
mods NeoForge ativos (Create, AE2, Iron Chests, Torchmaster…). Depois deixa o mundo correr, faz `/reload`, parte tudo e
grava. Resultado na 0.6.1: **0 exceções e 0 crashes**. Os 12 casos do mod de teste continuam certos e a cobertura do
conjunto de teste continua a **100%**.

### Bugs corrigidos
- **Crash ao usar o Deployer do Create** (`NoSuchMethodError: DeployerFakePlayer.setPos/getInventory`, que também
  impedia gravar o chunk). O FakePlayer NeoForge do NeoBridge estende o FakePlayer da Fabric API, e o remapeador
  não conhecia essa classe: os métodos herdados do Minecraft ficavam por traduzir. Agora o remapeador recebe a
  hierarquia das classes da Fabric API em nomes Mojang.
- **`ModInfo` do FML** (o AE2 faz `getMods().stream().map(ModInfo::getModId)`): era uma classe vazia e o lambda dava
  `ClassCastException`. Agora é a classe real devolvida por `getModInfo()` e `LoadingModList.getMods()`.
- **Mods desativados contavam como instalados**: as compatibilidades de outros mods (receitas com condição
  `mod_loaded`) tentavam usá-los. Agora `ModList.isLoaded` diz que não.
- Combustíveis acima de 32767 ticks (o bolo de blaze criativo do Create) faziam overflow na fornalha vanilla.
  Agora são limitados ao máximo vanilla.
- Uma exceção numa transferência para um inventário NeoForge já não estraga as transações da Fabric API.

### Mensagens claras em vez de stack traces
- **Dependências em falta** lidas do `neoforge.mods.toml`, por exemplo: *"Mod draconicevolution falhou ao construir:
  precisa de codechickenlib, brandonscore, que não está instalado. Põe-no em neoforge-mods (versão NeoForge) ou em
  mods (versão Fabric)."* Se o mod arrancar mesmo sem a dependência (o AE2 sem o GuideME), fica só uma nota.
- **Mods só de cliente** num servidor dedicado (Controlify, FPS Optimizer): aviso curto em vez de erro.
- Listeners desligados por falta de outro mod dizem qual é a classe e de que mod é (ex.: JER sem JEI).

### Menos ruído no log
- Já não aparecem os 15 avisos `unknown invokedynamic bsm`, os 9 erros falsos `No data fixer registered for …`
  (entidades de mods), o `Error loading class: org/jetbrains/annotations/…` (a biblioteca de anotações passou a vir
  incluída) nem os 90 avisos de mixins de cliente sem alvo no servidor dedicado.
- O aviso "Dados de X não carregados" sai uma vez, não a cada `/reload`.

### Limites conhecidos
- Injeções de mixin em assinaturas que só o NeoForge tem (ex.: `ServerEntity.sendPairingData` do Draconic) ainda não
  são traduzidas: essa parte do mod fica desligada.
- O teste de fumo cobre o servidor dedicado. O cliente (janela do jogo) não foi testado.

## 0.6.0 — grande update: 100% do conjunto de teste traduzido

| APIs NeoForge em falta (16 mods de teste) | 0.5.1 | 0.5.2 | 0.6.0 |
|---|---|---|---|
| total (inclui datagen) | 35 | 19 | **0** |

Medido com a mesma ferramenta, que só conta os mecanismos que cada versão tem. "100%" é sobre estes 16 mods
(Create, AE2, Draconic, ProjectE, Sophisticated Backpacks, Controlify, JER, Jade, Torchmaster…): outros mods podem
usar APIs que ainda faltam, e essas continuam a ser resolvidas em tempo real.

### Tradução de construtores (novo)
- **Construtores e `super(...)` com argumentos a mais** (o NeoForge acrescenta muitas vezes `modid`,
  `ExistingFileHelper`, `ConnectionType`…): a tradução descarta os argumentos extra e chama a versão vanilla. Vale
  também para `super.metodo(...)`. Exemplo de jogo real: `new RegistryFriendlyByteBuf(buf, registos, tipo)` (AE2).
- **`CreativeModeTab(Builder)`** (abas com classe própria, ex.: Draconic) traduzido para o construtor vanilla, mais
  **`CreativeModeTab.Builder.withTabFactory`**.

### Tempo real
- **Referências de método** (`estado::metodo`, `Classe::metodo`) a APIs em falta já não falham ao ligar: passam por
  um método-ponte que usa a resolução em tempo real.

### Mods NeoForge ↔ mods Fabric
- **Fluidos em itens, sentido Fabric → NeoForge**: um mod NeoForge que pede `Capabilities.FluidHandler.ITEM` a um
  item sem suporte NeoForge recebe o contentor da Fabric API. Funciona com baldes vanilla e com tanques/baldes de mods
  Fabric. Testado: drenar um balde de água dá 1000 mB e devolve o balde vazio.

### APIs novas
- `ConditionalOps` passa a ser um `RegistryOps` com contexto de condições (como no NeoForge), mais
  `SimpleJsonResourceReloadListener.makeConditionalOps()` (ProjectE) e `ConditionalOps.retrieveContext()`.
- `BuiltInPackSource.fromName`, `BlockState.getAppearance` → `FabricBlockState.getAppearance` da Fabric API.
- Geração de dados: `DataGenerator.addProvider(boolean, …)`/`getPackOutput()`, `RecipeOutput.accept(…, condições)`/
  `withConditions`, `TagAppender.add(TagEntry)`/`remove`/`getInternalBuilder`, `IntrinsicTagAppender.addTags`,
  `LootTableProvider.getTables`, construtores dos `TagsProvider` com `ExistingFileHelper`, e os métodos do
  `BlockStateProvider` que o Registrate usa.

### Testes
Mod NeoForge de teste no servidor Fabric real com **12 casos**, todos com o resultado esperado. Os 5 novos são:
construtor com argumento a mais, `super(...)` com argumento a mais, referência de método a API em falta, balde
vanilla via Fabric API e aba criativa com classe própria. A ponte de itens Create ↔ funis Fabric continua a funcionar,
as 3432 receitas carregam e o servidor arranca e para sem erros.

## 0.5.2 — resolução em tempo real

| | 0.5.1 | 0.5.2 |
|---|---|---|
| APIs NeoForge em falta (16 mods, total) | 35 | 20 (−43%) |
| …fora de datagen | 8 | 5 (−37%) |
| Referências que dariam `NoSuchMethodError`/`NoSuchFieldError` | todas as em falta | 0 (exceto construtores) |

### Resolução em tempo real (novo)
Ao traduzir um mod, cada chamada ou campo de API que não existe passa a ser ligado **na primeira vez que corre**,
em vez de derrubar o mod:
1. Se o método/campo existir no ambiente real, é usado: por exemplo `BlockState.getAppearance` vem da **Fabric API**,
   e outros podem vir de outros mods ou de mixins.
2. Assinaturas NeoForge com argumentos a mais ligam à versão vanilla (ex.: `ItemStack.getCount(boolean)` → `getCount()`).
3. Se não existir, a chamada devolve um **valor seguro** e fica um aviso no log (uma vez por API): `false`/0,
   listas/`Optional` vazios, `ItemStack.EMPTY`, e, em métodos de *builder*, o próprio objeto, para a cadeia continuar.
4. Campos que o NeoForge acrescenta a classes vanilla são guardados pelo NeoBridge em cada objeto (escrever e ler funciona).
- Classes NeoForge sem emulação: as classes vazias geradas ganham os **construtores** e as chamadas `super.metodo()`
  que os mods usam; campos `TagKey` (ex.: `Tags.Items.X`) passam a ser uma tag vazia em vez de `null`.
- O NeoBridge sabe o que os seus próprios mixins acrescentam às classes vanilla, por isso só passa para tempo real
  o que falta de verdade (179 referências no conjunto de teste; Create 64, AE2 5).
- No arranque do servidor: `Tempo real: X chamada(s) ligada(s) a métodos existentes, Y com valor seguro`.
- Testado com um mod NeoForge de teste no servidor real: os 7 casos (método da Fabric API, método/campo/método
  estático inexistentes, builder, classe NeoForge inexistente, argumento a mais) dão o resultado esperado.

### Correções
- **Classes NeoForge usadas só dentro do código** (`new X()`, `X.metodo()`) não eram detetadas como em falta e não
  recebiam classe vazia: davam `NoClassDefFoundError`. Agora são detetadas.

### APIs novas
- Páginas do inventário criativo (`CreativeTabsScreenPage`, `getCurrentPage`/`setCurrentPage` e o campo `pages`)
  ligadas à paginação da **Fabric API** (Controlify).
- `Ingredient.isCustom()`, `Ingredient.hasNoItems()`, `Advancement.CONDITIONAL_CODEC`.
- Membros de datagen em falta (`BlockStateProvider`, `ModelProvider.singleTexture`, `LanguageProvider.addBlock/addItem`,
  `GlobalLootModifierProvider.add(…, condições)`, `SpriteSourceProvider.CHESTS_ATLAS`).

### Limites
- Construtores de classes vanilla que só o NeoForge tem (ex.: `CreativeModeTab(Builder)` do Draconic e os
  `TagsProvider(…, ExistingFileHelper)` de datagen) ainda não são resolvidos.
- Um valor seguro evita o crash, mas a funcionalidade dessa API não existe: o aviso no log diz qual é.

## 0.5.1 — mods NeoForge e mods Fabric a trabalhar juntos

| | 0.5.0 | 0.5.1 |
|---|---|---|
| APIs NeoForge em falta fora de datagen (16 mods) | 23 | 8 (−65%) |
| Receitas carregadas no servidor de teste | 1318 | 3432 (todas, 0 erros) |
| Blocos NeoForge visíveis para mods Fabric (Transfer API) | 0 | 88 inventários + 13 tanques |

A ferramenta de medição passou a contar também os campos redirecionados e a herança, por isso o número
da 0.5.0 aqui (23) é o mesmo jar medido da mesma forma.

### Mods NeoForge ↔ mods Fabric (novo)
- **Inventários e tanques NeoForge na Transfer API do Fabric**: funis, tubos e máquinas de mods Fabric conseguem pôr
  e tirar itens/fluidos de blocos de mods NeoForge (Create, AE2, Iron Chests…). Testado: um funil encheu um Depot do
  Create e outro esvaziou-o, 5 diamantes do princípio ao fim, sem perdas nem duplicação.
- O caminho contrário (mods NeoForge a usar inventários/tanques de mods Fabric) já existia e agora evita
  embrulhar duas vezes.
- **Itens-contentor de fluido** (baldes, tanques portáteis) de mods NeoForge aparecem em `FluidStorage.ITEM`.
- **Energia**: ponte FE ↔ Team Reborn Energy (Tech Reborn, Modern Industrialization…), nos dois sentidos,
  1 FE = 1 E. Só se ativa com o mod `team_reborn_energy` instalado (não testado em jogo).
- As operações do Fabric (transações que podem ser desfeitas) são simuladas e só executadas no commit, com
  proteção contra prometer o mesmo item duas vezes.

### Correções importantes
- **`@EventBusSubscriber` sem `bus`** (NeoForge recente, ex.: Create 6): os eventos de mod (capabilities, packs…)
  iam para o bus errado e nunca chegavam. Agora cada método vai para o bus certo conforme o evento.
  Com isto o Create regista os seus inventários e as suas receitas geradas em tempo de execução.
- **Ingredientes NeoForge em receitas** (`neoforge:compound`, `intersection`, `difference`, `components` e tipos de
  mods) traduzidos para o formato do Fabric; ingredientes de fluido aceitam `"fluids": "id"` e `"ingredients"`.
- **Receitas maiores que 3×3** (`ShapedRecipePattern.setCraftingSize`, Mechanical Crafter do Create).
- **Thread do servidor em `SidedThreadGroups.SERVER`**, como no NeoForge (o AE2 dava erro ao parar o servidor).
- `Recipe.CONDITIONAL_CODEC` com `WithConditions`, como no NeoForge.
- **Redirecionamentos seguem a herança**: chamadas a APIs NeoForge feitas através de subclasses (ex.: uma `ItemEntity`
  do mod) também são traduzidas, sem saltar por cima de métodos que o mod redefine.

### APIs novas
- `CommonHooks.fireBlockBreak`, `onLeftClickBlock`, `onClientMineHold`, `onRightClickBlock`.
- `ModConfigSpec.getSpec()`, `getValues()`, `ValueSpec`, `Range`, `correct(CommentedConfig)` (ecrãs de configuração).
- `SwordItem(Tier, Properties, Tool)`, `ItemStack.update(Supplier, …)`, `ItemHandlerCopySlot(IItemHandler, …)`.
- `BlockAndTintGetter.getModelData(pos)`, `ServerGamePacketListenerImpl.getConnection()`,
  `BakedModelWrapper.applyTransform`, `RegisterClientExtensionsEvent.registerItem(…, Item...)` / `(…, Holder...)`.

## 0.5.0 — tradução 88% mais completa + servidor dedicado

Medido com a mesma ferramenta sobre o mesmo corpus de 16 mods reais (Create, AE2, Draconic Evolution, ProjectE,
Sophisticated Backpacks, Controlify, JER, Jade, Torchmaster, YUNG's API…):

| | 0.4.0 | 0.5.0 |
|---|---|---|
| APIs NeoForge em falta (distintas, inclui datagen) | 489 | 58 (−88%) |
| APIs em falta fora de datagen | 438 | 31 (−93%) |
| Referências em falta (fora de datagen) | 632 | 39 (−94%) |
| Create | 243 | 9 |
| AE2 | 92 | 3 |
| ProjectE | 77 | 10 |
| Draconic Evolution | 73 | 6 |

Testado num servidor dedicado Fabric real (Fabric API 0.116.7): **Create, AE2, Iron Chests, Jade, Natures Compass,
Torchmaster, YUNG's API, YACL, Flywheel, Ponder e Kleiders** carregam e o mundo arranca ("Done") sem crash.

### Servidor dedicado (novo)
- **Limpeza `@OnlyIn(Dist.CLIENT)`**, como o RuntimeDistCleaner do FML: métodos, campos e interfaces só-cliente são
  removidos no servidor, junto com os lambdas que só eles usavam. Era isto que fazia o Create falhar com
  `NoClassDefFoundError` em `LocalPlayer`/`Particle`.
- Interfaces só-cliente (BakedModel, VertexConsumer…) recebem versões vazias no servidor, para o verificador da JVM
  aceitar classes comuns que as mencionam.
- Redirecionamentos de extensões de cliente (BakedModel, ModelBaker, VertexConsumer) usam `Object` como recetor.

### Correções de tradução importantes
- **Mapeamentos**: classes não ofuscadas (ex.: `MinecraftServer`) ficavam de fora do remapeamento
  intermediary → Mojang com todos os seus membros. Os `@Shadow`/`@Inject` dos mixins dos mods nessas classes
  falhavam (ex.: AE2 `MinecraftServerMixin`). A cópia do Minecraft em nomes Mojang é regenerada automaticamente.
- **Access Transformers**: métodos que sobrescrevem outro (ex.: `HangingEntity.recalculateBoundingBox`) agora
  encontram o nome intermediary na classe-mãe.
- **Referências de método** (`Ingredient::isSimple`) passam pelos mesmos redirecionamentos que as chamadas diretas.
- **Classe ↔ interface**: chamadas compiladas contra uma versão do NeoForge em que a API era classe (ex.: `Lazy` no
  Registrate) são corrigidas automaticamente para o formato atual.
- Bibliotecas embutidas (ex.: Registrate) também recebem stubs de APIs em falta.
- Registos NeoForge com `withIntrusiveHolders()` e `Registry.addCallback(...)` (AE2).
- Um registo que aparece duas vezes já não recebe dois `RegisterEvent`.
- Ciclo de inicialização em `FluidIngredient` corrigido.
- NightConfig (core + toml) incluído, como no NeoForge; `ModConfigSpec.correct(CommentedConfig)`.
- `DatagenModLoader.isRunningDataGen()`.

### Robustez
- Mods desativados (falharam ao construir) já não carregam os seus dados: receitas e worldgen de um mod
  desativado deixavam o servidor sem arrancar.
- Biome modifiers com features inexistentes são ignorados com aviso em vez de impedir o mundo de abrir.
- Um listener de eventos que falha com `NoClassDefFoundError` (dependência em falta) é desligado sozinho,
  em vez de derrubar o jogo.

### Ainda não funcionam no servidor (esperado)
- Controlify, FPS Optimizer: mods só de cliente.
- JER: precisa do JEI.
- Draconic Evolution / Sophisticated Backpacks: precisam de BrandonsCore / SophisticatedCore na pasta `neoforge-mods`.

## 0.4.0 — grande update de tradução NeoForge → Fabric

O código-fonte foi reconstruído a partir do jar 0.3.1 (descompilado e remapeado para nomes Mojang)
e agora compila com `gradlew build` (Fabric Loom 1.7, Minecraft 1.21.1, Java 21).

### Tradução de Access Transformers (novo)
- `META-INF/accesstransformer.cfg` (e os listados em `[[accessTransformers]]`) são traduzidos em tempo
  de execução para entradas de Access Widener e injetados no Fabric Loader. Antes só aparecia o aviso
  "não suportado". O Jade usa 59 dessas entradas.

### Métodos de extensão do NeoForge em classes vanilla (novo)
O NeoForge adiciona métodos a classes do Minecraft (`level.getCapability(...)`, `entity.getPersistentData()`,
`item.getCreatorModId(...)`…). Agora as classes vanilla implementam as mesmas interfaces de extensão via mixin:
- `ILevelExtension` (Level), `IEntityExtension` (Entity), `IBlockEntityExtension` (BlockEntity, com `onLoad`/`onChunkUnloaded` chamados),
  `IItemStackExtension` (ItemStack, inclui `get/set/update(Supplier…)`), `IItemExtension` (Item), `IBlockStateExtension` (BlockState),
  `IPlayerExtension` (Player, `openMenu` com dados extras), `IPacketFlowExtension` (PacketFlow).
- Métodos avulsos: `EntityType.Builder.setTrackingRange/setUpdateInterval/...`, `Item.Properties.component(Supplier, …)`,
  `Biome.getModifiedClimateSettings/SpecialEffects`, `send(CustomPacketPayload)` nos packet listeners,
  `AbstractContainerScreen.getGuiLeft/getGuiTop/getXSize/getYSize/getSlotUnderMouse`.
- O JarPatcher passou a redirecionar também estáticos, construtores e chamadas via interface:
  `BlockTags/ItemTags/FluidTags/EntityTypeTags/BiomeTags.create(ResourceLocation)`, `SwordItem.createAttributes(Tier, float, float)`,
  `ItemProperties.register(…, ItemPropertyFunction)`, `SavedData.Factory(Supplier, BiFunction)`, `holderOrThrow`/`holder` em
  níveis e RegistryAccess, `Holder.getKey()`, `ItemContainerContents.getSlots/getStackInSlot`, `DyeColor.getTag()`.

### APIs NeoForge novas
- **Capabilities**: `BlockCapability`, `EntityCapability`, `ItemCapability`, `Capabilities` (ItemHandler, FluidHandler, EnergyStorage),
  `RegisterCapabilitiesEvent`, `BlockCapabilityCache`, `ICapabilityProvider`, `IBlockCapabilityProvider`.
  Sem provider registado, blocos caem para a **Transfer API do Fabric** (`ItemStorage.SIDED` / `FluidStorage.SIDED`):
  mods NeoForge veem baús vanilla e inventários/tanques de mods Fabric. Jogadores e entidades-contentor têm ItemHandler.
- **Itens**: `IItemHandler(Modifiable)`, `ItemStackHandler`, `SlotItemHandler`, `ItemHandlerHelper`, wrappers
  (`InvWrapper`, `SidedInvWrapper`, `CombinedInvWrapper`, `RangedWrapper`, `PlayerInvWrapper`, `PlayerMain/Armor/OffhandInvWrapper`, `EmptyItemHandler`).
- **Fluidos**: `FluidStack` (codecs e stream codecs), `FluidType` (reduzido), `IFluidHandler`, `IFluidHandlerItem`; mB ↔ gotas do Fabric.
- **Energia**: `IEnergyStorage`, `EnergyStorage`, `EmptyEnergyStorage`.
- **Menus**: `IMenuTypeExtension.create(IContainerFactory)` e `player.openMenu(provider, buf -> …)` via `ExtendedScreenHandlerType` do Fabric.
- **Permissões**: `PermissionAPI`, `PermissionNode`, `PermissionTypes`, contextos dinâmicos, `PermissionGatherEvent.Nodes`.
- **Varredura de anotações**: `ModList.getAllScanData()` / `ModFileScanData` (o Jade descobre os seus plugins por aqui).
- Outras: `WorldWorkerManager`, `ItemAbility`/`ItemAbilities`, `FakePlayer`/`FakePlayerFactory` (sobre o FakePlayer do Fabric),
  `InterModComms` + `InterModEnqueueEvent`/`InterModProcessEvent`, `ServerLifecycleHooks`, `EffectiveSide`, `SidedThreadGroups`,
  `INBTSerializable`, `AttachmentType.serializable(...)`, `PartEntity`, `IShearable`, `TranslatableEnum`, `EventHooks` (parcial),
  `NeoForgeMod.POISON_DAMAGE` (+ damage type `neoforge:poison`), `CanItemPerformAbility`.
- **Cliente**: `RegisterGuiLayersEvent` + `VanillaGuiLayers` (camadas desenhadas depois do HUD vanilla), `RegisterClientCommandsEvent`
  (comandos executados localmente), `IClientFluidTypeExtensions` (via FluidRenderHandlerRegistry), `RenderLivingEvent.Pre/Post`,
  `CustomizeGuiOverlayEvent` (classes; ainda não disparado), `ItemDecoratorHandler` (sem decorações).

### Eventos novos disparados
`EntityTickEvent.Pre/Post`, `LivingEvent.LivingJumpEvent`, `PlayerInteractEvent.LeftClickBlock` e `EntityInteract`,
`RenderLivingEvent.Pre/Post`, `FurnaceFuelBurnTimeEvent` (traduzido para o `FuelRegistry`), `RegisterSpawnPlacementsEvent`,
`RegisterCapabilitiesEvent`, `PermissionGatherEvent.Nodes`, `RegisterGuiLayersEvent`, `RegisterClientCommandsEvent`, IMC.

### Carregamento mais tolerante
- Eventos NeoForge ainda não emulados recebem **classes vazias geradas automaticamente** (`.neobridge/neobridge-event-stubs.jar`):
  o mod carrega e só esses listeners ficam inativos, em vez de o mod inteiro ser desativado.
- Um `@EventBusSubscriber` com API em falta é ignorado com aviso, sem desativar o mod.
- O relatório no log separa "eventos ainda não disparados" de "classes realmente em falta".

### Testado
- Análise estática: Jade 15.10.6, Nature's Compass 3.4.0 e Avaritia Lite 1.10.7 — 0 classes/membros NeoForge em falta.
- Servidor Fabric de produção 1.21.1 (Loader 0.16.9, Fabric API 0.116.7): Jade (5 plugins) e Nature's Compass carregam sem erros.
- Não testado em runtime: o lado cliente (HUD, comandos de cliente, renderização), que precisa de abrir o jogo.
- Avaritia Lite falha num **servidor dedicado** porque o próprio mod referencia `LocalPlayer` (classe só-cliente) ao registar itens;
  no NeoForge isso também falharia. Em single-player deve passar dessa fase.
