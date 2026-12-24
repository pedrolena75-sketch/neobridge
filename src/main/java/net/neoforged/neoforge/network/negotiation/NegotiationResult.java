package net.neoforged.neoforge.network.negotiation;

public final class NegotiationResult {
   private java.util.List<net.neoforged.neoforge.network.negotiation.NegotiatedNetworkComponent> components;
   private boolean success;
   private java.util.Map<net.minecraft.resources.ResourceLocation, net.minecraft.network.chat.Component> failureReasons;
   public NegotiationResult(java.util.List<net.neoforged.neoforge.network.negotiation.NegotiatedNetworkComponent> p0, boolean p1, java.util.Map<net.minecraft.resources.ResourceLocation, net.minecraft.network.chat.Component> p2) {
      this.components = p0;
      this.success = p1;
      this.failureReasons = p2;
   }
   public final java.lang.String toString() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, NegotiationResult.class, "net/neoforged/neoforge/network/negotiation/NegotiationResult", "toString");
   }
   public final int hashCode() {
      return 0;
   }
   public final boolean equals(java.lang.Object p0) {
      return false;
   }
   public java.util.List<net.neoforged.neoforge.network.negotiation.NegotiatedNetworkComponent> components() {
      return (java.util.List<net.neoforged.neoforge.network.negotiation.NegotiatedNetworkComponent>)dev.neobridge.runtime.LateLink.stub(java.util.List.class, this, NegotiationResult.class, "net/neoforged/neoforge/network/negotiation/NegotiationResult", "components");
   }
   public boolean success() {
      return false;
   }
   public java.util.Map<net.minecraft.resources.ResourceLocation, net.minecraft.network.chat.Component> failureReasons() {
      return (java.util.Map<net.minecraft.resources.ResourceLocation, net.minecraft.network.chat.Component>)dev.neobridge.runtime.LateLink.stub(java.util.Map.class, this, NegotiationResult.class, "net/neoforged/neoforge/network/negotiation/NegotiationResult", "failureReasons");
   }
}
