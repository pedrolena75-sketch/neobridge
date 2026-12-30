package dev.neobridge;

import net.neoforged.neoforge.common.NeoForgeConfig;
import dev.neobridge.attachment.AttachmentBridge;
import dev.neobridge.event.BridgeEventBus;
import dev.neobridge.loader.LoadedJar;
import dev.neobridge.loader.ScannedJar;
import dev.neobridge.registry.ExtraRegistries;
import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import net.fabricmc.loader.impl.launch.FabricLauncherBase;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

public final class NeoModManager {
   private static final List<NeoModManager.Entry> ENTRIES = new ArrayList<>();
   private static final Set<String> DISABLED = java.util.concurrent.ConcurrentHashMap.newKeySet();
   /** Primeira classe de outro mod que faltou a um listener do mod (o registo dos BlockEntity do Better Pipes sem o ARLib). */
   private static final Map<String, String> MISSING_CLASS = new java.util.concurrent.ConcurrentHashMap<>();
   private static final Set<net.minecraft.resources.ResourceLocation> SKIPPED_BLOCK_ENTITIES = java.util.concurrent.ConcurrentHashMap.newKeySet();

   private NeoModManager() {
   }

   /**
    * Mod que falhou ao construir/inicializar; os seus dados nao devem ser carregados. Os handlers de mixin dos mods
    * chamam isto a cada execucao (MixinTargets.guard), por isso e so uma consulta num conjunto.
    */
   public static boolean isDisabled(String modId) {
      return !DISABLED.isEmpty() && DISABLED.contains(modId);
   }

   public static boolean hasMods() {
      return !ENTRIES.isEmpty();
   }

   /** Ha algum mod desativado? Os guardas do jogo (usar itens, criar BlockEntity) so olham para o resto se houver. */
   public static boolean anyDisabled() {
      return !DISABLED.isEmpty();
   }

   /**
    * O item e de um mod desativado? Se for, avisa o jogador na barra de acao (so no cliente: o servidor tambem recusa,
    * mas a mensagem ficava duplicada num mundo local).
    */
   public static boolean refuseDisabledItem(net.minecraft.world.item.Item item, net.minecraft.world.entity.player.Player player) {
      String modId = BuiltInRegistries.ITEM.getKey(item).getNamespace();
      if (!isDisabled(modId)) {
         return false;
      }

      if (player != null && player.level().isClientSide()) {
         // o motivo inteiro nao cabe na barra de acao; ja foi para o chat ao entrar no mundo
         NeoModManager.Entry e = entry(modId);
         String name = e != null ? e.info.displayName() : modId;
         player.displayClientMessage(net.minecraft.network.chat.Component.literal(name + " esta desativado pelo NeoBridge (ver /neobridge mods)")
            .withStyle(net.minecraft.ChatFormatting.RED), true);
      }

      return true;
   }

   /** O bloco e de um mod desativado? O erro ao criar o BlockEntity dele fica no log uma vez por bloco. */
   public static boolean isDisabledBlock(net.minecraft.world.level.block.Block block, Throwable error) {
      net.minecraft.resources.ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
      if (!isDisabled(id.getNamespace())) {
         return false;
      }

      if (SKIPPED_BLOCK_ENTITIES.add(id)) {
         NeoBridge.LOG.warn("{} fica sem BlockEntity: o mod {} esta desativado ({})", id, id.getNamespace(), dev.neobridge.loader.RuntimeNames.readable(error.toString()));
      }

      return true;
   }

   private static NeoModManager.Entry entry(String modId) {
      for (NeoModManager.Entry e : ENTRIES) {
         if (e.info.modId().equals(modId)) {
            return e;
         }
      }

      return null;
   }

   /**
    * Um listener do mod foi desligado por faltar uma classe de outro mod. O que se partir depois (ex.: "Objeto ainda nao
    * registrado" no RegisterCapabilitiesEvent, porque o registo dos BlockEntity morreu ai) tem esta causa.
    */
   public static void noteMissingClass(String modId, String className) {
      if (modId != null && className != null && isNeoForgeMod(modId)) {
         MISSING_CLASS.putIfAbsent(modId, className);
      }
   }

   /** Os ids dos mods que vieram do Forge (para expor as capabilities deles: ver ForgeCapExports). */
   public static java.util.Set<String> forgeModIds() {
      java.util.Set<String> ids = new java.util.HashSet<>();
      for (NeoModManager.Entry e : ENTRIES) {
         if (dev.neobridge.loader.ForgeJars.isConverted(e.jar.scanned().source())) {
            ids.add(e.info.modId());
         }
      }

      return ids;
   }

