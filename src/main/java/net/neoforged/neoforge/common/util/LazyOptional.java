/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.common.util;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * O LazyOptional do Forge, que o NeoForge deixou cair. E um valor que so se calcula quando alguem o pede e que pode
 * deixar de valer (invalidate). Os mods Forge usam-no em todo o lado, sobretudo com as capabilities; existir aqui faz
 * com que o codigo deles ligue e corra, mesmo onde a capability por tras nao esta emulada: nesse caso fica vazio.
 */
public class LazyOptional<T> {
   private static final LazyOptional<Void> EMPTY = new LazyOptional<>(null);
   private final NonNullSupplier<T> supplier;
   private final java.util.List<NonNullConsumer<LazyOptional<T>>> listeners = new java.util.ArrayList<>();
   private T value;
   private boolean resolved;
   private boolean valid = true;

   private LazyOptional(NonNullSupplier<T> supplier) {
      this.supplier = supplier;
   }

   public static <T> LazyOptional<T> of(NonNullSupplier<T> supplier) {
      return supplier == null ? empty() : new LazyOptional<>(supplier);
   }

   @SuppressWarnings("unchecked")
   public static <T> LazyOptional<T> empty() {
      return (LazyOptional<T>)EMPTY;
   }

   private synchronized T value() {
      if (this.supplier == null || !this.valid) {
         return null;
      }

      if (!this.resolved) {
         this.value = this.supplier.get();
         this.resolved = true;
      }

      return this.value;
   }

   public boolean isPresent() {
      return this.value() != null;
   }

   public void ifPresent(NonNullConsumer<? super T> consumer) {
      T v = this.value();
      if (v != null) {
         consumer.accept(v);
      }
   }

   public <U> LazyOptional<U> map(NonNullFunction<? super T, ? extends U> mapper) {
      T v = this.value();
      if (v == null) {
         return empty();
      }

      U mapped = mapper.apply(v);
      return mapped == null ? empty() : of(() -> mapped);
   }

   /** O nome antigo do map. */
   public <U> LazyOptional<U> lazyMap(NonNullFunction<? super T, ? extends U> mapper) {
      return this.map(mapper);
   }

   public LazyOptional<T> filter(NonNullPredicate<? super T> predicate) {
      T v = this.value();
      return v != null && predicate.test(v) ? this : empty();
   }

   public Optional<T> resolve() {
      return Optional.ofNullable(this.value());
   }

   public T orElse(T other) {
      T v = this.value();
      return v != null ? v : other;
   }

   public T orElseGet(NonNullSupplier<? extends T> other) {
      T v = this.value();
      return v != null ? v : other.get();
   }

   public <X extends Throwable> T orElseThrow(Supplier<? extends X> exception) throws X {
      T v = this.value();
      if (v == null) {
         throw exception.get();
      }

      return v;
   }

   @SuppressWarnings("unchecked")
   public <X> LazyOptional<X> cast() {
      return (LazyOptional<X>)this;
   }

   public void ifPresentOrElse(NonNullConsumer<? super T> consumer, Runnable otherwise) {
      T v = this.value();
      if (v != null) {
         consumer.accept(v);
      } else {
         otherwise.run();
      }
   }

   /** Para saberem quando o valor deixa de valer (ex.: o bloco foi partido). */
   public void addListener(NonNullConsumer<LazyOptional<T>> listener) {
      if (this == EMPTY) {
         return;
      }

      synchronized (this) {
         if (this.valid) {
            this.listeners.add(listener);
            return;
         }
      }

      listener.accept(this);
   }

   public void invalidate() {
      java.util.List<NonNullConsumer<LazyOptional<T>>> toCall;
      synchronized (this) {
         if (!this.valid) {
            return;
         }

         this.valid = false;
         this.resolved = true;
         this.value = null;
         toCall = java.util.List.copyOf(this.listeners);
         this.listeners.clear();
      }

      for (NonNullConsumer<LazyOptional<T>> listener : toCall) {
         listener.accept(this);
      }
   }
}
