package net.neoforged.neoforge.network.handling;

import io.netty.channel.ChannelHandlerContext;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.minecraft.network.Connection;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.network.ConfigurationTask.Type;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.extensions.ICommonPacketListener;

public interface IPayloadContext {
   ICommonPacketListener listener();

   default Connection connection() {
      throw new UnsupportedOperationException("IPayloadContext.connection() nao e suportado pelo NeoBridge");
   }

   Player player();

   void reply(CustomPacketPayload var1);

   void disconnect(Component var1);

   CompletableFuture<Void> enqueueWork(Runnable var1);

   <T> CompletableFuture<T> enqueueWork(Supplier<T> var1);

   PacketFlow flow();

   default ConnectionProtocol protocol() {
      return ConnectionProtocol.PLAY;
   }

   default void handle(Packet<?> packet) {
      throw new UnsupportedOperationException("IPayloadContext.handle(Packet) nao e suportado pelo NeoBridge");
   }

   default void handle(CustomPacketPayload payload) {
      throw new UnsupportedOperationException("IPayloadContext.handle(CustomPacketPayload) nao e suportado pelo NeoBridge");
   }

   default void finishCurrentTask(Type type) {
   }

   default ChannelHandlerContext channelHandlerContext() {
      throw new UnsupportedOperationException("IPayloadContext.channelHandlerContext() nao e suportado pelo NeoBridge");
   }
}
