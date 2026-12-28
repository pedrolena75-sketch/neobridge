package dev.neobridge.network;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.extensions.ICommonPacketListener;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class ServerPayloadContext implements IPayloadContext {
   private final ServerPlayer player;

   public ServerPayloadContext(ServerPlayer player) {
      this.player = player;
   }

   @Override
   public ICommonPacketListener listener() {
      return null;
   }

   public ServerPlayer player() {
      return this.player;
   }

   @Override
   public void reply(CustomPacketPayload payload) {
      ServerPlayNetworking.send(this.player, payload);
   }

   @Override
   public void disconnect(Component reason) {
      this.player.connection.disconnect(reason);
   }

   @Override
   public CompletableFuture<Void> enqueueWork(Runnable task) {
      return this.enqueueWork(() -> {
         task.run();
         return null;
      });
   }

   @Override
   public <T> CompletableFuture<T> enqueueWork(Supplier<T> task) {
      MinecraftServer server = this.player.getServer();
      if (server != null && !server.isSameThread()) {
         return server.submit(task);
      } else {
         try {
            return CompletableFuture.completedFuture(task.get());
         } catch (Throwable t) {
            // um CompletableFuture falhado que ninguem olha e uma excecao perdida: o handler do pacote do mod falhava
            // calado e o jogador ficava a olhar para um ecra que nao mexia, sem nada no log
            dev.neobridge.NeoBridge.LOG.error("Falhou o trabalho de um pacote de mod", t);
            return CompletableFuture.failedFuture(t);
         }
      }
   }

   @Override
   public PacketFlow flow() {
      return PacketFlow.SERVERBOUND;
   }

   @Override
   public net.minecraft.network.Connection connection() {
      return dev.neobridge.compat.VanillaStatics.connection(this.player.connection);
   }
}
