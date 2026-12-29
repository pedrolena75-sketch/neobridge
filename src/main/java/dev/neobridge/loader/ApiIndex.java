package dev.neobridge.loader;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.neobridge.NeoBridge;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import net.fabricmc.mappingio.tree.MappingTree;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * Indice (em nomes Mojang) do que existe quando um mod e traduzido: o Minecraft, as classes NeoForge do NeoBridge
 * (mais o que os mixins do NeoBridge injetam nas classes vanilla), os jars dos mods e a JDK. Serve para o JarPatcher
 * saber, chamada a chamada, se o alvo falta de certeza; so essas passam para a resolucao em tempo real.
 */
final class ApiIndex {
   enum Status {
      FOUND,
      /** nao existe e a hierarquia e toda conhecida e passa por classes do Minecraft/NeoForge */
      MISSING_API,
      /** hierarquia com classes desconhecidas (outros mods ja traduzidos, Fabric...) ou sem nada de API */
      OTHER
   }

   record Info(String superName, String[] interfaces, Set<String> members) {
   }

   private static final Info EMPTY_NEOFORGE = new Info("java/lang/Object", new String[0], Set.of());
   private static final ThreadLocal<Map<String, Info>> CURRENT = ThreadLocal.withInitial(HashMap::new);
   private static final ThreadLocal<Map<String, Status>> MEMO = ThreadLocal.withInitial(HashMap::new);
   private static final Map<String, Optional<Info>> CACHE = new ConcurrentHashMap<>();
   private static volatile List<ZipFile> jars = List.of();
   private static volatile boolean useClassLoader;
   private static volatile Map<String, Set<String>> injectedInterfaces = Map.of();
   private static volatile Map<String, Set<String>> injectedMembers = Map.of();
   private static volatile Set<String> extensionMethods = Set.of();
   static volatile boolean enabled;

   private ApiIndex() {
   }

   /**
    * @param sources jars em nomes Mojang (mods a traduzir; em producao tambem o Minecraft e o shim do NeoBridge)
    * @param classLoader desenvolvimento: o Minecraft e o NeoBridge vem do classloader (ja em nomes Mojang)
    * @param tree mapeamentos para ler os mixins do NeoBridge em producao; null em desenvolvimento
    */
   static synchronized void open(List<Path> sources, boolean classLoader, MappingTree tree, String runtimeNs) {
      close();
      List<ZipFile> opened = new ArrayList<>();
      for (Path p : sources) {
         try {
            opened.add(new ZipFile(p.toFile()));
         } catch (IOException e) {
            NeoBridge.LOG.debug("Indice de APIs: nao foi possivel abrir {}", p, e);
         }
      }

      jars = List.copyOf(opened);
      useClassLoader = classLoader;
      loadMixinModel(tree, runtimeNs);
      Set<String> methods = new HashSet<>();
      injectedInterfaces.values().stream().flatMap(Set::stream).distinct().map(ApiIndex::info).filter(java.util.Objects::nonNull)
         .forEach(i -> i.members().stream().filter(m -> m.indexOf('(') > 0).forEach(methods::add));
      extensionMethods = methods;
      enabled = true;
   }

   static synchronized void close() {
      enabled = false;
      for (ZipFile z : jars) {
         try {
            z.close();
         } catch (IOException ignored) {
         }
      }

      jars = List.of();
      CACHE.clear();
   }

   /** @param method nome+descritor; pertence a alguma das interfaces que o NeoBridge acrescenta as classes do jogo? */
   static boolean isExtensionMethod(String method) {
      return enabled && extensionMethods.contains(method);
   }

   /** Classes do jar que vai ser transformado (lidas antes do patch). */
   static void beginJar(Map<String, Info> classes) {
      CURRENT.get().clear();
      CURRENT.get().putAll(classes);
      MEMO.get().clear();
   }

   static Info read(ClassNode node) {
      Set<String> members = new HashSet<>();
      for (MethodNode m : node.methods) {
         members.add(m.name + m.desc);
      }

      for (FieldNode f : node.fields) {
         members.add(f.name + ":" + f.desc);
      }

      return new Info(node.superName, node.interfaces.toArray(String[]::new), members);
   }