   /** O id e de um mod NeoForge carregado pelo NeoBridge (os blocos e itens dele usam-no como namespace). */
   public static boolean isNeoForgeMod(String modId) {
      for (NeoModManager.Entry e : ENTRIES) {
         if (e.info.modId().equals(modId)) {
            return true;
         }
      }

      return false;
   }

   static void createContainers() {
      for (LoadedJar jar : NeoBridge.jars()) {
         for (ScannedJar.ModInfo info : jar.scanned().mods()) {
            IEventBus bus = new BridgeEventBus(info.modId());
            ModContainer container = new net.neoforged.fml.javafmlmod.FMLModContainer(info.modId(), info.displayName(), info.version(), info.description(), bus);
            for (ScannedJar.ModClass modClass : jar.scanned().modClasses()) {
               if (modClass.modId().equals(info.modId())) {
                  container = dev.neobridge.compat.KotlinMods.container(container, modClass.className(), NeoModManager.class.getClassLoader());
                  break;
               }
            }

            ModList.get().neobridge$add(container);
            ENTRIES.add(new NeoModManager.Entry(info, jar, container));
         }
      }
   }

   /**
    * Como o LanguageHook.loadBuiltinLanguages do NeoForge: os en_us.json dos mods ficam disponiveis antes de os
    * construir. Ha mods que traduzem texto logo no arranque (o FPS Optimizer guarda assim a mensagem de inatividade) e
    * sem isto ficavam com a chave em vez do texto. O idioma escolhido no cliente substitui este quando os recursos carregam.
    */
   private static net.minecraft.locale.Language gameLanguage;

   private static void loadBuiltinLanguages() {
      Map<String, String> extra = new java.util.HashMap<>();
      for (LoadedJar jar : NeoBridge.jars()) {
         try {
            java.nio.file.Path assets = jar.root().resolve("assets");
            if (!java.nio.file.Files.isDirectory(assets)) {
               continue;
            }

            try (java.util.stream.Stream<java.nio.file.Path> namespaces = java.nio.file.Files.list(assets)) {
               for (java.nio.file.Path ns : namespaces.toList()) {
                  java.nio.file.Path lang = ns.resolve("lang").resolve("en_us.json");
                  if (java.nio.file.Files.isRegularFile(lang)) {
                     try (java.io.InputStream in = java.nio.file.Files.newInputStream(lang)) {
                        net.minecraft.locale.Language.loadFromJson(in, extra::putIfAbsent);
                     }
                  }
               }
            }
         } catch (java.io.IOException | RuntimeException e) {
            NeoBridge.LOG.debug("Idioma de {} nao lido", jar.runtimeJar().getFileName(), e);
         }
      }

      if (extra.isEmpty()) {
         return;
      }

      net.minecraft.locale.Language base = net.minecraft.locale.Language.getInstance();
      net.minecraft.locale.Language withMods = new net.minecraft.locale.Language() {
         @Override
         public String getOrDefault(String key, String fallback) {
            String value = extra.get(key);
            return value != null ? value : base.getOrDefault(key, fallback);
         }

         @Override
         public boolean has(String key) {
            return extra.containsKey(key) || base.has(key);
         }

         @Override
         public boolean isDefaultRightToLeft() {
            return base.isDefaultRightToLeft();
         }

         @Override
         public net.minecraft.util.FormattedCharSequence getVisualOrder(net.minecraft.network.chat.FormattedText text) {
            return base.getVisualOrder(text);
         }
      };
      net.minecraft.locale.Language.inject(withMods);
      gameLanguage = base;
   }

   /**
    * No cliente o idioma dos mods so serve para os construir: um texto traduzido depois disso, antes de os recursos
    * carregarem, fica com a chave, como no NeoForge (o EvilCraft da assim o nome as teclas, e o menu e que o traduz).
    */
   static void restoreGameLanguage() {
      if (gameLanguage != null) {
         net.minecraft.locale.Language.inject(gameLanguage);
         net.minecraft.client.resources.language.I18n.setLanguage(gameLanguage);
         gameLanguage = null;
      }
   }

