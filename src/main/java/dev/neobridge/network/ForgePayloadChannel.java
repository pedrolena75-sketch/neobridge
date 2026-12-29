package dev.neobridge.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.Connection;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Set;
import io.netty.util.AttributeKey;
import java.util.function.BiConsumer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.event.network.CustomPayloadEvent;
import net.neoforged.neoforge.network.Channel;
import net.neoforged.neoforge.network.ChannelBuilder;
import net.neoforged.neoforge.network.NetworkProtocol;
import net.neoforged.neoforge.network.SimpleChannel;
import net.neoforged.neoforge.network.payload.PayloadConnection;
import net.neoforged.neoforge.network.payload.PayloadFlow;
import net.neoforged.neoforge.network.payload.PayloadProtocol;
import net.neoforged.neoforge.network.payload.handler.PayloadHandlerFlow;
import net.neoforged.neoforge.network.payload.handler.PayloadHandlerProtocol;
import net.neoforged.neoforge.network.simple.handler.SimplePacket;

/**
 * O payloadChannel do Forge 1.21.4: o mod traz os CustomPacketPayload ja feitos, por isso cada tipo e registado tal e
 * qual na rede do Fabric. O nome do canal so serve para o mod o ler.
 *
 * <p>shortcut: as fases de login e de configuracao sao tratadas como jogo, que e onde o NeoBridge tem rede; um mod que
 * precise mesmo de falar antes de o jogador entrar fica sem essa mensagem.
 */
public final class ForgePayloadChannel extends Channel<CustomPacketPayload> implements PayloadConnection<CustomPacketPayload> {
   private final Set<ResourceLocation> types = ConcurrentHashMap.newKeySet();

   public ForgePayloadChannel(ChannelBuilder builder) {
      super(builder);
   }

   @Override
   protected CustomPacketPayload neobridge$payload(CustomPacketPayload message) {
      return message;
   }

   /** Aqui cada tipo de pacote e um canal: basta o outro lado conhecer um. */
   @Override
   public boolean isRemotePresent(Connection connection) {
      return connection == null || this.types.stream().anyMatch(id -> NetworkBridge.hasChannel(connection, id));
   }

   @SuppressWarnings("unchecked")
   private <BUF extends FriendlyByteBuf, MSG extends CustomPacketPayload> void register(
      PacketFlow flow, CustomPacketPayload.Type<MSG> type, StreamCodec<BUF, MSG> codec, BiConsumer<MSG, CustomPayloadEvent.Context> handler
   ) {
      this.types.add(type.id());
      StreamCodec<RegistryFriendlyByteBuf, MSG> play = (StreamCodec<RegistryFriendlyByteBuf, MSG>)(StreamCodec<?, MSG>)codec;
      if (flow != PacketFlow.SERVERBOUND) {
         NetworkBridge.registerToClient(type, play, (message, context) -> handler.accept(message, new SimpleChannel.MessageContext(context)));
      }

      if (flow != PacketFlow.CLIENTBOUND) {
         NetworkBridge.registerToServer(type, play, (message, context) -> handler.accept(message, new SimpleChannel.MessageContext(context)));
      }
   }

   @Override
   public <NEWBUF extends FriendlyByteBuf, NEWBASE extends CustomPacketPayload> PayloadProtocol<NEWBUF, NEWBASE> protocol(NetworkProtocol<NEWBUF> protocol) {
      return new Flow<>(null);
   }

   @Override
   public <NEWBUF extends FriendlyByteBuf, CTX, NEWBASE extends SimplePacket<CTX> & CustomPacketPayload> PayloadHandlerProtocol<NEWBUF, NEWBASE> protocol(
      AttributeKey<CTX> key, NetworkProtocol<NEWBUF> protocol
   ) {
      return new HandlerFlow<CTX, NEWBUF, NEWBASE>(key, null);
   }

   private final class Flow<BUF extends FriendlyByteBuf, BASE extends CustomPacketPayload> implements PayloadFlow<BUF, BASE> {
      private final PacketFlow flow;

