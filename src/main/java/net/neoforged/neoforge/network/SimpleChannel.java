/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.network;

import io.netty.util.AttributeKey;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.simple.SimpleFlow;
import net.neoforged.neoforge.network.simple.SimpleProtocol;
import net.neoforged.neoforge.network.simple.handler.SimpleHandlerFlow;
import net.neoforged.neoforge.network.simple.handler.SimpleHandlerProtocol;
import net.neoforged.neoforge.network.simple.handler.SimplePacket;
import org.apache.commons.lang3.function.TriConsumer;
import dev.neobridge.NeoBridge;
import dev.neobridge.network.ForgeChannel;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.network.CustomPayloadEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * O canal com mensagens do Forge: cada mensagem tem um numero, um escritor, um leitor e quem a trata. No fio vai o
 * numero num varint e a seguir o que o mod escrever, que e o formato do Forge.
 *
 * <p>Ha duas geracoes desta API a viver lado a lado no Forge 1.21.1 — a do {@code NetworkRegistry.newSimpleChannel},
 * que e a que a documentacao dele ainda mostra, e a do {@link ChannelBuilder}. As duas entram por aqui.
 */
public class SimpleChannel extends Channel<Object> implements net.neoforged.neoforge.network.simple.SimpleConnection<Object> {
   private final ForgeChannel channel;
   private final Map<Class<?>, SimpleChannel.Registration> byClass = new ConcurrentHashMap<>();
   private final Map<Integer, SimpleChannel.Registration> byIndex = new ConcurrentHashMap<>();

   public SimpleChannel(ResourceLocation id) {
      this(ChannelBuilder.named(id));
   }

   SimpleChannel(ChannelBuilder builder) {
      super(builder);
      this.channel = ForgeChannel.of(builder.getName());
      this.channel.setReceiver(this::receive);
   }

   public <MSG> SimpleChannel registerMessage(
      int index,
      Class<MSG> type,
      BiConsumer<MSG, FriendlyByteBuf> encoder,
      Function<FriendlyByteBuf, MSG> decoder,
      BiConsumer<MSG, Supplier<NetworkEvent.Context>> handler
   ) {
      return this.add(index, type, encoder, decoder, handler);
   }

   /** O mesmo com o sentido declarado. O sentido nao muda nada aqui: a rede do Fabric ja sabe de onde veio o pacote. */
   public <MSG> SimpleChannel registerMessage(
      int index,
      Class<MSG> type,
      BiConsumer<MSG, FriendlyByteBuf> encoder,
      Function<FriendlyByteBuf, MSG> decoder,
      BiConsumer<MSG, Supplier<NetworkEvent.Context>> handler,
      Optional<NetworkDirection> direction
   ) {
      return this.add(index, type, encoder, decoder, handler);
   }

   public <MSG> SimpleChannel.MessageBuilder<MSG> messageBuilder(Class<MSG> type) {
      return new SimpleChannel.MessageBuilder<>(this, type, this.byIndex.size());
   }

   public <MSG> SimpleChannel.MessageBuilder<MSG> messageBuilder(Class<MSG> type, int index) {
      return new SimpleChannel.MessageBuilder<>(this, type, index);
   }

   public <MSG> SimpleChannel.MessageBuilder<MSG> messageBuilder(Class<MSG> type, NetworkProtocol<?> protocol) {
      return this.messageBuilder(type);
   }

   public <MSG> SimpleChannel.MessageBuilder<MSG> messageBuilder(Class<MSG> type, int index, NetworkProtocol<?> protocol) {
      return this.messageBuilder(type, index);
   }

   public <MSG> SimpleChannel.MessageBuilder<MSG> messageBuilder(Class<MSG> type, NetworkDirection direction) {
      return new SimpleChannel.MessageBuilder<>(this, type, this.byIndex.size());
   }

   public <MSG> SimpleChannel.MessageBuilder<MSG> messageBuilder(Class<MSG> type, int index, NetworkDirection direction) {
      return new SimpleChannel.MessageBuilder<>(this, type, index);
   }

   public void send(ForgePacketDistributor.PacketTarget target, Object message) {
      this.send(message, target);
   }

