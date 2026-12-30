package dev.neobridge.loader;

import dev.neobridge.NeoBridge;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.Collection;
import java.util.Enumeration;
import java.util.HexFormat;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.JarOutputStream;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.util.zip.ZipFile;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.Remapper;

/**
 * Mods Forge: o jar passa a ter os nomes do NeoForge (ver ForgeNames) e dai para a frente e tratado como qualquer mod
 * NeoForge - mesma traducao, mesmos mixins, mesmos access transformers. Os mods Forge do 1.21.1 ja usam os nomes
 * Mojang do jogo (nao os SRG antigos), por isso nao e preciso mais nenhum mapeamento.
 *
 * <p>O resultado fica em .neobridge/forge e e reaproveitado enquanto o jar original nao mudar.
 */
public final class ForgeJars {
   /** Os jars ja traduzidos do Forge, para os logs dizerem "Forge" e nao "NeoForge". */
   private static final java.util.Set<Path> CONVERTED = java.util.concurrent.ConcurrentHashMap.newKeySet();
   private static final String FORGE_TOML = "META-INF/mods.toml";
   private static final String SERVICES = "META-INF/services/";
   private static final Pattern CLIENT_ONLY = Pattern.compile("(?m)^\\s*clientSideOnly\\s*=\\s*true\\b");
   private static final Pattern TEXT_NAMES = Pattern.compile("net[./]minecraftforge[./][A-Za-z0-9_$]+([./][A-Za-z0-9_$]+)*");
   /** Metodos que no NeoForge tem o mesmo nome e os mesmos argumentos mas devolvem outro tipo. */
   private static final java.util.Set<String> OTHER_RETURN = java.util.Set.of(
      "net/minecraftforge/registries/NewRegistryEvent.create(Lnet/minecraftforge/registries/RegistryBuilder;)Ljava/util/function/Supplier;",
      "net/minecraftforge/event/entity/living/MobSpawnEvent$FinalizeSpawn.getSpawner()Lnet/minecraft/world/level/BaseSpawner;",
      "net/minecraftforge/event/level/ExplosionEvent.getExplosion()Lnet/minecraft/world/level/Explosion;",
      "net/minecraftforge/event/level/ExplosionEvent$Start.getExplosion()Lnet/minecraft/world/level/Explosion;",
      "net/minecraftforge/event/level/ExplosionEvent$Detonate.getExplosion()Lnet/minecraft/world/level/Explosion;"
   );
   private static final Remapper REMAPPER = new Remapper() {
      @Override
      public String map(String internalName) {
         return ForgeNames.map(internalName);
      }

      /** O resultado do Event do Forge: ver Event.neobridge$setResult. */
      @Override
      public String mapMethodName(String owner, String name, String descriptor) {
         return descriptor.contains("Lnet/minecraftforge/eventbus/api/Event$Result;")
               && (name.equals("getResult") || name.equals("setResult") || name.equals("getUseBlock") || name.equals("getUseItem"))
            || OTHER_RETURN.contains(owner + "." + name + descriptor)
            ? "neobridge$" + name
            : name;
      }
   };

   private ForgeJars() {
   }

   /** Mod Forge: so META-INF/mods.toml e sem dependencia do neoforge (essa seria um mod NeoForge antigo). */
   static boolean isForge(ZipFile zip) {
      if (zip.getEntry(FORGE_TOML) == null || zip.getEntry(NeoModScanner.MODS_TOML) != null) {
         return false;
      }

      try (InputStream in = zip.getInputStream(zip.getEntry(FORGE_TOML))) {
         String text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
         return !text.contains("\"neoforge\"") && !text.contains("'neoforge'");
      } catch (IOException | RuntimeException e) {
         return false;
      }
   }

   /** Cada jar na sua pasta: um mod Forge largado em neoforge-mods/ passa para forge-mods/, e ao contrario. */
   static void sortFolders(Path neoForgeDir, Path forgeDir) throws IOException {
      moveMisplaced(neoForgeDir, forgeDir, "Forge", ForgeJars::isForge);
      moveMisplaced(forgeDir, neoForgeDir, "NeoForge", zip -> zip.getEntry(NeoModScanner.MODS_TOML) != null);
   }

   private static void moveMisplaced(Path from, Path to, String loader, Predicate<ZipFile> belongsThere) throws IOException {
      List<Path> jars;
      try (Stream<Path> files = Files.list(from)) {
         jars = files.filter(NeoBridgeLoader::isModFile).toList();
      }

      for (Path jar : jars) {
         try (ZipFile zip = new ZipFile(jar.toFile())) {
            if (!belongsThere.test(zip)) {
               continue;
            }
         } catch (IOException e) {
            continue; // jar ilegivel: quem o le a seguir e que diz porque
         }

         try {
            // sem REPLACE_EXISTING: se ja la houver um com o mesmo nome, nenhum dos dois se perde
            Files.move(jar, to.resolve(jar.getFileName()));
            NeoBridge.LOG.info("{} e um mod {}: passou de {}/ para {}/", jar.getFileName(), loader, from.getFileName(), to.getFileName());
         } catch (IOException e) {
            NeoBridge.LOG.warn("{} e um mod {} mas ficou em {}/, nao deu para o passar para {}/: {}", jar.getFileName(), loader, from.getFileName(), to.getFileName(), e.toString());
         }
      }
   }

