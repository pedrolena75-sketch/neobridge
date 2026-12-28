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
      return (net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.MinecraftRegisterPayload>)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type.class, this, MinecraftRegisterPayload.class, "net/neoforged/neoforge/network/payload/MinecraftRegisterPayload", "type");
   }
   public final java.lang.String toString() {
      return "MinecraftRegisterPayload[newChannels=" + this.newChannels + "]";
   }
   public final int hashCode() {
      return java.util.Objects.hash(this.newChannels);
   }
   public final boolean equals(java.lang.Object p0) {
      return p0 instanceof MinecraftRegisterPayload other && java.util.Objects.equals(this.newChannels, other.newChannels);
   }
   public java.util.Set<net.minecraft.resources.ResourceLocation> newChannels() {
      return this.newChannels;
   }
}
