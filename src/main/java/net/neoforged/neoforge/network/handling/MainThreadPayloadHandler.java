package net.neoforged.neoforge.network.handling;

public final class MainThreadPayloadHandler<T extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> implements net.neoforged.neoforge.network.handling.IPayloadHandler<T> {
   private net.neoforged.neoforge.network.handling.IPayloadHandler<T> handler;
   public MainThreadPayloadHandler(net.neoforged.neoforge.network.handling.IPayloadHandler<T> p0) {
      this.handler = p0;
   }
   public void handle(T p0, net.neoforged.neoforge.network.handling.IPayloadContext p1) {
   }
   public final java.lang.String toString() {
      return "MainThreadPayloadHandler[handler=" + this.handler + "]";
   }
   public final int hashCode() {
      return java.util.Objects.hash(this.handler);
   }
   public final boolean equals(java.lang.Object p0) {
      return p0 instanceof MainThreadPayloadHandler<?> other && java.util.Objects.equals(this.handler, other.handler);
   }
   public net.neoforged.neoforge.network.handling.IPayloadHandler<T> handler() {
      return this.handler;
   }
}