   static void constructAll() {
      ClassLoader cl = FabricLauncherBase.getLauncher().getTargetClassLoader();
      String dist = FMLEnvironment.dist.name();
      loadBuiltinLanguages();

      for (NeoModManager.Entry e : ENTRIES) {
         // o NeoForge recusaria o mod; aqui tenta-se na mesma (o AE2 declara o GuideME obrigatorio e funciona sem ele
         // no servidor). Se falhar, a mensagem diz que dependencia falta.
         e.missingDeps = missingDependencies(e);
         ModLoadingContext.get().setActiveContainer(e.container);

         try {
            ScannedJar scanned = e.jar.scanned();

            for (ScannedJar.ModClass modClass : scanned.modClasses()) {
               if (modClass.modId().equals(e.info.modId()) && matchesDist(modClass.dists(), dist)) {
                  Class<?> mainClass = Class.forName(modClass.className(), true, cl);
                  if (e.container instanceof net.neoforged.fml.javafmlmod.FMLModContainer java) {
                     java.neobridge$addModClass(mainClass);
                  }

                  construct(mainClass, e.container);
               }
            }

            String firstModId = scanned.mods().get(0).modId();

            for (ScannedJar.Subscriber sub : scanned.subscribers()) {
               String owner = sub.modId().isEmpty() ? firstModId : sub.modId();
               if (owner.equals(e.info.modId()) && matchesDist(sub.dists(), dist)) {
                  IEventBus bus = "MOD".equals(sub.bus()) ? e.container.getEventBus() : NeoForge.EVENT_BUS;

                  // Um subscriber com API em falta desativa so esse subscriber, nao o mod inteiro
                  try {
                     Class<?> owned = Class.forName(sub.className(), true, cl);
                     Object kotlin = dev.neobridge.compat.KotlinMods.objectOf(owned);
                     Object subscriber = kotlin == null ? owned : kotlin;
                     if ("AUTO".equals(sub.bus()) && e.container.getEventBus() instanceof dev.neobridge.event.BridgeEventBus modBus
                        && NeoForge.EVENT_BUS instanceof dev.neobridge.event.BridgeEventBus gameBus) {
                        java.util.function.Predicate<Class<?>> modEvent = net.neoforged.fml.event.IModBusEvent.class::isAssignableFrom;
                        modBus.register(subscriber, modEvent, false);
                        gameBus.register(subscriber, modEvent.negate(), false);
                     } else {
                        bus.register(subscriber);
                     }
                  } catch (LinkageError | ReflectiveOperationException | IllegalArgumentException var14) {
                     NeoBridge.LOG
                        .warn(
                           "Mod {}: @EventBusSubscriber {} ignorado ({}: {})",
                           new Object[]{e.info.modId(), sub.className(), var14.getClass().getSimpleName(), var14.getMessage()}
                        );
                  }
               }
            }

            e.container.getEventBus().post(new net.neoforged.fml.event.lifecycle.FMLConstructModEvent(e.container));
            NeoBridge.LOG.info(
               "Mod {} construido: {} {}",
               dev.neobridge.loader.ForgeJars.isConverted(e.jar.scanned().source()) ? "Forge" : "NeoForge",
               e.info.modId(),
               e.info.version()
            );
            if (!e.missingDeps.isEmpty()) {
               NeoBridge.LOG.info(
                  "  [{}] declara como obrigatorio {}, que nao esta instalado; arrancou na mesma, mas o que depender disso pode faltar",
                  e.info.modId(), String.join(", ", e.missingDeps)
               );
            }
         } catch (Throwable var13) {
            fail(e, "construir", var13);
         } finally {
            ModLoadingContext.get().setActiveContainer(null);
         }
      }
   }

   private static boolean matchesDist(Set<String> dists, String current) {
      return dists.isEmpty() || dists.contains(current);
   }

   private static void construct(Class<?> cls, ModContainer container) throws ReflectiveOperationException {
      if (dev.neobridge.compat.KotlinMods.objectOf(cls) != null) {
         return;
      }

      for (Constructor<?> ctor : cls.getDeclaredConstructors()) {
         Class<?>[] types = ctor.getParameterTypes();
         Object[] args = new Object[types.length];
         boolean ok = true;

         for (int i = 0; i < types.length && ok; i++) {
            if (types[i] == IEventBus.class) {
               args[i] = container.getEventBus();
            } else if (types[i].isInstance(container) && types[i] != Object.class) {
               args[i] = container;
            } else if (types[i] == Dist.class) {
               args[i] = FMLEnvironment.dist;
            } else if (types[i].isAssignableFrom(net.neoforged.fml.javafmlmod.FMLJavaModLoadingContext.class) && types[i] != Object.class) {
               // mods Forge: o construtor recebe o FMLJavaModLoadingContext (ou o ModLoadingContext, que e a base dele)
               args[i] = new net.neoforged.fml.javafmlmod.FMLJavaModLoadingContext(container);
            } else {
               ok = false;
            }
         }

         if (ok) {
            ctor.setAccessible(true);
            ctor.newInstance(args);
            return;
         }
      }

      throw new NoSuchMethodException(cls.getName() + " nao tem construtor compativel (IEventBus, ModContainer, Dist, FMLJavaModLoadingContext)");
   }

