package dev.neobridge.loader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Collection;
import java.util.Enumeration;
import java.util.Map;
import java.util.TreeMap;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.JarOutputStream;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.Remapper;

/**
 * As classes net.neoforged do NeoBridge vivem, no jar final, em dev.neobridge.nf.net.neoforged (o build.gradle reloca-as).
 * Mods Fabric trazem classes com os nomes verdadeiros do NeoForge: o Forge Config API Port (fml.config, ModConfigSpec),
 * a biblioteca de eventos do NeoForge, o CreativeCore (Dist/OnlyIn), e ha bibliotecas multiloader com mixins "a espera"
 * do NeoForge (o Yumi MC Core no DeferredRegister). Com um nome so para as duas, ganhava a do mod Fabric e os mods
 * NeoForge (ou o proprio NeoBridge) partiam. Relocadas, nada se cruza: os mods NeoForge traduzidos apontam para as do
 * NeoBridge e os mods Fabric continuam com as suas.
 */
public final class Relocation {
   public static final String NEOFORGE = "net/neoforged/";
   public static final String PREFIX = "dev/neobridge/nf/";
   private static final String DOTTED_PREFIX = "dev.neobridge.nf.";
   /** Jar de producao relocado; em desenvolvimento as classes do shim continuam em net.neoforged. */
   public static final boolean ACTIVE = Relocation.class.getClassLoader().getResource(PREFIX + "net/neoforged/bus/api/Event.class") != null;
   private static final Remapper RELOCATE = new Remapper() {
      @Override
      public String map(String internalName) {
         return relocate(internalName);
      }
   };
   private static final Remapper RESTORE = new Remapper() {
      @Override
      public String map(String internalName) {
         return original(internalName);
      }
   };

   private Relocation() {
   }

   public static String relocate(String internalName) {
      return ACTIVE && internalName.startsWith(NEOFORGE) ? PREFIX + internalName : internalName;
   }

   public static String original(String internalName) {
      return internalName.startsWith(PREFIX) ? internalName.substring(PREFIX.length()) : internalName;
   }

   /** Para mensagens: tira o prefixo de nomes com pontos ou barras. */
   public static String readable(String text) {
      return text == null || !text.contains("neobridge") ? text : text.replace(DOTTED_PREFIX, "").replace(PREFIX, "");
   }

   /** Le uma classe dos jars traduzidos com os nomes originais (net.neoforged), como se nao estivesse relocada. */
   public static ClassVisitor restoring(ClassVisitor delegate) {
      return new ClassRemapper(delegate, RESTORE);
   }

   /** O NeoBridge (ou o jogo) tem esta classe? Pelo nome original, relocada ou nao. */
   public static boolean exists(ClassLoader cl, String internalName) {
      return cl.getResource(relocate(internalName) + ".class") != null || cl.getResource(internalName + ".class") != null;
   }

   /** Bytes de uma classe do NeoBridge pelo nome original, onde quer que esteja (relocada ou nao). */
   public static InputStream resource(ClassLoader cl, String internalName) {
      InputStream in = cl.getResourceAsStream(relocate(internalName) + ".class");
      return in != null ? in : cl.getResourceAsStream(internalName + ".class");
   }

