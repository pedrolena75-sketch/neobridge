package dev.neobridge.compat;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Map;

/**
 * Se um mod reescreveu um metodo que o NeoForge acrescenta (onItemUseFirst num item, canConnectRedstone num bloco...).
 * So nesse caso o NeoBridge troca o comportamento do vanilla; tudo o resto, mods Fabric incluidos, fica como estava.
 */
public final class Overrides {
   /** nome do metodo -> se e publico na classe mais derivada que o declara */
   private static final ClassValue<Map<String, Boolean>> NAMES = new ClassValue<>() {
      @Override
      protected Map<String, Boolean> computeValue(Class<?> type) {
         Map<String, Boolean> names = new HashMap<>();
         collect(type, names);
         return names;
      }
   };

   private Overrides() {
   }

   public static boolean has(Object target, String method) {
      return NAMES.get(target.getClass()).getOrDefault(method, false);
   }

   /**
    * Um mod Fabric declarou o metodo sem ser publico (getBlockPathType do Oh The Biomes We've Gone): chama-lo pela interface
    * dava IllegalAccessError e fechava o mundo. No Fabric ninguem o chama, por isso o NeoBridge tambem nao.
    */
   public static boolean closed(Object target, String method) {
      return !NAMES.get(target.getClass()).getOrDefault(method, true);
   }

   private static void collect(Class<?> type, Map<String, Boolean> names) {
      if (type == null || type == Object.class || type.getName().startsWith("net.minecraft.") || type.getName().contains("net.neoforged.")) {
         return;
      }

      Map<String, Boolean> own = new HashMap<>();
      try {
         for (Method m : type.getDeclaredMethods()) {
            add(own, m.getName(), m.getModifiers());
         }
      } catch (LinkageError e) {
         // um metodo so-cliente num servidor: os nomes vem do ficheiro da classe, que nao carrega os tipos
         fromClassFile(type, own);
      }

      own.forEach(names::putIfAbsent);

      collect(type.getSuperclass(), names);
      for (Class<?> i : type.getInterfaces()) {
         collect(i, names);
      }
   }

   private static void add(Map<String, Boolean> names, String name, int access) {
      if (!Modifier.isPrivate(access)) {
         names.merge(name, Modifier.isPublic(access), Boolean::logicalOr);
      }
   }

   private static void fromClassFile(Class<?> type, Map<String, Boolean> names) {
      try (var in = type.getResourceAsStream("/" + type.getName().replace('.', '/') + ".class")) {
         if (in != null) {
            var node = new org.objectweb.asm.tree.ClassNode();
            new org.objectweb.asm.ClassReader(in.readAllBytes()).accept(node, org.objectweb.asm.ClassReader.SKIP_CODE);
            node.methods.forEach(m -> add(names, m.name, m.access));
         }
      } catch (java.io.IOException e) {
         dev.neobridge.NeoBridge.LOG.warn("Nao consegui ler os metodos de {}", type.getName(), e);
      }
   }
}
