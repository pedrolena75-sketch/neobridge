package dev.neobridge.client;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.client.multiplayer.ClientConfigurationPacketListenerImpl;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.extensions.ICommonPacketListener;
import net.neoforged.neoforge.network.handling.IPayloadContext;

final class ClientPayloadContext implements IPayloadContext {
   private final ClientCommonPacketListenerImpl listener;

   ClientPayloadContext(ClientCommonPacketListenerImpl listener) {
      this.listener = listener;
   }

   @Override
   public ICommonPacketListener listener() {
      return (ICommonPacketListener)this.listener;
   }

   @Override
   public Player player() {
      return Minecraft.getInstance().player;
   }

   @Override
   public void reply(CustomPacketPayload payload) {
      if (this.listener instanceof ClientConfigurationPacketListenerImpl) {
         ClientConfigurationNetworking.send(payload);
      } else {
         ClientPlayNetworking.send(payload);
      }
   }

   @Override
   public void disconnect(Component reason) {
      this.connection().disconnect(reason);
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
      Minecraft mc = Minecraft.getInstance();
      if (mc.isSameThread()) {
         try {
            return CompletableFuture.completedFuture(task.get());
         } catch (Throwable t) {
            // um CompletableFuture falhado que ninguem olha e uma excecao perdida: o handler do pacote do mod falhava
            // calado e o jogador ficava a olhar para um ecra que nao mexia, sem nada no log
            dev.neobridge.NeoBridge.LOG.error("Falhou o trabalho de um pacote de mod", t);
            return CompletableFuture.failedFuture(t);
         }
      } else {
         return mc.submit(task);
      }
   }

   @Override
   public PacketFlow flow() {
      return PacketFlow.CLIENTBOUND;
   }

   @Override
   public ConnectionProtocol protocol() {
      return this.listener.protocol();
   }
}
