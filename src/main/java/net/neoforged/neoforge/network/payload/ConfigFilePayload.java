package net.neoforged.neoforge.network.payload;

public final class ConfigFilePayload implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
   private java.lang.String fileName;
   private byte[] contents;
   public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.ConfigFilePayload> TYPE = null;
   public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, net.neoforged.neoforge.network.payload.ConfigFilePayload> STREAM_CODEC = null;
   public ConfigFilePayload(java.lang.String p0, byte[] p1) {
      this.fileName = p0;
      this.contents = p1;
   }
   public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.ConfigFilePayload> type() {
      return (net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.ConfigFilePayload>)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type.class, this, ConfigFilePayload.class, "net/neoforged/neoforge/network/payload/ConfigFilePayload", "type");
   }
   public final java.lang.String toString() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, ConfigFilePayload.class, "net/neoforged/neoforge/network/payload/ConfigFilePayload", "toString");
   }
   public final int hashCode() {
      return 0;
   }
   public final boolean equals(java.lang.Object p0) {
      return false;
   }
   public java.lang.String fileName() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, ConfigFilePayload.class, "net/neoforged/neoforge/network/payload/ConfigFilePayload", "fileName");
   }
   public byte[] contents() {
      return (byte[])dev.neobridge.runtime.LateLink.stub(byte[].class, this, ConfigFilePayload.class, "net/neoforged/neoforge/network/payload/ConfigFilePayload", "contents");
   }
}
