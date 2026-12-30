package dev.neobridge.compat;

import dev.neobridge.loader.RuntimeNames;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Reflexao com os nomes oficiais do jogo: primeiro o nome dado, depois o que ele tem no Fabric.
 * Fora do VanillaStatics de proposito: os plugins de mixin usam isto antes de o jogo se poder carregar.
 */
public final class Reflections {
   private Reflections() {
   }

   public static Class<?> forName(String name) throws ClassNotFoundException {
      return forName(name, true, Reflections.class.getClassLoader());
   }

   public static Class<?> forName(String name, boolean initialize, ClassLoader loader) throws ClassNotFoundException {
      try {
         return Class.forName(name, initialize, loader);
      } catch (ClassNotFoundException e) {
         String runtime = RuntimeNames.type(name);
         if (runtime.equals(name)) {
            throw e;
         }

         return Class.forName(runtime, initialize, loader);
      }
   }

   public static Field getDeclaredField(Class<?> owner, String name) throws NoSuchFieldException {
      try {
         return owner.getDeclaredField(name);
      } catch (NoSuchFieldException e) {
         String runtime = RuntimeNames.field(owner, name);
         if (runtime == null || runtime.equals(name)) {
            throw e;
         }

         return owner.getDeclaredField(runtime);
      }
   }

   public static Field getField(Class<?> owner, String name) throws NoSuchFieldException {
      try {
         return owner.getField(name);
      } catch (NoSuchFieldException e) {
         String runtime = RuntimeNames.field(owner, name);
         if (runtime == null || runtime.equals(name)) {
            throw e;
         }

         return owner.getField(runtime);
      }
   }

   public static Method getDeclaredMethod(Class<?> owner, String name, Class<?>... types) throws NoSuchMethodException {
      try {
         return owner.getDeclaredMethod(name, types);
      } catch (NoSuchMethodException e) {
         String runtime = RuntimeNames.method(owner, name, types);
         if (runtime == null || runtime.equals(name)) {
            throw e;
         }

         return owner.getDeclaredMethod(runtime, types);
      }
   }

   public static Method getMethod(Class<?> owner, String name, Class<?>... types) throws NoSuchMethodException {
      try {
         return owner.getMethod(name, types);
      } catch (NoSuchMethodException e) {
         String runtime = RuntimeNames.method(owner, name, types);
         if (runtime == null || runtime.equals(name)) {
            throw e;
         }

         return owner.getMethod(runtime, types);
      }
   }
}