   /**
    * Classes net.neoforged que estes jars usam (e as que eles proprios definem), com o nome relocado: entram no
    * remapeamento dos mods NeoForge. Os nomes vem do bytecode (tipos, descritores, assinaturas, anotacoes).
    */
   public static Map<String, String> mappingsFor(Collection<Path> jars, Collection<String> extraDotted) {
      Map<String, String> out = new TreeMap<>();
      if (!ACTIVE) {
         return out;
      }

      Remapper recorder = new Remapper() {
         @Override
         public String map(String internalName) {
            if (internalName.startsWith(NEOFORGE)) {
               out.putIfAbsent(internalName, PREFIX + internalName);
            }

            return internalName;
         }
      };
      for (Path jar : jars) {
         try (JarFile file = new JarFile(jar.toFile())) {
            for (Enumeration<JarEntry> e = file.entries(); e.hasMoreElements(); ) {
               JarEntry entry = e.nextElement();
               if (entry.getName().endsWith(".class") && !entry.getName().startsWith("META-INF/")) {
                  try (InputStream in = file.getInputStream(entry)) {
                     byte[] bytes = in.readAllBytes();
                     // com um destino a serio: sem ele o ClassRemapper nao entra no codigo dos metodos e escapavam os nomes
                     // usados so la dentro (new / chamadas a classes NeoForge em falta, cujos stubs tambem sao relocados)
                     new ClassReader(bytes).accept(new ClassRemapper(new org.objectweb.asm.tree.ClassNode(), recorder), ClassReader.SKIP_FRAMES);
                     mixinTargetStrings(bytes, out);
                  } catch (RuntimeException ignored) {
                  }
               }
            }
         } catch (IOException ignored) {
         }
      }

      for (String dotted : extraDotted) {
         String name = dotted.replace('.', '/');
         if (name.startsWith(NEOFORGE)) {
            out.putIfAbsent(name, PREFIX + name);
         }
      }

      return out;
   }

   /** @Mixin(targets = "net.neoforged...") e texto, nao referencia de classe: tambem tem de ir para o nome relocado. */
   private static void mixinTargetStrings(byte[] bytes, Map<String, String> out) {
      if (!new String(bytes, java.nio.charset.StandardCharsets.ISO_8859_1).contains("Lorg/spongepowered/asm/mixin/Mixin;")) {
         return;
      }

      org.objectweb.asm.tree.ClassNode node = new org.objectweb.asm.tree.ClassNode();
      new ClassReader(bytes).accept(node, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
      for (java.util.List<org.objectweb.asm.tree.AnnotationNode> list : java.util.Arrays.asList(node.invisibleAnnotations, node.visibleAnnotations)) {
         if (list == null) {
            continue;
         }

         for (org.objectweb.asm.tree.AnnotationNode a : list) {
            if (!"Lorg/spongepowered/asm/mixin/Mixin;".equals(a.desc) || a.values == null) {
               continue;
            }

            for (int i = 0; i + 1 < a.values.size(); i += 2) {
               if ("targets".equals(a.values.get(i)) && a.values.get(i + 1) instanceof java.util.List<?> targets) {
                  for (Object t : targets) {
                     String name = String.valueOf(t).replace('.', '/');
                     if (name.startsWith(NEOFORGE)) {
                        out.putIfAbsent(name, PREFIX + name);
                     }
                  }
               }
            }
         }
      }
   }

   /** Reescreve um jar gerado pelo NeoBridge (classes vazias) para os nomes relocados. */
   public static void relocateJar(Path jar) throws IOException {
      if (!ACTIVE || !Files.exists(jar)) {
         return;
      }

      Path tmp = jar.resolveSibling(jar.getFileName() + ".tmp");
      try (JarFile in = new JarFile(jar.toFile()); OutputStream fileOut = new java.io.BufferedOutputStream(Files.newOutputStream(tmp), 1 << 16); JarOutputStream out = new JarOutputStream(fileOut)) {
         for (Enumeration<JarEntry> e = in.entries(); e.hasMoreElements(); ) {
            JarEntry entry = e.nextElement();
            byte[] bytes;
            try (InputStream stream = in.getInputStream(entry)) {
               bytes = stream.readAllBytes();
            }

            String name = entry.getName();
            if (name.endsWith(".class")) {
               ClassWriter writer = new ClassWriter(0);
               new ClassReader(bytes).accept(new ClassRemapper(writer, RELOCATE), 0);
               bytes = writer.toByteArray();
               name = relocate(name.substring(0, name.length() - 6)) + ".class";
            }

            out.putNextEntry(new JarEntry(name));
            out.write(bytes);
            out.closeEntry();
         }
      }

      Files.move(tmp, jar, StandardCopyOption.REPLACE_EXISTING);
   }
}
