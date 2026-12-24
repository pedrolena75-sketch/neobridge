package net.neoforged.neoforge.network.payload;

public final class SplitPacketPayload implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
   private byte[] payload;
   public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.SplitPacketPayload> TYPE = null;
   public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, net.neoforged.neoforge.network.payload.SplitPacketPayload> STREAM_CODEC = null;
   public SplitPacketPayload(byte[] p0) {
      this.payload = p0;
   }
   public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.SplitPacketPayload> type() {
      return (net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.SplitPacketPayload>)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type.class, this, SplitPacketPayload.class, "net/neoforged/neoforge/network/payload/SplitPacketPayload", "type");
   }
   public final java.lang.String toString() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, SplitPacketPayload.class, "net/neoforged/neoforge/network/payload/SplitPacketPayload", "toString");
   }
   public final int hashCode() {
      return 0;
   }
   public final boolean equals(java.lang.Object p0) {
      return false;
   }
   public byte[] payload() {
      return (byte[])dev.neobridge.runtime.LateLink.stub(byte[].class, this, SplitPacketPayload.class, "net/neoforged/neoforge/network/payload/SplitPacketPayload", "payload");
   }
}
