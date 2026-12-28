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
      return "FrozenRegistryPayload[registryName=" + this.registryName + ", snapshot=" + this.snapshot + "]";
   }
   public final int hashCode() {
      return java.util.Objects.hash(this.registryName, this.snapshot);
   }
   public final boolean equals(java.lang.Object p0) {
      return p0 instanceof FrozenRegistryPayload other && java.util.Objects.equals(this.registryName, other.registryName) && java.util.Objects.equals(this.snapshot, other.snapshot);
   }
   public net.minecraft.resources.ResourceLocation registryName() {
      return this.registryName;
   }
   public net.neoforged.neoforge.registries.RegistrySnapshot snapshot() {
      return this.snapshot;
   }
}
