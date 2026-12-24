package net.neoforged.neoforge.common.extensions;

public interface IClientCommonPacketListenerExtension extends net.neoforged.neoforge.common.extensions.ICommonPacketListener {
   public default void send(net.minecraft.network.protocol.common.custom.CustomPacketPayload p0) {
   }
   public default void disconnect(net.minecraft.network.chat.Component p0) {
   }
   public default net.minecraft.util.thread.ReentrantBlockableEventLoop<?> getMainThreadEventLoop() {
      return null;
   }
}
