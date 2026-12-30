package dev.neobridge.loader;

import dev.neobridge.NeoBridge;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import net.fabricmc.loader.impl.FabricLoaderImpl;
import net.fabricmc.loader.impl.launch.FabricLauncherBase;
import net.fabricmc.mappingio.tree.MappingTree;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

/**
 * Traduz Access Transformers (META-INF/accesstransformer.cfg) dos mods NeoForge para entradas de Access Widener e
 * as injeta no AccessWidener do Fabric Loader. Roda no preLaunch, antes de as classes do Minecraft carregarem.
 */
public final class AccessTransformerBridge {
   private static final java.util.regex.Pattern SRG_NAME = java.util.regex.Pattern.compile("\\b[fm]_\\d+_(?![\\w$])([^#]*)#\\s*([\\w$<>]+)");
   private static final String DEFAULT_AT = "META-INF/accesstransformer.cfg";

   private AccessTransformerBridge() {
   }

   /** Os mods Forge ainda trazem aqui nomes SRG (f_43110_), com o nome a serio no comentario. */
   private static String mojangName(String line) {
      java.util.regex.Matcher srg = SRG_NAME.matcher(line);
      return srg.find() ? line.substring(0, srg.start()) + srg.group(2) + srg.group(1) : line;
   }

   /** Le os ATs declarados no jar (o padrao e os listados em [[accessTransformers]] do neoforge.mods.toml). */
   public static List<String> read(ZipFile jar) throws IOException {
      Set<String> files = new LinkedHashSet<>();
      files.add(DEFAULT_AT);
      ZipEntry toml = jar.getEntry(NeoModScanner.MODS_TOML);
      if (toml != null) {
         try (InputStream in = jar.getInputStream(toml)) {
            for (Map<String, Object> at : Toml.tables(Toml.parse(new String(in.readAllBytes(), StandardCharsets.UTF_8)), "accessTransformers")) {
               Object file = at.get("file");
               if (file != null) {
                  files.add(file.toString().startsWith("/") ? file.toString().substring(1) : file.toString());
               }
            }
         }
      }

      List<String> lines = new ArrayList<>();
      for (String name : files) {
         ZipEntry entry = jar.getEntry(name);
         if (entry != null) {
            try (InputStream in = jar.getInputStream(entry)) {
               lines.addAll(new String(in.readAllBytes(), StandardCharsets.UTF_8).lines().map(AccessTransformerBridge::mojangName).toList());
            }
         }
      }

      return lines;
   }

   /**
    * Junta o AW traduzido ao do Fabric Loader. O Loader 0.17+ trocou o AccessWidener pelos "class tweakers"
    * (getClassTweaker + ClassTweakerReader, que leem o mesmo formato); o 0.16 e anteriores usam getAccessWidener +
    * AccessWidenerReader. Tudo por reflexao: uma referencia direta a API que nao existe partia o NeoBridge inteiro
    * (NoClassDefFoundError no preLaunch e nenhum mod NeoForge carregava no Loader 0.19).
    */
   private static void inject(byte[] aw, String runtimeNs) throws ReflectiveOperationException {
      Object loader = FabricLoaderImpl.INSTANCE;
      ClassLoader cl = FabricLoaderImpl.class.getClassLoader();
      Object visitorTarget;
      Class<?> visitorType;
      Class<?> readerType;
      Object reader;
      try {
         visitorTarget = loader.getClass().getMethod("getClassTweaker").invoke(loader);
         visitorType = Class.forName("net.fabricmc.loader.impl.lib.classtweaker.api.visitor.ClassTweakerVisitor", true, cl);
         readerType = Class.forName("net.fabricmc.loader.impl.lib.classtweaker.api.ClassTweakerReader", true, cl);
         reader = readerType.getMethod("create", visitorType).invoke(null, visitorTarget);
      } catch (NoSuchMethodException | ClassNotFoundException newApiMissing) {
         visitorTarget = loader.getClass().getMethod("getAccessWidener").invoke(loader);
         visitorType = Class.forName("net.fabricmc.loader.impl.lib.accesswidener.AccessWidenerVisitor", true, cl);
         readerType = Class.forName("net.fabricmc.loader.impl.lib.accesswidener.AccessWidenerReader", true, cl);
         reader = readerType.getConstructor(visitorType).newInstance(visitorTarget);
      }

      try {
         readerType.getMethod("read", byte[].class, String.class).invoke(reader, aw, runtimeNs);
         refreshMixinInfo(aw);
      } catch (java.lang.reflect.InvocationTargetException e) {
         if (e.getCause() instanceof RuntimeException runtime) {
            throw runtime;
         }

         throw e;
      }
   }

