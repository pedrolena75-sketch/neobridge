package dev.neobridge.network;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.extensions.ICommonPacketListener;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** O contexto de um pacote recebido durante a fase de configuracao: ainda nao ha jogador. */
public final class ConfigurationPayloadContext implements IPayloadContext {
   private final ServerConfigurationPacketListenerImpl listener;

   public ConfigurationPayloadContext(ServerConfigurationPacketListenerImpl listener) {
      this.listener = listener;
   }

   @Override
   public ICommonPacketListener listener() {
      return (ICommonPacketListener)this.listener;
   }

   @Override
   public Player player() {
      return null;
   }

   @Override
   public void reply(CustomPacketPayload payload) {
      if (net.fabricmc.fabric.api.networking.v1.ServerConfigurationNetworking.canSend(this.listener, payload.type())) {
         net.fabricmc.fabric.api.networking.v1.ServerConfigurationNetworking.send(this.listener, payload);
      }
   }

   @Override
   public void disconnect(Component reason) {
      this.listener.disconnect(reason);
   }

   @Override
   public CompletableFuture<Void> enqueueWork(Runnable work) {
      return this.enqueueWork(() -> {
         work.run();
         return null;
      });
   }

   /** Como no NeoForge: o trabalho vai para a thread do servidor, nao fica na thread da rede onde o pacote chegou. */
   @Override
   public <T> CompletableFuture<T> enqueueWork(Supplier<T> work) {
      net.minecraft.server.MinecraftServer server = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
      if (server != null && !server.isSameThread()) {
         return server.submit(work);
      }

      try {
         return CompletableFuture.completedFuture(work.get());
      } catch (Throwable t) {
         // sem esta linha a excecao morria dentro de um future que ninguem olha, e a ligacao ficava pendurada
         dev.neobridge.NeoBridge.LOG.error("Falhou o trabalho de um pacote de configuracao de mod", t);
         return CompletableFuture.failedFuture(t);
      }
   }

   @Override
   public PacketFlow flow() {
      return PacketFlow.SERVERBOUND;
   }

   @Override
   public net.minecraft.network.ConnectionProtocol protocol() {
      return net.minecraft.network.ConnectionProtocol.CONFIGURATION;
   }

   @Override
   public void finishCurrentTask(net.minecraft.server.network.ConfigurationTask.Type type) {
      dev.neobridge.compat.VanillaStatics.finishCurrentTask(this.listener, type);
   }
}
