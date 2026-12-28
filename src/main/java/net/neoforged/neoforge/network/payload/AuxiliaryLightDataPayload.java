package net.neoforged.neoforge.network.payload;

public final class AuxiliaryLightDataPayload implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
   private net.minecraft.world.level.ChunkPos pos;
   private java.util.Map<net.minecraft.core.BlockPos, java.lang.Byte> entries;
   public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.AuxiliaryLightDataPayload> TYPE = null;
   public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, net.neoforged.neoforge.network.payload.AuxiliaryLightDataPayload> STREAM_CODEC = null;
   public AuxiliaryLightDataPayload(net.minecraft.world.level.ChunkPos p0, java.util.Map<net.minecraft.core.BlockPos, java.lang.Byte> p1) {
      this.pos = p0;
      this.entries = p1;
   }
   public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.AuxiliaryLightDataPayload> type() {
      return (net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.AuxiliaryLightDataPayload>)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type.class, this, AuxiliaryLightDataPayload.class, "net/neoforged/neoforge/network/payload/AuxiliaryLightDataPayload", "type");
   }
   public final java.lang.String toString() {
      return "AuxiliaryLightDataPayload[pos=" + this.pos + ", entries=" + this.entries + "]";
   }
   public final int hashCode() {
      return java.util.Objects.hash(this.pos, this.entries);
   }
   public final boolean equals(java.lang.Object p0) {
      return p0 instanceof AuxiliaryLightDataPayload other && java.util.Objects.equals(this.pos, other.pos) && java.util.Objects.equals(this.entries, other.entries);
   }
   public net.minecraft.world.level.ChunkPos pos() {
      return this.pos;
   }
   public java.util.Map<net.minecraft.core.BlockPos, java.lang.Byte> entries() {
      return this.entries;
   }
}
