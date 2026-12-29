package net.neoforged.neoforge.common.extensions;

import net.minecraft.network.PacketSendListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.minecraft.util.thread.ReentrantBlockableEventLoop;

public interface IServerCommonPacketListenerExtension extends ICommonPacketListener {
   private ServerCommonPacketListenerImpl self() {
      return (ServerCommonPacketListenerImpl)this;
   }

   @Override
   default void send(Packet<?> packet) {
      this.self().send(packet);
   }

   @Override
   default void send(CustomPacketPayload payload) {
      this.self().send(new ClientboundCustomPayloadPacket(payload));
   }

   default void send(Packet<?> packet, PacketSendListener listener) {
      this.self().send(packet, listener);
   }

   default void send(CustomPacketPayload payload, PacketSendListener listener) {
      this.self().send(new ClientboundCustomPayloadPacket(payload), listener);
   }

   @Override
   default void disconnect(Component reason) {
      this.self().disconnect(reason);
   }

   @Override
   default ReentrantBlockableEventLoop<?> getMainThreadEventLoop() {
      return this.self().server;
   }
}
