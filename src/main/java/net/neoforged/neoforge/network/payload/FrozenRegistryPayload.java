package net.neoforged.neoforge.network.payload;

public final class FrozenRegistryPayload implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
   private net.minecraft.resources.ResourceLocation registryName;
   private net.neoforged.neoforge.registries.RegistrySnapshot snapshot;
   public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.FrozenRegistryPayload> TYPE = null;
   public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, net.neoforged.neoforge.network.payload.FrozenRegistryPayload> STREAM_CODEC = null;
   public FrozenRegistryPayload(net.minecraft.resources.ResourceLocation p0, net.neoforged.neoforge.registries.RegistrySnapshot p1) {
      this.registryName = p0;
      this.snapshot = p1;
   }
   public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.FrozenRegistryPayload> type() {
      return (net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.FrozenRegistryPayload>)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type.class, this, FrozenRegistryPayload.class, "net/neoforged/neoforge/network/payload/FrozenRegistryPayload", "type");
   }
   public final java.lang.String toString() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, FrozenRegistryPayload.class, "net/neoforged/neoforge/network/payload/FrozenRegistryPayload", "toString");
   }
   public final int hashCode() {
      return 0;
   }
   public final boolean equals(java.lang.Object p0) {
      return false;
   }
   public net.minecraft.resources.ResourceLocation registryName() {
      return (net.minecraft.resources.ResourceLocation)dev.neobridge.runtime.LateLink.stub(net.minecraft.resources.ResourceLocation.class, this, FrozenRegistryPayload.class, "net/neoforged/neoforge/network/payload/FrozenRegistryPayload", "registryName");
   }
   public net.neoforged.neoforge.registries.RegistrySnapshot snapshot() {
      return (net.neoforged.neoforge.registries.RegistrySnapshot)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.registries.RegistrySnapshot.class, this, FrozenRegistryPayload.class, "net/neoforged/neoforge/network/payload/FrozenRegistryPayload", "snapshot");
   }
}
