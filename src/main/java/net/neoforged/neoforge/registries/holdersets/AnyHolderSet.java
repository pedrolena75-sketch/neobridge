/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.registries.holdersets;

import com.mojang.datafixers.util.Either;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.HolderSet;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;

/**
 * O conjunto "todos os elementos deste registo" (nos datapacks, {"type": "neoforge:any"}).
 * O Mekanism usa-o para as regras de mineracao da Meka-Tool: sem ele a ferramenta fica sem a regra.
 */
public record AnyHolderSet<T>(HolderLookup.RegistryLookup<T> registryLookup) implements ICustomHolderSet<T> {
   public static final HolderSetType TYPE = new AnyHolderSet.Type();

   @Override
   public HolderSetType type() {
      return TYPE;
   }

   @Override
   public Iterator<Holder<T>> iterator() {
      return this.stream().iterator();
   }

   @Override
   public Stream<Holder<T>> stream() {
      return this.registryLookup.listElements().map(Function.identity());
    }

   @Override
   public int size() {
      return (int)this.stream().count();
   }

   @Override
   public Either<TagKey<T>, List<Holder<T>>> unwrap() {
      return Either.right(this.stream().toList());
   }

   @Override
   public Optional<Holder<T>> getRandomElement(RandomSource random) {
      return Util.getRandomSafe(this.stream().toList(), random);
   }

   @Override
   public Holder<T> get(int i) {
      List<Holder<T>> holders = this.stream().toList();
      Holder<T> holder = i >= holders.size() ? null : holders.get(i);
      if (holder == null) {
         throw new NoSuchElementException("Nao ha elemento " + i + " no registo " + this.registryLookup.key());
      }
      return holder;
   }

   @Override
   public boolean contains(Holder<T> holder) {
      // O NeoForge percorre todos os ids; aqui pergunta-se ao registo de uma vez, que isto e chamado a cada bloco partido
      return holder.unwrapKey().map(key -> this.registryLookup.get(key).isPresent()).orElse(false);
   }

   @Override
   public boolean canSerializeIn(HolderOwner<T> holderOwner) {
      return this.registryLookup.canSerializeIn(holderOwner);
   }

   @Override
   public Optional<TagKey<T>> unwrapKey() {
      return Optional.empty();
   }

   @Override
   public String toString() {
      return "AnySet(" + this.registryLookup.key() + ")";
   }
   public boolean isBound() {
      return true;
   }

   public static class Type implements HolderSetType {
      @Override
      public <T> com.mojang.serialization.MapCodec<? extends ICustomHolderSet<T>> makeCodec(net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<T>> registryKey, com.mojang.serialization.Codec<Holder<T>> holderCodec, boolean forceList) {
         com.mojang.serialization.MapCodec<HolderLookup.RegistryLookup<T>> lookup = dev.neobridge.compat.VanillaStatics.retrieveRegistryLookup(registryKey);
         return lookup.xmap(AnyHolderSet::new, AnyHolderSet::registryLookup);
      }

      @Override
      public <T> net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, ? extends ICustomHolderSet<T>> makeStreamCodec(net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<T>> registryKey) {
         return net.minecraft.network.codec.StreamCodec.<net.minecraft.network.RegistryFriendlyByteBuf, AnyHolderSet<T>>of(
            (buf, set) -> {}, buf -> new AnyHolderSet<>(buf.registryAccess().lookupOrThrow(registryKey))
         );
      }
   }
}
