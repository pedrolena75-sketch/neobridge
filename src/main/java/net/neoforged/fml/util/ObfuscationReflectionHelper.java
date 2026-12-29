/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml.util;

import dev.neobridge.loader.RuntimeNames;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/** Reflexao por nome Mojang: em producao os nomes sao traduzidos para os nomes intermediarios do Fabric. */
public final class ObfuscationReflectionHelper {
   private ObfuscationReflectionHelper() {
   }

   @SuppressWarnings("unchecked")
   public static <T, E> T getPrivateValue(Class<? super E> classToAccess, E instance, String fieldName) {
      try {
         return (T)findField(classToAccess, fieldName).get(instance);
      } catch (IllegalAccessException e) {
         throw new ObfuscationReflectionHelper.UnableToAccessFieldException(e);
      }
   }

   public static <T, E> void setPrivateValue(Class<? super T> classToAccess, T instance, E value, String fieldName) {
      try {
         findField(classToAccess, fieldName).set(instance, value);
      } catch (IllegalAccessException e) {
         throw new ObfuscationReflectionHelper.UnableToAccessFieldException(e);
      }
   }

   public static Method findMethod(Class<?> clazz, String methodName, Class<?>... parameterTypes) {
      try {
         Method m = clazz.getDeclaredMethod(RuntimeNames.method(clazz, methodName, parameterTypes), parameterTypes);
         m.setAccessible(true);
         return m;
      } catch (NoSuchMethodException e) {
         throw new ObfuscationReflectionHelper.UnableToFindMethodException(e);
      }
   }

   public static <T> Constructor<T> findConstructor(Class<T> clazz, Class<?>... parameterTypes) {
      try {
         Constructor<T> c = clazz.getDeclaredConstructor(parameterTypes);
         c.setAccessible(true);
         return c;
      } catch (NoSuchMethodException e) {
         throw new ObfuscationReflectionHelper.UnknownConstructorException(e.getMessage());
      }
   }

   public static <T> Field findField(Class<? super T> clazz, String fieldName) {
      try {
         Field f = clazz.getDeclaredField(RuntimeNames.field(clazz, fieldName));
         f.setAccessible(true);
         return f;
      } catch (NoSuchFieldException e) {
         throw new ObfuscationReflectionHelper.UnableToFindFieldException(e);
      }
   }

   public static class UnableToAccessFieldException extends RuntimeException {
      UnableToAccessFieldException(Exception e) {
         super(e);
      }
   }

   public static class UnableToFindFieldException extends RuntimeException {
      UnableToFindFieldException(Exception e) {
         super(e);
      }
   }

   public static class UnableToFindMethodException extends RuntimeException {
      public UnableToFindMethodException(Throwable failed) {
         super(failed);
      }
   }

   public static class UnknownConstructorException extends RuntimeException {
      public UnknownConstructorException(String message) {
         super(message);
      }
   }
}
