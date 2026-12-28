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
      return "NetworkChannel[id=" + this.id + ", chosenVersion=" + this.chosenVersion + "]";
   }
   public final int hashCode() {
      return java.util.Objects.hash(this.id, this.chosenVersion);
   }
   public final boolean equals(java.lang.Object p0) {
      return p0 instanceof NetworkChannel other && java.util.Objects.equals(this.id, other.id) && java.util.Objects.equals(this.chosenVersion, other.chosenVersion);
   }
   public net.minecraft.resources.ResourceLocation id() {
      return this.id;
   }
   public java.lang.String chosenVersion() {
      return this.chosenVersion;
   }
}
