package dev.neobridge.loader;

import dev.neobridge.NeoBridge;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Set;
import java.util.TreeSet;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.JarOutputStream;
import net.fabricmc.mappingio.tree.MappingTree;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;

/**
 * Algumas classes NeoForge do NeoBridge estendem classes da Fabric API (ex.: o FakePlayer do NeoForge e um FakePlayer
 * da Fabric, para mods Fabric o reconhecerem). O remapeador trabalha em nomes Mojang e nao conhecia essas classes:
 * metodos herdados do Minecraft por subclasses dos mods (DeployerFakePlayer.setPos do Create) ficavam sem traduzir.
 * Aqui gera-se um jar so com a hierarquia dessas classes da Fabric API (pais em nomes Mojang), para o classpath.
 */
final class FabricHierarchy {
   private FabricHierarchy() {
   }

   static Path generate(Path cacheDir, Path shim, MappingTree tree, String runtimeNs) throws IOException {
      Set<String> roots = new TreeSet<>();
      try (JarFile jar = new JarFile(shim.toFile())) {
         Enumeration<JarEntry> entries = jar.entries();
         while (entries.hasMoreElements()) {
            JarEntry e = entries.nextElement();
            if (!e.getName().endsWith(".class")) {
               continue;
            }

            try (InputStream in = jar.getInputStream(e)) {
               ClassReader r = new ClassReader(in.readAllBytes());
               addFabric(roots, r.getSuperName());
               for (String itf : r.getInterfaces()) {
                  addFabric(roots, itf);
               }
            }
         }
      }

      int rt = tree.getNamespaceId(runtimeNs);
      int mj = tree.getNamespaceId(Mappings.MOJMAP);
      Path out = cacheDir.resolve("fabric-hierarchy-mojmap.jar");
      Set<String> done = new HashSet<>();
      ArrayDeque<String> queue = new ArrayDeque<>(roots);
      try (OutputStream fo = new java.io.BufferedOutputStream(Files.newOutputStream(out), 1 << 16); JarOutputStream jar = new JarOutputStream(fo)) {
         while (!queue.isEmpty()) {
            String name = queue.poll();
            if (!done.add(name)) {
               continue;
            }

            byte[] bytes;
            try (InputStream in = FabricHierarchy.class.getClassLoader().getResourceAsStream(name + ".class")) {
               if (in == null) {
                  continue;
               }

               bytes = in.readAllBytes();
            }

            ClassReader r = new ClassReader(bytes);
            String superName = toMojmap(tree, r.getSuperName(), rt, mj);
            String[] interfaces = r.getInterfaces().clone();
            for (int i = 0; i < interfaces.length; i++) {
               interfaces[i] = toMojmap(tree, interfaces[i], rt, mj);
               addFabric(queue, interfaces[i]);
            }

            addFabric(queue, superName);
            ClassWriter cw = new ClassWriter(0);
            cw.visit(Opcodes.V21, r.getAccess(), name, null, superName, interfaces);
            cw.visitEnd();
            jar.putNextEntry(new JarEntry(name + ".class"));
            jar.write(cw.toByteArray());
            jar.closeEntry();
         }
      }

      if (!done.isEmpty()) {
         NeoBridge.LOG.debug("Hierarquia da Fabric API para o remapeador: {}", done);
      }

      return out;
   }

   private static void addFabric(java.util.Collection<String> out, String name) {
      if (name != null && name.startsWith("net/fabricmc/")) {
         out.add(name);
      }
   }

   private static String toMojmap(MappingTree tree, String name, int rt, int mj) {
      if (name == null) {
         return null;
      }

      MappingTree.ClassMapping c = tree.getClass(name, rt);
      return c != null && c.getName(mj) != null ? c.getName(mj) : name;
   }
}