   private static Info readBytes(byte[] bytes) {
      ClassNode node = new ClassNode();
      new ClassReader(bytes).accept(node, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
      return read(node);
   }

   private static boolean isApi(String name) {
      return name.startsWith("net/minecraft/") || name.startsWith("com/mojang/") || name.startsWith("net/neoforged/");
   }

   private static Info info(String name) {
      Info current = CURRENT.get().get(name);
      if (current != null) {
         return current;
      }

      return CACHE.computeIfAbsent(name, n -> Optional.ofNullable(load(n))).orElse(null);
   }

   private static Info load(String name) {
      Info found = null;
      try {
         for (ZipFile z : jars) {
            ZipEntry e = z.getEntry(name + ".class");
            if (e != null) {
               try (InputStream in = z.getInputStream(e)) {
                  found = readBytes(in.readAllBytes());
                  break;
               }
            }
         }

         // bibliotecas do jogo (DataFixerUpper, Brigadier, fastutil...) tem o mesmo nome em todos os namespaces: sem elas
         // a hierarquia do Registry (que implementa com.mojang.serialization.Keyable) ficava "desconhecida" e as chamadas
         // a metodos que o NeoForge acrescenta (Registry.containsValue...) davam NoSuchMethodError em vez de tempo real
         if (found == null && (useClassLoader || isJdk(name) || isLibrary(name))) {
            ClassLoader cl = isJdk(name) ? ClassLoader.getSystemClassLoader() : ApiIndex.class.getClassLoader();
            try (InputStream in = cl.getResourceAsStream(name + ".class")) {
               if (in != null) {
                  found = readBytes(in.readAllBytes());
               }
            }
         }
      } catch (IOException | RuntimeException e) {
         return null;
      }

      if (found == null && name.startsWith("net/neoforged/")) {
         // API NeoForge sem emulacao: vira uma classe vazia gerada pelo EventStubs
         return EMPTY_NEOFORGE;
      }

      if (found != null) {
         Set<String> itfs = injectedInterfaces.get(name);
         Set<String> members = injectedMembers.get(name);
         if (itfs != null || members != null) {
            Set<String> allItfs = new java.util.LinkedHashSet<>(List.of(found.interfaces()));
            if (itfs != null) {
               allItfs.addAll(itfs);
            }

            Set<String> allMembers = new HashSet<>(found.members());
            if (members != null) {
               allMembers.addAll(members);
            }

            found = new Info(found.superName(), allItfs.toArray(String[]::new), allMembers);
         }
      }

      return found;
   }

   private static boolean isJdk(String name) {
      return name.startsWith("java/") || name.startsWith("javax/") || name.startsWith("jdk/") || name.startsWith("sun/");
   }

   private static boolean isLibrary(String name) {
      return name.startsWith("com/mojang/serialization/") || name.startsWith("com/mojang/datafixers/") || name.startsWith("com/mojang/brigadier/")
         || name.startsWith("com/mojang/authlib/") || name.startsWith("com/mojang/logging/") || name.startsWith("it/unimi/dsi/fastutil/")
         || name.startsWith("com/google/") || name.startsWith("org/joml/") || name.startsWith("io/netty/") || name.startsWith("org/apache/commons/");
   }

   /**
    * O nome com que um mixin do NeoBridge junta este metodo a alguma destas classes do jogo, ou null. Quando o jogo ja
    * tem outro metodo com esse nome (o renderArmorPiece com menos argumentos), o do NeoBridge chama-se neobridge$nome.
    */
   static String injected(List<String> owners, String name, String desc) {
      for (String owner : owners) {
         Set<String> members = injectedMembers.getOrDefault(owner, Set.of());
         for (String candidate : List.of("neobridge$" + name, name)) {
            if (members.contains(candidate + desc)) {
               return candidate;
            }
         }
      }

      return null;
   }

   /** Superclasse e interfaces de uma classe da API que o NeoBridge fornece, ou null se nao se sabe. */
   static String[] parents(String name) {
      Info info = enabled ? info(name) : null;
      if (info == null || info == EMPTY_NEOFORGE) {
         return null;
      }

      List<String> out = new ArrayList<>(List.of(info.interfaces()));
      if (info.superName() != null) {
         out.add(0, info.superName());
      }

      return out.toArray(String[]::new);
   }

   /** Membros declarados (nome+descritor; campos com ":") de uma classe conhecida, ou null se nao se sabe. */
   static Set<String> members(String owner) {
      Info info = info(owner);
      return info == null ? null : info.members();
   }

   /** @param member nome+descritor de metodo, ou nome + ":" + descritor de campo */
   static Status lookup(String owner, String member) {
      String key = owner + "#" + member;
      Map<String, Status> memo = MEMO.get();
      Status cached = memo.get(key);
      if (cached != null) {
         return cached;
      }

      Status result = search(owner, member);
      memo.put(key, result);
      return result;
   }

   private static Status search(String owner, String member) {
      if (owner.startsWith("[")) {
         return Status.OTHER;
      }

      boolean unknown = false;
      boolean api = false;
      Set<String> seen = new HashSet<>();
      ArrayDeque<String> queue = new ArrayDeque<>();
      queue.add(owner);
      while (!queue.isEmpty()) {
         String c = queue.poll();
         if (!seen.add(c)) {
            continue;
         }

         Info i = info(c);
         if (i == null) {
            unknown = true;
            continue;
         }

         api |= isApi(c);
         if (i.members().contains(member)) {
            return Status.FOUND;
         }

         if (i.superName() != null) {
            queue.add(i.superName());
         }

         queue.addAll(List.of(i.interfaces()));
      }

      return !unknown && api ? Status.MISSING_API : Status.OTHER;
   }

   /** O construtor existe na propria classe? (construtores nao se herdam; so classes do Minecraft/NeoForge) */
   static boolean constructorMissing(String owner, String desc) {
      Info i = isApi(owner) ? info(owner) : null;
      return i != null && i != EMPTY_NEOFORGE && !i.members().contains("<init>" + desc);
   }

   /**
    * Versao com menos parametros (os primeiros iguais) do metodo/construtor pedido: o NeoForge acrescenta muitas vezes
    * argumentos no fim (modid, ExistingFileHelper...). Devolve o descritor com mais parametros, ou null.
    */
   static String prefixCandidate(String owner, String name, String desc, boolean inherited) {
      Type[] wanted = Type.getArgumentTypes(desc);
      Type wantedReturn = Type.getReturnType(desc);
      String best = null;
      int bestLength = -1;
      List<String> classes = new ArrayList<>();
      if (inherited) {
         Set<String> seen = new HashSet<>();
         ArrayDeque<String> queue = new ArrayDeque<>(List.of(owner));
         while (!queue.isEmpty()) {
            String c = queue.poll();
            Info i = seen.add(c) ? info(c) : null;
            if (i != null) {
               classes.add(c);
               if (i.superName() != null) {
                  queue.add(i.superName());
               }

               queue.addAll(List.of(i.interfaces()));
            }
         }
      } else {
         classes.add(owner);
      }

      for (String c : classes) {
         Info i = info(c);
         if (i == null) {
            continue;
         }

         for (String member : i.members()) {
            if (!member.startsWith(name + "(")) {
               continue;
            }

            String d = member.substring(name.length());
            Type[] args = Type.getArgumentTypes(d);
            if (args.length >= wanted.length || args.length <= bestLength || !Type.getReturnType(d).equals(wantedReturn)) {
               continue;
            }

            boolean prefix = true;
            for (int k = 0; k < args.length && prefix; k++) {
               prefix = args[k].equals(wanted[k]);
            }

            if (prefix) {
               best = d;
               bestLength = args.length;
            }
         }
      }

      return best;
   }

   /**
    * Os mixins do NeoBridge fazem as classes vanilla implementar as interfaces de extensao do NeoForge
    * (IBlockExtension...) e acrescentam metodos. Sem isto essas chamadas pareceriam em falta.
    */
   private static void loadMixinModel(MappingTree tree, String runtimeNs) {
      Map<String, Set<String>> itfs = new HashMap<>();
      Map<String, Set<String>> members = new HashMap<>();
      ClassLoader cl = ApiIndex.class.getClassLoader();
      try (InputStream in = cl.getResourceAsStream("neobridge.mixins.json")) {
         if (in == null) {
            return;
         }

         JsonObject config = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
         String pkg = config.get("package").getAsString().replace('.', '/');
         int rt = tree == null ? -1 : tree.getNamespaceId(runtimeNs);
         int mj = tree == null ? -1 : tree.getNamespaceId(Mappings.MOJMAP);
         for (String section : List.of("mixins", "client", "server")) {
            if (!(config.get(section) instanceof JsonArray list)) {
               continue;
            }

            for (JsonElement e : list) {
               String mixin = pkg + "/" + e.getAsString().replace('.', '/');
               try (InputStream cin = cl.getResourceAsStream(mixin + ".class")) {
                  if (cin == null) {
                     continue;
                  }

                  // no jar de producao as interfaces NeoForge estao relocadas; a analise dos mods usa os nomes originais
                  ClassNode node = new ClassNode();
                  new ClassReader(cin.readAllBytes()).accept(Relocation.restoring(node), ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
                  for (String target : mixinTargets(node)) {
                     String moj = toMojmap(tree, target, rt, mj);
                     for (String itf : node.interfaces) {
                        if (itf.startsWith("net/neoforged/")) {
                           itfs.computeIfAbsent(moj, k -> new HashSet<>()).add(itf);
                        }
                     }

                     for (MethodNode m : node.methods) {
                        if ((m.access & (org.objectweb.asm.Opcodes.ACC_PRIVATE | org.objectweb.asm.Opcodes.ACC_SYNTHETIC)) == 0 && !m.name.startsWith("<")) {
                           String desc = tree == null ? m.desc : tree.mapDesc(m.desc, rt, mj);
                           members.computeIfAbsent(moj, k -> new HashSet<>()).add(m.name + desc);
                        }
                     }

                     // campos que os mixins acrescentam (ex.: "pages" do ecra criativo, lido por @Accessor de outros mods)
                     for (FieldNode f : node.fields) {
                        String desc = tree == null ? f.desc : tree.mapDesc(f.desc, rt, mj);
                        members.computeIfAbsent(moj, k -> new HashSet<>()).add(f.name + ":" + desc);
                     }
                  }
               }
            }
         }
      } catch (IOException | RuntimeException e) {
         NeoBridge.LOG.debug("Indice de APIs: mixins do NeoBridge nao lidos", e);
      }

      injectedInterfaces = Map.copyOf(itfs);
      injectedMembers = Map.copyOf(members);
   }

   private static List<String> mixinTargets(ClassNode node) {
      List<String> out = new ArrayList<>();
      for (List<AnnotationNode> list : java.util.Arrays.asList(node.invisibleAnnotations, node.visibleAnnotations)) {
         if (list == null) {
            continue;
         }

         for (AnnotationNode a : list) {
            if (!"Lorg/spongepowered/asm/mixin/Mixin;".equals(a.desc) || a.values == null) {
               continue;
            }

            for (int i = 0; i + 1 < a.values.size(); i += 2) {
               Object v = a.values.get(i + 1);
               if (v instanceof List<?> values) {
                  for (Object o : values) {
                     if (o instanceof Type t) {
                        out.add(t.getInternalName());
                     } else if (o instanceof String s) {
                        out.add(s.replace('.', '/'));
                     }
                  }
               }
            }
         }
      }

      return out;
   }

   private static String toMojmap(MappingTree tree, String name, int rt, int mj) {
      if (tree == null || rt < 0 || mj < 0) {
         return name;
      }

      MappingTree.ClassMapping c = tree.getClass(name, rt);
      return c != null && c.getName(mj) != null ? c.getName(mj) : name;
   }
}
