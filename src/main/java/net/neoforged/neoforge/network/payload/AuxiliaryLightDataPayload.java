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
      return null;
   }
   public final java.lang.String toString() {
      return null;
   }
   public final int hashCode() {
      return 0;
   }
   public final boolean equals(java.lang.Object p0) {
      return false;
   }
   public net.minecraft.world.level.ChunkPos pos() {
      return null;
   }
   public java.util.Map<net.minecraft.core.BlockPos, java.lang.Byte> entries() {
      return null;
   }
}
