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
   public java.lang.String chosenVersion() {
      return null;
   }
}
