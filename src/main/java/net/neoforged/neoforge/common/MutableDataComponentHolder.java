/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common;

import java.util.function.BiFunction;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.minecraft.core.component.DataComponentHolder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;

/**
 * Implementada por ItemStack (via mixin) e FluidStack. Os metodos sao default e delegam para o ItemStack vanilla,
 * porque em producao os metodos vanilla tem nomes intermediarios.
 */
public interface MutableDataComponentHolder extends DataComponentHolder {
   private net.minecraft.world.item.ItemStack neobridge$stack() {
      return (net.minecraft.world.item.ItemStack)(Object)this;
   }

   default <T> T set(DataComponentType<? super T> type, T value) {
      return this.neobridge$stack().set(type, value);
   }

   default <T> T set(Supplier<? extends DataComponentType<? super T>> type, T value) {
      return this.set(type.get(), value);
   }

   default <T, U> T update(DataComponentType<T> type, T defaultValue, U updateContext, BiFunction<T, U, T> updater) {
      return this.set(type, updater.apply(this.getOrDefault(type, defaultValue), updateContext));
   }

   default <T> T update(DataComponentType<T> type, T defaultValue, UnaryOperator<T> updater) {
      return this.set(type, updater.apply(this.getOrDefault(type, defaultValue)));
   }

   default <T, U> T update(Supplier<? extends DataComponentType<T>> type, T defaultValue, U updateContext, BiFunction<T, U, T> updater) {
      return this.update(type.get(), defaultValue, updateContext, updater);
   }

   default <T> T update(Supplier<? extends DataComponentType<T>> type, T defaultValue, UnaryOperator<T> updater) {
      return this.update(type.get(), defaultValue, updater);
   }

   default <T> T remove(DataComponentType<? extends T> type) {
      return this.neobridge$stack().remove(type);
   }

   default <T> T remove(Supplier<? extends DataComponentType<? extends T>> type) {
      return this.remove(type.get());
   }

   default void applyComponents(DataComponentPatch patch) {
      this.neobridge$stack().applyComponents(patch);
   }

   default void applyComponents(net.minecraft.core.component.DataComponentMap components) {
      this.neobridge$stack().applyComponents(components);
   }

   default void copyFrom(DataComponentHolder src, DataComponentType<?>... componentTypes) {
      for (DataComponentType<?> type : componentTypes) {
         this.neobridge$copy(type, src);
      }
   }

   default void copyFrom(DataComponentHolder src, Supplier<? extends DataComponentType<?>>... componentTypes) {
      for (Supplier<? extends DataComponentType<?>> type : componentTypes) {
         this.neobridge$copy(type.get(), src);
      }
   }

   private <T> void neobridge$copy(DataComponentType<T> type, DataComponentHolder src) {
      this.set(type, src.get(type));
   }
}
