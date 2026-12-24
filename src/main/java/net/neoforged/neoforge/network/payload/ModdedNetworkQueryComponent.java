package net.neoforged.neoforge.network.payload;

public final class ModdedNetworkQueryComponent {
   private net.minecraft.resources.ResourceLocation id;
   private java.lang.String version;
   private java.util.Optional<net.minecraft.network.protocol.PacketFlow> flow;
   private boolean optional;
   public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, net.neoforged.neoforge.network.payload.ModdedNetworkQueryComponent> STREAM_CODEC = null;
   public ModdedNetworkQueryComponent(net.neoforged.neoforge.network.registration.PayloadRegistration<?> p0) {
      this.id = null;
      this.version = null;
      this.flow = null;
      this.optional = false;
   }
   public ModdedNetworkQueryComponent(net.minecraft.resources.ResourceLocation p0, java.lang.String p1, java.util.Optional<net.minecraft.network.protocol.PacketFlow> p2, boolean p3) {
      this.id = p0;
      this.version = p1;
      this.flow = p2;
      this.optional = p3;
   }
   public final java.lang.String toString() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, ModdedNetworkQueryComponent.class, "net/neoforged/neoforge/network/payload/ModdedNetworkQueryComponent", "toString");
   }
   public final int hashCode() {
      return 0;
   }
   public final boolean equals(java.lang.Object p0) {
      return false;
   }
   public net.minecraft.resources.ResourceLocation id() {
      return (net.minecraft.resources.ResourceLocation)dev.neobridge.runtime.LateLink.stub(net.minecraft.resources.ResourceLocation.class, this, ModdedNetworkQueryComponent.class, "net/neoforged/neoforge/network/payload/ModdedNetworkQueryComponent", "id");
   }
   public java.lang.String version() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, ModdedNetworkQueryComponent.class, "net/neoforged/neoforge/network/payload/ModdedNetworkQueryComponent", "version");
   }
   public java.util.Optional<net.minecraft.network.protocol.PacketFlow> flow() {
      return (java.util.Optional<net.minecraft.network.protocol.PacketFlow>)dev.neobridge.runtime.LateLink.stub(java.util.Optional.class, this, ModdedNetworkQueryComponent.class, "net/neoforged/neoforge/network/payload/ModdedNetworkQueryComponent", "flow");
   }
   public boolean optional() {
      return false;
   }
}
