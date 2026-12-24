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
      return null;
   }
   public final int hashCode() {
      return 0;
   }
   public final boolean equals(java.lang.Object p0) {
      return false;
   }
   public java.util.List<net.neoforged.neoforge.network.negotiation.NegotiatedNetworkComponent> components() {
      return null;
   }
   public boolean success() {
      return false;
   }
   public java.util.Map<net.minecraft.resources.ResourceLocation, net.minecraft.network.chat.Component> failureReasons() {
      return null;
   }
}
