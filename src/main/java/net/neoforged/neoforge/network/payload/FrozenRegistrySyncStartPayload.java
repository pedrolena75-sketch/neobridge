package net.neoforged.neoforge.network.payload;

public final class FrozenRegistrySyncStartPayload implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
   private java.util.List<net.minecraft.resources.ResourceLocation> toAccess;
   public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.FrozenRegistrySyncStartPayload> TYPE = null;
   public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, net.neoforged.neoforge.network.payload.FrozenRegistrySyncStartPayload> STREAM_CODEC = null;
   public FrozenRegistrySyncStartPayload(java.util.List<net.minecraft.resources.ResourceLocation> p0) {
      this.toAccess = p0;
   }
   public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.FrozenRegistrySyncStartPayload> type() {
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
   public java.util.List<net.minecraft.resources.ResourceLocation> toAccess() {
      return null;
   }
}
