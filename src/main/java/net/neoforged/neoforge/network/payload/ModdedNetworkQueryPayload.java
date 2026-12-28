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
      return (net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.ModdedNetworkQueryPayload>)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type.class, this, ModdedNetworkQueryPayload.class, "net/neoforged/neoforge/network/payload/ModdedNetworkQueryPayload", "type");
   }
   public static net.neoforged.neoforge.network.payload.ModdedNetworkQueryPayload fromRegistry(java.util.Map<net.minecraft.network.ConnectionProtocol, java.util.Map<net.minecraft.resources.ResourceLocation, net.neoforged.neoforge.network.registration.PayloadRegistration<?>>> p0) {
      return (net.neoforged.neoforge.network.payload.ModdedNetworkQueryPayload)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.network.payload.ModdedNetworkQueryPayload.class, null, ModdedNetworkQueryPayload.class, "net/neoforged/neoforge/network/payload/ModdedNetworkQueryPayload", "fromRegistry");
   }
   public final java.lang.String toString() {
      return "ModdedNetworkQueryPayload[queries=" + this.queries + "]";
   }
   public final int hashCode() {
      return java.util.Objects.hash(this.queries);
   }
   public final boolean equals(java.lang.Object p0) {
      return p0 instanceof ModdedNetworkQueryPayload other && java.util.Objects.equals(this.queries, other.queries);
   }
   public java.util.Map<net.minecraft.network.ConnectionProtocol, java.util.Set<net.neoforged.neoforge.network.payload.ModdedNetworkQueryComponent>> queries() {
      return this.queries;
   }
}
