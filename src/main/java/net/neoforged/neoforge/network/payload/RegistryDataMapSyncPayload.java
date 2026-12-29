/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.network.payload;

public final class RegistryDataMapSyncPayload<T> implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
   private net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<T>> registryKey;
   private java.util.Map<net.minecraft.resources.ResourceLocation, java.util.Map<net.minecraft.resources.ResourceKey<T>, ?>> dataMaps;
   public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.RegistryDataMapSyncPayload<?>> TYPE = null;
   public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, net.neoforged.neoforge.network.payload.RegistryDataMapSyncPayload<?>> STREAM_CODEC = null;
   private static final com.google.gson.Gson GSON = null;
   public RegistryDataMapSyncPayload(net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<T>> p0, java.util.Map<net.minecraft.resources.ResourceLocation, java.util.Map<net.minecraft.resources.ResourceKey<T>, ?>> p1) {
      this.registryKey = p0;
      this.dataMaps = p1;
   }
   public static <T> net.neoforged.neoforge.network.payload.RegistryDataMapSyncPayload<T> decode(net.minecraft.network.RegistryFriendlyByteBuf p0) {
      return (net.neoforged.neoforge.network.payload.RegistryDataMapSyncPayload<T>)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.network.payload.RegistryDataMapSyncPayload.class, null, RegistryDataMapSyncPayload.class, "net/neoforged/neoforge/network/payload/RegistryDataMapSyncPayload", "decode");
   }
   public void write(net.minecraft.network.RegistryFriendlyByteBuf p0) {
   }
   public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.RegistryDataMapSyncPayload<?>> type() {
      return (net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.RegistryDataMapSyncPayload<?>>)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type.class, this, RegistryDataMapSyncPayload.class, "net/neoforged/neoforge/network/payload/RegistryDataMapSyncPayload", "type");
   }
   private static <T> T readJsonWithRegistryCodec(net.minecraft.network.RegistryFriendlyByteBuf p0, com.mojang.serialization.Codec<T> p1) {
      return (T)dev.neobridge.runtime.LateLink.stub(Object.class, null, RegistryDataMapSyncPayload.class, "net/neoforged/neoforge/network/payload/RegistryDataMapSyncPayload", "readJsonWithRegistryCodec");
   }
   private static <T> void writeJsonWithRegistryCodec(net.minecraft.network.RegistryFriendlyByteBuf p0, com.mojang.serialization.Codec<T> p1, T p2) {
   }
   public final java.lang.String toString() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, RegistryDataMapSyncPayload.class, "net/neoforged/neoforge/network/payload/RegistryDataMapSyncPayload", "toString");
   }
   public final int hashCode() {
      return java.util.Objects.hash(this.registryKey, this.dataMaps);
   }
   public final boolean equals(java.lang.Object p0) {
      return p0 instanceof RegistryDataMapSyncPayload<?> other && java.util.Objects.equals(this.registryKey, other.registryKey) && java.util.Objects.equals(this.dataMaps, other.dataMaps);
   }
   public net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<T>> registryKey() {
      return (net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<T>>)dev.neobridge.runtime.LateLink.stub(net.minecraft.resources.ResourceKey.class, this, RegistryDataMapSyncPayload.class, "net/neoforged/neoforge/network/payload/RegistryDataMapSyncPayload", "registryKey");
   }
   public java.util.Map<net.minecraft.resources.ResourceLocation, java.util.Map<net.minecraft.resources.ResourceKey<T>, ?>> dataMaps() {
      return (java.util.Map<net.minecraft.resources.ResourceLocation, java.util.Map<net.minecraft.resources.ResourceKey<T>, ?>>)dev.neobridge.runtime.LateLink.stub(java.util.Map.class, this, RegistryDataMapSyncPayload.class, "net/neoforged/neoforge/network/payload/RegistryDataMapSyncPayload", "dataMaps");
   }
}