   public void sendToServer(Object message) {
      this.neobridge$sendTo(message, null, true);
   }

   public void sendTo(Object message, Connection connection, NetworkDirection direction) {
      this.send(message, connection);
   }

   public void reply(Object message, NetworkEvent.Context context) {
      this.neobridge$sendTo(message, context == null ? null : context.getSender(), context != null && context.isClientSide());
   }

   private <MSG> SimpleChannel add(
      int index, Class<MSG> type, BiConsumer<MSG, FriendlyByteBuf> encoder, Function<FriendlyByteBuf, MSG> decoder, BiConsumer<MSG, ?> handler
   ) {
      SimpleChannel.Registration registration = new SimpleChannel.Registration(
         index, type, (BiConsumer<Object, FriendlyByteBuf>)encoder, (Function<FriendlyByteBuf, Object>)decoder, (BiConsumer<Object, Object>)handler
      );
      this.byClass.put(type, registration);
      this.byIndex.put(index, registration);
      return this;
   }

   /** Chamado no fim do registo; no Forge fecha o canal, aqui nao ha nada para fechar. */
   public SimpleChannel build() {
      return this;
   }

   @Override
   protected CustomPacketPayload neobridge$payload(Object message) {
      FriendlyByteBuf data = this.encode(message);
      return data == null ? null : this.channel.payload(data);
   }

   private <MSG> void neobridge$add(Class<MSG> type, StreamCodec<? extends FriendlyByteBuf, MSG> codec, BiConsumer<MSG, CustomPayloadEvent.Context> handler) {
      this.messageBuilder(type).codec(codec).consumer(handler).add();
   }

   @Override
   public <NEWBUF extends FriendlyByteBuf, NEWBASE> SimpleProtocol<NEWBUF, NEWBASE> protocol(NetworkProtocol<NEWBUF> protocol) {
      return new Flow<>(null);
   }

   @Override
   public <NEWBUF extends FriendlyByteBuf, CTX, NEWBASE extends SimplePacket<CTX>> SimpleHandlerProtocol<NEWBUF, NEWBASE> protocol(
      AttributeKey<CTX> key, NetworkProtocol<NEWBUF> protocol
   ) {
      return new HandlerFlow<CTX, NEWBUF, NEWBASE>(key, null);
   }

   private final class Flow<BUF extends FriendlyByteBuf, BASE> implements SimpleFlow<BUF, BASE> {
      private final PacketFlow flow;

      private Flow(PacketFlow flow) {
         this.flow = flow;
      }

      @Override
      public SimpleFlow<BUF, BASE> flow(PacketFlow flow) {
         return new Flow<>(flow);
      }

      @Override
      public <MSG extends BASE> SimpleFlow<BUF, BASE> add(Class<MSG> type, StreamCodec<BUF, MSG> codec, BiConsumer<MSG, CustomPayloadEvent.Context> handler) {
         SimpleChannel.this.neobridge$add(type, codec, handler);
         return this;
      }

      @Override
      public <NEWBUF extends FriendlyByteBuf, NEWBASE> SimpleProtocol<NEWBUF, NEWBASE> protocol(NetworkProtocol<NEWBUF> protocol) {
         return SimpleChannel.this.protocol(protocol);
      }

      @Override
      public <NEWBUF extends FriendlyByteBuf, NEWCTX, NEWBASE extends SimplePacket<NEWCTX>> SimpleHandlerProtocol<NEWBUF, NEWBASE> protocol(
         AttributeKey<NEWCTX> key, NetworkProtocol<NEWBUF> protocol
      ) {
         return SimpleChannel.this.protocol(key, protocol);
      }

      @Override
      public SimpleChannel build() {
         return SimpleChannel.this;
      }
   }

   private final class HandlerFlow<CTX, BUF extends FriendlyByteBuf, BASE> implements SimpleHandlerFlow<BUF, BASE> {
      private final AttributeKey<CTX> key;
      private final PacketFlow flow;

      private HandlerFlow(AttributeKey<CTX> key, PacketFlow flow) {
         this.key = key;
         this.flow = flow;
      }

      @Override
      public SimpleHandlerFlow<BUF, BASE> flow(PacketFlow flow) {
         return new HandlerFlow<>(this.key, flow);
      }

