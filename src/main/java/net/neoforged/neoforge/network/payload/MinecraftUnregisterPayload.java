package net.neoforged.neoforge.network.payload;

public final class MinecraftUnregisterPayload implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
   private java.util.Set<net.minecraft.resources.ResourceLocation> forgottenChannels;
   public static final net.minecraft.resources.ResourceLocation ID = null;
   public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.MinecraftUnregisterPayload> TYPE = null;
   public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, net.neoforged.neoforge.network.payload.MinecraftUnregisterPayload> STREAM_CODEC = null;
   public MinecraftUnregisterPayload(java.util.Set<net.minecraft.resources.ResourceLocation> p0) {
      this.forgottenChannels = p0;
   }
   public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.MinecraftUnregisterPayload> type() {
      return (net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.MinecraftUnregisterPayload>)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type.class, this, MinecraftUnregisterPayload.class, "net/neoforged/neoforge/network/payload/MinecraftUnregisterPayload", "type");
   }
   public final java.lang.String toString() {
      return "MinecraftUnregisterPayload[forgottenChannels=" + this.forgottenChannels + "]";
   }
   public final int hashCode() {
      return java.util.Objects.hash(this.forgottenChannels);
   }
   public final boolean equals(java.lang.Object p0) {
      return p0 instanceof MinecraftUnregisterPayload other && java.util.Objects.equals(this.forgottenChannels, other.forgottenChannels);
   }
   public java.util.Set<net.minecraft.resources.ResourceLocation> forgottenChannels() {
      return this.forgottenChannels;
   }
}
