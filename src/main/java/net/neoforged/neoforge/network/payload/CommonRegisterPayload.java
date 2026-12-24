package net.neoforged.neoforge.network.payload;

public final class CommonRegisterPayload implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
   private int version;
   private net.minecraft.network.ConnectionProtocol protocol;
   private java.util.Set<net.minecraft.resources.ResourceLocation> channels;
   public static final net.minecraft.resources.ResourceLocation ID = null;
   public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.CommonRegisterPayload> TYPE = null;
   public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, net.neoforged.neoforge.network.payload.CommonRegisterPayload> STREAM_CODEC = null;
   public CommonRegisterPayload(int p0, net.minecraft.network.ConnectionProtocol p1, java.util.Set<net.minecraft.resources.ResourceLocation> p2) {
      this.version = p0;
      this.protocol = p1;
      this.channels = p2;
   }
   public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.CommonRegisterPayload> type() {
      return (net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.CommonRegisterPayload>)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type.class, this, CommonRegisterPayload.class, "net/neoforged/neoforge/network/payload/CommonRegisterPayload", "type");
   }
   private static net.minecraft.network.ConnectionProtocol protocolById(java.lang.String p0) {
      return (net.minecraft.network.ConnectionProtocol)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.ConnectionProtocol.class, null, CommonRegisterPayload.class, "net/neoforged/neoforge/network/payload/CommonRegisterPayload", "protocolById");
   }
   public final java.lang.String toString() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, CommonRegisterPayload.class, "net/neoforged/neoforge/network/payload/CommonRegisterPayload", "toString");
   }
   public final int hashCode() {
      return 0;
   }
   public final boolean equals(java.lang.Object p0) {
      return false;
   }
   public int version() {
      return 0;
   }
   public net.minecraft.network.ConnectionProtocol protocol() {
      return (net.minecraft.network.ConnectionProtocol)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.ConnectionProtocol.class, this, CommonRegisterPayload.class, "net/neoforged/neoforge/network/payload/CommonRegisterPayload", "protocol");
   }
   public java.util.Set<net.minecraft.resources.ResourceLocation> channels() {
      return (java.util.Set<net.minecraft.resources.ResourceLocation>)dev.neobridge.runtime.LateLink.stub(java.util.Set.class, this, CommonRegisterPayload.class, "net/neoforged/neoforge/network/payload/CommonRegisterPayload", "channels");
   }
}
