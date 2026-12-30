package dev.neobridge.loader;

import dev.neobridge.NeoBridge;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.stream.Stream;
import java.util.zip.ZipFile;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.impl.launch.FabricLauncherBase;
import net.fabricmc.mappingio.tree.MemoryMappingTree;
import org.spongepowered.asm.mixin.FabricUtil;
import org.spongepowered.asm.mixin.Mixins;

public final class NeoBridgeLoader {
   private static final String PIPELINE_VERSION = "2";
   private static final Set<Path> LIBRARIES = new HashSet<>();
   private static final Map<Path, Path> PARENTS = new HashMap<>();

   private NeoBridgeLoader() {
   }

   public static void discoverAndPrepare() throws IOException {
      FabricLoader fabric = FabricLoader.getInstance();
      Path modsDir = fabric.getGameDir().resolve("neoforge-mods");
      Files.createDirectories(modsDir);
      // pasta propria para mods Forge: o sortFolders poe cada jar na sua, o ForgeJars.convert decide pelo conteudo
      Path forgeDir = fabric.getGameDir().resolve("forge-mods");
      Files.createDirectories(forgeDir);
      ForgeJars.sortFolders(modsDir, forgeDir);
      List<Path> inFabricFolder = neoForgeJarsIn(fabric.getGameDir().resolve("mods"));
      String runtimeNs = fabric.getMappingResolver().getCurrentRuntimeNamespace();
      boolean remap = !"named".equals(runtimeNs);
      Path cacheDir = fabric.getGameDir().resolve(".neobridge");
      Path modCache = cacheDir.resolve("mods");
      Files.createDirectories(modCache);
      JarPatcher.stripClientOnly = fabric.getEnvironmentType() == net.fabricmc.api.EnvType.SERVER;
      String salt = runtimeNs
         + ":"
         + fabric.getEnvironmentType()
         + ":"
         + fabric.getModContainer("neobridge").map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("?")
         + ":"
         + patcherFingerprint(fabric)
         // jars traduzidos com as classes NeoForge relocadas sao outro formato: nao se reaproveitam os antigos
         + (Relocation.ACTIVE ? ":nf2" : "");
      boolean trustScanCache = !fabric.isDevelopmentEnvironment();
      List<ScannedJar> scanned = new ArrayList<>();
      Map<ScannedJar, Path> outputs = new LinkedHashMap<>();
      Map<ScannedJar, Set<String>> missingByJar = new LinkedHashMap<>();
      Map<ScannedJar, Path> pending = new LinkedHashMap<>();
      Deque<Path> queue = new ArrayDeque<>();

      for (Path dir : List.of(modsDir, forgeDir)) {
         try (Stream<Path> files = Files.list(dir)) {
            files.filter(NeoBridgeLoader::isModFile).sorted().forEach(queue::add);
         }
      }

      // depois dos de neoforge-mods: se o mesmo mod estiver nas duas pastas, fica o de neoforge-mods
      queue.addAll(inFabricFolder);

      Set<String> seenNested = new HashSet<>();
      Map<String, Path> neoIds = new HashMap<>();
      List<Path> forgeConverted = new ArrayList<>();

      while (!queue.isEmpty()) {
         Path file = queue.poll();
         // mods Forge: ficam com os nomes do NeoForge e seguem dai em diante o mesmo caminho dos mods NeoForge
         Path forge = ForgeJars.convert(file, cacheDir);
         if (forge != file) {
            forgeConverted.add(forge);
            if (PARENTS.containsKey(file)) {
               PARENTS.put(forge, PARENTS.get(file));
            }

            file = forge;
         }

         try {
            String base = file.getFileName().toString().replaceAll("\\.jar$", "");
            Path out = modCache.resolve(base + "-" + hash(file, salt) + ".jar");
            Path meta = out.resolveSibling(out.getFileName() + ".json");
            ScanCache.Cached cached = trustScanCache && Files.exists(out) ? ScanCache.read(meta, file) : null;
            ScannedJar jar;
            Set<String> missing;
            if (cached != null) {
               jar = cached.scanned();
               missing = cached.missingApis();
            } else if (isLibrary(file)) {
               jar = new ScannedJar(file, List.of(), List.of(), List.of(), List.of(), false, false, false);
               // bibliotecas embutidas (ex.: Registrate) tambem usam APIs NeoForge e precisam de stubs
               missing = JarPatcher.findMissingApis(file, name -> Relocation.exists(NeoBridgeLoader.class.getClassLoader(), name));
               if (!Files.exists(out)) {
                  pending.put(jar, out);
               }
            } else {
               if (JarInJar.isFmlLibrary(file)) {
                  // uma biblioteca solta na pasta dos mods; o que interessa pode vir dentro (o Kotlin for Forge)
                  LIBRARIES.add(file);
                  queue.addFirst(file);
                  queueNested(file, cacheDir.resolve("jarjar").resolve(base), queue, seenNested);
                  continue;
               }

               ForeignJars.Verdict otherVersion = ForeignJars.otherMinecraft(file);
               if (otherVersion != null) {
                  leaveOut(file, otherVersion, fabric, neoIds);
                  continue;
               }

               jar = NeoModScanner.scan(file);
               if (jar == null) {
                  ForeignJars.Verdict foreign = ForeignJars.classify(file);
                  if (foreign != null) {
                     leaveOut(file, foreign, fabric, neoIds);
                  } else {
                     NeoBridge.LOG.warn("{} nao e um mod NeoForge (ou ja e um mod Fabric), ignorando", file.getFileName());
                  }

                  continue;
               }

               missing = JarPatcher.findMissingApis(file, name -> Relocation.exists(NeoBridgeLoader.class.getClassLoader(), name));
               if (!Files.exists(out)) {
                  pending.put(jar, out);
               } else {
                  ScanCache.write(meta, jar, missing);
               }
            }

            if (isDuplicate(jar, file, fabric, neoIds) || conflictsWithFabric(jar, file, fabric) || clientOnly(jar, file, fabric)) {
               pending.remove(jar);
               continue;
            }

            scanned.add(jar);
            outputs.put(jar, out);
            missingByJar.put(jar, missing);
            if (jar.hasJarInJar()) {
               queueNested(file, cacheDir.resolve("jarjar").resolve(base), queue, seenNested);
            }
         } catch (Exception var24) {
            NeoBridge.LOG.error("Falha ao ler {}", file.getFileName(), var24);
         }
      }

      // Os mods ja em cache foram remapeados sem os de agora no classpath: classes de um mod que estendem as de outro (o
      // Draconic estende o Brandon's Core e o CodeChickenLib) ficavam com sobreposicoes do jogo por traduzir. Se algum
      // mod mudou, traduzem-se todos juntos.
      if (!pending.isEmpty()) {
         for (ScannedJar jar : scanned) {
            pending.putIfAbsent(jar, outputs.get(jar));
         }
      }

      pruneCache(modCache, outputs.values());
      ForgeJars.prune(cacheDir, forgeConverted);
      if (scanned.isEmpty()) {
         NeoBridge.LOG.info("Nenhum mod NeoForge em {} nem em mods/", modsDir);
      } else {
         if (!pending.isEmpty()) {
            transform(pending, remap, cacheDir, fabric);

            for (Entry<ScannedJar, Path> e : pending.entrySet()) {
               Path outx = e.getValue();
               ScanCache.write(outx.resolveSibling(outx.getFileName() + ".json"), e.getKey(), missingByJar.get(e.getKey()));
            }
         }

         applyAccessTransformers(scanned, remap, runtimeNs, cacheDir, fabric);
         Set<String> allMissing = new java.util.TreeSet<>();
         missingByJar.values().forEach(allMissing::addAll);
         Path stubJar = cacheDir.resolve("neobridge-event-stubs.jar");
         Set<String> stubbed = Set.of();

         try {
            stubbed = EventStubs.generate(allMissing, stubJar, NeoBridgeLoader.class.getClassLoader(), outputs.values());
            if (!stubbed.isEmpty()) {
               FabricLauncherBase.getLauncher().addToClassPath(stubJar, new String[0]);
               NeoBridge.LOG.info("{} classe(s) NeoForge sem emulacao receberam classes vazias para os mods carregarem", stubbed.size());
            }
         } catch (IOException var25) {
            NeoBridge.LOG.error("Falha ao gerar stubs de eventos", var25);
         }

         if (fabric.getEnvironmentType() == net.fabricmc.api.EnvType.SERVER) {
            Path clientStubs = cacheDir.resolve("neobridge-client-interfaces.jar");
            try {
               Set<String> itfs = EventStubs.generateClientInterfaces(clientStubs, NeoBridgeLoader.class.getClassLoader(), outputs.values());
               if (!itfs.isEmpty()) {
                  FabricLauncherBase.getLauncher().addToClassPath(clientStubs, new String[0]);
                  NeoBridge.LOG.info("{} interface(s) so-cliente receberam versoes vazias no servidor dedicado", itfs.size());
               }
            } catch (IOException e) {
               NeoBridge.LOG.error("Falha ao gerar interfaces de cliente", e);
            }
         }

         for (ScannedJar jarx : scanned) {
            Set<String> missingx = new java.util.TreeSet<>(missingByJar.get(jarx));
            Set<String> stubbedx = new java.util.TreeSet<>(missingx);
            missingx.removeAll(stubbed);
            stubbedx.retainAll(stubbed);
            report(jarx, missingx, stubbedx);
            Path runtimeJar = outputs.get(jarx);
            FabricLauncherBase.getLauncher().addToClassPath(runtimeJar, new String[0]);
            NeoBridge.addJar(new LoadedJar(jarx, runtimeJar, missingx));
         }

         // so depois de todos conhecidos: o plugin de mixins de um mod pode logo perguntar pela lista de mods
         for (ScannedJar jarx : scanned) {
            for (String mixinConfig : jarx.mixinConfigs()) {
               try {
                  Mixins.addConfiguration(mixinConfig);
                  decorate(mixinConfig, jarx);
                  NeoBridge.LOG.info("Mixin config registrada: {}", mixinConfig);
               } catch (Throwable var22) {
                  NeoBridge.LOG.error("Falha ao registrar mixin config {}", mixinConfig, var22);
               }
            }
         }
      }
   }

