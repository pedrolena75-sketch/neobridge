package net.neoforged.neoforge.network;

import dev.neobridge.NeoBridge;
import dev.neobridge.network.ForgeChannel;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.network.CustomPayloadEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * O canal "cru" do Forge: nao sabe nada das mensagens, entrega o buffer a quem o ouve. E este que o collective usa, e o
 * unico dos canais do Forge que se viu mesmo em uso no 1.21.1.
 */
public class EventNetworkChannel extends Channel<Object> {
   private final ForgeChannel channel;
   private final List<Consumer<CustomPayloadEvent>> listeners = new CopyOnWriteArrayList<>();

   private final int version;

   public EventNetworkChannel(ResourceLocation id) {
      this(id, 0);
   }

   EventNetworkChannel(ResourceLocation id, int version) {
      this.version = version;
      this.channel = ForgeChannel.of(id);
      this.channel.setReceiver(this::receive);
   }

   public EventNetworkChannel addListener(Consumer<CustomPayloadEvent> listener) {
      if (listener != null) {
         this.listeners.add(listener);
      }

      return this;
   }

   /**
    * No Forge isto diz se o outro lado anunciou este canal no aperto de mao. Aqui nao ha aperto de mao por canal, por
    * isso responde-se que sim: o pacote segue e, se do outro lado ninguem o conhecer, e descartado em vez de rebentar.
    */
   public boolean isRemotePresent(Connection connection) {
      return true;
   }

   /** O que o Forge chama com o buffer ja escrito. O tipo e Object porque o do Forge e generico e apaga-se para Object. */
   public void send(Object message, Connection connection) {
      FriendlyByteBuf data = asBuffer(message);
      if (data != null) {
         this.channel.sendTo(ForgePacketDistributor.playerFor(connection), ForgePacketDistributor.isClientSide(connection), data);
      }
   }

   public void send(Object message, ForgePacketDistributor.PacketTarget target) {
      FriendlyByteBuf data = asBuffer(message);
      if (data != null) {
         target.neobridge$send(this.channel.payload(data));
      }
   }

   @Override
   public void encode(FriendlyByteBuf buffer, Object message) {
      FriendlyByteBuf data = asBuffer(message);
      if (data != null) {
         buffer.writeBytes(data.slice());
      }
   }

   @Override
   public int getProtocolVersion() {
      return this.version;
   }

   @Override
   public ResourceLocation getName() {
      return this.channel.id();
   }

   private void receive(FriendlyByteBuf data, IPayloadContext context) {
      CustomPayloadEvent event = new CustomPayloadEvent(this.channel.id(), data, new CustomPayloadEvent.Context(context), 0);

      for (Consumer<CustomPayloadEvent> listener : this.listeners) {
         listener.accept(event);
      }
   }

   private static FriendlyByteBuf asBuffer(Object message) {
      if (message instanceof FriendlyByteBuf buf) {
         return buf;
      } else if (message instanceof byte[] bytes) {
         FriendlyByteBuf buf = ForgeChannel.buffer();
         buf.writeBytes(bytes);
         return buf;
      } else {
         NeoBridge.LOG
            .warn("Canal de eventos do Forge: nao sei enviar um {}, o pacote foi deitado fora", message == null ? "null" : message.getClass().getName());
         return null;
      }
   }
}
