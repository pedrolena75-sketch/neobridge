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
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, ModdedPlayPayloadRegistration.class, "net/neoforged/neoforge/network/registration/ModdedPlayPayloadRegistration", "toString");
   }
   public final int hashCode() {
      return 0;
   }
   public final boolean equals(java.lang.Object p0) {
      return false;
   }
   public net.minecraft.resources.ResourceLocation id() {
      return (net.minecraft.resources.ResourceLocation)dev.neobridge.runtime.LateLink.stub(net.minecraft.resources.ResourceLocation.class, this, ModdedPlayPayloadRegistration.class, "net/neoforged/neoforge/network/registration/ModdedPlayPayloadRegistration", "id");
   }
   public java.lang.Class<T> type() {
      return (java.lang.Class<T>)dev.neobridge.runtime.LateLink.stub(java.lang.Class.class, this, ModdedPlayPayloadRegistration.class, "net/neoforged/neoforge/network/registration/ModdedPlayPayloadRegistration", "type");
   }
   public net.neoforged.neoforge.network.handling.IPayloadHandler<T> handler() {
      return (net.neoforged.neoforge.network.handling.IPayloadHandler<T>)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.network.handling.IPayloadHandler.class, this, ModdedPlayPayloadRegistration.class, "net/neoforged/neoforge/network/registration/ModdedPlayPayloadRegistration", "handler");
   }
   public net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, T> reader() {
      return (net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, T>)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.codec.StreamCodec.class, this, ModdedPlayPayloadRegistration.class, "net/neoforged/neoforge/network/registration/ModdedPlayPayloadRegistration", "reader");
   }
}
