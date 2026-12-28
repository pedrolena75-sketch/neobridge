package net.neoforged.neoforge.network.registration;

public final class ModdedConfigurationPayloadRegistration<T extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> {
   private net.minecraft.resources.ResourceLocation id;
   private java.lang.Class<T> type;
   private net.neoforged.neoforge.network.handling.IPayloadHandler<T> handler;
   private net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, T> reader;
   public ModdedConfigurationPayloadRegistration(net.minecraft.resources.ResourceLocation p0, java.lang.Class<T> p1, net.neoforged.neoforge.network.handling.IPayloadHandler<T> p2, net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, T> p3) {
      this.id = p0;
      this.type = p1;
      this.handler = p2;
      this.reader = p3;
   }
   public final java.lang.String toString() {
      return "ModdedConfigurationPayloadRegistration[id=" + this.id + ", type=" + this.type + ", handler=" + this.handler + ", reader=" + this.reader + "]";
   }
   public final int hashCode() {
      return java.util.Objects.hash(this.id, this.type, this.handler, this.reader);
   }
   public final boolean equals(java.lang.Object p0) {
      return p0 instanceof ModdedConfigurationPayloadRegistration<?> other && java.util.Objects.equals(this.id, other.id) && java.util.Objects.equals(this.type, other.type) && java.util.Objects.equals(this.handler, other.handler) && java.util.Objects.equals(this.reader, other.reader);
   }
   public net.minecraft.resources.ResourceLocation id() {
      return this.id;
   }
   public java.lang.Class<T> type() {
      return this.type;
   }
   public net.neoforged.neoforge.network.handling.IPayloadHandler<T> handler() {
      return this.handler;
   }
   public net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, T> reader() {
      return this.reader;
   }
}