   /**
    * O jar com os nomes do NeoForge, ou o proprio ficheiro se nao for um mod Forge.
    *
    * @param cacheDir a pasta .neobridge do jogo
    */
   static Path convert(Path source, Path cacheDir) {
      try (ZipFile zip = new ZipFile(source.toFile())) {
         if (!isForge(zip)) {
            return source;
         }
      } catch (IOException e) {
         return source;
      }

      try {
         Path dir = cacheDir.resolve("forge");
         Files.createDirectories(dir);
         String name = source.getFileName().toString();
         String base = name.endsWith(".jar") ? name.substring(0, name.length() - 4) : name;
         Path out = dir.resolve(base + "-" + hash(source) + ".jar");
         CONVERTED.add(out);
         if (Files.exists(out)) {
            return out;
         }

         NeoBridge.LOG.info("Mod Forge: a passar {} para os nomes do NeoForge...", source.getFileName());
         Path tmp = out.resolveSibling(out.getFileName() + ".tmp");
         write(source, tmp);
         Files.move(tmp, out, StandardCopyOption.REPLACE_EXISTING);
         return out;
      } catch (IOException | RuntimeException e) {
         NeoBridge.LOG.error("Falha a traduzir o mod Forge {}", source.getFileName(), e);
         return source;
      }
   }

   /** clientSideOnly=true no mods.toml: o Forge nem carrega o mod num servidor dedicado. (O NeoForge nao tem isto.) */
   static boolean isClientOnly(Path jar) {
      if (!isConverted(jar)) {
         return false;
      }

      try (ZipFile zip = new ZipFile(jar.toFile());
           InputStream in = zip.getInputStream(zip.getEntry(NeoModScanner.MODS_TOML))) {
         return CLIENT_ONLY.matcher(new String(in.readAllBytes(), StandardCharsets.UTF_8)).find();
      } catch (IOException | RuntimeException e) {
         return false;
      }
   }

   private static final java.util.Map<String, Boolean> IS_INTERFACE = new java.util.concurrent.ConcurrentHashMap<>();

   /** true ou false se o NeoBridge traz a classe; null se nao for dele. */
   private static Boolean isInterface(String owner) {
      if (!owner.startsWith("net/neoforged/")) {
         return null;
      }

      Boolean known = IS_INTERFACE.get(owner);
      if (known == null) {
         try (InputStream in = ForgeJars.class.getResourceAsStream("/" + owner + ".class")) {
            if (in == null) {
               return null;
            }

            known = (new ClassReader(in).getAccess() & org.objectweb.asm.Opcodes.ACC_INTERFACE) != 0;
            IS_INTERFACE.put(owner, known);
         } catch (IOException e) {
            return null;
         }
      }

      return known;
   }

   /** Ha classes que num lado sao interface e no outro nao (o Lazy): com a chamada do tipo errado a JVM recusa-a. */
   private static final class KindFixer extends org.objectweb.asm.MethodVisitor {
      private KindFixer(org.objectweb.asm.MethodVisitor next) {
         super(org.objectweb.asm.Opcodes.ASM9, next);
      }

      @Override
      public void visitMethodInsn(int opcode, String owner, String name, String descriptor, boolean itf) {
         Boolean real = isInterface(owner);
         if (real != null && real != itf) {
            itf = real;
            if (opcode == org.objectweb.asm.Opcodes.INVOKEINTERFACE || opcode == org.objectweb.asm.Opcodes.INVOKEVIRTUAL) {
               opcode = real ? org.objectweb.asm.Opcodes.INVOKEINTERFACE : org.objectweb.asm.Opcodes.INVOKEVIRTUAL;
            }
         }

         super.visitMethodInsn(opcode, owner, name, descriptor, itf);
      }

      @Override
      public void visitInvokeDynamicInsn(String name, String descriptor, org.objectweb.asm.Handle bootstrap, Object... args) {
         for (int i = 0; i < args.length; i++) {
            if (args[i] instanceof org.objectweb.asm.Handle handle) {
               Boolean real = isInterface(handle.getOwner());
               if (real != null && real != handle.isInterface()) {
                  int tag = handle.getTag();
                  if (tag == org.objectweb.asm.Opcodes.H_INVOKEINTERFACE || tag == org.objectweb.asm.Opcodes.H_INVOKEVIRTUAL) {
                     tag = real ? org.objectweb.asm.Opcodes.H_INVOKEINTERFACE : org.objectweb.asm.Opcodes.H_INVOKEVIRTUAL;
                  }

                  args[i] = new org.objectweb.asm.Handle(tag, handle.getOwner(), handle.getName(), handle.getDesc(), real);
               }
            }
         }

         super.visitInvokeDynamicInsn(name, descriptor, bootstrap, args);
      }
   }

