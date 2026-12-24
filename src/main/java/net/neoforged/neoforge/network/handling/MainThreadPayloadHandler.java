package net.neoforged.neoforge.network.handling;

public final class MainThreadPayloadHandler<T extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> implements net.neoforged.neoforge.network.handling.IPayloadHandler<T> {
   private net.neoforged.neoforge.network.handling.IPayloadHandler<T> handler;
   public MainThreadPayloadHandler(net.neoforged.neoforge.network.handling.IPayloadHandler<T> p0) {
      this.handler = p0;
   }
   public void handle(T p0, net.neoforged.neoforge.network.handling.IPayloadContext p1) {
   }
   public final java.lang.String toString() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, MainThreadPayloadHandler.class, "net/neoforged/neoforge/network/handling/MainThreadPayloadHandler", "toString");
   }
   public final int hashCode() {
      return 0;
   }
   public final boolean equals(java.lang.Object p0) {
      return false;
   }
   public net.neoforged.neoforge.network.handling.IPayloadHandler<T> handler() {
      return (net.neoforged.neoforge.network.handling.IPayloadHandler<T>)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.network.handling.IPayloadHandler.class, this, MainThreadPayloadHandler.class, "net/neoforged/neoforge/network/handling/MainThreadPayloadHandler", "handler");
   }
}
