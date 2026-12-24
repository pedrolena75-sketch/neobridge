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
   public net.minecraft.resources.ResourceLocation registryName() {
      return null;
   }
   public net.neoforged.neoforge.registries.RegistrySnapshot snapshot() {
      return null;
   }
}
