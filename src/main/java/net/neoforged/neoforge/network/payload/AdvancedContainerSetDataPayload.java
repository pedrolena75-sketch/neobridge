package net.neoforged.neoforge.network.payload;

public final class AdvancedContainerSetDataPayload implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
   private byte containerId;
   private short dataId;
   private int value;
   public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.AdvancedContainerSetDataPayload> TYPE = null;
   public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, net.neoforged.neoforge.network.payload.AdvancedContainerSetDataPayload> STREAM_CODEC = null;
   public AdvancedContainerSetDataPayload(byte p0, short p1, int p2) {
      this.containerId = p0;
      this.dataId = p1;
      this.value = p2;
   }
   public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.AdvancedContainerSetDataPayload> type() {
      return (net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.AdvancedContainerSetDataPayload>)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type.class, this, AdvancedContainerSetDataPayload.class, "net/neoforged/neoforge/network/payload/AdvancedContainerSetDataPayload", "type");
   }
   public net.minecraft.network.protocol.game.ClientboundContainerSetDataPacket toVanillaPacket() {
      return (net.minecraft.network.protocol.game.ClientboundContainerSetDataPacket)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.protocol.game.ClientboundContainerSetDataPacket.class, this, AdvancedContainerSetDataPayload.class, "net/neoforged/neoforge/network/payload/AdvancedContainerSetDataPayload", "toVanillaPacket");
   }
   public final java.lang.String toString() {
      return "AdvancedContainerSetDataPayload[containerId=" + this.containerId + ", dataId=" + this.dataId + ", value=" + this.value + "]";
   }
   public final int hashCode() {
      return java.util.Objects.hash(this.containerId, this.dataId, this.value);
   }
   public final boolean equals(java.lang.Object p0) {
      return p0 instanceof AdvancedContainerSetDataPayload other && java.util.Objects.equals(this.containerId, other.containerId) && java.util.Objects.equals(this.dataId, other.dataId) && java.util.Objects.equals(this.value, other.value);
   }
   public byte containerId() {
      return (byte)0;
   }
   public short dataId() {
      return (short)0;
   }
   public int value() {
      return this.value;
   }
}
