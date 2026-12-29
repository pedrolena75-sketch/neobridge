package dev.neobridge.network;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStarting;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStopped;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

public final class NetworkBridge {
   private static final Set<ResourceLocation> TO_CLIENT = new HashSet<>();
   private static final Set<ResourceLocation> TO_SERVER = new HashSet<>();
   private static final List<NetworkBridge.ClientHandler<?>> CLIENT_HANDLERS = new ArrayList<>();
   private static Consumer<NetworkBridge.ClientHandler<?>> clientRegistrar;
   private static Consumer<CustomPacketPayload> clientSender;
   private static java.util.function.Supplier<net.minecraft.core.RegistryAccess> clientRegistries;
   private static java.util.function.Predicate<ResourceLocation> clientChannels;
   private static MinecraftServer server;

   private NetworkBridge() {
   }

   public static void install() {
      ServerLifecycleEvents.SERVER_STARTING.register((ServerStarting)s -> server = s);
      ServerLifecycleEvents.SERVER_STOPPED.register((ServerStopped)s -> server = null);
   }

   public static <T extends CustomPacketPayload> void registerToClient(
      Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, IPayloadHandler<T> handler
   ) {
      if (TO_CLIENT.add(type.id())) {
         PayloadTypeRegistry.playS2C().register(type, net.neoforged.neoforge.network.registration.NetworkRegistry.neobridge$register(net.minecraft.network.ConnectionProtocol.PLAY, net.minecraft.network.protocol.PacketFlow.CLIENTBOUND, type.id(), codec));
      }

      NetworkBridge.ClientHandler<T> entry = new NetworkBridge.ClientHandler<>(type, handler);
      CLIENT_HANDLERS.add(entry);
      if (clientRegistrar != null) {
         clientRegistrar.accept(entry);
      }
   }

   public static <T extends CustomPacketPayload> void registerToServer(
      Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, IPayloadHandler<T> handler
   ) {
      if (TO_SERVER.add(type.id())) {
         PayloadTypeRegistry.playC2S().register(type, net.neoforged.neoforge.network.registration.NetworkRegistry.neobridge$register(net.minecraft.network.ConnectionProtocol.PLAY, net.minecraft.network.protocol.PacketFlow.SERVERBOUND, type.id(), codec));
      }

      ServerPlayNetworking.registerGlobalReceiver(type, (payload, context) -> handle(handler, (T)payload, new net.neoforged.neoforge.network.handling.ServerPayloadContext((net.neoforged.neoforge.common.extensions.ICommonPacketListener)context.player().connection, type.id())));
   }

   public static void attachClient(Consumer<NetworkBridge.ClientHandler<?>> registrar, Consumer<CustomPacketPayload> sender) {
      clientRegistrar = registrar;
      clientSender = sender;

      for (NetworkBridge.ClientHandler<?> h : CLIENT_HANDLERS) {
         registrar.accept(h);
      }
   }

   public static List<NetworkBridge.ClientHandler<?>> clientHandlers() {
      return Collections.unmodifiableList(CLIENT_HANDLERS);
   }

   public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
      ServerPlayNetworking.send(player, payload);
   }

   public static void sendToServer(CustomPacketPayload payload) {
      if (clientSender == null) {
         throw new IllegalStateException("PacketDistributor.sendToServer so pode ser usado no cliente");
      } else {
         clientSender.accept(payload);
      }
   }

   public static MinecraftServer server() {
      return server;
   }

   public static void attachClientChannels(java.util.function.Predicate<ResourceLocation> channels) {
      clientChannels = channels;
   }

   /** Se o outro lado desta ligacao disse que recebe este pacote. */
   public static boolean hasChannel(net.minecraft.network.Connection connection, ResourceLocation id) {
      return switch (connection.getPacketListener()) {
         case net.minecraft.server.network.ServerGamePacketListenerImpl game -> ServerPlayNetworking.canSend(game, id);
         case net.minecraft.server.network.ServerConfigurationPacketListenerImpl config ->
            net.fabricmc.fabric.api.networking.v1.ServerConfigurationNetworking.canSend(config, id);
         case null -> false;
         default -> clientChannels != null && clientChannels.test(id);
      };
   }

   /** Quem sabe os registos do lado do cliente (so o cliente os tem quando nao ha servidor nesta maquina). */
   public static void attachClientRegistries(java.util.function.Supplier<net.minecraft.core.RegistryAccess> registries) {
      clientRegistries = registries;
   }

   /** Se isto e um cliente fisico, ou seja, se ha para onde mandar um pacote do cliente para o servidor. */
   public static boolean hasClient() {
      return clientSender != null;
   }

   /**
    * Os registos do mundo, ou null se ainda nao ha mundo. Em 1.21.1 so um RegistryFriendlyByteBuf escreve ou le um
    * ItemStack, e para o construir e preciso isto.
    *
    * <p>Os do servidor so valem no fio dele. Num mundo de um jogador o cliente tem as suas proprias copias dos registos
    * de datapack, e escrever um ItemStack encantado com os registos do servidor nao encontrava o id do encantamento.
    */
   public static net.minecraft.core.RegistryAccess registries() {
      MinecraftServer current = server;
      if (current != null && current.isSameThread()) {
         return current.registryAccess();
      }

      java.util.function.Supplier<net.minecraft.core.RegistryAccess> client = clientRegistries;
      net.minecraft.core.RegistryAccess fromClient = client == null ? null : client.get();
      if (fromClient != null) {
         return fromClient;
      }

      // servidor dedicado fora do fio principal: os registos dele sao os unicos que ha
      return current == null ? null : current.registryAccess();
   }

   public record ClientHandler<T extends CustomPacketPayload>(Type<T> type, IPayloadHandler<T> handler) {
   }

   /** Corre o handler de um mod. Como no NeoForge, um erro dele fica no log em vez de fechar o jogo. */
   public static <T extends CustomPacketPayload> void handle(IPayloadHandler<T> handler, T payload, net.neoforged.neoforge.network.handling.IPayloadContext context) {
      try {
         handler.handle(payload, context);
      } catch (RuntimeException | LinkageError e) {
         dev.neobridge.NeoBridge.LOG.error("Falhou o trabalho do pacote de mod {}", payload.type().id(), e);
      }
   }
}