      private Flow(PacketFlow flow) {
         this.flow = flow;
      }

      @Override
      public PayloadFlow<BUF, BASE> flow(PacketFlow flow) {
         return new Flow<>(flow);
      }

      @Override
      public <MSG extends BASE> PayloadFlow<BUF, BASE> add(CustomPacketPayload.Type<MSG> type, StreamCodec<BUF, MSG> codec, BiConsumer<MSG, CustomPayloadEvent.Context> handler) {
         ForgePayloadChannel.this.register(this.flow, type, codec, handler);
         return this;
      }

      @Override
      public <NEWBUF extends FriendlyByteBuf, NEWBASE extends CustomPacketPayload> PayloadProtocol<NEWBUF, NEWBASE> protocol(NetworkProtocol<NEWBUF> protocol) {
         return ForgePayloadChannel.this.protocol(protocol);
      }

      @Override
      public <NEWBUF extends FriendlyByteBuf, NEWCTX, NEWBASE extends SimplePacket<NEWCTX> & CustomPacketPayload> PayloadHandlerProtocol<NEWBUF, NEWBASE> protocol(
         AttributeKey<NEWCTX> key, NetworkProtocol<NEWBUF> protocol
      ) {
         return ForgePayloadChannel.this.protocol(key, protocol);
      }

      @Override
      public ForgePayloadChannel build() {
         return ForgePayloadChannel.this;
      }
   }

   private final class HandlerFlow<CTX, BUF extends FriendlyByteBuf, BASE extends CustomPacketPayload> implements PayloadHandlerFlow<BUF, BASE> {
      private final AttributeKey<CTX> key;
      private final PacketFlow flow;

      private HandlerFlow(AttributeKey<CTX> key, PacketFlow flow) {
         this.key = key;
         this.flow = flow;
      }

      @Override
      public PayloadHandlerFlow<BUF, BASE> flow(PacketFlow flow) {
         return new HandlerFlow<>(this.key, flow);
      }

      @SuppressWarnings("unchecked")
      @Override
      public <MSG extends BASE> PayloadHandlerFlow<BUF, BASE> add(CustomPacketPayload.Type<MSG> type, StreamCodec<BUF, MSG> codec) {
         return this.add(type, codec, (message, context) -> ((SimplePacket<CTX>)message).handle(ForgePayloadChannel.this.neobridge$attribute(this.key, context), context));
      }

      @Override
      public <MSG extends BASE> PayloadHandlerFlow<BUF, BASE> addMain(CustomPacketPayload.Type<MSG> type, StreamCodec<BUF, MSG> codec) {
         return this.add(type, codec);
      }

      @Override
      public <MSG extends BASE> PayloadHandlerFlow<BUF, BASE> add(
         CustomPacketPayload.Type<MSG> type, StreamCodec<BUF, MSG> codec, BiConsumer<MSG, CustomPayloadEvent.Context> handler
      ) {
         ForgePayloadChannel.this.register(this.flow, type, codec, handler);
         return this;
      }

      @Override
      public <NEWBUF extends FriendlyByteBuf, NEWBASE extends CustomPacketPayload> PayloadProtocol<NEWBUF, NEWBASE> protocol(NetworkProtocol<NEWBUF> protocol) {
         return ForgePayloadChannel.this.protocol(protocol);
      }

      @Override
      public <NEWBUF extends FriendlyByteBuf, NEWCTX, NEWBASE extends SimplePacket<NEWCTX> & CustomPacketPayload> PayloadHandlerProtocol<NEWBUF, NEWBASE> protocol(
         AttributeKey<NEWCTX> key, NetworkProtocol<NEWBUF> protocol
      ) {
         return ForgePayloadChannel.this.protocol(key, protocol);
      }

      @Override
      public ForgePayloadChannel build() {
         return ForgePayloadChannel.this;
      }
   }
}