      @SuppressWarnings("unchecked")
      @Override
      public <MSG extends BASE> SimpleHandlerFlow<BUF, BASE> add(Class<MSG> type, StreamCodec<BUF, MSG> codec) {
         return this.add(type, codec, (message, context) -> ((SimplePacket<CTX>)message).handle(SimpleChannel.this.neobridge$attribute(this.key, context), context));
      }

      @Override
      public <MSG extends BASE> SimpleHandlerFlow<BUF, BASE> addMain(Class<MSG> type, StreamCodec<BUF, MSG> codec) {
         return this.add(type, codec);
      }

      @Override
      public <MSG extends BASE> SimpleHandlerFlow<BUF, BASE> add(
         Class<MSG> type, StreamCodec<BUF, MSG> codec, BiConsumer<MSG, CustomPayloadEvent.Context> handler
      ) {
         SimpleChannel.this.neobridge$add(type, codec, handler);
         return this;
      }

      @Override
      public <NEWBUF extends FriendlyByteBuf, NEWBASE> SimpleProtocol<NEWBUF, NEWBASE> protocol(NetworkProtocol<NEWBUF> protocol) {
         return SimpleChannel.this.protocol(protocol);
      }

      @Override
      public <NEWBUF extends FriendlyByteBuf, NEWCTX, NEWBASE extends SimplePacket<NEWCTX>> SimpleHandlerProtocol<NEWBUF, NEWBASE> protocol(
         AttributeKey<NEWCTX> key, NetworkProtocol<NEWBUF> protocol
      ) {
         return SimpleChannel.this.protocol(key, protocol);
      }

      @Override
      public SimpleChannel build() {
         return SimpleChannel.this;
      }
   }

   private FriendlyByteBuf encode(Object message) {
      if (message == null) {
         return null;
      } else {
         SimpleChannel.Registration registration = this.lookup(message.getClass());
         if (registration == null) {
            NeoBridge.LOG.warn("Canal {} do Forge: a mensagem {} nao foi registada, nao vai sair daqui", this.channel.id(), message.getClass().getName());
            return null;
         } else {
            FriendlyByteBuf buf = ForgeChannel.buffer();
            buf.writeVarInt(registration.index);
            registration.encoder.accept(message, buf);
            return buf;
         }
      }
   }

   /** O Forge aceita a classe exata; aceitar tambem as de cima evita falhar calado com mensagens que herdam. */
   private SimpleChannel.Registration lookup(Class<?> type) {
      for (Class<?> probe = type; probe != null && probe != Object.class; probe = probe.getSuperclass()) {
         SimpleChannel.Registration registration = this.byClass.get(probe);
         if (registration != null) {
            return registration;
         }
      }

      return null;
   }

   private void receive(FriendlyByteBuf data, IPayloadContext context) {
      int index = data.readVarInt();
      SimpleChannel.Registration registration = this.byIndex.get(index);
      if (registration == null) {
         NeoBridge.LOG.warn("Canal {} do Forge: chegou a mensagem numero {}, que ninguem registou", this.channel.id(), index);
      } else {
         Object message = registration.decoder.apply(data);
         registration.handler.accept(message, new SimpleChannel.MessageContext(context));
      }
   }

   /**
    * O segundo argumento de quem trata a mensagem mudou de geracao para geracao: era um
    * {@code Supplier<NetworkEvent.Context>} e passou a ser o proprio {@code CustomPayloadEvent.Context}. Os genericos
    * apagam-se, por isso o descritor e o mesmo e nao da para ter os dois metodos. Entao entrega-se um objeto que e as
    * duas coisas ao mesmo tempo, e cada mod ve o que espera ver.
    */
   public static final class MessageContext extends CustomPayloadEvent.Context implements Supplier<NetworkEvent.Context> {
      private final NetworkEvent.Context legacy;

      public MessageContext(IPayloadContext context) {
         super(context);
         this.legacy = new NetworkEvent.Context(this);
      }

      @Override
      public NetworkEvent.Context get() {
         return this.legacy;
      }
   }

   private static final class Registration {
      private final int index;
      private final Class<?> type;
      private final BiConsumer<Object, FriendlyByteBuf> encoder;
      private final Function<FriendlyByteBuf, Object> decoder;
      private final BiConsumer<Object, Object> handler;

