/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.jarjar.nio.util;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/** Vem com o carregador do NeoForge; ha mods que a usam (Health Indicators). */
public class Lazy<T> {
   private Supplier<T> source;
   private T value;

   private Lazy(Supplier<T> source) {
      this.source = source;
   }

   public static <T> Lazy<T> of() {
      return new Lazy<>(() -> null);
   }

   public static <T> Lazy<T> of(T value) {
      return new Lazy<>(() -> value);
   }

   public static <T> Lazy<T> of(Supplier<T> source) {
      return new Lazy<>(source);
   }

   public synchronized T get() {
      if (this.source != null) {
         this.value = this.source.get();
         this.source = null;
      }

      return this.value;
   }

   public void ifPresent(Consumer<T> consumer) {
      T v = this.get();
      if (v != null) {
         consumer.accept(v);
      }
   }

   public <R> Lazy<R> map(Function<T, R> mapper) {
      return of((Supplier<R>)() -> {
         T v = this.get();
         return v == null ? null : mapper.apply(v);
      });
   }

   public T orElse(T other) {
      T v = this.get();
      return v == null ? other : v;
   }
}
