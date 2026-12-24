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
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, AuxiliaryLightDataPayload.class, "net/neoforged/neoforge/network/payload/AuxiliaryLightDataPayload", "toString");
   }
   public final int hashCode() {
      return 0;
   }
   public final boolean equals(java.lang.Object p0) {
      return false;
   }
   public net.minecraft.world.level.ChunkPos pos() {
      return (net.minecraft.world.level.ChunkPos)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.level.ChunkPos.class, this, AuxiliaryLightDataPayload.class, "net/neoforged/neoforge/network/payload/AuxiliaryLightDataPayload", "pos");
   }
   public java.util.Map<net.minecraft.core.BlockPos, java.lang.Byte> entries() {
      return (java.util.Map<net.minecraft.core.BlockPos, java.lang.Byte>)dev.neobridge.runtime.LateLink.stub(java.util.Map.class, this, AuxiliaryLightDataPayload.class, "net/neoforged/neoforge/network/payload/AuxiliaryLightDataPayload", "entries");
   }
}
