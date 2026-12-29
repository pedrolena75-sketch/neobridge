package dev.neobridge.loader;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import net.fabricmc.mappingio.tree.MappingTree;
import net.fabricmc.tinyremapper.IMappingProvider;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * No NeoForge, um access transformer que alarga um metodo privado do jogo deixa os mods sobrepo-lo (o CCShaderInstance do
 * CodeChickenLib sobrepoe o ShaderInstance.parseUniformNode para criar os seus uniforms). O tiny-remapper nao propaga nomes
 * a partir de metodos privados, por isso esses metodos ficavam com o nome Mojang e nunca eram chamados (os shaders do
 * Brandon's Core e do Draconic davam ClassCastException). Aqui cada um recebe o nome de execucao do metodo que sobrepoe.
 */
final class AtOverrides {
   /** Privados no jogo que o proprio NeoBridge abre para os mods sobreporem ("extendable" em neobridge.accesswidener). */
   private static final Map<String, Set<String>> OWN = Map.of(
      "net/minecraft/client/gui/components/DebugScreenOverlay", Set.of("renderLines(Lnet/minecraft/client/gui/GuiGraphics;Ljava/util/List;Z)V"),
      "net/minecraft/client/gui/screens/inventory/AbstractContainerScreen",
      Set.of("renderSlotHighlightBack(Lnet/minecraft/client/gui/GuiGraphics;)V", "renderSlotHighlightFront(Lnet/minecraft/client/gui/GuiGraphics;)V"),
      "net/minecraft/client/renderer/entity/layers/HumanoidArmorLayer",
      Set.of("getArmorModel(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;Lnet/minecraft/world/entity/EquipmentSlot;)Lnet/minecraft/client/model/HumanoidModel;")
   );

   private AtOverrides() {
   }

   /**
    * @param atJars jars cujos access transformers contam (os de todos os mods valem para todos, como no NeoForge)
    * @param modJars os mods a traduzir, em nomes Mojang
    * @param gameJars o jogo em nomes Mojang
    */
   static Map<IMappingProvider.Member, String> find(Collection<Path> atJars, Collection<Path> modJars, Collection<Path> gameJars, MappingTree tree, String runtimeNs)
      throws IOException {
      Map<IMappingProvider.Member, String> out = new HashMap<>();
      Map<String, Set<String>> widened = widenedMethods(atJars);
      Map<String, ClassNode> modClasses = new HashMap<>();
      Map<Path, List<String>> byJar = new HashMap<>();
      for (Path jar : modJars) {
         Set<String> before = new HashSet<>(modClasses.keySet());
         readClasses(jar, modClasses);
         byJar.put(jar, modClasses.keySet().stream().filter(c -> !before.contains(c)).toList());
      }

      try (GameClasses game = new GameClasses(gameJars)) {
         interfacesImplementedByGame(modClasses, game, tree, runtimeNs, out);
         for (Map.Entry<Path, List<String>> jar : byJar.entrySet()) {
            bridgeSplitNames(jar.getKey(), jar.getValue(), modClasses, game, tree, runtimeNs, out);
         }

         for (ClassNode cls : modClasses.values()) {
            for (MethodNode m : cls.methods) {
               if ((m.access & (Opcodes.ACC_STATIC | Opcodes.ACC_PRIVATE)) != 0 || m.name.startsWith("<")) {
                  continue;
               }

               String key = m.name + m.desc;
               String sup = cls.superName;
               while (sup != null) {
                  Set<String> methods = widened.get(sup);
                  if (methods != null && methods.contains(key) && game.isPrivate(sup, m.name, m.desc)) {
                     String[] mapped = AccessTransformerBridge.mapMethod(tree, sup, m.name, m.desc, runtimeNs);
                     if (mapped != null && !mapped[0].equals(m.name)) {
                        out.put(new IMappingProvider.Member(cls.name, m.name, m.desc), mapped[0]);
                     }

                     break;
                  }

                  ClassNode modSuper = modClasses.get(sup);
                  sup = modSuper != null ? modSuper.superName : game.superName(sup);
               }
            }
         }
      }

      return out;
   }

   /**
    * Interface de um mod cujo metodo e implementado por um metodo do jogo herdado: o Level getLevel() de uma interface do
    * Mekanism e o BlockEntity.getLevel() da classe que a implementa. Nos nomes Mojang coincidem; depois de traduzir, o do
    * jogo passa a method_10997 e o da interface ficava getLevel (AbstractMethodError com a maquina a trabalhar). O metodo
    * da interface recebe o nome de execucao do metodo do jogo; as outras classes que o implementem seguem-no.
    */
   private static void interfacesImplementedByGame(
      Map<String, ClassNode> modClasses, GameClasses game, MappingTree tree, String runtimeNs, Map<IMappingProvider.Member, String> out
   ) {
      for (ClassNode cls : modClasses.values()) {
         if ((cls.access & Opcodes.ACC_INTERFACE) != 0 || cls.interfaces.isEmpty()) {
            continue;
         }

         String root = cls.superName;
         while (root != null && modClasses.containsKey(root)) {
            root = modClasses.get(root).superName;
         }

         if (root == null || root.equals("java/lang/Object") || game.get(root) == null) {
            continue;
         }

         Set<String> seen = new HashSet<>();
         java.util.ArrayDeque<String> queue = new java.util.ArrayDeque<>(cls.interfaces);
         while (!queue.isEmpty()) {
            String name = queue.poll();
            ClassNode itf = modClasses.get(name);
            if (itf == null || !seen.add(name)) {
               continue;
            }

            queue.addAll(itf.interfaces);
            for (MethodNode m : itf.methods) {
               if ((m.access & (Opcodes.ACC_STATIC | Opcodes.ACC_PRIVATE)) != 0 || m.name.startsWith("<")) {
                  continue;
               }

               String owner = game.declaring(root, m.name, m.desc);
               String[] mapped = owner == null ? null : AccessTransformerBridge.mapMethod(tree, owner, m.name, m.desc, runtimeNs);
               if (mapped != null && !mapped[0].equals(m.name)) {
                  out.put(new IMappingProvider.Member(itf.name, m.name, m.desc), mapped[0]);
               }
            }
         }
      }
   }

   /**
    * Metodos com o mesmo nome Mojang em tipos do jogo sem relacao entre si tem nomes de execucao diferentes: o getItem(int) do
    * Container e o do RecipeInput. Uma classe de um mod que herda um do SimpleContainer e implementa o outro ficava sem ele
    * (AbstractMethodError ao procurar a receita: Environmental Accumulator do EvilCraft). Ganha um metodo que chama o herdado.
    * shortcut: se a propria classe do mod declarar o metodo o tiny-remapper escolhe um dos nomes; acrescentar quando aparecer um caso.
    */
   private static void bridgeSplitNames(
      Path jar, List<String> names, Map<String, ClassNode> modClasses, GameClasses game, MappingTree tree, String runtimeNs,
      Map<IMappingProvider.Member, String> out
   ) throws IOException {
      Map<String, Map<String, MethodNode>> bridges = new HashMap<>();
      for (String name : names) {
         ClassNode cls = modClasses.get(name);
         if ((cls.access & Opcodes.ACC_INTERFACE) != 0 || cls.interfaces.isEmpty() || "java/lang/Object".equals(cls.superName)) {
            continue;
         }

         Set<String> inherited = supertypes(cls.superName, modClasses, game);
         for (String itf : supertypes(cls.interfaces, modClasses, game)) {
            ClassNode node = inherited.contains(itf) || modClasses.containsKey(itf) ? null : game.get(itf);
            if (node == null) {
               continue;
            }

            for (MethodNode m : node.methods) {
               if ((m.access & (Opcodes.ACC_STATIC | Opcodes.ACC_PRIVATE)) != 0 || declares(cls, m) || !concrete(cls.superName, m, modClasses, game)) {
                  continue;
               }

               String[] wanted = AccessTransformerBridge.mapMethod(tree, itf, m.name, m.desc, runtimeNs);
               String own = null;
               for (String type : inherited) {
                  ClassNode t = own != null || modClasses.containsKey(type) ? null : game.get(type);
                  String[] mapped = t == null || !declares(t, m) ? null : AccessTransformerBridge.mapMethod(tree, type, m.name, m.desc, runtimeNs);
                  own = mapped == null ? own : mapped[0];
               }

               if (wanted != null && own != null && !wanted[0].equals(own)) {
                  bridges.computeIfAbsent(name, k -> new HashMap<>()).put(wanted[0], m);
                  out.put(new IMappingProvider.Member(name, "neobridge$" + wanted[0], m.desc), wanted[0]);
               }
            }
         }
      }

      if (bridges.isEmpty()) {
         return;
      }

      try (java.nio.file.FileSystem zip = java.nio.file.FileSystems.newFileSystem(jar)) {
         for (Map.Entry<String, Map<String, MethodNode>> e : bridges.entrySet()) {
            Path file = zip.getPath(e.getKey() + ".class");
            ClassReader reader = new ClassReader(java.nio.file.Files.readAllBytes(file));
            org.objectweb.asm.ClassWriter writer = new org.objectweb.asm.ClassWriter(reader, org.objectweb.asm.ClassWriter.COMPUTE_MAXS);
            reader.accept(writer, 0);
            e.getValue().forEach((runtimeName, m) -> {
               org.objectweb.asm.commons.GeneratorAdapter g = new org.objectweb.asm.commons.GeneratorAdapter(
                  writer.visitMethod(Opcodes.ACC_PUBLIC, "neobridge$" + runtimeName, m.desc, null, null), Opcodes.ACC_PUBLIC, "neobridge$" + runtimeName, m.desc
               );
               g.loadThis();
               g.loadArgs();
               g.visitMethodInsn(Opcodes.INVOKEVIRTUAL, reader.getSuperName(), m.name, m.desc, false);
               g.returnValue();
               g.endMethod();
            });
            writer.visitEnd();
            java.nio.file.Files.write(file, writer.toByteArray());
         }
      }
   }

   private static Set<String> supertypes(String name, Map<String, ClassNode> modClasses, GameClasses game) {
      return supertypes(List.of(name), modClasses, game);
   }

   /** Os tipos dados e todos os que estao acima deles, das classes para as interfaces. */
   private static Set<String> supertypes(List<String> names, Map<String, ClassNode> modClasses, GameClasses game) {
      Set<String> seen = new java.util.LinkedHashSet<>();
      java.util.ArrayDeque<String> queue = new java.util.ArrayDeque<>(names);
      while (!queue.isEmpty()) {
         String name = queue.poll();
         ClassNode node = !seen.add(name) ? null : modClasses.containsKey(name) ? modClasses.get(name) : game.get(name);
         if (node != null) {
            if (node.superName != null) {
               queue.addFirst(node.superName);
            }

            queue.addAll(node.interfaces);
         }
      }

      return seen;
   }

   private static boolean declares(ClassNode cls, MethodNode method) {
      return cls.methods.stream().anyMatch(m -> m.name.equals(method.name) && m.desc.equals(method.desc));
   }

   /** Alguma classe (nao interface), de name para cima, tem o metodo com codigo e herdavel? */
   private static boolean concrete(String name, MethodNode method, Map<String, ClassNode> modClasses, GameClasses game) {
      for (String c = name; c != null; ) {
         ClassNode node = modClasses.containsKey(c) ? modClasses.get(c) : game.get(c);
         if (node == null) {
            return false;
         }

         for (MethodNode m : node.methods) {
            if (m.name.equals(method.name) && m.desc.equals(method.desc)) {
               return (m.access & (Opcodes.ACC_ABSTRACT | Opcodes.ACC_STATIC | Opcodes.ACC_PRIVATE)) == 0;
            }
         }

         c = node.superName;
      }

      return false;
   }

   /** dono -> nome+descritor dos metodos que algum AT torna public/protected (os construtores nao se sobrepoem). */
   private static Map<String, Set<String>> widenedMethods(Collection<Path> jars) throws IOException {
      Map<String, Set<String>> widened = new HashMap<>();
      OWN.forEach((owner, methods) -> widened.put(owner, new HashSet<>(methods)));
      for (Path jar : jars) {
         try (ZipFile zip = new ZipFile(jar.toFile())) {
            for (String raw : AccessTransformerBridge.read(zip)) {
               String line = (raw.contains("#") ? raw.substring(0, raw.indexOf('#')) : raw).trim();
               String[] parts = line.split("\\s+");
               if (parts.length >= 3 && parts[2].indexOf('(') > 0 && !parts[2].startsWith("<")
                  && (parts[0].startsWith("public") || parts[0].startsWith("protected"))) {
                  widened.computeIfAbsent(parts[1].replace('.', '/'), k -> new HashSet<>()).add(parts[2]);
               }
            }
         }
      }

      return widened;
   }

   private static void readClasses(Path jar, Map<String, ClassNode> into) throws IOException {
      try (ZipFile zip = new ZipFile(jar.toFile())) {
         for (ZipEntry e : java.util.Collections.list(zip.entries())) {
            if (e.getName().endsWith(".class") && !e.getName().startsWith("META-INF/")) {
               try (InputStream in = zip.getInputStream(e)) {
                  ClassNode node = new ClassNode();
                  new ClassReader(in.readAllBytes()).accept(node, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
                  into.putIfAbsent(node.name, node);
               } catch (RuntimeException ignored) {
               }
            }
         }
      }
   }

   /** Classes do jogo lidas a pedido (so as que estao acima de classes de mods). */
   private static final class GameClasses implements AutoCloseable {
      private final List<ZipFile> jars = new ArrayList<>();
      private final Map<String, ClassNode> cache = new HashMap<>();

      GameClasses(Collection<Path> paths) throws IOException {
         for (Path p : paths) {
            this.jars.add(new ZipFile(p.toFile()));
         }
      }

      String superName(String name) {
         ClassNode node = this.get(name);
         return node == null ? null : node.superName;
      }

      boolean isPrivate(String owner, String name, String desc) {
         ClassNode node = this.get(owner);
         if (node != null) {
            for (MethodNode m : node.methods) {
               if (m.name.equals(name) && m.desc.equals(desc)) {
                  return (m.access & Opcodes.ACC_PRIVATE) != 0 && (m.access & Opcodes.ACC_STATIC) == 0;
               }
            }
         }

         return false;
      }

      /** A classe ou interface do jogo, a partir de name, que declara o metodo (herdavel) ou null. */
      String declaring(String name, String method, String desc) {
         ClassNode node = name == null ? null : this.get(name);
         if (node == null) {
            return null;
         }

         for (MethodNode m : node.methods) {
            if (m.name.equals(method) && m.desc.equals(desc) && (m.access & (Opcodes.ACC_STATIC | Opcodes.ACC_PRIVATE)) == 0) {
               return name;
            }
         }

         String found = this.declaring(node.superName, method, desc);
         for (int i = 0; found == null && i < node.interfaces.size(); i++) {
            found = this.declaring(node.interfaces.get(i), method, desc);
         }

         return found;
      }

      private ClassNode get(String name) {
         if (this.cache.containsKey(name)) {
            return this.cache.get(name);
         }

         ClassNode node = null;
         for (ZipFile jar : this.jars) {
            ZipEntry e = jar.getEntry(name + ".class");
            if (e != null) {
               try (InputStream in = jar.getInputStream(e)) {
                  node = new ClassNode();
                  new ClassReader(in.readAllBytes()).accept(node, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
               } catch (IOException | RuntimeException ignored) {
                  node = null;
               }

               break;
            }
         }

         this.cache.put(name, node);
         return node;
      }

      @Override
      public void close() throws IOException {
         for (ZipFile jar : this.jars) {
            jar.close();
         }
      }
   }
}
