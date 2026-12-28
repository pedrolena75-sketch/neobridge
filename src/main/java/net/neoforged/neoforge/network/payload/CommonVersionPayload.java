package net.neoforged.neoforge.network.payload;

public final class CommonVersionPayload implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
   private java.util.List<java.lang.Integer> versions;
   public static final net.minecraft.resources.ResourceLocation ID = null;
   public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.CommonVersionPayload> TYPE = null;
   public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, net.neoforged.neoforge.network.payload.CommonVersionPayload> STREAM_CODEC = null;
   public CommonVersionPayload() {
      this.versions = null;
   }
   public CommonVersionPayload(java.util.List<java.lang.Integer> p0) {
      this.versions = p0;
   }
   public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.CommonVersionPayload> type() {
      return (net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.CommonVersionPayload>)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type.class, this, CommonVersionPayload.class, "net/neoforged/neoforge/network/payload/CommonVersionPayload", "type");
   }
   public final java.lang.String toString() {
      return "CommonVersionPayload[versions=" + this.versions + "]";
   }
   public final int hashCode() {
      return java.util.Objects.hash(this.versions);
   }
   public final boolean equals(java.lang.Object p0) {
      return p0 instanceof CommonVersionPayload other && java.util.Objects.equals(this.versions, other.versions);
   }
   public java.util.List<java.lang.Integer> versions() {
      return this.versions;
   }
}
