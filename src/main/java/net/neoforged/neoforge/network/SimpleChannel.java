package net.neoforged.neoforge.network;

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
public class SimpleChannel extends Channel<Object> {
   private final ForgeChannel channel;
   private final Map<Class<?>, SimpleChannel.Registration> byClass = new ConcurrentHashMap<>();
   private final Map<Integer, SimpleChannel.Registration> byIndex = new ConcurrentHashMap<>();

   private final int version;

   public SimpleChannel(ResourceLocation id) {
      this(id, 0);
   }

   SimpleChannel(ResourceLocation id, int version) {
      this.version = version;
      this.channel = ForgeChannel.of(id);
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

   public <MSG> SimpleChannel.MessageBuilder<MSG> messageBuilder(Class<MSG> type, NetworkDirection direction) {
      return new SimpleChannel.MessageBuilder<>(this, type, this.byIndex.size());
   }

   public <MSG> SimpleChannel.MessageBuilder<MSG> messageBuilder(Class<MSG> type, int index, NetworkDirection direction) {
      return new SimpleChannel.MessageBuilder<>(this, type, index);
   }

   public <MSG> SimpleChannel.MessageBuilder<MSG> messageBuilder(Class<MSG> type, NetworkProtocol<?> protocol) {
      return new SimpleChannel.MessageBuilder<>(this, type, this.byIndex.size());
   }

   public <MSG> SimpleChannel.MessageBuilder<MSG> messageBuilder(Class<MSG> type, int index, NetworkProtocol<?> protocol) {
      return new SimpleChannel.MessageBuilder<>(this, type, index);
   }

   public void send(ForgePacketDistributor.PacketTarget target, Object message) {
      this.dispatch(message, target);
   }

   /** A ordem da geracao nova. Sao descritores diferentes, por isso as duas podem viver juntas. */
   public void send(Object message, ForgePacketDistributor.PacketTarget target) {
      this.dispatch(message, target);
   }

   /** Pela ligacao que o mod tem na mao: a do jogador, ou a do cliente para o servidor. */
   @Override
   public void send(Object message, Connection connection) {
      FriendlyByteBuf data = this.encode(message);
      if (data != null) {
         this.channel.sendTo(ForgePacketDistributor.playerFor(connection), ForgePacketDistributor.isClientSide(connection), data);
      }
   }

   /** O ultimo passo do construtor do Forge. As mensagens ja ficaram ligadas uma a uma. */
   public SimpleChannel build() {
      return this;
   }

   public void sendToServer(Object message) {
      FriendlyByteBuf data = this.encode(message);
      if (data != null) {
         this.channel.sendToServer(data);
      }
   }

   public void sendTo(Object message, Connection connection, NetworkDirection direction) {
      FriendlyByteBuf data = this.encode(message);
      if (data != null) {
         this.channel.sendTo(ForgePacketDistributor.playerFor(connection), ForgePacketDistributor.isClientSide(connection), data);
      }
   }

   public void reply(Object message, NetworkEvent.Context context) {
      this.replyTo(message, context == null ? null : context.getSender(), context != null && context.isClientSide());
   }

   public void reply(Object message, CustomPayloadEvent.Context context) {
      this.replyTo(message, context == null ? null : context.getSender(), context != null && context.isClientSide());
   }

   @Override
   public int getProtocolVersion() {
      return this.version;
   }

   @Override
   public void encode(FriendlyByteBuf buffer, Object message) {
      FriendlyByteBuf data = this.encode(message);
      if (data != null) {
         buffer.writeBytes(data);
      }
   }

   @Override
   public ResourceLocation getName() {
      return this.channel.id();
   }

   /** Do lado do servidor a resposta vai para quem mandou; do lado do cliente nao ha sender e vai para o servidor. */
   private void replyTo(Object message, ServerPlayer sender, boolean clientSide) {
      FriendlyByteBuf data = this.encode(message);
      if (data != null) {
         this.channel.sendTo(sender, clientSide, data);
      }
   }

   private void dispatch(Object message, ForgePacketDistributor.PacketTarget target) {
      FriendlyByteBuf data = this.encode(message);
      if (data != null && target != null) {
         target.neobridge$send(this.channel.payload(data));
      }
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

      /** O sentido nao muda nada: a rede do Fabric ja sabe de onde veio o pacote. */
      public SimpleChannel.MessageBuilder<MSG> direction(net.minecraft.network.protocol.PacketFlow flow) {
         return this;
      }

      @SuppressWarnings({"unchecked", "rawtypes"})
      public SimpleChannel.MessageBuilder<MSG> codec(net.minecraft.network.codec.StreamCodec<? extends FriendlyByteBuf, MSG> codec) {
         net.minecraft.network.codec.StreamCodec raw = codec;
         return this.encoder((message, buffer) -> raw.encode(buffer, message)).decoder(buffer -> (MSG)raw.decode(buffer));
      }

      public SimpleChannel.MessageBuilder<MSG> consumer(BiConsumer<MSG, CustomPayloadEvent.Context> handler) {
         this.handler = handler;
         return this;
      }

      /** Quem trata a mensagem responde se a tratou. */
      public SimpleChannel.MessageBuilder<MSG> consumerNetworkThread(SimpleChannel.MessageBuilder.ToBooleanBiFunction<MSG, CustomPayloadEvent.Context> handler) {
         return this.consumer((message, context) -> context.setPacketHandled(handler.applyAsBool(message, context)));
      }

      @FunctionalInterface
      public interface ToBooleanBiFunction<T, U> {
         boolean applyAsBool(T first, U second);
      }

      /** Aqui ja se esta na thread do jogo, por isso "main" e "network" acabam no mesmo sitio. */
      public SimpleChannel.MessageBuilder<MSG> consumerMainThread(BiConsumer<MSG, Supplier<NetworkEvent.Context>> handler) {
         this.handler = handler;
         return this;
      }

      public SimpleChannel.MessageBuilder<MSG> consumerNetworkThread(BiConsumer<MSG, Supplier<NetworkEvent.Context>> handler) {
         this.handler = handler;
         return this;
      }

      public SimpleChannel add() {
         return this.channel.add(this.index, this.type, this.encoder, this.decoder, this.handler);
      }
   }
}
