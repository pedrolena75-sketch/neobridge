package dev.neobridge.network;

import dev.neobridge.NeoBridge;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.networking.v1.FabricServerConfigurationNetworkHandler;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.server.network.ConfigurationTask;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;
import net.neoforged.neoforge.network.config.ConfigurationTaskContext;
import net.neoforged.neoforge.network.event.RegisterConfigurationTasksEvent;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

/**
 * A fase de configuracao: o bocado entre o jogador entrar e o mundo aparecer. O NeoBridge ignorava-a, e os mods que a
 * usam (Mekanism, CodeChickenLib, Brandon's Core, Draconic) perdiam o que mandavam ao cliente nesse momento.
 */
public final class ConfigurationBridge {
   /** Handlers de pacotes de configuracao que o cliente tem de ouvir (ligados pelo NeoBridgeClient). */
   public record ClientHandler<T extends CustomPacketPayload>(Type<T> type, IPayloadHandler<T> handler) {
   }

   private static final List<ClientHandler<?>> CLIENT_HANDLERS = new ArrayList<>();
   private static final Set<Object> REGISTERED = new HashSet<>();
   private static Consumer<ClientHandler<?>> clientRegistrar;

   private ConfigurationBridge() {
   }

   public static <T extends CustomPacketPayload> void registerToClient(
      Type<T> type, StreamCodec<? super FriendlyByteBuf, T> codec, IPayloadHandler<T> handler
   ) {
      if (REGISTERED.add("S2C:" + type.id())) {
         PayloadTypeRegistry.configurationS2C().register(type, net.neoforged.neoforge.network.registration.NetworkRegistry.neobridge$register(net.minecraft.network.ConnectionProtocol.CONFIGURATION, net.minecraft.network.protocol.PacketFlow.CLIENTBOUND, type.id(), codec));
      }

      ClientHandler<T> entry = new ClientHandler<>(type, handler);
      CLIENT_HANDLERS.add(entry);
      if (clientRegistrar != null) {
         clientRegistrar.accept(entry);
      }
   }

   @SuppressWarnings("unchecked")
   public static <T extends CustomPacketPayload> void registerToServer(
      Type<T> type, StreamCodec<? super FriendlyByteBuf, T> codec, IPayloadHandler<T> handler
   ) {
      if (REGISTERED.add("C2S:" + type.id())) {
         PayloadTypeRegistry.configurationC2S().register(type, net.neoforged.neoforge.network.registration.NetworkRegistry.neobridge$register(net.minecraft.network.ConnectionProtocol.CONFIGURATION, net.minecraft.network.protocol.PacketFlow.SERVERBOUND, type.id(), codec));
         ServerConfigurationNetworking.registerGlobalReceiver(
            type, (payload, context) -> NetworkBridge.handle(handler, (T)payload, new net.neoforged.neoforge.network.handling.ServerPayloadContext((net.neoforged.neoforge.common.extensions.ICommonPacketListener)context.networkHandler(), type.id()))
         );
      }
   }

   public static void attachClient(Consumer<ClientHandler<?>> registrar) {
      clientRegistrar = registrar;
      CLIENT_HANDLERS.forEach(registrar);
   }

   /** Corre as tarefas dos mods quando um jogador esta a entrar. */
   public static void install() {
      registerToClient(
         net.neoforged.neoforge.network.payload.ConfigFilePayload.TYPE,
         net.neoforged.neoforge.network.payload.ConfigFilePayload.STREAM_CODEC,
         (payload, context) -> net.neoforged.neoforge.network.ConfigSync.receiveSyncedConfig(payload.contents(), payload.fileName())
      );
      ServerConfigurationConnectionEvents.CONFIGURE.register((handler, server) -> {
         RegisterConfigurationTasksEvent event = new RegisterConfigurationTasksEvent(handler);
         dev.neobridge.NeoModManager.postToAll(c -> event, "registar tarefas de configuracao");
         List<ConfigurationTask> tasks = new ArrayList<>();
         if (!net.neoforged.neoforge.network.ConfigSync.syncConfigs().isEmpty()) {
            tasks.add(new net.neoforged.neoforge.network.configuration.SyncConfig(handler));
         }

         tasks.addAll(event.getConfigurationTasks());
         net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.network.GatherLoginConfigurationTasksEvent(
            dev.neobridge.compat.VanillaStatics.connection(handler), tasks::add
         ));
         if (tasks.isEmpty()) {
            return;
         }

         // A fila e a da vanilla; o addTask do Fabric so a enche. Arrancar a primeira tarefa e com o
         // startConfiguration da vanilla, que corre logo a seguir a este evento: se fossemos nos a arranca-la, a
         // vanilla encontrava-a a meio e rebentava com "Task ... has not finished yet". Por isso as tarefas dos mods
         // ficam antes da sincronizacao de registos, e nao a seguir como no NeoForge.
         for (ConfigurationTask task : tasks) {
            ((FabricServerConfigurationNetworkHandler)handler).addTask(new Guarded(task, handler));
         }

         NeoBridge.LOG.info("{} tarefa(s) de configuracao na fila para um jogador a entrar", tasks.size());
      });
   }

   /**
    * Embrulha a tarefa do mod para nao deixar sair um payload que o cliente nao registou: um cliente sem o mod cai da
    * ligacao se receber um payload desconhecido. O resto (o currentTask, o finishCurrentTask) fica com a vanilla.
    */
   private record Guarded(ConfigurationTask task, ServerConfigurationPacketListenerImpl handler) implements ConfigurationTask {
      @Override
      public void start(Consumer<Packet<?>> sender) {
         Consumer<Packet<?>> guarded = packet -> {
            if (packet instanceof ClientboundCustomPayloadPacket custom
               && !ServerConfigurationNetworking.canSend(this.handler, custom.payload().type())) {
               NeoBridge.LOG.debug("Tarefa de configuracao: o cliente nao aceita {}", custom.payload().type().id());
               return;
            }

            sender.accept(packet);
         };
         // no Forge a tarefa recebe um contexto em vez do envio, e e ela que diz quando acabou
         java.lang.reflect.Method forge = org.apache.commons.lang3.reflect.MethodUtils.getAccessibleMethod(this.task.getClass(), "start", ConfigurationTaskContext.class);
         if (forge == null) {
            this.task.start(guarded);
            return;
         }

         try {
            forge.invoke(this.task, new ConfigurationTaskContext(
               dev.neobridge.compat.VanillaStatics.connection(this.handler), guarded, this.handler::finishCurrentTask
            ));
         } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Tarefa de configuracao " + this.type() + " falhou", e);
         }
      }

      @Override
      public ConfigurationTask.Type type() {
         return this.task.type();
      }
   }
}
