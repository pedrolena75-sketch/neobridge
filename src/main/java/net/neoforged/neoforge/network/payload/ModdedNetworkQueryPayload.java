package net.neoforged.neoforge.network.payload;

public final class ModdedNetworkQueryPayload implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
   private java.util.Map<net.minecraft.network.ConnectionProtocol, java.util.Set<net.neoforged.neoforge.network.payload.ModdedNetworkQueryComponent>> queries;
   public static final net.minecraft.resources.ResourceLocation ID = null;
   public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.ModdedNetworkQueryPayload> TYPE = null;
   public static net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, net.neoforged.neoforge.network.payload.ModdedNetworkQueryPayload> STREAM_CODEC;
   public ModdedNetworkQueryPayload(java.util.Map<net.minecraft.network.ConnectionProtocol, java.util.Set<net.neoforged.neoforge.network.payload.ModdedNetworkQueryComponent>> p0) {
      this.queries = p0;
   }
   public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.ModdedNetworkQueryPayload> type() {
      return null;
   }
   public static net.neoforged.neoforge.network.payload.ModdedNetworkQueryPayload fromRegistry(java.util.Map<net.minecraft.network.ConnectionProtocol, java.util.Map<net.minecraft.resources.ResourceLocation, net.neoforged.neoforge.network.registration.PayloadRegistration<?>>> p0) {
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
   public java.util.Map<net.minecraft.network.ConnectionProtocol, java.util.Set<net.neoforged.neoforge.network.payload.ModdedNetworkQueryComponent>> queries() {
      return null;
   }
}
