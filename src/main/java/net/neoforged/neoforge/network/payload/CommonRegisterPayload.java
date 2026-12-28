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
      return "CommonRegisterPayload[version=" + this.version + ", protocol=" + this.protocol + ", channels=" + this.channels + "]";
   }
   public final int hashCode() {
      return java.util.Objects.hash(this.version, this.protocol, this.channels);
   }
   public final boolean equals(java.lang.Object p0) {
      return p0 instanceof CommonRegisterPayload other && java.util.Objects.equals(this.version, other.version) && java.util.Objects.equals(this.protocol, other.protocol) && java.util.Objects.equals(this.channels, other.channels);
   }
   public int version() {
      return this.version;
   }
   public net.minecraft.network.ConnectionProtocol protocol() {
      return this.protocol;
   }
   public java.util.Set<net.minecraft.resources.ResourceLocation> channels() {
      return this.channels;
   }
}