   static void runRegistration() {
      Registry<?> attachments = NeoForgeRegistries.ATTACHMENT_TYPES;
      postToAll(c -> new net.neoforged.neoforge.registries.NewRegistryEvent(), "criar registros");
      postToAll(c -> new net.neoforged.neoforge.registries.DataPackRegistryEvent.NewRegistry(), "criar registros de datapack");
      postToAll(c -> new net.neoforged.neoforge.registries.ModifyRegistriesEvent(), "modificar registros");

      dev.neobridge.ext.StateCaches.hold();
      try {
         net.neoforged.neoforge.registries.GameData.postRegisterEvents();
      } finally {
         dev.neobridge.ext.StateCaches.release();
      }

      AttachmentBridge.registerAll();
      net.neoforged.neoforge.registries.RegistryBuilder.neobridge$bakeAll();
      net.neoforged.neoforge.registries.DeferredRegister.neobridge$reportMissingRegistries();
      NeoForgeRegistries.neobridge$bakeEntityDataSerializers();
      dev.neobridge.compat.CustomIngredientBridge.registerAll();
   }

   /**
    * A ordem do NeoForge (GameData.getRegistrationOrder): atributos, componentes de dados e particulas
    * primeiro, depois os registos do jogo pela ordem em que foram criados, e os outros pelo nome. Os mods contam com
    * ela: o More Armor+ (MCreator) guarda o material no RegisterEvent dos materiais e usa-o ao criar os itens. Pela ordem
    * do vanilla os itens vinham antes, as armaduras ficavam com material null e vesti-las crashava o jogo.
    */
   public static List<Registry<?>> registrationOrder() {
      // um registro pode aparecer duas vezes (ex.: o Create regista-o a mao alem do RegistryBuilder); dois
      // RegisterEvent registariam tudo de novo
      Set<Registry<?>> seen = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
      List<Registry<?>> order = new ArrayList<>();
      for (Registry<?> first : List.of(BuiltInRegistries.ATTRIBUTE, BuiltInRegistries.DATA_COMPONENT_TYPE, BuiltInRegistries.PARTICLE_TYPE)) {
         if (seen.add(first)) {
            order.add(first);
         }
      }

      List<Registry<?>> others = new ArrayList<>();
      for (Registry<?> registry : BuiltInRegistries.REGISTRY) {
         if (net.minecraft.resources.ResourceLocation.DEFAULT_NAMESPACE.equals(registry.key().location().getNamespace())) {
            if (seen.add(registry)) {
               order.add(registry);
            }
         } else {
            others.add(registry);
         }
      }

      others.addAll(ExtraRegistries.all());
      others.sort(java.util.Comparator.comparing((Registry<?> r) -> r.key().location().getNamespace()).thenComparing(r -> r.key().location().getPath()));
      for (Registry<?> registry : others) {
         if (seen.add(registry)) {
            order.add(registry);
         }
      }

      return order;
   }

   /** Le os configs de servidor de dentro do mundo que esta a abrir. Se o mundo ainda nao tiver o ficheiro, vai
    * busca-lo a defaultconfigs/, que e por onde um modpack entrega as afinacoes dele. */
   public static void loadServerConfigs(net.minecraft.server.MinecraftServer server) {
      java.nio.file.Path dir = server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve("serverconfig");
      java.nio.file.Path padroes = net.fabricmc.loader.api.FabricLoader.getInstance()
         .getGameDir()
         .resolve(net.neoforged.fml.loading.FMLConfig.defaultConfigPath());

      for (NeoModManager.Entry e : configOwners()) {
         if (!e.failed) {
            for (ModConfig config : e.container.neobridge$configs()) {
               if (config.getType() == ModConfig.Type.SERVER) {
                  try {
                     java.nio.file.Path file = dir.resolve(config.getFileName());
                     if (!java.nio.file.Files.exists(file)) {
                        java.nio.file.Path padrao = padroes.resolve(config.getFileName());
                        java.nio.file.Files.createDirectories(dir);
                        if (!java.nio.file.Files.exists(padrao)) {
                           // o NeoBridge tambem cria estas em config/: um mundo novo comeca com o que la estiver
                           padrao = net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve(config.getFileName());
                        }

                        if (java.nio.file.Files.exists(padrao)) {
                           java.nio.file.Files.copy(padrao, file);
                        }
                     }

                     config.neobridge$load(file);
                     config.neobridge$open(true);

                     post(e, new ModConfigEvent.Loading(config), "carregar config do mundo");
                  } catch (Exception var9) {
                     NeoBridge.LOG.error("Falha ao ler o config de servidor {} de {}", new Object[]{config.getFileName(), e.container.getModId(), var9});
                  }
               }
            }
         }
      }
   }