      private Registration(
         int index,
         Class<?> type,
         BiConsumer<Object, FriendlyByteBuf> encoder,
         Function<FriendlyByteBuf, Object> decoder,
         BiConsumer<Object, Object> handler
      ) {
         this.index = index;
         this.type = type;
         this.encoder = encoder;
         this.decoder = decoder;
         this.handler = handler;
      }
   }

   public static final class MessageBuilder<MSG> {
      private final SimpleChannel channel;
      private final Class<MSG> type;
      private final int index;
      private BiConsumer<MSG, FriendlyByteBuf> encoder;
      private Function<FriendlyByteBuf, MSG> decoder;
      private BiConsumer<MSG, ?> handler;

      MessageBuilder(SimpleChannel channel, Class<MSG> type, int index) {
         this.channel = channel;
         this.type = type;
         this.index = index;
      }

      public SimpleChannel.MessageBuilder<MSG> encoder(BiConsumer<MSG, FriendlyByteBuf> encoder) {
         this.encoder = encoder;
         return this;
      }

      public SimpleChannel.MessageBuilder<MSG> decoder(Function<FriendlyByteBuf, MSG> decoder) {
         this.decoder = decoder;
         return this;
      }

      /** O sentido nao muda nada aqui: o ForgeChannel recebe nos dois. */
      public SimpleChannel.MessageBuilder<MSG> direction(PacketFlow direction) {
         return this;
      }

      @SuppressWarnings("unchecked")
      public SimpleChannel.MessageBuilder<MSG> codec(StreamCodec<? extends FriendlyByteBuf, MSG> codec) {
         StreamCodec<FriendlyByteBuf, MSG> any = (StreamCodec<FriendlyByteBuf, MSG>)codec;
         this.encoder = (message, buf) -> any.encode(buf, message);
         this.decoder = any::decode;
         return this;
      }

      /** O contexto serve as duas geracoes: e o do Forge atual e tambem o Supplier que a API antiga esperava. */
      public SimpleChannel.MessageBuilder<MSG> consumer(BiConsumer<MSG, CustomPayloadEvent.Context> handler) {
         this.handler = handler;
         return this;
      }

      public SimpleChannel.MessageBuilder<MSG> consumerMainThread(BiConsumer<MSG, CustomPayloadEvent.Context> handler) {
         return this.consumer(handler);
      }

      public <C> SimpleChannel.MessageBuilder<MSG> consumerMainThread(AttributeKey<C> key, TriConsumer<C, MSG, CustomPayloadEvent.Context> handler) {
         return this.consumer((message, context) -> handler.accept(this.channel.neobridge$attribute(key, context), message, context));
      }

      public SimpleChannel.MessageBuilder<MSG> consumerNetworkThread(BiConsumer<MSG, CustomPayloadEvent.Context> handler) {
         return this.consumer(handler);
      }

      public <C> SimpleChannel.MessageBuilder<MSG> consumerNetworkThread(AttributeKey<C> key, TriConsumer<C, MSG, CustomPayloadEvent.Context> handler) {
         return this.consumerMainThread(key, handler);
      }

      public SimpleChannel.MessageBuilder<MSG> consumerNetworkThread(ToBooleanBiFunction<MSG, CustomPayloadEvent.Context> handler) {
         return this.consumer(handler::applyAsBool);
      }

      public <C> SimpleChannel.MessageBuilder<MSG> consumerNetworkThread(AttributeKey<C> key, ToBooleanTriFunction<C, MSG, CustomPayloadEvent.Context> handler) {
         return this.consumer((message, context) -> handler.applyAsBool(this.channel.neobridge$attribute(key, context), message, context));
      }

      public SimpleChannel add() {
         return this.channel.add(this.index, this.type, this.encoder, this.decoder, this.handler);
      }

      @FunctionalInterface
      public interface ToBooleanBiFunction<T, U> {
         boolean applyAsBool(T first, U second);
      }

      @FunctionalInterface
      public interface ToBooleanTriFunction<T, U, V> {
         boolean applyAsBool(T first, U second, V third);
      }
   }
}