   /**
    * O Mixin ja leu as classes que os mixins da Fabric API alteram, e guardou os metodos como privados. Depois de um AT os
    * abrir, nao os encontrava ao procurar as variaveis locais e a classe rebentava (o ModelDiscovery, com o Puzzles Lib).
    */
   private static void refreshMixinInfo(byte[] aw) throws ReflectiveOperationException {
      java.lang.reflect.Field modifiers = Class.forName("org.spongepowered.asm.mixin.transformer.ClassInfo$Member").getDeclaredField("modifiers");
      modifiers.setAccessible(true);
      for (String line : new String(aw, StandardCharsets.UTF_8).split("\n")) {
         String[] p = line.split("\t");
         var info = p.length == 5 && p[0].equals("accessible") && p[1].equals("method") ? org.spongepowered.asm.mixin.transformer.ClassInfo.fromCache(p[2]) : null;
         if (info != null) {
            for (var method : info.getMethods()) {
               if (method.getOriginalName().equals(p[3]) && method.getOriginalDesc().equals(p[4])) {
                  modifiers.setInt(method, method.getAccess() & ~(Opcodes.ACC_PRIVATE | Opcodes.ACC_PROTECTED | Opcodes.ACC_FINAL) | Opcodes.ACC_PUBLIC);
               }
            }
         }
      }
   }

   /**
    * @param tree mapeamentos com namespaces "mojmap" e o namespace de execucao; null em ambiente de desenvolvimento
    *             (execucao ja em nomes Mojang)
    * @return quantas entradas de AW foram aplicadas
    */
   public static int apply(String modIds, List<String> atLines, MappingTree tree, String runtimeNs) {
      StringBuilder aw = new StringBuilder("accessWidener\tv2\t").append(runtimeNs).append('\n');
      int count = 0;
      int skipped = 0;
      Set<String> alreadyLoaded = new LinkedHashSet<>();

      for (String raw : atLines) {
         String line = raw.contains("#") ? raw.substring(0, raw.indexOf('#')) : raw;
         line = line.trim();
         if (line.isEmpty()) {
            continue;
         }

         String[] parts = line.split("\\s+");
         if (parts.length < 2) {
            continue;
         }

         String modifier = parts[0];
         boolean widen = modifier.startsWith("public") || modifier.startsWith("protected");
         boolean definalize = modifier.endsWith("-f");
         String owner = parts[1].replace('.', '/');
         String runtimeOwner = mapClass(tree, owner, runtimeNs);
         if (runtimeOwner == null) {
            skipped++;
            continue;
         }

         if (FabricLauncherBase.getLauncher().isClassLoaded(runtimeOwner.replace('/', '.'))) {
            alreadyLoaded.add(owner);
         }

         if (parts.length == 2) {
            if (widen) {
               aw.append("accessible\tclass\t").append(runtimeOwner).append('\n');
               count++;
            }

            if (definalize) {
               aw.append("extendable\tclass\t").append(runtimeOwner).append('\n');
               count++;
            }
         } else {
            // ha ATs com pontos nos tipos (Ljava.util.List;), que o NeoForge aceita (Paginated Advancements)
            String member = parts[2].replace('.', '/');
            if (member.equals("*") || member.equals("*()")) {
               boolean allMethods = member.equals("*()");
               List<String[]> members = allMembers(tree, owner, runtimeOwner, runtimeNs, allMethods);
               if (members.isEmpty()) {
                  skipped++;
                  continue;
               }

               for (String[] each : members) {
                  if (allMethods) {
                     if (each[0].equals("<init>") || each[0].equals("<clinit>")) {
                        continue;
                     }

                     if (widen) {
                        aw.append("accessible\tmethod\t").append(runtimeOwner).append('\t').append(each[0]).append('\t').append(each[1]).append('\n');
                        count++;
                     }

                     if (definalize || widen) {
                        aw.append("extendable\tmethod\t").append(runtimeOwner).append('\t').append(each[0]).append('\t').append(each[1]).append('\n');
                        count++;
                     }
                  } else {
                     if (widen) {
                        aw.append("accessible\tfield\t").append(runtimeOwner).append('\t').append(each[0]).append('\t').append(each[1]).append('\n');
                        count++;
                     }

                     if (definalize) {
                        aw.append("mutable\tfield\t").append(runtimeOwner).append('\t').append(each[0]).append('\t').append(each[1]).append('\n');
                        count++;
                     }
                  }
               }

               continue;
            }

            int paren = member.indexOf('(');
            if (paren > 0) {
               String[] mapped = mapMethod(tree, owner, member.substring(0, paren), member.substring(paren), runtimeNs);
               if (mapped == null) {
                  skipped++;
                  continue;
               }

               if (widen) {
                  aw.append("accessible\tmethod\t").append(runtimeOwner).append('\t').append(mapped[0]).append('\t').append(mapped[1]).append('\n');
                  count++;
               }

               // O public/protected do NeoForge nao poe final, mas o "accessible" do Fabric torna um metodo privado em
               // public FINAL: os mods que o alargam para o sobrepor (o CCShaderInstance do CodeChickenLib sobrepoe o
               // parseUniformNode) ficavam sem efeito. Com "extendable" junto fica public (ou protected) sem final.
               if (definalize || widen && !mapped[0].equals("<init>")) {
                  aw.append("extendable\tmethod\t").append(runtimeOwner).append('\t').append(mapped[0]).append('\t').append(mapped[1]).append('\n');
                  count++;
               }
            } else {
               String[] mapped = mapField(tree, owner, runtimeOwner, member, runtimeNs);
               if (mapped == null) {
                  skipped++;
                  continue;
               }

               if (widen) {
                  aw.append("accessible\tfield\t").append(runtimeOwner).append('\t').append(mapped[0]).append('\t').append(mapped[1]).append('\n');
                  count++;
               }

               if (definalize) {
                  aw.append("mutable\tfield\t").append(runtimeOwner).append('\t').append(mapped[0]).append('\t').append(mapped[1]).append('\n');
                  count++;
               }
            }
         }
      }

      if (count > 0) {
         try {
            inject(aw.toString().getBytes(StandardCharsets.UTF_8), runtimeNs);
         } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            NeoBridge.LOG.error("  [{}] falha ao aplicar Access Transformers traduzidos", modIds, e);
            return 0;
         }
      }

