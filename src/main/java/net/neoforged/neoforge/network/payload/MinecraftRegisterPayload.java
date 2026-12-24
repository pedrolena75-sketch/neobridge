package net.neoforged.neoforge.network.payload;

public final class MinecraftRegisterPayload implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
   private java.util.Set<net.minecraft.resources.ResourceLocation> newChannels;
   public static final net.minecraft.resources.ResourceLocation ID = null;
   public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.MinecraftRegisterPayload> TYPE = null;
   public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, net.neoforged.neoforge.network.payload.MinecraftRegisterPayload> STREAM_CODEC = null;
   public MinecraftRegisterPayload(java.util.Set<net.minecraft.resources.ResourceLocation> p0) {
      this.newChannels = p0;
   }
   public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.MinecraftRegisterPayload> type() {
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
   public java.util.Set<net.minecraft.resources.ResourceLocation> newChannels() {
      return null;
   }
}
