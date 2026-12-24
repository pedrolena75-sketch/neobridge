package net.neoforged.neoforge.network.payload;

public final class ModdedNetworkSetupFailedPayload implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
   private java.util.Map<net.minecraft.resources.ResourceLocation, net.minecraft.network.chat.Component> failureReasons;
   public static final net.minecraft.resources.ResourceLocation ID = null;
   public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.ModdedNetworkSetupFailedPayload> TYPE = null;
   public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, net.neoforged.neoforge.network.payload.ModdedNetworkSetupFailedPayload> STREAM_CODEC = null;
   public ModdedNetworkSetupFailedPayload(java.util.Map<net.minecraft.resources.ResourceLocation, net.minecraft.network.chat.Component> p0) {
      this.failureReasons = p0;
   }
   public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.ModdedNetworkSetupFailedPayload> type() {
      return (net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.ModdedNetworkSetupFailedPayload>)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type.class, this, ModdedNetworkSetupFailedPayload.class, "net/neoforged/neoforge/network/payload/ModdedNetworkSetupFailedPayload", "type");
   }
   public final java.lang.String toString() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, ModdedNetworkSetupFailedPayload.class, "net/neoforged/neoforge/network/payload/ModdedNetworkSetupFailedPayload", "toString");
   }
   public final int hashCode() {
      return 0;
   }
   public final boolean equals(java.lang.Object p0) {
      return false;
   }
   public java.util.Map<net.minecraft.resources.ResourceLocation, net.minecraft.network.chat.Component> failureReasons() {
      return (java.util.Map<net.minecraft.resources.ResourceLocation, net.minecraft.network.chat.Component>)dev.neobridge.runtime.LateLink.stub(java.util.Map.class, this, ModdedNetworkSetupFailedPayload.class, "net/neoforged/neoforge/network/payload/ModdedNetworkSetupFailedPayload", "failureReasons");
   }
}
