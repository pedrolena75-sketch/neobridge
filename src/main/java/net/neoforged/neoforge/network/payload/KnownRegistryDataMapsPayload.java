package net.neoforged.neoforge.network.payload;

public final class KnownRegistryDataMapsPayload implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
   private java.util.Map<net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<?>>, java.util.List<net.neoforged.neoforge.network.payload.KnownRegistryDataMapsPayload.KnownDataMap>> dataMaps;
   public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.KnownRegistryDataMapsPayload> TYPE = null;
   public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, net.neoforged.neoforge.network.payload.KnownRegistryDataMapsPayload> STREAM_CODEC = null;
   public KnownRegistryDataMapsPayload(java.util.Map<net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<?>>, java.util.List<net.neoforged.neoforge.network.payload.KnownRegistryDataMapsPayload.KnownDataMap>> p0) {
      this.dataMaps = p0;
   }
   public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.KnownRegistryDataMapsPayload> type() {
      return null;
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
   public java.util.Map<net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<?>>, java.util.List<net.neoforged.neoforge.network.payload.KnownRegistryDataMapsPayload.KnownDataMap>> dataMaps() {
      return null;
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
         return null;
      }
      public final int hashCode() {
         return 0;
      }
      public final boolean equals(java.lang.Object p0) {
         return false;
      }
      public net.minecraft.resources.ResourceLocation id() {
         return null;
      }
      public boolean mandatory() {
         return false;
      }
   }
}
