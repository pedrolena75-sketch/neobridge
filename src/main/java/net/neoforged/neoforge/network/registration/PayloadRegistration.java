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
      return (net.minecraft.resources.ResourceLocation)dev.neobridge.runtime.LateLink.stub(net.minecraft.resources.ResourceLocation.class, this, PayloadRegistration.class, "net/neoforged/neoforge/network/registration/PayloadRegistration", "id");
   }
   public boolean matchesFlow(net.minecraft.network.protocol.PacketFlow p0) {
      return false;
   }
   public final java.lang.String toString() {
      return "PayloadRegistration[type=" + this.type + ", codec=" + this.codec + ", handler=" + this.handler + ", protocols=" + this.protocols + ", flow=" + this.flow + ", version=" + this.version + ", optional=" + this.optional + "]";
   }
   public final int hashCode() {
      return java.util.Objects.hash(this.type, this.codec, this.handler, this.protocols, this.flow, this.version, this.optional);
   }
   public final boolean equals(java.lang.Object p0) {
      return p0 instanceof PayloadRegistration<?> other && java.util.Objects.equals(this.type, other.type) && java.util.Objects.equals(this.codec, other.codec) && java.util.Objects.equals(this.handler, other.handler) && java.util.Objects.equals(this.protocols, other.protocols) && java.util.Objects.equals(this.flow, other.flow) && java.util.Objects.equals(this.version, other.version) && java.util.Objects.equals(this.optional, other.optional);
   }
   public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<T> type() {
      return this.type;
   }
   public net.minecraft.network.codec.StreamCodec<? super net.minecraft.network.RegistryFriendlyByteBuf, T> codec() {
      return this.codec;
   }
   public net.neoforged.neoforge.network.handling.IPayloadHandler<T> handler() {
      return this.handler;
   }
   public java.util.List<net.minecraft.network.ConnectionProtocol> protocols() {
      return this.protocols;
   }
   public java.util.Optional<net.minecraft.network.protocol.PacketFlow> flow() {
      return this.flow;
   }
   public java.lang.String version() {
      return this.version;
   }
   public boolean optional() {
      return this.optional;
   }
}