   /** Config de servidor recebida ao entrar: vale enquanto durar a ligacao. */
   public static void acceptSyncedConfig(String fileName, byte[] contents) {
      for (NeoModManager.Entry e : configOwners()) {
         if (!e.failed) {
            for (ModConfig config : e.container.neobridge$configs()) {
               if (config.getType() == ModConfig.Type.SERVER && config.getFileName().equals(fileName)) {
                  config.neobridge$loadSynced(contents);
                  config.neobridge$open(true);
                  post(e, new ModConfigEvent.Loading(config), "carregar config do servidor");
               }
            }
         }
      }
   }

   /** Saiu de um servidor: os valores dele nao podem ficar para o mundo seguinte. */
   public static void dropSyncedConfigs() {
      resetWorldRestartValues();
      for (NeoModManager.Entry e : configOwners()) {
         if (!e.failed) {
            for (ModConfig config : e.container.neobridge$configs()) {
               if (config.getType() == ModConfig.Type.SERVER) {
                  post(e, new ModConfigEvent.Unloading(config), "fechar config do servidor");
                  config.neobridge$open(false);
                  if (config.neobridge$synced()) {
                     e.container.neobridge$load(config);
                  }
               }
            }
         }
      }
   }

   /** Os valores marcados com worldRestart() so mudam quando se sai do mundo. */
   private static void resetWorldRestartValues() {
      for (ModConfig config : net.neoforged.fml.config.ModConfigs.getFileMap().values()) {
         if (config.getSpec() instanceof net.neoforged.neoforge.common.ModConfigSpec spec) {
            spec.resetCaches(net.neoforged.neoforge.common.ModConfigSpec.RestartType.WORLD);
         }
      }
   }

   public static void postConfig(ModConfig config, Event event) {
      for (NeoModManager.Entry e : configOwners()) {
         if (!e.failed && e.container.neobridge$configs().contains(config)) {
            post(e, event, "recarregar config");
         }
      }
   }

   /** Cliente ligado a um servidor que nao mandou configs: ficam os valores do ficheiro local. */
   public static void useLocalServerConfigs() {
      for (NeoModManager.Entry e : configOwners()) {
         if (!e.failed) {
            for (ModConfig config : e.container.neobridge$configs()) {
               if (config.getType() == ModConfig.Type.SERVER && !config.neobridge$synced()) {
                  config.neobridge$open(true);
                  post(e, new ModConfigEvent.Loading(config), "carregar config do servidor");
               }
            }
         }
      }
   }

   public static void unloadServerConfigs() {
      resetWorldRestartValues();
      for (NeoModManager.Entry e : configOwners()) {
         if (!e.failed) {
            for (ModConfig config : e.container.neobridge$configs()) {
               if (config.getType() == ModConfig.Type.SERVER) {
                  post(e, new ModConfigEvent.Unloading(config), "fechar config do mundo");
                  config.neobridge$open(false);
                  dev.neobridge.config.ConfigWatcher.forget(config);
               }
            }
         }
      }
   }

   static void loadConfigs() {
      for (NeoModManager.Entry e : configOwners()) {
         if (!e.failed) {
            for (ModConfig config : e.container.neobridge$configs()) {
               if (config.getType() == ModConfig.Type.CLIENT && !net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) {
                  continue;
               }

               if (config.getType() != ModConfig.Type.STARTUP) {
                  e.container.neobridge$load(config);
               }

               // a de servidor so conta como carregada quando ha mundo (loadServerConfigs) ou ligacao a um servidor
               if (config.getType() != ModConfig.Type.SERVER) {
                  post(e, new ModConfigEvent.Loading(config), "carregar config");
               }
            }
         }
      }
   }

   /** O ultimo passo da carga no NeoForge: ha mods (XaeroLib) que so fecham a lista de pacotes no setup do cliente ou do servidor. */
   public static void registerPayloads() {
      postToAll(c -> new net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent(), "registrar pacotes de rede");
   }

