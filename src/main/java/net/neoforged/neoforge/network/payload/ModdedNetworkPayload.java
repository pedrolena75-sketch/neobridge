package net.neoforged.neoforge.network.payload;

public final class ModdedNetworkPayload implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
   private net.neoforged.neoforge.network.registration.NetworkPayloadSetup setup;
   public static final net.minecraft.resources.ResourceLocation ID = null;
   public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.ModdedNetworkPayload> TYPE = null;
   public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, net.neoforged.neoforge.network.payload.ModdedNetworkPayload> STREAM_CODEC = null;
   public ModdedNetworkPayload(net.neoforged.neoforge.network.registration.NetworkPayloadSetup p0) {
      this.setup = p0;
   }
   public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.ModdedNetworkPayload> type() {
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
   public net.neoforged.neoforge.network.registration.NetworkPayloadSetup setup() {
      return null;
   }
}
