/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.fml;

import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public final class OptionalMod<T> {
   private final String modId;
   private T value;
   private boolean searched;
   private static final OptionalMod<?> EMPTY = new OptionalMod(true);

   public static <M> OptionalMod<M> of(String modId) {
      return new OptionalMod(modId);
   }

   private static <T> OptionalMod<T> empty() {
      return (OptionalMod<T>)EMPTY;
   }

   private OptionalMod(boolean searched) {
      this.searched = searched;
      this.modId = "";
   }

   private OptionalMod(String modId) {
      this.modId = modId;
   }

   private T getValue() {
      if (!this.searched) {
         this.value = (T)ModList.get().getModObjectById(this.modId).orElse(null);
         this.searched = true;
      }

      return this.value;
   }

   public T get() {
      if (this.getValue() == null) {
         throw new NoSuchElementException("No value present");
      } else {
         return this.getValue();
      }
   }

   public String getModId() {
      return this.modId;
   }

   public boolean isPresent() {
      return this.getValue() != null;
   }

   public void ifPresent(Consumer<? super T> consumer) {
      if (this.getValue() != null) {
         consumer.accept(this.getValue());
      }
   }

   public OptionalMod<T> filter(Predicate<? super T> predicate) {
      Objects.requireNonNull(predicate);
      if (!this.isPresent()) {
         return this;
      } else {
         return predicate.test(this.getValue()) ? this : empty();
      }
   }

   public <U> Optional<U> map(Function<? super T, ? extends U> mapper) {
      Objects.requireNonNull(mapper);
      return !this.isPresent() ? Optional.empty() : Optional.ofNullable(mapper.apply(this.getValue()));
   }

   public <U> Optional<U> flatMap(Function<? super T, Optional<U>> mapper) {
      Objects.requireNonNull(mapper);
      return !this.isPresent() ? Optional.empty() : Objects.requireNonNull(mapper.apply(this.getValue()));
   }

   public T orElse(T other) {
      return this.getValue() != null ? this.getValue() : other;
   }

   public T orElseGet(Supplier<? extends T> other) {
      return this.getValue() != null ? this.getValue() : other.get();
   }

   public <X extends Throwable> T orElseThrow(Supplier<? extends X> exceptionSupplier) throws X {
      if (this.getValue() != null) {
         return this.getValue();
      } else {
         throw exceptionSupplier.get();
      }
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else {
         return obj instanceof OptionalMod<?> optionalMod ? Objects.equals(optionalMod.modId, this.modId) : false;
      }
   }

   @Override
   public int hashCode() {
      return Objects.hashCode(this.modId);
   }
}
