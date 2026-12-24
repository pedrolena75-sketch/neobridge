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
      return (net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.ModdedNetworkPayload>)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type.class, this, ModdedNetworkPayload.class, "net/neoforged/neoforge/network/payload/ModdedNetworkPayload", "type");
   }
   public final java.lang.String toString() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, ModdedNetworkPayload.class, "net/neoforged/neoforge/network/payload/ModdedNetworkPayload", "toString");
   }
   public final int hashCode() {
      return 0;
   }
   public final boolean equals(java.lang.Object p0) {
      return false;
   }
   public net.neoforged.neoforge.network.registration.NetworkPayloadSetup setup() {
      return (net.neoforged.neoforge.network.registration.NetworkPayloadSetup)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.network.registration.NetworkPayloadSetup.class, this, ModdedNetworkPayload.class, "net/neoforged/neoforge/network/payload/ModdedNetworkPayload", "setup");
   }
}
