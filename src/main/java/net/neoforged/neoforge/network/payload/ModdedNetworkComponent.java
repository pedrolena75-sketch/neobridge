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
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, ModdedNetworkComponent.class, "net/neoforged/neoforge/network/payload/ModdedNetworkComponent", "toString");
   }
   public final int hashCode() {
      return 0;
   }
   public final boolean equals(java.lang.Object p0) {
      return false;
   }
   public net.minecraft.resources.ResourceLocation id() {
      return (net.minecraft.resources.ResourceLocation)dev.neobridge.runtime.LateLink.stub(net.minecraft.resources.ResourceLocation.class, this, ModdedNetworkComponent.class, "net/neoforged/neoforge/network/payload/ModdedNetworkComponent", "id");
   }
   public java.util.Optional<java.lang.String> version() {
      return (java.util.Optional<java.lang.String>)dev.neobridge.runtime.LateLink.stub(java.util.Optional.class, this, ModdedNetworkComponent.class, "net/neoforged/neoforge/network/payload/ModdedNetworkComponent", "version");
   }
}
