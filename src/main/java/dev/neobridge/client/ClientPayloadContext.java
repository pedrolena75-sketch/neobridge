package dev.neobridge.client;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.extensions.ICommonPacketListener;
import net.neoforged.neoforge.network.handling.IPayloadContext;

final class ClientPayloadContext implements IPayloadContext {
   static final ClientPayloadContext INSTANCE = new ClientPayloadContext();

   private ClientPayloadContext() {
   }

   @Override
   public ICommonPacketListener listener() {
      return null;
   }

   @Override
   public Player player() {
      return Minecraft.getInstance().player;
   }

   @Override
   public void reply(CustomPacketPayload payload) {
      ClientPlayNetworking.send(payload);
   }

   @Override
   public void disconnect(Component reason) {
      ClientPacketListener connection = Minecraft.getInstance().getConnection();
      if (connection != null) {
         connection.getConnection().disconnect(reason);
      }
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
         } catch (Throwable var4) {
            return CompletableFuture.failedFuture(var4);
         }
      } else {
         return mc.submit(task);
      }
   }

   @Override
   public PacketFlow flow() {
      return PacketFlow.CLIENTBOUND;
   }
}
