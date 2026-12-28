package net.neoforged.neoforge.network.negotiation;

public final class NegotiatedNetworkComponent {
   private net.minecraft.resources.ResourceLocation id;
   private java.lang.String version;
   public NegotiatedNetworkComponent(net.minecraft.resources.ResourceLocation p0, java.lang.String p1) {
      this.id = p0;
      this.version = p1;
   }
   public final java.lang.String toString() {
      return "NegotiatedNetworkComponent[id=" + this.id + ", version=" + this.version + "]";
   }
   public final int hashCode() {
      return java.util.Objects.hash(this.id, this.version);
   }
   public final boolean equals(java.lang.Object p0) {
      return p0 instanceof NegotiatedNetworkComponent other && java.util.Objects.equals(this.id, other.id) && java.util.Objects.equals(this.version, other.version);
   }
   public net.minecraft.resources.ResourceLocation id() {
      return this.id;
   }
   public java.lang.String version() {
      return this.version;
   }
}
