package net.neoforged.neoforge.network.payload;

public final class ModdedNetworkComponent {
   private net.minecraft.resources.ResourceLocation id;
   private java.util.Optional<java.lang.String> version;
   public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, net.neoforged.neoforge.network.payload.ModdedNetworkComponent> STREAM_CODEC = null;
   public ModdedNetworkComponent(net.minecraft.resources.ResourceLocation p0, java.util.Optional<java.lang.String> p1) {
      this.id = p0;
      this.version = p1;
   }
   public final java.lang.String toString() {
      return "ModdedNetworkComponent[id=" + this.id + ", version=" + this.version + "]";
   }
   public final int hashCode() {
      return java.util.Objects.hash(this.id, this.version);
   }
   public final boolean equals(java.lang.Object p0) {
      return p0 instanceof ModdedNetworkComponent other && java.util.Objects.equals(this.id, other.id) && java.util.Objects.equals(this.version, other.version);
   }
   public net.minecraft.resources.ResourceLocation id() {
      return this.id;
   }
   public java.util.Optional<java.lang.String> version() {
      return this.version;
   }
}