   public static void postToAll(Function<ModContainer, ? extends Event> factory, String stage) {
      List<DeferredWork> previous = deferred;
      List<DeferredWork> work = deferred = new ArrayList<>();
      try {
         for (NeoModManager.Entry e : ENTRIES) {
            if (!e.failed) {
               post(e, factory.apply(e.container), stage);
            }
         }
      } finally {
         deferred = previous;
      }

      for (DeferredWork w : work) {
         if (!w.entry.failed) {
            run(w.entry, w.task, stage + " (enqueueWork)");
         }
      }
   }

   private record DeferredWork(NeoModManager.Entry entry, Runnable task) {
   }

   /** O enqueueWork do evento que esta a passar pelos mods, ou null se nao houver nenhum. So a thread do arranque lhe mexe. */
   private static List<DeferredWork> deferred;

   /** Guarda trabalho para quando o evento em curso acabar de passar por todos os mods. False: nao ha nenhum, corre-se ja. */
   public static boolean defer(ModContainer container, Runnable task) {
      if (deferred != null) {
         for (NeoModManager.Entry e : ENTRIES) {
            if (e.container == container) {
               deferred.add(new DeferredWork(e, task));
               return true;
            }
         }
      }

      return false;
   }

   private static NeoModManager.Entry neoForge;

   /** Os mods e o proprio NeoForge, que tem as suas configs (neoforge-server.toml e as outras). */
   private static List<NeoModManager.Entry> configOwners() {
      if (neoForge == null) {
         ModContainer container = ModList.get().getModContainerById("neoforge").orElseThrow();
         container.addConfig(new ModConfig(ModConfig.Type.CLIENT, NeoForgeConfig.clientSpec, container));
         container.addConfig(new ModConfig(ModConfig.Type.SERVER, NeoForgeConfig.serverSpec, container));
         container.addConfig(new ModConfig(ModConfig.Type.COMMON, NeoForgeConfig.commonSpec, container));
         neoForge = new NeoModManager.Entry(new ScannedJar.ModInfo("neoforge", "", "NeoForge", ""), null, container);
      }

      List<NeoModManager.Entry> owners = new ArrayList<>(ENTRIES);
      owners.add(neoForge);
      return owners;
   }

   private static void post(NeoModManager.Entry e, Event event, String stage) {
      if (e == neoForge) {
         return;
      }

      run(e, () -> e.container.getEventBus().post(event), stage);
   }

   private static void run(NeoModManager.Entry e, Runnable task, String stage) {
      ModLoadingContext context = ModLoadingContext.get();
      ModContainer previous = context.neobridge$active();
      context.setActiveContainer(e.container);

      try {
         task.run();
      } catch (Throwable var9) {
         fail(e, stage, var9);
      } finally {
         context.setActiveContainer(previous);
      }
   }

