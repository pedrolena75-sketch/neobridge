/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.registries.holdersets;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.HolderSetCodec;
import net.minecraft.resources.ResourceKey;

/** Os elementos que estao em pelo menos um dos conjuntos. */
public class OrHolderSet<T> extends CompositeHolderSet<T> {
   public static final HolderSetType TYPE = new OrHolderSet.Type();

   public OrHolderSet(List<HolderSet<T>> values) {
      super(values);
   }

   @SafeVarargs
   public OrHolderSet(HolderSet<T>... values) {
      this(List.of(values));
   }

   @Override
   public HolderSetType type() {
      return TYPE;
   }

   @Override
   protected Set<Holder<T>> createSet() {
      return this.getComponents().stream().flatMap(HolderSet::stream).collect(Collectors.toCollection(LinkedHashSet::new));
   }

   @Override
   public boolean contains(Holder<T> holder) {
      return this.getComponents().stream().anyMatch(set -> set.contains(holder));
   }

   @Override
   public String toString() {
      return "OrSet[" + this.getComponents() + "]";
   }

   public static class Type implements HolderSetType {
      @Override
      public <T> MapCodec<? extends ICustomHolderSet<T>> makeCodec(ResourceKey<? extends Registry<T>> registryKey, Codec<Holder<T>> holderCodec, boolean forceList) {
         return HolderSetCodec.create(registryKey, holderCodec, forceList).listOf().<OrHolderSet<T>>xmap(OrHolderSet::new, CompositeHolderSet::homogenize).fieldOf("values");
      }

      @Override
      public <T> StreamCodec<RegistryFriendlyByteBuf, ? extends ICustomHolderSet<T>> makeStreamCodec(ResourceKey<? extends Registry<T>> registryKey) {
         return ByteBufCodecs.holderSet(registryKey).apply(ByteBufCodecs.list()).map(OrHolderSet::new, CompositeHolderSet::getComponents);
      }
   }
}
