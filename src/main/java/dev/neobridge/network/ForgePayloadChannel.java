package dev.neobridge.network;

import dev.neobridge.NeoBridge;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import net.minecraft.network.Connection;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.network.CustomPayloadEvent;
import net.neoforged.neoforge.network.Channel;
import net.neoforged.neoforge.network.ForgePacketDistributor;
import net.neoforged.neoforge.network.NetworkProtocol;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.payload.PayloadConnection;
import net.neoforged.neoforge.network.payload.PayloadFlow;
import net.neoforged.neoforge.network.payload.PayloadProtocol;

/**
 * O canal de payloads do Forge ({@code ChannelBuilder.payloadChannel()}). Cada mensagem ja e um pacote do jogo com o seu
 * id, que e o que o Fabric regista: aqui so se liga uma coisa a outra, na fase e no sentido que o mod pedir.
 */
public final class ForgePayloadChannel extends Channel<CustomPacketPayload> {
   private final ResourceLocation name;
   private final int version;
   private final Map<ResourceLocation, StreamCodec<FriendlyByteBuf, CustomPacketPayload>> codecs = new ConcurrentHashMap<>();

   public ForgePayloadChannel(ResourceLocation name, int version) {
      this.name = name;
      this.version = version;
   }

   public PayloadConnection<CustomPacketPayload> builder() {
      return new Step<>(null, null);
   }

   @Override
   public ResourceLocation getName() {
      return this.name;
   }

   @Override
   public int getProtocolVersion() {
      return this.version;
   }

   /** O nome do canal nao viaja, so os ids das mensagens: ha canal se o outro lado conhecer alguma. */
   @Override
   public boolean isRemotePresent(Connection connection) {
      return connection != null && this.codecs.keySet().stream().anyMatch(id -> NetworkBridge.hasChannel(connection.getPacketListener(), id));
   }

   @Override
   public void encode(FriendlyByteBuf buffer, CustomPacketPayload message) {
      StreamCodec<FriendlyByteBuf, CustomPacketPayload> codec = this.codecs.get(message.type().id());
      if (codec == null) {
         throw new IllegalArgumentException("Canal " + this.name + ": a mensagem " + message.type().id() + " nao foi registada");
      }

      codec.encode(buffer, message);
   }

   @Override
   public void send(CustomPacketPayload message, ForgePacketDistributor.PacketTarget target) {
      target.neobridge$send(message);
   }

   @Override
   public void send(CustomPacketPayload message, Connection connection) {
      ServerPlayer player = ForgePacketDistributor.playerFor(connection);
      if (player != null) {
         NetworkBridge.sendToPlayer(player, message);
      } else if (connection != null && NetworkBridge.hasChannel(connection.getPacketListener(), message.type().id())) {
         // a fase de configuracao, em que ainda nao ha jogador, e o cliente em qualquer das fases
         connection.send(
            ForgePacketDistributor.isClientSide(connection) ? new ServerboundCustomPayloadPacket(message) : new ClientboundCustomPayloadPacket(message)
         );
      } else {
         NeoBridge.LOG.debug("Canal {} do Forge: o outro lado nao aceita {}", this.name, message.type().id());
      }
   }

   @SuppressWarnings("unchecked")
   private <MSG extends CustomPacketPayload> void register(
      ConnectionProtocol phase,
      PacketFlow flow,
      CustomPacketPayload.Type<MSG> type,
      StreamCodec<? extends FriendlyByteBuf, MSG> codec,
      BiConsumer<MSG, CustomPayloadEvent.Context> handler
   ) {
      this.codecs.put(type.id(), (StreamCodec<FriendlyByteBuf, CustomPacketPayload>)(StreamCodec<?, ?>)codec);
      if (phase == ConnectionProtocol.LOGIN) {
         NeoBridge.LOG.warn("Canal {} do Forge: {} e da fase de login, que o NeoBridge nao liga", this.name, type.id());
         return;
      }

      if (phase != ConnectionProtocol.CONFIGURATION) {
         StreamCodec<RegistryFriendlyByteBuf, MSG> play = (StreamCodec<RegistryFriendlyByteBuf, MSG>)codec;
         if (flow != PacketFlow.SERVERBOUND) {
            NetworkBridge.registerToClient(type, play, (message, context) -> this.deliver(message, context, handler));
         }

         if (flow != PacketFlow.CLIENTBOUND) {
            NetworkBridge.registerToServer(type, play, (message, context) -> this.deliver(message, context, handler));
         }
      }

      if (phase != ConnectionProtocol.PLAY) {
         StreamCodec<FriendlyByteBuf, MSG> plain = (StreamCodec<FriendlyByteBuf, MSG>)codec;
         if (flow != PacketFlow.SERVERBOUND) {
            ConfigurationBridge.registerToClient(type, plain, (message, context) -> this.deliver(message, context, handler));
         }

         if (flow != PacketFlow.CLIENTBOUND) {
            ConfigurationBridge.registerToServer(type, plain, (message, context) -> this.deliver(message, context, handler));
         }
      }
   }

   /** Um mod que rebente a tratar um pacote nao pode levar o jogo com ele. */
   private <MSG> void deliver(MSG message, IPayloadContext context, BiConsumer<MSG, CustomPayloadEvent.Context> handler) {
      try {
         handler.accept(message, new CustomPayloadEvent.Context(context));
      } catch (Throwable e) {
         NeoBridge.LOG.error("O canal {} do Forge rebentou a tratar um pacote", this.name, e);
      }
   }

   /** Os passos fase, sentido e mensagem sao o mesmo objeto com mais ou menos preenchido. */
   private final class Step<BUF extends FriendlyByteBuf> implements PayloadFlow<BUF, CustomPacketPayload> {
      private final ConnectionProtocol phase;
      private final PacketFlow flow;

      private Step(ConnectionProtocol phase, PacketFlow flow) {
         this.phase = phase;
         this.flow = flow;
      }

      @Override
      public <NEW extends FriendlyByteBuf> PayloadProtocol<NEW, CustomPacketPayload> protocol(NetworkProtocol<NEW> protocol) {
         return new Step<>(protocol == null ? null : protocol.toVanilla(), null);
      }

      @Override
      public PayloadFlow<BUF, CustomPacketPayload> flow(PacketFlow flow) {
         return new Step<>(this.phase, flow);
      }

      @Override
      public <MSG extends CustomPacketPayload> PayloadFlow<BUF, CustomPacketPayload> add(
         CustomPacketPayload.Type<MSG> type, StreamCodec<BUF, MSG> codec, BiConsumer<MSG, CustomPayloadEvent.Context> handler
      ) {
         ForgePayloadChannel.this.register(this.phase, this.flow, type, codec, handler);
         return this;
      }

      @Override
      public Channel<CustomPacketPayload> build() {
         return ForgePayloadChannel.this;
      }
   }
}
