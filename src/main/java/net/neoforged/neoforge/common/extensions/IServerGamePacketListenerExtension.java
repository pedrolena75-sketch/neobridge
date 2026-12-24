package net.neoforged.neoforge.common.extensions;

public interface IServerGamePacketListenerExtension extends net.neoforged.neoforge.common.extensions.IServerCommonPacketListenerExtension {
   public default void sendBundled(net.minecraft.network.protocol.common.custom.CustomPacketPayload... p0) {
   }
   public default void sendBundled(java.lang.Iterable<net.minecraft.network.protocol.common.custom.CustomPacketPayload> p0) {
   }
}
