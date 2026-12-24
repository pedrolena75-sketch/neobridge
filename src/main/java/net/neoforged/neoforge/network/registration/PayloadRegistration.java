package net.neoforged.neoforge.network.registration;

public final class PayloadRegistration<T extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> {
   private net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<T> type;
   private net.minecraft.network.codec.StreamCodec<? super net.minecraft.network.RegistryFriendlyByteBuf, T> codec;
   private net.neoforged.neoforge.network.handling.IPayloadHandler<T> handler;
   private java.util.List<net.minecraft.network.ConnectionProtocol> protocols;
   private java.util.Optional<net.minecraft.network.protocol.PacketFlow> flow;
   private java.lang.String version;
   private boolean optional;
   public PayloadRegistration(net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<T> p0, net.minecraft.network.codec.StreamCodec<? super net.minecraft.network.RegistryFriendlyByteBuf, T> p1, net.neoforged.neoforge.network.handling.IPayloadHandler<T> p2, java.util.List<net.minecraft.network.ConnectionProtocol> p3, java.util.Optional<net.minecraft.network.protocol.PacketFlow> p4, java.lang.String p5, boolean p6) {
      this.type = p0;
      this.codec = p1;
      this.handler = p2;
      this.protocols = p3;
      this.flow = p4;
      this.version = p5;
      this.optional = p6;
   }
   public net.minecraft.resources.ResourceLocation id() {
      return null;
   }
   public boolean matchesFlow(net.minecraft.network.protocol.PacketFlow p0) {
      return false;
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
   public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<T> type() {
      return null;
   }
   public net.minecraft.network.codec.StreamCodec<? super net.minecraft.network.RegistryFriendlyByteBuf, T> codec() {
      return null;
   }
   public net.neoforged.neoforge.network.handling.IPayloadHandler<T> handler() {
      return null;
   }
   public java.util.List<net.minecraft.network.ConnectionProtocol> protocols() {
      return null;
   }
   public java.util.Optional<net.minecraft.network.protocol.PacketFlow> flow() {
      return null;
   }
   public java.lang.String version() {
      return null;
   }
   public boolean optional() {
      return false;
   }
}
