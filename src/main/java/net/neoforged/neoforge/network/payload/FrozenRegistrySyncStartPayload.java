package net.neoforged.neoforge.network.payload;

public final class FrozenRegistrySyncStartPayload implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
   private java.util.List<net.minecraft.resources.ResourceLocation> toAccess;
   public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.FrozenRegistrySyncStartPayload> TYPE = null;
   public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, net.neoforged.neoforge.network.payload.FrozenRegistrySyncStartPayload> STREAM_CODEC = null;
   public FrozenRegistrySyncStartPayload(java.util.List<net.minecraft.resources.ResourceLocation> p0) {
      this.toAccess = p0;
   }
   public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.FrozenRegistrySyncStartPayload> type() {
      return (net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.FrozenRegistrySyncStartPayload>)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type.class, this, FrozenRegistrySyncStartPayload.class, "net/neoforged/neoforge/network/payload/FrozenRegistrySyncStartPayload", "type");
   }
   public final java.lang.String toString() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, FrozenRegistrySyncStartPayload.class, "net/neoforged/neoforge/network/payload/FrozenRegistrySyncStartPayload", "toString");
   }
   public final int hashCode() {
      return 0;
   }
   public final boolean equals(java.lang.Object p0) {
      return false;
   }
   public java.util.List<net.minecraft.resources.ResourceLocation> toAccess() {
      return (java.util.List<net.minecraft.resources.ResourceLocation>)dev.neobridge.runtime.LateLink.stub(java.util.List.class, this, FrozenRegistrySyncStartPayload.class, "net/neoforged/neoforge/network/payload/FrozenRegistrySyncStartPayload", "toAccess");
   }
}