   private static void fail(NeoModManager.Entry e, String stage, Throwable t) {
      e.failed = true;
      DISABLED.add(e.info.modId());
      // os @SubscribeEvent deste mod tem de sair do bus: senao continuavam a correr a cada evento e a rebentar
      if (net.neoforged.neoforge.common.NeoForge.EVENT_BUS instanceof dev.neobridge.event.BridgeEventBus bus) {
         int tirados = bus.neobridge$unregisterMod(e.info.modId());
         if (tirados > 0) {
            NeoBridge.LOG.warn("Tirei {} listener(s) do mod {}, que foi desativado", tirados, e.info.modId());
         }
      }
      Throwable root = t;

      while (root.getCause() != null) {
         root = root.getCause();
      }

      boolean missingClass = root instanceof NoClassDefFoundError || root instanceof ClassNotFoundException;
      // nomes Mojang (net.minecraft.client.gui.screens.Screen) em vez de net.minecraft.class_437
      String what = dev.neobridge.loader.RuntimeNames.readable(String.valueOf(root.getMessage()).replace('/', '.'));
      boolean clientOnly = missingClass && FMLEnvironment.dist == Dist.DEDICATED_SERVER && (what.startsWith("net.minecraft.") || what.startsWith("com.mojang.blaze3d."));
      if (!clientOnly && !e.missingDeps.isEmpty()) {
         // o mod declarou as dependencias: e quase sempre isso
         e.problem = "precisa de " + String.join(", ", e.missingDeps) + (e.missingDeps.size() > 1 ? ", que nao estao instalados" : ", que nao esta instalado");
         NeoBridge.LOG.error(
            "Mod {} falhou ao {}: precisa de {}, que nao esta instalado ({}). Poe-no na pasta mods (versao Fabric ou NeoForge). O mod foi desativado.",
            new Object[]{e.info.modId(), stage, String.join(", ", e.missingDeps), missingClass ? "falta a classe " + what : root.toString()}
         );
         return;
      }

      String earlier = MISSING_CLASS.get(e.info.modId());
      if (!missingClass && earlier != null) {
         // o erro de agora e consequencia: o que falta e a classe que ja tinha desligado parte do mod
         e.problem = "falta " + earlier + ", de outro mod que nao esta instalado";
         NeoBridge.LOG.error(
            "Mod {} falhou ao {}: precisa de {}, de outro mod que nao esta instalado (sem ela parte do mod nao se registou: {}). Falta uma dependencia. O mod foi desativado.",
            new Object[]{e.info.modId(), stage, earlier, dev.neobridge.loader.RuntimeNames.readable(root.toString())}
         );
         return;
      }

      if (!missingClass && !(root instanceof NoSuchMethodError) && !(root instanceof NoSuchFieldError)) {
         e.problem = "falhou ao " + stage + ": " + dev.neobridge.loader.RuntimeNames.readable(root.toString());
         NeoBridge.LOG.error("Mod {} falhou ao {}. O mod foi desativado.", new Object[]{e.info.modId(), stage, t});
         return;
      }

      if (clientOnly) {
         // a classe so existe no cliente: e um mod so de cliente (ex.: Controlify), nao faz falta no servidor
         e.problem = "mod so de cliente (usa " + what + ")";
         NeoBridge.LOG.warn("Mod {} usa classes que so existem no cliente ({}): parece um mod so de cliente e foi desativado neste servidor.", e.info.modId(), what);
      } else if (missingClass && !what.startsWith("net.neoforged.")) {
         e.problem = "falta " + what + ", de outro mod que nao esta instalado";
         NeoBridge.LOG.error(
            "Mod {} falhou ao {}: precisa de uma classe de outro mod que nao esta instalado ({}). Falta uma dependencia. O mod foi desativado.",
            new Object[]{e.info.modId(), stage, what}
         );
      } else {
         e.problem = "usa uma API do NeoForge que o NeoBridge nao emula (" + what + ")";
         NeoBridge.LOG.error(
            "Mod {} falhou ao {}: usa uma API do NeoForge que o NeoBridge nao emula ({}). O mod foi desativado.", new Object[]{e.info.modId(), stage, what}
         );
      }
   }

   /** Estado de um mod NeoForge (para o /neobridge mods). */
   public record ModStatus(String modId, String version, String displayName, boolean failed, String problem, List<String> missingDeps) {
   }

   /** Para o Mod Menu: o estado, o jar traduzido e o container de cada mod (null nos que ficaram de fora no arranque). */
   public record ModView(ModStatus status, String description, dev.neobridge.loader.LoadedJar jar, ModContainer container) {
   }

   public static List<NeoModManager.ModView> views() {
      List<NeoModManager.ModView> list = new ArrayList<>();
      for (NeoModManager.Entry e : ENTRIES) {
         list.add(
            new NeoModManager.ModView(
               new NeoModManager.ModStatus(e.info.modId(), e.info.version(), e.info.displayName(), e.failed, e.problem, e.missingDeps),
               e.info.description(),
               e.jar,
               e.container
            )
         );
      }

      for (dev.neobridge.loader.NeoBridgeLoader.LeftOut l : dev.neobridge.loader.NeoBridgeLoader.leftOut()) {
         list.add(new NeoModManager.ModView(new NeoModManager.ModStatus(l.modId(), l.version(), l.displayName(), true, l.reason(), List.of()), "", null, null));
      }

      return list;
   }

   /** Mods que arrancaram e depois foram desativados: os blocos e itens deles ficam registados, mas sem dados nem modelos. */
   public static List<NeoModManager.ModStatus> disabled() {
      List<NeoModManager.ModStatus> list = new ArrayList<>();
      for (NeoModManager.Entry e : ENTRIES) {
         if (e.failed) {
            list.add(new NeoModManager.ModStatus(e.info.modId(), e.info.version(), e.info.displayName(), true, e.problem, e.missingDeps));
         }
      }

      return list;
   }

