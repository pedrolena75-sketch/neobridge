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
      return null;
   }
   public void write(net.minecraft.network.RegistryFriendlyByteBuf p0) {
   }
   public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.RegistryDataMapSyncPayload<?>> type() {
      return null;
   }
   private static <T> T readJsonWithRegistryCodec(net.minecraft.network.RegistryFriendlyByteBuf p0, com.mojang.serialization.Codec<T> p1) {
      return null;
   }
   private static <T> void writeJsonWithRegistryCodec(net.minecraft.network.RegistryFriendlyByteBuf p0, com.mojang.serialization.Codec<T> p1, T p2) {
   }
   public final java.lang.String toString() {
      return null;
   }
   public final int hashCode() {
      return 0;
   }
   public final boolean equals(java.lang.Object p0) {
      return false;
   }
   public net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<T>> registryKey() {
      return null;
   }
   public java.util.Map<net.minecraft.resources.ResourceLocation, java.util.Map<net.minecraft.resources.ResourceKey<T>, ?>> dataMaps() {
      return null;
   }
}
