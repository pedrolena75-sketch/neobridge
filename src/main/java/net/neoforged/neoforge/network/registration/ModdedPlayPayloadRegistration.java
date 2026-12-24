package net.neoforged.neoforge.network.registration;

public final class ModdedPlayPayloadRegistration<T extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> {
   private net.minecraft.resources.ResourceLocation id;
   private java.lang.Class<T> type;
   private net.neoforged.neoforge.network.handling.IPayloadHandler<T> handler;
   private net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, T> reader;
   public ModdedPlayPayloadRegistration(net.minecraft.resources.ResourceLocation p0, java.lang.Class<T> p1, net.neoforged.neoforge.network.handling.IPayloadHandler<T> p2, net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, T> p3) {
      this.id = p0;
      this.type = p1;
      this.handler = p2;
      this.reader = p3;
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
   public net.minecraft.resources.ResourceLocation id() {
      return null;
   }
   public java.lang.Class<T> type() {
      return null;
   }
   public net.neoforged.neoforge.network.handling.IPayloadHandler<T> handler() {
      return null;
   }
   public net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, T> reader() {
      return null;
   }
}
