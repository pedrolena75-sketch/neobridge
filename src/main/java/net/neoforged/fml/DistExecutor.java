/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.fml;

import java.util.concurrent.Callable;
import java.util.function.Supplier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;

/** Correr codigo so de um dos lados. Os "safe" do Forge so verificam a lambda em desenvolvimento; aqui sao iguais. */
public final class DistExecutor {
   private DistExecutor() {
   }

   public static <T> T callWhenOn(Dist dist, Supplier<Callable<T>> toRun) {
      return unsafeCallWhenOn(dist, toRun);
   }

   public static <T> T unsafeCallWhenOn(Dist dist, Supplier<Callable<T>> toRun) {
      return dist == FMLEnvironment.dist ? call(toRun.get()) : null;
   }

   public static <T> T safeCallWhenOn(Dist dist, Supplier<SafeCallable<T>> toRun) {
      return dist == FMLEnvironment.dist ? call(toRun.get()) : null;
   }

   public static void runWhenOn(Dist dist, Supplier<Runnable> toRun) {
      unsafeRunWhenOn(dist, toRun);
   }

   public static void unsafeRunWhenOn(Dist dist, Supplier<Runnable> toRun) {
      if (dist == FMLEnvironment.dist) {
         toRun.get().run();
      }
   }

   public static void safeRunWhenOn(Dist dist, Supplier<SafeRunnable> toRun) {
      if (dist == FMLEnvironment.dist) {
         toRun.get().run();
      }
   }

   public static <T> T runForDist(Supplier<Supplier<T>> client, Supplier<Supplier<T>> server) {
      return unsafeRunForDist(client, server);
   }

   public static <T> T unsafeRunForDist(Supplier<Supplier<T>> client, Supplier<Supplier<T>> server) {
      return (FMLEnvironment.dist == Dist.CLIENT ? client : server).get().get();
   }

   public static <T> T safeRunForDist(Supplier<SafeSupplier<T>> client, Supplier<SafeSupplier<T>> server) {
      return (FMLEnvironment.dist == Dist.CLIENT ? client : server).get().get();
   }

   private static <T> T call(Callable<T> callable) {
      try {
         return callable.call();
      } catch (Exception e) {
         throw new RuntimeException(e);
      }
   }

   public interface SafeReferent {
   }

   public interface SafeCallable<T> extends SafeReferent, Callable<T>, java.io.Serializable {
   }

   public interface SafeSupplier<T> extends SafeReferent, Supplier<T>, java.io.Serializable {
   }

   public interface SafeRunnable extends SafeReferent, Runnable, java.io.Serializable {
   }
}