   /** O nivel do Mixin que o NeoForge do 1.21.4 traz (0.15.2). Sem isto o Fabric usa o mais recente, que para o jogo por coisas que la sao avisos. */
   private static void decorate(String mixinConfig, ScannedJar jar) {
      for (org.spongepowered.asm.mixin.transformer.Config config : Mixins.getConfigs()) {
         if (config.getName().equals(mixinConfig) && !config.getConfig().hasDecoration(FabricUtil.KEY_COMPATIBILITY)) {
            config.getConfig().decorate(FabricUtil.KEY_COMPATIBILITY, FabricUtil.COMPATIBILITY_0_14_0);
            if (!jar.mods().isEmpty()) {
               config.getConfig().decorate(FabricUtil.KEY_MOD_ID, jar.mods().getFirst().modId());
            }
         }
      }
   }

   private static void transform(Map<ScannedJar, Path> pending, boolean remap, Path cacheDir, FabricLoader fabric) throws IOException {
      Path work = Files.createTempDirectory("neobridge");

      try {
         transform(pending, remap, cacheDir, fabric, work);
      } finally {
         deleteRecursively(work);
      }
   }

   private static void applyAccessTransformers(List<ScannedJar> scanned, boolean remap, String runtimeNs, Path cacheDir, FabricLoader fabric) {
      java.util.function.Supplier<net.fabricmc.mappingio.tree.MappingTree> mappings = com.google.common.base.Suppliers.memoize(() -> {
         try {
            return remap ? Mappings.load(cacheDir, fabric.getModContainer("minecraft").orElseThrow().getMetadata().getVersion().getFriendlyString()) : null;
         } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
         }
      });
      for (ScannedJar jar : scanned) {
         try (ZipFile zip = new ZipFile(jar.source().toFile())) {
            java.util.zip.ZipEntry toml = zip.getEntry(NeoModScanner.MODS_TOML);
            if (toml != null) {
               EnumExtender.read(zip, Toml.tables(Toml.parse(new String(zip.getInputStream(toml).readAllBytes(), java.nio.charset.StandardCharsets.UTF_8)), "mods"), mappings, runtimeNs);
            }
         } catch (Exception | LinkageError e) {
            NeoBridge.LOG.error("  [{}] falha ao ler as constantes para enums do jogo", jar.source().getFileName(), e);
         }

         if (jar.hasAccessTransformer() && !jar.mods().isEmpty()) {
            String ids = String.join(", ", jar.mods().stream().map(ScannedJar.ModInfo::modId).toList());

            try (ZipFile zip = new ZipFile(jar.source().toFile())) {
               List<String> lines = AccessTransformerBridge.read(zip);
               if (!lines.isEmpty()) {
                  AccessTransformerBridge.apply(ids, lines, mappings.get(), runtimeNs);
               }
            } catch (Exception | LinkageError e) {
               // so os AT deste mod ficam sem efeito; os outros mods NeoForge continuam
               NeoBridge.LOG.error("  [{}] falha ao traduzir Access Transformers", ids, e);
            }
         }
      }
   }

   private static boolean isLibrary(Path file) {
      return LIBRARIES.contains(file);
   }

   /** O jar que traz este dentro, ou null se estava solto numa pasta. */
   public static Path parentOf(Path file) {
      return PARENTS.get(file);
   }

   private static void queueNested(Path parent, Path outDir, Deque<Path> queue, Set<String> seen) throws IOException {
      for (Path nested : JarInJar.extract(parent, outDir)) {
         String name = nested.getFileName().toString();
         if (seen.add(name)) {
            PARENTS.put(nested, parent);
            switch (JarInJar.kind(nested)) {
               case FABRIC_MOD:
                  NeoBridge.LOG.info("  [{}] jar embutido {} e um mod Fabric; ignorado", parent.getFileName(), name);
                  break;
               case NEOFORGE_MOD:
                  NeoBridge.LOG.info("  [{}] mod NeoForge embutido: {}", parent.getFileName(), name);
                  queue.add(nested);
                  break;
               case LIBRARY:
                  String probe = JarInJar.firstClass(nested);
                  if (probe != null && NeoBridgeLoader.class.getClassLoader().getResource(probe) != null) {
                     NeoBridge.LOG.info("  [{}] biblioteca embutida {} ja existe no jogo; usando a existente", parent.getFileName(), name);
                  } else {
                     NeoBridge.LOG.info("  [{}] biblioteca embutida: {}", parent.getFileName(), name);
                     LIBRARIES.add(nested);
                     queue.add(nested);
                  }
            }
         }
      }
   }

   /** A Forgified Fabric API (Sinytra), que ha mods NeoForge que trazem dentro: sao as mesmas classes net.fabricmc da API que ja ca esta. */
   public static boolean isForgifiedFabricApi(String modId) {
      return modId.startsWith("fabric_") && FabricLoader.getInstance().isModLoaded(modId.replace('_', '-'));
   }

   /**
    * O mesmo mod duas vezes registaria tudo duas vezes (o jogo para com "chave duplicada"). Se ja existe a versao Fabric
    * (pasta mods), fica essa, que e nativa; se o mesmo mod NeoForge aparece em dois ficheiros, carrega-se o primeiro.
    */
   private static boolean isDuplicate(ScannedJar jar, Path file, FabricLoader fabric, Map<String, Path> neoIds) {
      for (ScannedJar.ModInfo info : jar.mods()) {
         if (isForgifiedFabricApi(info.modId())) {
            NeoBridge.LOG.info("{}: e uma peca da Fabric API convertida para NeoForge; fica a verdadeira", file.getFileName());
            return true;
         }

         if (fabric.isModLoaded(info.modId())) {
            String fabricVersion = fabric.getModContainer(info.modId()).map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("?");
            NeoBridge.LOG.warn(
               "{}: o mod {} ja esta instalado na versao Fabric ({}); a versao NeoForge ({}) fica de fora para nao registar tudo duas vezes",
               file.getFileName(), info.modId(), fabricVersion, info.version()
            );
            LEFT_OUT.add(new LeftOut(info, "fica a versao Fabric (" + fabricVersion + "), que ja esta instalada"));
            return true;
         }

         Path first = neoIds.get(info.modId());
         if (first != null) {
            NeoBridge.LOG.warn("{}: o mod {} ja veio de {}; esta copia fica de fora", file.getFileName(), info.modId(), first.getFileName());
            return true;
         }
      }

      jar.mods().forEach(info -> neoIds.put(info.modId(), file));
      return false;
   }

   /**
    * Mods NeoForge que fecham o jogo ao lado de um certo mod Fabric, por causa do que esse mod Fabric faz (nao do
    * NeoBridge). Ficam de fora com a explicacao, em vez de o jogo nao abrir. Chave: id do mod NeoForge.
    */
   private static final Map<String, Conflict> CONFLICTS = Map.of(
      "controlify",
      new Conflict(
         "powah",
         net.fabricmc.api.EnvType.CLIENT,
         "o Powah cria um ecra de chat enquanto os mods Fabric arrancam, antes de o jogo ter as opcoes, e o Controlify precisa delas (o jogo fechava ao abrir)"
      )
   );

   private record Conflict(String fabricMod, net.fabricmc.api.EnvType env, String reason) {
   }

   /**
    * Mods que ainda nao dao para traduzir. Arrancar so metade e pior do que nao arrancar: o Mekanism ficava desativado
    * com blocos registados e o servidor continuava a mandar os pacotes dele, que expulsavam o jogador ao entrar no mundo.
    */
   private static final Map<String, String> UNSUPPORTED = Map.of();

   private static boolean conflictsWithFabric(ScannedJar jar, Path file, FabricLoader fabric) {
      for (ScannedJar.ModInfo info : jar.mods()) {
         String unsupported = UNSUPPORTED.get(info.modId());
         if (unsupported != null) {
            NeoBridge.LOG.warn("{}: o mod {} fica de fora: {}", file.getFileName(), info.modId(), unsupported);
            LEFT_OUT.add(new LeftOut(info, unsupported));
            return true;
         }

         Conflict c = CONFLICTS.get(info.modId());
         if (c != null && fabric.getEnvironmentType() == c.env() && fabric.isModLoaded(c.fabricMod())) {
            NeoBridge.LOG.warn(
               "{}: o mod {} fica de fora porque nao funciona com o mod Fabric {}: {}. Para usar o {}, tira o {}.",
               file.getFileName(), info.modId(), c.fabricMod(), c.reason(), info.modId(), c.fabricMod()
            );
            LEFT_OUT.add(new LeftOut(info, "nao funciona com o " + c.fabricMod() + " (Fabric): " + c.reason() + ". Para o usar, tira o " + c.fabricMod()));
            return true;
         }
      }

      return false;
   }

   private static boolean clientOnly(ScannedJar jar, Path file, FabricLoader fabric) {
      if (fabric.getEnvironmentType() != net.fabricmc.api.EnvType.SERVER || !ForgeJars.isClientOnly(file)) {
         return false;
      }

      NeoBridge.LOG.info("{} e so para o cliente: no servidor fica de fora", file.getFileName());
      jar.mods().forEach(info -> LEFT_OUT.add(new LeftOut(info, "e so para o cliente")));
      return true;
   }

   /** Mod NeoForge que ficou de fora no arranque (repetido ou incompativel), para o /neobridge mods. */
   public record LeftOut(String modId, String version, String displayName, String reason) {
      LeftOut(ScannedJar.ModInfo info, String reason) {
         this(info.modId(), info.version(), info.displayName(), reason);
      }
   }

   private static final List<LeftOut> LEFT_OUT = new java.util.concurrent.CopyOnWriteArrayList<>();

   public static List<LeftOut> leftOut() {
      return List.copyOf(LEFT_OUT);
   }

   /** Jar que o NeoBridge nao traduz (mod Forge, de outra versao, Fabric na pasta errada...), com a razao. */
   private static void leaveOut(Path file, ForeignJars.Verdict verdict, FabricLoader fabric, Map<String, Path> neoIds) {
      NeoBridge.LOG.warn("{} fica de fora: {}", file.getFileName(), verdict.reason());
      for (ScannedJar.ModInfo info : verdict.mods()) {
         // se a versao Fabric ou a NeoForge certa do mesmo mod ja esta instalada, este jar so sobra: basta o log
         if (!fabric.isModLoaded(info.modId()) && !neoIds.containsKey(info.modId())) {
            LEFT_OUT.add(new LeftOut(info, verdict.reason()));
         }
      }
   }

   /**
    * Mods NeoForge postos na pasta mods/, junto dos mods Fabric: o Fabric Loader nao os carrega (so avisa que nao sao
    * dele) e o NeoBridge trata-os como os de neoforge-mods/. Jars com fabric.mod.json sao multiloader: ficam para o Fabric.
    */
   /** Jars e, para os explicar, os .litemod do LiteLoader (zips com outro nome). */
   static boolean isModFile(Path file) {
      String name = file.getFileName().toString();
      return name.endsWith(".jar") || name.endsWith(".litemod");
   }

   private static List<Path> neoForgeJarsIn(Path fabricMods) {
      List<Path> found = new ArrayList<>();
      List<String> neoForge = new ArrayList<>();
      if (Files.isDirectory(fabricMods)) {
         try (Stream<Path> files = Files.list(fabricMods)) {
            for (Path file : files.filter(NeoBridgeLoader::isModFile).sorted().toList()) {
               try (ZipFile zip = new ZipFile(file.toFile())) {
                  if (zip.getEntry("fabric.mod.json") == null) {
                     if (zip.getEntry("META-INF/neoforge.mods.toml") != null) {
                        found.add(file);
                        neoForge.add(file.getFileName().toString());
                     } else if (ForeignJars.looksForeign(zip)) {
                        // Forge, Quilt, LiteLoader, java agents...: o NeoBridge nao os traduz, mas diz no /neobridge mods
                        // e no Mod Menu porque ficam de fora (o Fabric ignora-os sem dizer nada)
                        found.add(file);
                     }
                  }
               } catch (IOException var10) {
               }
            }
         } catch (IOException var12) {
            NeoBridge.LOG.debug("Nao foi possivel listar {}", fabricMods, var12);
         }
      }

      if (!neoForge.isEmpty()) {
         NeoBridge.LOG.info(
            "{} mod(s) NeoForge na pasta mods/ (o Fabric Loader avisa que nao sao dele; o NeoBridge carrega-os): {}", neoForge.size(), neoForge
         );
      }

      return found;
   }

   private static void pruneCache(Path modCache, Collection<Path> inUse) {
      Set<Path> keep = new HashSet<>();

      for (Path p : inUse) {
         keep.add(p);
         keep.add(p.resolveSibling(p.getFileName() + ".json"));
      }

      try (Stream<Path> files = Files.list(modCache)) {
         for (Path p : files.toList()) {
            if (!keep.contains(p)) {
               Files.deleteIfExists(p);
            }
         }
      } catch (IOException var8) {
         NeoBridge.LOG.debug("Nao foi possivel limpar o cache {}", modCache, var8);
      }
   }

   private static void deleteRecursively(Path dir) {
      try (Stream<Path> paths = Files.walk(dir)) {
         for (Path p : paths.sorted(Comparator.reverseOrder()).toList()) {
            Files.deleteIfExists(p);
         }
      } catch (IOException var6) {
         NeoBridge.LOG.debug("Nao foi possivel apagar {}", dir, var6);
      }
   }

   /**
    * Transforma os jars em paralelo. Todo o estado por jar do JarPatcher, do ApiIndex e do MixinTargets ja e ThreadLocal
    * ou ConcurrentHashMap, por isso cada jar pode ir na sua thread. Travado nas 4: cada jar em curso tem as classes dele
    * em memoria ao mesmo tempo, e um modpack grande traz dezenas.
    */
   private static void patchAll(Map<ScannedJar, Path> pending, Path work) throws IOException {
      int threads = Math.min(pending.size(), Math.min(4, Math.max(1, Runtime.getRuntime().availableProcessors() - 1)));
      if (threads <= 1) {
         for (Entry<ScannedJar, Path> e : pending.entrySet()) {
            patchOne(e, work);
         }

         return;
      }

      java.util.concurrent.ExecutorService pool = java.util.concurrent.Executors.newFixedThreadPool(threads, r -> {
         Thread t = new Thread(r, "neobridge-transformar");
         t.setDaemon(true);
         return t;
      });

      try {
         List<java.util.concurrent.Future<?>> jobs = new ArrayList<>();

         for (Entry<ScannedJar, Path> e : pending.entrySet()) {
            jobs.add(pool.submit(() -> {
               patchOne(e, work);
               return null;
            }));
         }

         for (java.util.concurrent.Future<?> job : jobs) {
            try {
               job.get();
            } catch (InterruptedException var8) {
               Thread.currentThread().interrupt();
               throw new IOException("interrompido a transformar os mods", var8);
            } catch (java.util.concurrent.ExecutionException var9) {
               Throwable cause = var9.getCause();
               if (cause instanceof IOException io) {
                  throw io;
               } else if (cause instanceof RuntimeException re) {
                  throw re;
               } else if (cause instanceof Error err) {
                  throw err;
               } else {
                  throw new IOException(cause);
               }
            }
         }
      } finally {
         // se um jar falhou, os outros ainda vao a meio da escrita: esperar que parem antes de a pasta de trabalho ser
         // apagada, senao o erro de limpeza tapa o erro verdadeiro
         pool.shutdownNow();

         try {
            pool.awaitTermination(30L, java.util.concurrent.TimeUnit.SECONDS);
         } catch (InterruptedException var11) {
            Thread.currentThread().interrupt();
         }
      }
   }

   private static void patchOne(Entry<ScannedJar, Path> e, Path work) throws IOException {
      NeoBridge.LOG.info("Transformando {}...", e.getKey().source().getFileName());
      // os mixins de um mod que nao arranque (dependencia em falta) ficam inertes: ver MixinTargets.guard
      MixinTargets.MOD.set(e.getKey().mods().isEmpty() ? null : e.getKey().mods().get(0).modId());

      try {
         JarPatcher.patch(e.getKey().source(), work.resolve(e.getValue().getFileName()), Set.copyOf(e.getKey().mixinConfigs()));
      } finally {
         // a thread do pool e reaproveitada: sem isto o jar seguinte herdava o modId deste
         MixinTargets.MOD.remove();
      }
   }

   private static void transform(Map<ScannedJar, Path> pending, boolean remap, Path cacheDir, FabricLoader fabric, Path work) throws IOException {
      Map<Path, Path> patchedToFinal = new LinkedHashMap<>();
      MemoryMappingTree tree = null;
      List<Path> gameJars = List.of();
      Path shim = null;
      Path fabricHierarchy = null;
      if (remap) {
         // o JarPatcher precisa da hierarquia do Minecraft em nomes Mojang (redirecionamentos em subclasses)
         String mcVersion = ((ModContainer)fabric.getModContainer("minecraft").orElseThrow()).getMetadata().getVersion().getFriendlyString();
         tree = Mappings.load(cacheDir, mcVersion);
         gameJars = mojmapGameJars(tree, cacheDir, mcVersion, fabric);
         shim = extractShim(cacheDir, fabric);
         // classes da Fabric API que o shim estende (FakePlayer): sem a hierarquia, membros herdados ficavam por traduzir
         fabricHierarchy = FabricHierarchy.generate(cacheDir, shim, tree, Mappings.INTERMEDIARY);
         JarPatcher.useGameJars(gameJars);
      }

      // indice do que existe (para a resolucao em tempo real): mods deste lote, Minecraft e shim em nomes Mojang
      List<Path> indexSources = new ArrayList<>();
      pending.keySet().forEach(j -> indexSources.add(j.source()));
      indexSources.addAll(gameJars);
      if (shim != null) {
         indexSources.add(shim);
         indexSources.add(fabricHierarchy);
      }

      ApiIndex.open(indexSources, !remap, tree, Mappings.INTERMEDIARY);
      try {
         // a ordem daqui entra no classpath do remap: fica a de pending, nao a de quem acabar primeiro
         for (Entry<ScannedJar, Path> e : pending.entrySet()) {
            patchedToFinal.put(work.resolve(e.getValue().getFileName()), e.getValue());
         }

         patchAll(pending, work);
      } finally {
         JarPatcher.closeGameJars();
         ApiIndex.close();
         MixinTargets.clear();
      }

      if (!remap) {
         for (Entry<Path, Path> e : patchedToFinal.entrySet()) {
            Files.move(e.getKey(), e.getValue(), StandardCopyOption.REPLACE_EXISTING);
         }
      } else {
         List<Path> classpath = new ArrayList<>(gameJars);
         classpath.add(shim);
         classpath.add(fabricHierarchy);
         classpath.addAll(patchedToFinal.keySet());
         Map<Path, Path> tmpOutputs = new LinkedHashMap<>();

         for (Entry<Path, Path> e : patchedToFinal.entrySet()) {
            tmpOutputs.put(e.getKey(), work.resolve("remapped-" + e.getKey().getFileName()));
         }

         // as net.neoforged usadas pelos mods passam para as do NeoBridge (relocadas): nao chocam com as de mods Fabric
         List<Path> relocationSources = new ArrayList<>(patchedToFinal.keySet());
         relocationSources.add(shim);
         List<Path> atJars = pending.keySet().stream().map(ScannedJar::source).toList();
         Map<net.fabricmc.tinyremapper.IMappingProvider.Member, String> overrides = AtOverrides.find(atJars, patchedToFinal.keySet(), gameJars, tree, Mappings.INTERMEDIARY);
         if (!overrides.isEmpty()) {
            NeoBridge.LOG.info("{} metodo(s) de mods ligados a metodos do jogo que so em nomes Mojang coincidiam", overrides.size());
         }

         JarRemapper.remap(tree, "mojmap", "intermediary", classpath, tmpOutputs, Relocation.mappingsFor(relocationSources, List.of()), overrides);

         for (Entry<Path, Path> e : tmpOutputs.entrySet()) {
            Files.move(e.getValue(), patchedToFinal.get(e.getKey()), StandardCopyOption.REPLACE_EXISTING);
         }
      }
   }

   private static List<Path> mojmapGameJars(MemoryMappingTree tree, Path cacheDir, String mcVersion, FabricLoader fabric) throws IOException {
      List<Path> gameJars = ((ModContainer)fabric.getModContainer("minecraft").orElseThrow()).getOrigin().getPaths();
      Map<Path, Path> toRemap = new LinkedHashMap<>();
      List<Path> result = new ArrayList<>();

      for (Path jar : gameJars) {
         Path out = cacheDir.resolve("minecraft").resolve(mcVersion + "-" + hash(jar, "mojmap-v2") + ".jar");
         result.add(out);
         if (!Files.exists(out)) {
            toRemap.put(jar, out);
         }
      }

      if (!toRemap.isEmpty()) {
         NeoBridge.LOG.info("Gerando copia do Minecraft em nomes Mojang (so na primeira vez, pode demorar)...");
         Files.createDirectories(cacheDir.resolve("minecraft"));
         JarRemapper.remap(tree, "intermediary", "mojmap", List.of(), toRemap);
      }

      return result;
   }

   private static Path extractShim(Path cacheDir, FabricLoader fabric) throws IOException {
      ModContainer self = (ModContainer)fabric.getModContainer("neobridge").orElseThrow();
      Path inside = (Path)self.findPath("META-INF/neobridge/shim-mojmap.jar").orElseThrow(() -> new IOException("shim-mojmap.jar ausente do jar do NeoBridge"));
      Path out = cacheDir.resolve("shim-mojmap-" + self.getMetadata().getVersion().getFriendlyString() + ".jar");

      try (InputStream in = Files.newInputStream(inside)) {
         Files.copy(in, out, StandardCopyOption.REPLACE_EXISTING);
      }

      return out;
   }

   private static void report(ScannedJar jar, Set<String> missing, Set<String> stubbed) {
      if (jar.mods().isEmpty()) {
         NeoBridge.LOG.info("Biblioteca embutida no classpath: {}", jar.source().getFileName());
      } else {
         String ids = String.join(", ", jar.mods().stream().map(ScannedJar.ModInfo::modId).toList());
         NeoBridge.LOG.info("Mod {} encontrado: {} ({})", ForgeJars.isConverted(jar.source()) ? "Forge" : "NeoForge", ids, jar.source().getFileName());
         java.util.List<String> events = stubbed.stream().filter(c -> EventStubs.isEventLike(c.replace('.', '/'))).toList();
         java.util.List<String> others = stubbed.stream().filter(c -> !EventStubs.isEventLike(c.replace('.', '/'))).toList();
         if (!events.isEmpty()) {
            NeoBridge.LOG.info("  [{}] {} evento(s) ainda nao sao disparados pelo NeoBridge (listeners ficam inativos):", ids, events.size());
            events.stream().limit(15L).forEach(c -> NeoBridge.LOG.info("    ~ {}", c));
            if (events.size() > 15) {
               NeoBridge.LOG.info("    ... e mais {}", events.size() - 15);
            }
         }

         if (!others.isEmpty()) {
            NeoBridge.LOG.warn("  [{}] {} classe(s) do NeoForge sem emulacao: o mod carrega e o que as usar e resolvido em tempo real (valores seguros):", ids, others.size());
            others.stream().limit(15L).forEach(c -> NeoBridge.LOG.warn("    ~ {}", c));
            if (others.size() > 15) {
               NeoBridge.LOG.warn("    ... e mais {}", others.size() - 15);
            }
         }

         if (missing.isEmpty() && stubbed.isEmpty()) {
            NeoBridge.LOG.info("  [{}] todas as classes do NeoForge usadas estao disponiveis", ids);
         } else if (missing.isEmpty()) {
            // so classes resolvidas por stub/tempo real, ja listadas acima
         } else {
            NeoBridge.LOG.warn("  [{}] usa {} classe(s) do NeoForge que o NeoBridge nao emula:", ids, missing.size());
            missing.stream().limit(25L).forEach(c -> NeoBridge.LOG.warn("    - {}", c));
            if (missing.size() > 25) {
               NeoBridge.LOG.warn("    ... e mais {}", missing.size() - 25);
            }
         }
      }
   }

   /** Muda sempre que o NeoBridge muda, mesmo com a mesma versao: jars traduzidos por outro codigo nao se reaproveitam. */
   private static String patcherFingerprint(FabricLoader fabric) throws IOException {
      Path self = fabric.getModContainer("neobridge").orElseThrow().getOrigin().getPaths().get(0);
      if (Files.isRegularFile(self)) {
         return hash(self, "neobridge");
      }

      try {
         String var1;
         try (InputStream in = JarPatcher.class.getResourceAsStream("JarPatcher.class")) {
            if (in == null) {
               return "?";
            }

            var1 = Integer.toHexString(Arrays.hashCode(in.readAllBytes()));
         }

         return var1;
      } catch (IOException var5) {
         return "?";
      }
   }

   private static String hash(Path file, String salt) throws IOException {
      try {
         MessageDigest md = MessageDigest.getInstance("SHA-1");
         md.update(("2:" + salt + ":").getBytes());

         try (InputStream in = Files.newInputStream(file)) {
            byte[] buf = new byte[65536];

            int n;
            while ((n = in.read(buf)) > 0) {
               md.update(buf, 0, n);
            }
         }

         return HexFormat.of().formatHex(md.digest()).substring(0, 12);
      } catch (NoSuchAlgorithmException var8) {
         throw new IllegalStateException(var8);
      }
   }
}
