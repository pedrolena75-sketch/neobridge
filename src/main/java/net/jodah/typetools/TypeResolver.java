package net.jodah.typetools;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.util.HashMap;
import java.util.Map;

/** O Forge traz esta biblioteca e ha mods que a usam sem a trazer. Escrita de novo, so com o que eles chamam. */
public final class TypeResolver {
   /** O que se responde quando nao se consegue saber. */
   public static final class Unknown {
      private Unknown() {
      }
   }

   private TypeResolver() {
   }

   public static <T, S extends T> Class<?> resolveRawArgument(Class<T> type, Class<S> subType) {
      Class<?>[] all = resolveRawArguments(type, subType);
      return all == null || all.length == 0 ? Unknown.class : all[0];
   }

   public static <T, S extends T> Class<?>[] resolveRawArguments(Class<T> type, Class<S> subType) {
      TypeVariable<?>[] vars = type.getTypeParameters();
      Class<?>[] result = new Class<?>[vars.length];
      Map<TypeVariable<?>, Type> known = new HashMap<>();
      collect(subType, known);
      for (int i = 0; i < vars.length; i++) {
         result[i] = raw(known, vars[i]);
      }

      if (vars.length == 1 && result[0] == Unknown.class && subType.isSynthetic()) {
         result[0] = lambdaArgument(subType);
      }

      return result;
   }

   private static void collect(Class<?> c, Map<TypeVariable<?>, Type> known) {
      if (c == null) {
         return;
      }

      collect(c.getGenericSuperclass(), known);
      for (Type t : c.getGenericInterfaces()) {
         collect(t, known);
      }
   }

   private static void collect(Type t, Map<TypeVariable<?>, Type> known) {
      if (t instanceof ParameterizedType p && p.getRawType() instanceof Class<?> c) {
         TypeVariable<?>[] vars = c.getTypeParameters();
         for (int i = 0; i < vars.length; i++) {
            known.putIfAbsent(vars[i], p.getActualTypeArguments()[i]);
         }

         collect(c, known);
      } else if (t instanceof Class<?> c) {
         collect(c, known);
      }
   }

   private static Class<?> raw(Map<TypeVariable<?>, Type> known, Type t) {
      for (int i = 0; i < 32 && t instanceof TypeVariable<?>; i++) {
         t = known.get(t);
      }

      return t instanceof Class<?> c ? c : t instanceof ParameterizedType p && p.getRawType() instanceof Class<?> c ? c : Unknown.class;
   }

   /** Uma lambda nao guarda o tipo; o metodo que ela chama, guarda. */
   private static Class<?> lambdaArgument(Class<?> lambda) {
      try {
         Field unsafeField = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
         unsafeField.setAccessible(true);
         sun.misc.Unsafe unsafe = (sun.misc.Unsafe)unsafeField.get(null);
         Field trusted = MethodHandles.Lookup.class.getDeclaredField("IMPL_LOOKUP");
         MethodHandles.Lookup lookup = (MethodHandles.Lookup)unsafe.getObject(unsafe.staticFieldBase(trusted), unsafe.staticFieldOffset(trusted));
         Class<?> poolType = Class.forName("jdk.internal.reflect.ConstantPool");
         Object pool = lookup.findVirtual(Class.class, "getConstantPool", MethodType.methodType(poolType)).invoke(lambda);
         int size = (int)lookup.findVirtual(poolType, "getSize", MethodType.methodType(int.class)).invoke(pool);
         MethodHandle at = lookup.findVirtual(poolType, "getMemberRefInfoAt", MethodType.methodType(String[].class, int.class));
         for (int i = size - 1; i > 0; i--) {
            String[] ref;
            try {
               ref = (String[])at.invoke(pool, i);
            } catch (IllegalArgumentException notAReference) {
               continue;
            }

            if (ref[1].equals("<init>") || !ref[2].startsWith("(")) {
               continue;
            }

            MethodType called = MethodType.fromMethodDescriptorString(ref[2], lambda.getClassLoader());
            int n = called.parameterCount();
            return n > 0 ? called.wrap().parameterType(n - 1) : Class.forName(ref[0].replace('/', '.'), false, lambda.getClassLoader());
         }
      } catch (Throwable e) {
         dev.neobridge.NeoBridge.LOG.debug("Nao deu para saber o tipo de {}", lambda, e);
      }

      return Unknown.class;
   }
}