   public static List<NeoModManager.ModStatus> status() {
      List<NeoModManager.ModStatus> list = new ArrayList<>();
      for (NeoModManager.Entry e : ENTRIES) {
         list.add(new NeoModManager.ModStatus(e.info.modId(), e.info.version(), e.info.displayName(), e.failed, e.problem, e.missingDeps));
      }

      for (dev.neobridge.loader.NeoBridgeLoader.LeftOut l : dev.neobridge.loader.NeoBridgeLoader.leftOut()) {
         list.add(new NeoModManager.ModStatus(l.modId(), l.version(), l.displayName(), true, l.reason(), List.of()));
      }

      return list;
   }

   /**
    * Mod NeoForge de onde veio uma classe, pelo jar traduzido que a carregou; para bibliotecas embutidas (ex.:
    * Registrate) o nome do ficheiro. Null para classes do jogo, do Fabric ou do proprio NeoBridge.
    */
   public static String modIdOf(Class<?> cls) {
      if (cls == null) {
         return null;
      }

      try {
         java.security.CodeSource source = cls.getProtectionDomain().getCodeSource();
         if (source == null || source.getLocation() == null) {
            return null;
         }

         // os jars traduzidos tem nomes unicos (nome-hash.jar): basta comparar o nome
         String file = java.nio.file.Path.of(source.getLocation().toURI()).getFileName().toString();
         for (LoadedJar jar : NeoBridge.jars()) {
            if (jar.runtimeJar().getFileName().toString().equals(file)) {
               return jar.scanned().mods().isEmpty()
                  ? jar.scanned().source().getFileName().toString().replaceAll("\\.jar$", "")
                  : jar.scanned().mods().get(0).modId();
            }
         }
      } catch (java.net.URISyntaxException | RuntimeException | LinkageError e) {
         // CodeSource ilegivel: fica por saber
      }

      return null;
   }

   /** Dependencias obrigatorias do neoforge.mods.toml que nao estao instaladas (ex.: Draconic sem BrandonsCore). */
   private static List<String> missingDependencies(NeoModManager.Entry e) {
      Map<String, Object> toml;
      try (java.util.jar.JarFile jar = new java.util.jar.JarFile(e.jar.scanned().source().toFile())) {
         java.util.zip.ZipEntry entry = jar.getEntry(dev.neobridge.loader.NeoModScanner.MODS_TOML);
         if (entry == null) {
            return List.of();
         }

         try (java.io.InputStream in = jar.getInputStream(entry)) {
            toml = dev.neobridge.loader.Toml.parse(new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8));
         }
      } catch (java.io.IOException | RuntimeException ex) {
         return List.of();
      }

      if (!(dev.neobridge.loader.Toml.get(toml, "dependencies") instanceof Map<?, ?> all) || !(all.get(e.info.modId()) instanceof List<?> deps)) {
         return List.of();
      }

      List<String> missing = new ArrayList<>();
      for (Object o : deps) {
         if (!(o instanceof Map<?, ?> dep) || dep.get("modId") == null) {
            continue;
         }

         String id = String.valueOf(dep.get("modId"));
         // NeoForge 1.21: type = "required"/"optional"/...; versoes antigas: mandatory = true
         String type = dep.containsKey("type") ? String.valueOf(dep.get("type")) : (Boolean.TRUE.equals(dep.get("mandatory")) ? "required" : "optional");
         String side = dep.containsKey("side") ? String.valueOf(dep.get("side")).toUpperCase(java.util.Locale.ROOT) : "BOTH";
         boolean otherSide = side.equals("CLIENT") && FMLEnvironment.dist != Dist.CLIENT || side.equals("SERVER") && FMLEnvironment.dist == Dist.CLIENT;
         if (!"required".equalsIgnoreCase(type) || otherSide || isInstalled(id)) {
            continue;
         }

         Object range = dep.get("versionRange");
         missing.add(range == null ? id : id + " " + range);
      }

      return missing;
   }

   private static boolean isInstalled(String modId) {
      switch (modId) {
         case "minecraft", "neoforge", "forge", "fml", "javafml", "java":
            return true;
         default:
            for (NeoModManager.Entry other : ENTRIES) {
               if (other.info.modId().equals(modId)) {
                  return true;
               }
            }

            return net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded(modId) || dev.neobridge.loader.NeoBridgeLoader.isForgifiedFabricApi(modId);
      }
   }

   static final class Entry {
      final ScannedJar.ModInfo info;
      final LoadedJar jar;
      final ModContainer container;
      boolean failed;
      String problem;
      List<String> missingDeps = List.of();

      Entry(ScannedJar.ModInfo info, LoadedJar jar, ModContainer container) {
         this.info = info;
         this.jar = jar;
         this.container = container;
      }
   }
}