      NeoBridge.LOG.info("  [{}] Access Transformers traduzidos para Access Widener: {} entrada(s){}", modIds, count, skipped > 0 ? ", " + skipped + " ignorada(s)" : "");
      if (!alreadyLoaded.isEmpty()) {
         NeoBridge.LOG.warn("  [{}] classes ja carregadas antes do NeoBridge (AT sem efeito): {}", modIds, alreadyLoaded);
      }

      return count;
   }

   /**
    * Os ATs do NeoForge aceitam wildcard: {@code *} sao todos os campos da classe e {@code *()} todos os metodos. O
    * Access Widener do Fabric nao tem wildcard, e por isso estas linhas eram simplesmente ignoradas: um mod que conte
    * com elas levava IllegalAccessError a primeira vez que tocasse num membro privado. Agora a linha e aberta numa
    * entrada por membro, lida dos mapeamentos (ou da propria classe, em desenvolvimento).
    */
   private static List<String[]> allMembers(MappingTree tree, String owner, String runtimeOwner, String runtimeNs, boolean methods) {
      List<String[]> all = new ArrayList<>();
      if (tree != null) {
         int src = tree.getNamespaceId(Mappings.MOJMAP);
         int dst = tree.getNamespaceId(runtimeNs);
         MappingTree.ClassMapping cls = tree.getClass(owner, src);
         if (cls != null) {
            if (methods) {
               for (MappingTree.MethodMapping m : cls.getMethods()) {
                  if (m.getName(dst) != null && m.getDesc(dst) != null) {
                     all.add(new String[]{m.getName(dst), m.getDesc(dst)});
                  }
               }
            } else {
               for (MappingTree.FieldMapping f : cls.getFields()) {
                  if (f.getName(dst) != null && f.getDesc(dst) != null) {
                     all.add(new String[]{f.getName(dst), f.getDesc(dst)});
                  }
               }
            }
         }

         return all;
      }

      // dev: os nomes ja sao Mojang, e lem-se da propria classe
      try (InputStream in = AccessTransformerBridge.class.getClassLoader().getResourceAsStream(runtimeOwner + ".class")) {
         if (in == null) {
            return all;
         }

         new ClassReader(in.readAllBytes()).accept(new ClassVisitor(Opcodes.ASM9) {
            @Override
            public FieldVisitor visitField(int access, String name, String descriptor, String signature, Object value) {
               if (!methods) {
                  all.add(new String[]{name, descriptor});
               }

               return null;
            }

            @Override
            public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
               if (methods) {
                  all.add(new String[]{name, descriptor});
               }

               return null;
            }
         }, ClassReader.SKIP_CODE);
      } catch (IOException | RuntimeException ignored) {
      }

      return all;
   }

   private static String mapClass(MappingTree tree, String owner, String runtimeNs) {
      if (tree == null) {
         return owner;
      }

      MappingTree.ClassMapping cls = tree.getClass(owner, tree.getNamespaceId(Mappings.MOJMAP));
      if (cls == null) {
         // classes que nao sao do Minecraft (ou sem mapeamento) mantem o nome
         // classes do NeoForge: as do NeoBridge estao relocadas no jar de producao
         return owner.startsWith("net/minecraft/") || owner.startsWith("com/mojang/blaze3d/") ? null : Relocation.relocate(owner);
      }

      String name = cls.getName(tree.getNamespaceId(runtimeNs));
      return name != null ? name : owner;
   }

   static String[] mapMethod(MappingTree tree, String owner, String name, String desc, String runtimeNs) {
      if (tree == null) {
         return new String[]{name, desc};
      }

      int src = tree.getNamespaceId(Mappings.MOJMAP);
      int dst = tree.getNamespaceId(runtimeNs);
      MappingTree.ClassMapping cls = tree.getClass(owner, src);
      MappingTree.MethodMapping m = cls == null ? null : cls.getMethod(name, desc, src);
      if (m != null) {
         String mapped = m.getName(dst);
         if (mapped == null) {
            // override: o intermediary so nomeia o metodo na classe que o declarou primeiro
            mapped = inheritedMethodName(tree, owner, name, desc, src, dst);
         }

         return new String[]{mapped != null ? mapped : name, m.getDesc(dst)};
      }

      // construtores e metodos sem mapeamento: so o descritor precisa ser traduzido
      return name.equals("<init>") || cls == null ? new String[]{name, tree.mapDesc(desc, src, dst)} : null;
   }

   private static String inheritedMethodName(MappingTree tree, String owner, String name, String desc, int src, int dst) {
      java.util.ArrayDeque<String> queue = new java.util.ArrayDeque<>();
      Set<String> seen = new java.util.HashSet<>();
      queue.add(owner);
      while (!queue.isEmpty()) {
         String mojOwner = queue.poll();
         if (!seen.add(mojOwner)) {
            continue;
         }

         MappingTree.ClassMapping cls = tree.getClass(mojOwner, src);
         if (cls == null) {
            continue;
         }

         MappingTree.MethodMapping m = cls.getMethod(name, desc, src);
         if (m != null && m.getName(dst) != null) {
            return m.getName(dst);
         }

         String runtimeName = cls.getName(dst) != null ? cls.getName(dst) : mojOwner;
         try (InputStream in = AccessTransformerBridge.class.getClassLoader().getResourceAsStream(runtimeName + ".class")) {
            if (in == null) {
               continue;
            }

            ClassReader reader = new ClassReader(in.readAllBytes());
            List<String> parents = new java.util.ArrayList<>();
            if (reader.getSuperName() != null) {
               parents.add(reader.getSuperName());
            }

            parents.addAll(List.of(reader.getInterfaces()));
            for (String parent : parents) {
               MappingTree.ClassMapping pc = tree.getClass(parent, dst);
               queue.add(pc != null && pc.getName(src) != null ? pc.getName(src) : parent);
            }
         } catch (IOException ignored) {
         }
      }

      return null;
   }

   private static String[] mapField(MappingTree tree, String owner, String runtimeOwner, String name, String runtimeNs) {
      if (tree != null) {
         int src = tree.getNamespaceId(Mappings.MOJMAP);
         int dst = tree.getNamespaceId(runtimeNs);
         MappingTree.ClassMapping cls = tree.getClass(owner, src);
         MappingTree.FieldMapping f = cls == null ? null : cls.getField(name, null, src);
         return f == null ? null : new String[]{f.getName(dst), f.getDesc(dst)};
      }

      // dev: os nomes ja sao Mojang; o descritor vem da propria classe
      try (InputStream in = AccessTransformerBridge.class.getClassLoader().getResourceAsStream(runtimeOwner + ".class")) {
         if (in == null) {
            return null;
         }

         String[] result = new String[1];
         new ClassReader(in.readAllBytes()).accept(new ClassVisitor(Opcodes.ASM9) {
            @Override
            public FieldVisitor visitField(int access, String fieldName, String descriptor, String signature, Object value) {
               if (fieldName.equals(name)) {
                  result[0] = descriptor;
               }

               return null;
            }
         }, ClassReader.SKIP_CODE);
         return result[0] == null ? null : new String[]{name, result[0]};
      } catch (IOException e) {
         return null;
      }
   }
}
