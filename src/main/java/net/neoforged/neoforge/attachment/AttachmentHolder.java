/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.attachment;

import com.mojang.serialization.DynamicOps;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Dados guardados num objeto do proprio mod. As entidades, blocos, chunks e mundos do jogo nao passam por aqui:
 * usam os dados guardados do Fabric (ver AttachmentHolderMixin).
 */
public abstract class AttachmentHolder implements IAttachmentHolder {
   public static final String ATTACHMENTS_NBT_KEY = "neoforge:attachments";
   Map<AttachmentType<?>, Object> attachments;

   public AttachmentHolder() {
   }

   final Map<AttachmentType<?>, Object> getAttachmentMap() {
      if (this.attachments == null) {
         this.attachments = new IdentityHashMap<>(4);
      }
      return this.attachments;
   }

   IAttachmentHolder getExposedHolder() {
      return this;
   }

   @Override
   public final boolean hasAttachments() {
      return this.attachments != null && !this.attachments.isEmpty();
   }

   @Override
   public final boolean hasData(AttachmentType<?> type) {
      Objects.requireNonNull(type);
      return this.attachments != null && this.attachments.containsKey(type);
   }

   @SuppressWarnings("unchecked")
   @Override
   public final <T> T getData(AttachmentType<T> type) {
      Objects.requireNonNull(type);
      T data = (T)this.getAttachmentMap().get(type);
      if (data == null) {
         data = type.neobridge$createDefault(this.getExposedHolder());
         this.attachments.put(type, data);
      }
      return data;
   }

   @SuppressWarnings("unchecked")
   @Override
   public <T> Optional<T> getExistingData(AttachmentType<T> type) {
      return this.attachments == null ? Optional.empty() : Optional.ofNullable((T)this.attachments.get(type));
   }

   @SuppressWarnings("unchecked")
   @Override
   public <T> T setData(AttachmentType<T> type, T data) {
      Objects.requireNonNull(type);
      Objects.requireNonNull(data);
      return (T)this.getAttachmentMap().put(type, data);
   }

   @SuppressWarnings("unchecked")
   @Override
   public <T> T removeData(AttachmentType<T> type) {
      Objects.requireNonNull(type);
      return this.attachments == null ? null : (T)this.attachments.remove(type);
   }

   /** Null se nao houver nada para gravar. */
   public final CompoundTag serializeAttachments(HolderLookup.Provider provider) {
      if (this.attachments == null) {
         return null;
      }
      DynamicOps<Tag> ops = provider.createSerializationContext(NbtOps.INSTANCE);
      CompoundTag tag = new CompoundTag();
      this.attachments.forEach((type, data) -> write(tag, ops, type, data));
      return tag.isEmpty() ? null : tag;
   }

   @SuppressWarnings("unchecked")
   private static <T> void write(CompoundTag tag, DynamicOps<Tag> ops, AttachmentType<T> type, Object data) {
      ResourceLocation id = NeoForgeRegistries.ATTACHMENT_TYPES.getKey(type);
      if (type.neobridge$codec() != null && id != null) {
         type.neobridge$codec()
            .encodeStart(ops, (T)data)
            .resultOrPartial(error -> dev.neobridge.NeoBridge.LOG.error("Falha ao gravar o dado {}: {}", id, error))
            .ifPresent(value -> tag.put(id.toString(), value));
      }
   }

   protected final void deserializeAttachments(HolderLookup.Provider provider, CompoundTag tag) {
      DynamicOps<Tag> ops = provider.createSerializationContext(NbtOps.INSTANCE);
      for (String key : tag.getAllKeys()) {
         ResourceLocation id = ResourceLocation.tryParse(key);
         AttachmentType<?> type = id == null ? null : NeoForgeRegistries.ATTACHMENT_TYPES.getValue(id);
         if (type == null || type.neobridge$codec() == null) {
            dev.neobridge.NeoBridge.LOG.error("Dado guardado desconhecido ou sem leitor, ignorado: {}", key);
            continue;
         }
         type.neobridge$codec()
            .parse(ops, tag.get(key))
            .resultOrPartial(error -> dev.neobridge.NeoBridge.LOG.error("Falha ao ler o dado {}: {}", key, error))
            .ifPresent(value -> this.getAttachmentMap().put(type, value));
      }
   }

   /** Para objetos que nao podem estender o AttachmentHolder: guardam um destes num campo. */
   public static class AsField extends AttachmentHolder {
      private final IAttachmentHolder exposedHolder;

      public AsField(IAttachmentHolder exposedHolder) {
         this.exposedHolder = exposedHolder;
      }

      @Override
      IAttachmentHolder getExposedHolder() {
         return this.exposedHolder;
      }

      public void deserializeInternal(HolderLookup.Provider provider, CompoundTag tag) {
         this.deserializeAttachments(provider, tag);
      }
   }
}
