package net.neoforged.neoforge.network.negotiation;

public final class NegotiableNetworkComponent {
   private net.minecraft.resources.ResourceLocation id;
   private java.lang.String version;
   private java.util.Optional<net.minecraft.network.protocol.PacketFlow> flow;
   private boolean optional;
   public NegotiableNetworkComponent(net.neoforged.neoforge.network.registration.PayloadRegistration<?> p0) {
      this.id = null;
      this.version = null;
      this.flow = null;
      this.optional = false;
   }
   public NegotiableNetworkComponent(net.neoforged.neoforge.network.payload.ModdedNetworkQueryComponent p0) {
      this.id = null;
      this.version = null;
      this.flow = null;
      this.optional = false;
   }
   public NegotiableNetworkComponent(net.minecraft.resources.ResourceLocation p0, java.lang.String p1, java.util.Optional<net.minecraft.network.protocol.PacketFlow> p2, boolean p3) {
      this.id = p0;
      this.version = p1;
      this.flow = p2;
      this.optional = p3;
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
   public java.lang.String version() {
      return null;
   }
   public java.util.Optional<net.minecraft.network.protocol.PacketFlow> flow() {
      return null;
   }
   public boolean optional() {
      return false;
   }
}
