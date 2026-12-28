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
      return "ConfigFilePayload[fileName=" + this.fileName + ", contents=" + this.contents + "]";
   }
   public final int hashCode() {
      return java.util.Objects.hash(this.fileName, this.contents);
   }
   public final boolean equals(java.lang.Object p0) {
      return p0 instanceof ConfigFilePayload other && java.util.Objects.equals(this.fileName, other.fileName) && java.util.Objects.equals(this.contents, other.contents);
   }
   public java.lang.String fileName() {
      return this.fileName;
   }
   public byte[] contents() {
      return this.contents;
   }
}
