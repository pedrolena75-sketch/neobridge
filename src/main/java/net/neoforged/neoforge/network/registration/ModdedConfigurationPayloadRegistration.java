package net.neoforged.neoforge.network.registration;

public final class ModdedConfigurationPayloadRegistration<T extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> {
   private net.minecraft.resources.ResourceLocation id;
   private java.lang.Class<T> type;
   private net.neoforged.neoforge.network.handling.IPayloadHandler<T> handler;
   private net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, T> reader;
   public ModdedConfigurationPayloadRegistration(net.minecraft.resources.ResourceLocation p0, java.lang.Class<T> p1, net.neoforged.neoforge.network.handling.IPayloadHandler<T> p2, net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, T> p3) {
      this.id = p0;
      this.type = p1;
      this.handler = p2;
      this.reader = p3;
   }
   public final java.lang.String toString() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, ModdedConfigurationPayloadRegistration.class, "net/neoforged/neoforge/network/registration/ModdedConfigurationPayloadRegistration", "toString");
   }
   public final int hashCode() {
      return 0;
   }
   public final boolean equals(java.lang.Object p0) {
      return false;
   }
   public net.minecraft.resources.ResourceLocation id() {
      return (net.minecraft.resources.ResourceLocation)dev.neobridge.runtime.LateLink.stub(net.minecraft.resources.ResourceLocation.class, this, ModdedConfigurationPayloadRegistration.class, "net/neoforged/neoforge/network/registration/ModdedConfigurationPayloadRegistration", "id");
   }
   public java.lang.Class<T> type() {
      return (java.lang.Class<T>)dev.neobridge.runtime.LateLink.stub(java.lang.Class.class, this, ModdedConfigurationPayloadRegistration.class, "net/neoforged/neoforge/network/registration/ModdedConfigurationPayloadRegistration", "type");
   }
   public net.neoforged.neoforge.network.handling.IPayloadHandler<T> handler() {
      return (net.neoforged.neoforge.network.handling.IPayloadHandler<T>)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.network.handling.IPayloadHandler.class, this, ModdedConfigurationPayloadRegistration.class, "net/neoforged/neoforge/network/registration/ModdedConfigurationPayloadRegistration", "handler");
   }
   public net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, T> reader() {
      return (net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, T>)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.codec.StreamCodec.class, this, ModdedConfigurationPayloadRegistration.class, "net/neoforged/neoforge/network/registration/ModdedConfigurationPayloadRegistration", "reader");
   }
}
