/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.network.payload;

public final class KnownRegistryDataMapsPayload implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
   private java.util.Map<net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<?>>, java.util.List<net.neoforged.neoforge.network.payload.KnownRegistryDataMapsPayload.KnownDataMap>> dataMaps;
   public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.KnownRegistryDataMapsPayload> TYPE = null;
   public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, net.neoforged.neoforge.network.payload.KnownRegistryDataMapsPayload> STREAM_CODEC = null;
   public KnownRegistryDataMapsPayload(java.util.Map<net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<?>>, java.util.List<net.neoforged.neoforge.network.payload.KnownRegistryDataMapsPayload.KnownDataMap>> p0) {
      this.dataMaps = p0;
   }
   public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.KnownRegistryDataMapsPayload> type() {
      return (net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.KnownRegistryDataMapsPayload>)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type.class, this, KnownRegistryDataMapsPayload.class, "net/neoforged/neoforge/network/payload/KnownRegistryDataMapsPayload", "type");
   }
   public final java.lang.String toString() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, KnownRegistryDataMapsPayload.class, "net/neoforged/neoforge/network/payload/KnownRegistryDataMapsPayload", "toString");
   }
   public final int hashCode() {
      return java.util.Objects.hash(this.dataMaps);
   }
   public final boolean equals(java.lang.Object p0) {
      return p0 instanceof KnownRegistryDataMapsPayload other && java.util.Objects.equals(this.dataMaps, other.dataMaps);
   }
   public java.util.Map<net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<?>>, java.util.List<net.neoforged.neoforge.network.payload.KnownRegistryDataMapsPayload.KnownDataMap>> dataMaps() {
      return (java.util.Map<net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<?>>, java.util.List<net.neoforged.neoforge.network.payload.KnownRegistryDataMapsPayload.KnownDataMap>>)dev.neobridge.runtime.LateLink.stub(java.util.Map.class, this, KnownRegistryDataMapsPayload.class, "net/neoforged/neoforge/network/payload/KnownRegistryDataMapsPayload", "dataMaps");
   }

   public final static class KnownDataMap {
      private net.minecraft.resources.ResourceLocation id;
      private boolean mandatory;
      public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, net.neoforged.neoforge.network.payload.KnownRegistryDataMapsPayload.KnownDataMap> STREAM_CODEC = null;
      public KnownDataMap(net.minecraft.resources.ResourceLocation p0, boolean p1) {
         this.id = p0;
         this.mandatory = p1;
      }
      public final java.lang.String toString() {
         return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, KnownRegistryDataMapsPayload.KnownDataMap.class, "net/neoforged/neoforge/network/payload/KnownRegistryDataMapsPayload$KnownDataMap", "toString");
      }
      public final int hashCode() {
         return 0;
      }
      public final boolean equals(java.lang.Object p0) {
         return false;
      }
      public net.minecraft.resources.ResourceLocation id() {
         return (net.minecraft.resources.ResourceLocation)dev.neobridge.runtime.LateLink.stub(net.minecraft.resources.ResourceLocation.class, this, KnownRegistryDataMapsPayload.KnownDataMap.class, "net/neoforged/neoforge/network/payload/KnownRegistryDataMapsPayload$KnownDataMap", "id");
      }
      public boolean mandatory() {
         return this.mandatory;
      }
   }
}
