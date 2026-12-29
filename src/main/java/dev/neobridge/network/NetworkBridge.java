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
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketListener;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

public final class NetworkBridge {
   private static final Set<ResourceLocation> TO_CLIENT = new HashSet<>();
   private static final Set<ResourceLocation> TO_SERVER = new HashSet<>();
   private static final List<NetworkBridge.ClientHandler<?>> CLIENT_HANDLERS = new ArrayList<>();
   private static Consumer<NetworkBridge.ClientHandler<?>> clientRegistrar;
   private static Consumer<CustomPacketPayload> clientSender;
   private static java.util.function.Supplier<net.minecraft.core.RegistryAccess> clientRegistries;
   private static java.util.function.BiPredicate<PacketListener, ResourceLocation> clientChannels;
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
         PayloadTypeRegistry.playS2C().register(type, codec);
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
         PayloadTypeRegistry.playC2S().register(type, codec);
      }

      ServerPlayNetworking.registerGlobalReceiver(type, (payload, context) -> handler.handle((T)payload, new ServerPayloadContext(context.player())));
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
      // um jogador a meio de ser criado ainda nao tem ligacao (attachments e capabilities que se sincronizam logo)
      if (player.connection != null) {
         ServerPlayNetworking.send(player, payload);
      }
   }

   public static void sendToServer(CustomPacketPayload payload) {
      if (clientSender == null) {
         throw new IllegalStateException("PacketDistributor.sendToServer so pode ser usado no cliente");
      } else {
         clientSender.accept(payload);
      }
   }

   /** O cliente diz que canais aceita o servidor (na fase de jogo ou na de configuracao). */
   public static void attachClientChannels(java.util.function.BiPredicate<PacketListener, ResourceLocation> channels) {
      clientChannels = channels;
   }

   /** O outro lado desta ligacao recebe este pacote? */
   public static boolean hasChannel(PacketListener listener, ResourceLocation id) {
      return switch (listener) {
         case null -> false;
         case ServerGamePacketListenerImpl game -> ServerPlayNetworking.canSend(game, id);
         case ServerConfigurationPacketListenerImpl configuration -> ServerConfigurationNetworking.canSend(configuration, id);
         default -> clientChannels != null && clientChannels.test(listener, id);
      };
   }

   public static MinecraftServer server() {
      return server;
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
}
