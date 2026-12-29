package net.neoforged.neoforge.common.extensions;

import dev.neobridge.ext.MenuBridge;
import dev.neobridge.network.NetworkBridge;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.util.thread.ReentrantBlockableEventLoop;
import net.neoforged.neoforge.network.connection.ConnectionType;

/** O que as ligacoes do jogo sabem fazer no NeoForge, dos dois lados (posto nas classes do jogo pelos mixins). */
public interface ICommonPacketListener extends PacketListener {
   default void send(Packet<?> packet) {
      this.getConnection().send(packet);
   }

   void send(CustomPacketPayload payload);

   void disconnect(Component reason);

   Connection getConnection();

   ReentrantBlockableEventLoop<?> getMainThreadEventLoop();

   default boolean hasChannel(ResourceLocation payloadId) {
      return NetworkBridge.hasChannel(this, payloadId);
   }

   default boolean hasChannel(CustomPacketPayload.Type<?> type) {
      return this.hasChannel(type.id());
   }

   default boolean hasChannel(CustomPacketPayload payload) {
      return this.hasChannel(payload.type());
   }

   // shortcut: so um jogador ja no mundo se sabe se tem o NeoBridge; nos outros casos conta como tendo
   default ConnectionType getConnectionType() {
      return this instanceof ServerGamePacketListenerImpl && !this.hasChannel(MenuBridge.MenuData.TYPE) ? ConnectionType.OTHER : ConnectionType.NEOFORGE;
   }
}
