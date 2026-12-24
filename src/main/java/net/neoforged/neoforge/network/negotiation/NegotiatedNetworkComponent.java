package net.neoforged.neoforge.network.negotiation;

public final class NegotiatedNetworkComponent {
   private net.minecraft.resources.ResourceLocation id;
   private java.lang.String version;
   public NegotiatedNetworkComponent(net.minecraft.resources.ResourceLocation p0, java.lang.String p1) {
      this.id = p0;
      this.version = p1;
   }
   public final java.lang.String toString() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, NegotiatedNetworkComponent.class, "net/neoforged/neoforge/network/negotiation/NegotiatedNetworkComponent", "toString");
   }
   public final int hashCode() {
      return 0;
   }
   public final boolean equals(java.lang.Object p0) {
      return false;
   }
   public net.minecraft.resources.ResourceLocation id() {
      return (net.minecraft.resources.ResourceLocation)dev.neobridge.runtime.LateLink.stub(net.minecraft.resources.ResourceLocation.class, this, NegotiatedNetworkComponent.class, "net/neoforged/neoforge/network/negotiation/NegotiatedNetworkComponent", "id");
   }
   public java.lang.String version() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, NegotiatedNetworkComponent.class, "net/neoforged/neoforge/network/negotiation/NegotiatedNetworkComponent", "version");
   }
}
