package net.neoforged.neoforge.network.payload;

public final class KnownRegistryDataMapsReplyPayload implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
   private java.util.Map<net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<?>>, java.util.Collection<net.minecraft.resources.ResourceLocation>> dataMaps;
   public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.KnownRegistryDataMapsReplyPayload> TYPE = null;
   public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, net.neoforged.neoforge.network.payload.KnownRegistryDataMapsReplyPayload> STREAM_CODEC = null;
   public KnownRegistryDataMapsReplyPayload(java.util.Map<net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<?>>, java.util.Collection<net.minecraft.resources.ResourceLocation>> p0) {
      this.dataMaps = p0;
   }
   public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.KnownRegistryDataMapsReplyPayload> type() {
      return (net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.KnownRegistryDataMapsReplyPayload>)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type.class, this, KnownRegistryDataMapsReplyPayload.class, "net/neoforged/neoforge/network/payload/KnownRegistryDataMapsReplyPayload", "type");
   }
   public final java.lang.String toString() {
      return "KnownRegistryDataMapsReplyPayload[dataMaps=" + this.dataMaps + "]";
   }
   public final int hashCode() {
      return java.util.Objects.hash(this.dataMaps);
   }
   public final boolean equals(java.lang.Object p0) {
      return p0 instanceof KnownRegistryDataMapsReplyPayload other && java.util.Objects.equals(this.dataMaps, other.dataMaps);
   }
   public java.util.Map<net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<?>>, java.util.Collection<net.minecraft.resources.ResourceLocation>> dataMaps() {
      return this.dataMaps;
   }
}