   private static void write(Path source, Path target) throws IOException {
      try (JarFile in = new JarFile(source.toFile());
           OutputStream fileOut = new java.io.BufferedOutputStream(Files.newOutputStream(target), 1 << 16);
           JarOutputStream out = new JarOutputStream(fileOut)) {
         for (Enumeration<JarEntry> e = in.entries(); e.hasMoreElements(); ) {
            JarEntry entry = e.nextElement();
            // a assinatura do jar deixa de bater certo mal se toque numa classe, e um jar Forge assinado rebentava
            // com SecurityException quando o NeoBridge o fosse ler outra vez: o mod inteiro nao carregava
            if (entry.isDirectory() || JarPatcher.isSignatureFile(entry.getName())) {
               continue;
            }

            byte[] bytes;
            try (InputStream stream = in.getInputStream(entry)) {
               bytes = stream.readAllBytes();
            }

            String name = entry.getName();
            if (name.endsWith(".class")) {
               ClassWriter writer = new ClassWriter(0);
               new ClassReader(bytes).accept(new ClassRemapper(writer, REMAPPER) {
                  @Override
                  public org.objectweb.asm.MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
                     return new org.objectweb.asm.commons.MethodRemapper(
                        new KindFixer(this.cv.visitMethod(
                           access, this.remapper.mapMethodName(this.className, name, descriptor), this.remapper.mapMethodDesc(descriptor),
                           this.remapper.mapSignature(signature, false), exceptions == null ? null : this.remapper.mapTypes(exceptions)
                        )),
                        this.remapper
                     );
                  }

                  @Override
                  public void visitInnerClass(String name, String outerName, String innerName, int access) {
                     // uma classe interior do Forge pode ser uma classe solta no NeoForge: a relacao deixa de existir, e com os
                     // nomes trocados a JVM recusa a classe do mod ("both outer and inner class")
                     if (outerName == null || ForgeNames.map(name).equals(ForgeNames.map(outerName) + "$" + innerName)) {
                        super.visitInnerClass(name, outerName, innerName, access);
                     }
                  }
               }, 0);
               bytes = writer.toByteArray();
               name = ForgeNames.map(name.substring(0, name.length() - 6)) + ".class";
            } else if (FORGE_TOML.equals(name)) {
               name = NeoModScanner.MODS_TOML;
            } else if (isText(name)) {
               // mixins.json ("plugin"), META-INF/services, ... tambem nomeiam classes. So o conteudo: o nome da
               // entrada e um caminho (assets/.../en_us.json, META-INF/accesstransformer.cfg) e tem de ficar igual.
               bytes = replaceNames(new String(bytes, StandardCharsets.UTF_8)).getBytes(StandardCharsets.UTF_8);
               if (name.startsWith(SERVICES)) {
                  name = SERVICES + ForgeNames.mapDotted(name.substring(SERVICES.length()));
               }
            }

            out.putNextEntry(new JarEntry(name));
            out.write(bytes);
            out.closeEntry();
         }
      }
   }

   /** Ficheiros que podem nomear classes. Os de assets/ e data/ sao conteudo do jogo e ficam intactos. */
   private static boolean isText(String name) {
      if (name.startsWith("assets/") || name.startsWith("data/")) {
         return false;
      }

      return name.endsWith(".json") || name.endsWith(".cfg") || name.endsWith(".toml") || name.startsWith(SERVICES);
   }

   private static String replaceNames(String text) {
      Matcher m = TEXT_NAMES.matcher(text);
      StringBuilder sb = new StringBuilder();
      while (m.find()) {
         String found = m.group();
         String mapped = found.startsWith("net/") ? ForgeNames.map(found) : ForgeNames.mapDotted(found);
         m.appendReplacement(sb, Matcher.quoteReplacement(mapped));
      }

      m.appendTail(sb);
      return sb.toString();
   }

   private static String hash(Path file) throws IOException {
      try {
         MessageDigest digest = MessageDigest.getInstance("SHA-1");
         digest.update(Files.readAllBytes(file));
         // a versao do NeoBridge entra na conta: um NeoBridge novo traduz outra vez, com a tabela nova
         String version = net.fabricmc.loader.api.FabricLoader.getInstance()
            .getModContainer("neobridge")
            .map(c -> c.getMetadata().getVersion().getFriendlyString())
            .orElse("?");
         digest.update(("forge-" + version).getBytes(StandardCharsets.UTF_8));
         return HexFormat.of().formatHex(digest.digest()).substring(0, 12);
      } catch (java.security.NoSuchAlgorithmException e) {
         throw new IOException(e);
      }
   }

   /** Este jar veio de um mod Forge? */
   public static boolean isConverted(Path jar) {
      return CONVERTED.contains(jar);
   }

   /** Apaga as traducoes de jars que ja nao estao instalados. */
   static void prune(Path cacheDir, Collection<Path> inUse) {
      Path dir = cacheDir.resolve("forge");
      if (!Files.isDirectory(dir)) {
         return;
      }

      try (Stream<Path> files = Files.list(dir)) {
         for (Path p : files.toList()) {
            if (!inUse.contains(p)) {
               Files.deleteIfExists(p);
            }
         }
      } catch (IOException e) {
         NeoBridge.LOG.debug("Nao foi possivel limpar {}", dir, e);
      }
   }
}
