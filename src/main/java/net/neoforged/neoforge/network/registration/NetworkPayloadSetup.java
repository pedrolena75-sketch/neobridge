package net.neoforged.neoforge.network.registration;

public final class NetworkPayloadSetup {
   private java.util.Map<net.minecraft.network.ConnectionProtocol, java.util.Map<net.minecraft.resources.ResourceLocation, net.neoforged.neoforge.network.registration.NetworkChannel>> channels;
   public static net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, net.neoforged.neoforge.network.registration.NetworkPayloadSetup> STREAM_CODEC;
   public NetworkPayloadSetup(java.util.Map<net.minecraft.network.ConnectionProtocol, java.util.Map<net.minecraft.resources.ResourceLocation, net.neoforged.neoforge.network.registration.NetworkChannel>> p0) {
      this.channels = p0;
   }
   public java.util.Map<net.minecraft.resources.ResourceLocation, net.neoforged.neoforge.network.registration.NetworkChannel> getChannels(net.minecraft.network.ConnectionProtocol p0) {
      return null;
   }
   public net.neoforged.neoforge.network.registration.NetworkChannel getChannel(net.minecraft.network.ConnectionProtocol p0, net.minecraft.resources.ResourceLocation p1) {
      return null;
   }
   public static net.neoforged.neoforge.network.registration.NetworkPayloadSetup empty() {
      return null;
   }
   public static net.neoforged.neoforge.network.registration.NetworkPayloadSetup from(java.util.Map<net.minecraft.network.ConnectionProtocol, net.neoforged.neoforge.network.negotiation.NegotiationResult> p0) {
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
   public java.util.Map<net.minecraft.network.ConnectionProtocol, java.util.Map<net.minecraft.resources.ResourceLocation, net.neoforged.neoforge.network.registration.NetworkChannel>> channels() {
      return null;
   }
}
