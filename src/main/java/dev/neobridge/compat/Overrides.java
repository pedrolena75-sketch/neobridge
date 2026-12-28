package dev.neobridge.compat;

import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Set;

/**
 * Se um mod reescreveu um metodo que o NeoForge acrescenta (onItemUseFirst num item, canConnectRedstone num bloco...).
 * So nesse caso o NeoBridge troca o comportamento do vanilla; tudo o resto, mods Fabric incluidos, fica como estava.
 */
public final class Overrides {
   private static final ClassValue<Set<String>> NAMES = new ClassValue<>() {
      @Override
      protected Set<String> computeValue(Class<?> type) {
         Set<String> names = new HashSet<>();
         collect(type, names);
         return names;
      }
   };

   private Overrides() {
   }

   public static boolean has(Object target, String method) {
      return NAMES.get(target.getClass()).contains(method);
   }

   private static void collect(Class<?> type, Set<String> names) {
      if (type == null || type == Object.class || type.getName().startsWith("net.minecraft.") || type.getName().contains("net.neoforged.")) {
         return;
      }

      try {
         for (Method m : type.getDeclaredMethods()) {
            names.add(m.getName());
         }
      } catch (LinkageError e) {
         // um metodo so-cliente num servidor: os nomes vem do ficheiro da classe, que nao carrega os tipos
         fromClassFile(type, names);
      }

      collect(type.getSuperclass(), names);
      for (Class<?> i : type.getInterfaces()) {
         collect(i, names);
      }
   }

   private static void fromClassFile(Class<?> type, Set<String> names) {
      try (var in = type.getResourceAsStream("/" + type.getName().replace('.', '/') + ".class")) {
         if (in != null) {
            var node = new org.objectweb.asm.tree.ClassNode();
            new org.objectweb.asm.ClassReader(in.readAllBytes()).accept(node, org.objectweb.asm.ClassReader.SKIP_CODE);
            node.methods.forEach(m -> names.add(m.name));
         }
      } catch (java.io.IOException e) {
         dev.neobridge.NeoBridge.LOG.warn("Nao consegui ler os metodos de {}", type.getName(), e);
      }
   }
}
