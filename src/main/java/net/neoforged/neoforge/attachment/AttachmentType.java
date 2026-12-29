/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.attachment;

import com.mojang.serialization.Codec;
import dev.neobridge.NeoBridge;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;

public final class AttachmentType<T> {
   private final Function<IAttachmentHolder, T> defaultValue;
   private final Codec<T> codec;
   private final boolean copyOnDeath;
   private final IAttachmentCopyHandler<T> copyHandler;

   private AttachmentType(AttachmentType.Builder<T> builder) {
      this.defaultValue = builder.defaultValue;
      this.codec = builder.codec;
      this.copyOnDeath = builder.copyOnDeath;
      this.copyHandler = builder.copyHandler;
   }

   public static <T> AttachmentType.Builder<T> builder(Supplier<T> defaultValueSupplier) {
      return new AttachmentType.Builder<>(holder -> defaultValueSupplier.get());
   }

   public static <T> AttachmentType.Builder<T> builder(Function<IAttachmentHolder, T> defaultValueConstructor) {
      return new AttachmentType.Builder<>(defaultValueConstructor);
   }

   public static <S extends net.neoforged.neoforge.common.util.INBTSerializable<T>, T extends net.minecraft.nbt.Tag> AttachmentType.Builder<S> serializable(
      Supplier<S> defaultValueSupplier
   ) {
      return serializable(holder -> defaultValueSupplier.get());
   }

   public static <S extends net.neoforged.neoforge.common.util.INBTSerializable<T>, T extends net.minecraft.nbt.Tag> AttachmentType.Builder<S> serializable(
      Function<IAttachmentHolder, S> defaultValueConstructor
   ) {
      return new AttachmentType.Builder<>(defaultValueConstructor).serialize(dev.neobridge.attachment.NbtSerializableCodec.create(defaultValueConstructor));
   }

   public T neobridge$createDefault(IAttachmentHolder holder) {
      return this.defaultValue.apply(holder);
   }

   public Codec<T> neobridge$codec() {
      return this.codec;
   }

   public IAttachmentCopyHandler<T> neobridge$copyHandler() {
      return this.copyHandler;
   }

   public boolean neobridge$copyOnDeath() {
      return this.copyOnDeath;
   }

   public static class Builder<T> {
      private final Function<IAttachmentHolder, T> defaultValue;
      private Codec<T> codec;
      private boolean copyOnDeath;
      private IAttachmentCopyHandler<T> copyHandler;

      private Builder(Function<IAttachmentHolder, T> defaultValue) {
         this.defaultValue = defaultValue;
      }

      public AttachmentType.Builder<T> serialize(Codec<T> codec) {
         this.codec = codec;
         return this;
      }

      public AttachmentType.Builder<T> serialize(Codec<T> codec, Predicate<? super T> shouldSerialize) {
         return this.serialize(dev.neobridge.attachment.NbtSerializableCodec.onlyIf(codec, shouldSerialize));
      }

      public <S extends net.minecraft.nbt.Tag> AttachmentType.Builder<T> serialize(IAttachmentSerializer<S, T> serializer) {
         return this.serialize(dev.neobridge.attachment.NbtSerializableCodec.fromSerializer(serializer));
      }

      public AttachmentType.Builder<T> copyOnDeath() {
         this.copyOnDeath = true;
         return this;
      }

      public AttachmentType.Builder<T> copyHandler(IAttachmentCopyHandler<T> handler) {
         this.copyHandler = handler;
         return this;
      }

      public AttachmentType.Builder<T> sync(StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {
         NeoBridge.LOG.warn("AttachmentType.sync() nao e suportado pelo NeoBridge; o dado nao sera sincronizado com o cliente");
         return this;
      }

      public AttachmentType.Builder<T> sync(
         BiPredicate<IAttachmentHolder, ServerPlayer> sendToPlayer, StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec
      ) {
         return this.sync(streamCodec);
      }

      public AttachmentType<T> build() {
         return new AttachmentType<>(this);
      }
   }
}
