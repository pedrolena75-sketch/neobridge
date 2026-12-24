package net.neoforged.neoforge.network.registration;

public final class NetworkChannel {
   private net.minecraft.resources.ResourceLocation id;
   private java.lang.String chosenVersion;
   public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, net.neoforged.neoforge.network.registration.NetworkChannel> STREAM_CODEC = null;
   public NetworkChannel(net.minecraft.resources.ResourceLocation p0, java.lang.String p1) {
      this.id = p0;
      this.chosenVersion = p1;
   }
   public final java.lang.String toString() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, NetworkChannel.class, "net/neoforged/neoforge/network/registration/NetworkChannel", "toString");
   }
   public final int hashCode() {
      return 0;
   }
   public final boolean equals(java.lang.Object p0) {
      return false;
   }
   public net.minecraft.resources.ResourceLocation id() {
      return (net.minecraft.resources.ResourceLocation)dev.neobridge.runtime.LateLink.stub(net.minecraft.resources.ResourceLocation.class, this, NetworkChannel.class, "net/neoforged/neoforge/network/registration/NetworkChannel", "id");
   }
   public java.lang.String chosenVersion() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, NetworkChannel.class, "net/neoforged/neoforge/network/registration/NetworkChannel", "chosenVersion");
   }
}
