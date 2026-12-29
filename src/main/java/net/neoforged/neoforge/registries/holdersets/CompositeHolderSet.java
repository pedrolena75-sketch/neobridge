/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.registries.holdersets;

import com.mojang.datafixers.util.Either;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.HolderSet;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.neoforged.neoforge.common.extensions.IHolderSetExtension;

/**
 * Conjunto feito de outros. Nada fica em cache: no Fabric as etiquetas nao avisam quando mudam num /reload,
 * e uma lista guardada ficava com os elementos antigos.
 */
public abstract class CompositeHolderSet<T> implements ICustomHolderSet<T> {
   private final List<HolderSet<T>> components;

   public CompositeHolderSet(List<HolderSet<T>> components) {
      this.components = components;
   }

   protected abstract Set<Holder<T>> createSet();

   public List<HolderSet<T>> getComponents() {
      return this.components;
   }

   public Set<Holder<T>> getSet() {
      return this.createSet();
   }

   public List<Holder<T>> getList() {
      return List.copyOf(this.createSet());
   }

   /** Nunca ha nada guardado para invalidar. */
   public void addInvalidationListener(Runnable runnable) {
   }

   @Override
   public Stream<Holder<T>> stream() {
      return this.getList().stream();
   }

   @Override
   public Iterator<Holder<T>> iterator() {
      return this.getList().iterator();
   }

   @Override
   public int size() {
      return this.getList().size();
   }

   @Override
   public Either<TagKey<T>, List<Holder<T>>> unwrap() {
      return Either.right(this.getList());
   }

   @Override
   public Optional<Holder<T>> getRandomElement(RandomSource random) {
      return Util.getRandomSafe(this.getList(), random);
   }

   @Override
   public Holder<T> get(int index) {
      return this.getList().get(index);
   }

   @Override
   public Optional<TagKey<T>> unwrapKey() {
      return Optional.empty();
   }

   @Override
   public boolean contains(Holder<T> holder) {
      return this.getSet().contains(holder);
   }

   @Override
   public boolean canSerializeIn(HolderOwner<T> owner) {
      return this.components.stream().allMatch(set -> set.canSerializeIn(owner));
   }

   /** Uma lista JSON nao pode misturar formas: se misturasse, embrulha-se cada conjunto num objeto. */
   public List<HolderSet<T>> homogenize() {
      if (this.isHomogenous()) {
         return this.components;
      }
      return this.components.stream().<HolderSet<T>>map(set -> set instanceof ICustomHolderSet ? set : new OrHolderSet<>(List.of(set))).toList();
   }

   public boolean isHomogenous() {
      return this.components.stream().map(CompositeHolderSet::form).distinct().count() <= 1L;
   }

   private static IHolderSetExtension.SerializationType form(HolderSet<?> set) {
      if (set instanceof ICustomHolderSet<?> custom) {
         return custom.serializationType();
      }
      return set.unwrapKey().isPresent() || set.size() == 1 ? IHolderSetExtension.SerializationType.STRING : IHolderSetExtension.SerializationType.LIST;
   }
}
