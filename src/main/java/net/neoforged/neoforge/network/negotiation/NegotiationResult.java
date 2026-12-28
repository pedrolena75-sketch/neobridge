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
      return "NegotiationResult[components=" + this.components + ", success=" + this.success + ", failureReasons=" + this.failureReasons + "]";
   }
   public final int hashCode() {
      return java.util.Objects.hash(this.components, this.success, this.failureReasons);
   }
   public final boolean equals(java.lang.Object p0) {
      return p0 instanceof NegotiationResult other && java.util.Objects.equals(this.components, other.components) && java.util.Objects.equals(this.success, other.success) && java.util.Objects.equals(this.failureReasons, other.failureReasons);
   }
   public java.util.List<net.neoforged.neoforge.network.negotiation.NegotiatedNetworkComponent> components() {
      return this.components;
   }
   public boolean success() {
      return this.success;
   }
   public java.util.Map<net.minecraft.resources.ResourceLocation, net.minecraft.network.chat.Component> failureReasons() {
      return this.failureReasons;
   }
}
