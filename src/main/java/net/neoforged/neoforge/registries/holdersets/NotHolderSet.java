/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.registries.holdersets;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.HolderSetCodec;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;

/** Tudo o que esta no registo menos o conjunto dado. Tambem nao guarda cache, ver {@link CompositeHolderSet}. */
public class NotHolderSet<T> implements ICustomHolderSet<T> {
   public static final HolderSetType TYPE = new NotHolderSet.Type();
   private final HolderLookup.RegistryLookup<T> registryLookup;
   private final HolderSet<T> value;

   public NotHolderSet(HolderLookup.RegistryLookup<T> registryLookup, HolderSet<T> value) {
      this.registryLookup = registryLookup;
      this.value = value;
   }

   public HolderLookup.RegistryLookup<T> registryLookup() {
      return this.registryLookup;
   }

   public HolderSet<T> value() {
      return this.value;
   }

   @Override
   public HolderSetType type() {
      return TYPE;
   }

   /** Nunca ha nada guardado para invalidar. */
   public void addInvalidationListener(Runnable runnable) {
   }

   private List<Holder<T>> getList() {
      return this.registryLookup.listElements().<Holder<T>>map(h -> h).filter(h -> !this.value.contains(h)).toList();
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
      return !this.value.contains(holder);
   }

   @Override
   public boolean canSerializeIn(HolderOwner<T> owner) {
      return this.registryLookup.canSerializeIn(owner) && this.value.canSerializeIn(owner);
   }

   /** Nao se escreve no JSON: vem do registo com que se esta a ler. */
   @SuppressWarnings("unchecked")
   private static <T> MapCodec<HolderLookup.RegistryLookup<T>> lookupCodec(ResourceKey<? extends Registry<T>> key) {
      return ExtraCodecs.retrieveContext(
         ops -> ops instanceof RegistryOps<?> registryOps && registryOps.owner(key).orElse(null) instanceof HolderLookup.RegistryLookup<?> lookup
            ? DataResult.success((HolderLookup.RegistryLookup<T>)lookup)
            : DataResult.error(() -> "Registo sem consulta: " + key)
      );
   }

   @Override
   public String toString() {
      return "NotSet(" + this.value + ")";
   }

   public static class Type implements HolderSetType {
      @Override
      public <T> MapCodec<? extends ICustomHolderSet<T>> makeCodec(ResourceKey<? extends Registry<T>> registryKey, Codec<Holder<T>> holderCodec, boolean forceList) {
         return RecordCodecBuilder.<NotHolderSet<T>>mapCodec(
            i -> i.group(
                  NotHolderSet.<T>lookupCodec(registryKey).forGetter(NotHolderSet::registryLookup),
                  HolderSetCodec.create(registryKey, holderCodec, forceList).fieldOf("value").forGetter(NotHolderSet::value)
               )
               .apply(i, NotHolderSet::new)
         );
      }

      @Override
      public <T> StreamCodec<RegistryFriendlyByteBuf, ? extends ICustomHolderSet<T>> makeStreamCodec(ResourceKey<? extends Registry<T>> registryKey) {
         StreamCodec<RegistryFriendlyByteBuf, HolderSet<T>> valueCodec = ByteBufCodecs.holderSet(registryKey);
         return StreamCodec.of(
            (buf, set) -> valueCodec.encode(buf, set.value), buf -> new NotHolderSet<>(buf.registryAccess().lookupOrThrow(registryKey), valueCodec.decode(buf))
         );
      }
   }
}
