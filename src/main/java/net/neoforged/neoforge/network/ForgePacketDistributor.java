package net.neoforged.neoforge.network;

import dev.neobridge.compat.VanillaStatics;
import dev.neobridge.network.NetworkBridge;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;

/**
 * O PacketDistributor do Forge, que nao e o do NeoForge apesar do nome: aqui e um objeto com constantes
 * (PLAYER, ALL, TRACKING_CHUNK, ...) e um {@code with(...)} que devolve um alvo, enquanto o do NeoForge sao metodos
 * estaticos. Por isso esta com outro nome, e o {@code ForgeNames} manda o do Forge para aqui — se partilhassem o nome,
 * um mod Forge ia dar de caras com a API errada.
 *
 * <p>Os jogadores so sao procurados na hora de enviar: um alvo pode ser guardado e reutilizado, como no Forge.
 */
public class ForgePacketDistributor<T> {
   public static final ForgePacketDistributor<ServerPlayer> PLAYER = new ForgePacketDistributor<>(ForgePacketDistributor.Kind.PLAYER);
   public static final ForgePacketDistributor<Void> ALL = new ForgePacketDistributor<>(ForgePacketDistributor.Kind.ALL);
   public static final ForgePacketDistributor<Void> SERVER = new ForgePacketDistributor<>(ForgePacketDistributor.Kind.SERVER);
   public static final ForgePacketDistributor<LevelChunk> TRACKING_CHUNK = new ForgePacketDistributor<>(ForgePacketDistributor.Kind.TRACKING_CHUNK);
   public static final ForgePacketDistributor<Entity> TRACKING_ENTITY = new ForgePacketDistributor<>(ForgePacketDistributor.Kind.TRACKING_ENTITY);
   public static final ForgePacketDistributor<Entity> TRACKING_ENTITY_AND_SELF = new ForgePacketDistributor<>(
      ForgePacketDistributor.Kind.TRACKING_ENTITY_AND_SELF
   );
   public static final ForgePacketDistributor<ResourceKey<Level>> DIMENSION = new ForgePacketDistributor<>(ForgePacketDistributor.Kind.DIMENSION);
   public static final ForgePacketDistributor<ForgePacketDistributor.TargetPoint> NEAR = new ForgePacketDistributor<>(ForgePacketDistributor.Kind.NEAR);
   public static final ForgePacketDistributor<List<Connection>> NMLIST = new ForgePacketDistributor<>(ForgePacketDistributor.Kind.NMLIST);

   private final ForgePacketDistributor.Kind kind;

   /** So num distribuidor feito pelo mod: quem recebe o pacote ja montado. */
   private final BiFunction<ForgePacketDistributor<T>, T, Consumer<Packet<?>>> functor;

   private ForgePacketDistributor(ForgePacketDistributor.Kind kind) {
      this.kind = kind;
      this.functor = null;
   }

   public ForgePacketDistributor(BiFunction<ForgePacketDistributor<T>, T, Consumer<Packet<?>>> functor) {
      this(functor, NetworkDirection.PLAY_TO_CLIENT);
   }

   public ForgePacketDistributor(BiFunction<ForgePacketDistributor<T>, T, Consumer<Packet<?>>> functor, NetworkDirection direction) {
      this.kind = direction.isServerbound() ? ForgePacketDistributor.Kind.CUSTOM_SERVER : ForgePacketDistributor.Kind.CUSTOM;
      this.functor = functor;
   }

   public ForgePacketDistributor.PacketTarget with(T arg) {
      return new ForgePacketDistributor.PacketTarget(this.kind, this.functor == null ? arg : this.functor.apply(this, arg));
   }

   /** A forma antiga, em que o alvo chegava dentro de um fornecedor. */
   public ForgePacketDistributor.PacketTarget with(Supplier<T> arg) {
      return this.with(arg == null ? null : arg.get());
   }

   public ForgePacketDistributor.PacketTarget noArg() {
      return this.with((T)null);
   }

   /** O jogador desta ligacao, ou nulo se for a do cliente. A lista de jogadores e curta; nao vale a pena um indice. */
   public static ServerPlayer playerFor(Connection connection) {
      MinecraftServer server = NetworkBridge.server();
      if (server != null && connection != null) {
         for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.connection != null && VanillaStatics.connection(player.connection) == connection) {
               return player;
            }
         }
      }

      return null;
   }

   /**
    * Se esta ligacao e a do lado do cliente. E por aqui que se decide para onde mandar quando nao se encontra jogador:
    * por haver servidor nao da, porque num mundo de um jogador so ha servidor integrado e o cliente esta ca na mesma.
    */
   public static boolean isClientSide(Connection connection) {
      return connection != null && connection.getReceiving() == net.minecraft.network.protocol.PacketFlow.CLIENTBOUND;
   }

   private static enum Kind {
      PLAYER,
      ALL,
      SERVER,
      TRACKING_CHUNK,
      TRACKING_ENTITY,
      TRACKING_ENTITY_AND_SELF,
      DIMENSION,
      NEAR,
      NMLIST,
      CUSTOM,
      CUSTOM_SERVER;
   }

   /** Um ponto e o seu alcance em blocos ({@code r2}, apesar do nome, e o raio), com um jogador que fica de fora. */
   public record TargetPoint(ServerPlayer excluded, double x, double y, double z, double r2, ResourceKey<Level> dim) {
      public TargetPoint(double x, double y, double z, double r2, ResourceKey<Level> dim) {
         this(null, x, y, z, r2, dim);
      }
   }

   public static final class PacketTarget {
      private final ForgePacketDistributor.Kind kind;
      private final Object arg;

      PacketTarget(ForgePacketDistributor.Kind kind, Object arg) {
         this.kind = kind;
         this.arg = arg;
      }

      public boolean toServer() {
         return this.kind == ForgePacketDistributor.Kind.SERVER;
      }

      /** Manda a todos os do alvo. */
      @SuppressWarnings("unchecked")
      public void neobridge$send(CustomPacketPayload payload) {
         if (this.kind == ForgePacketDistributor.Kind.CUSTOM) {
            ((Consumer<Packet<?>>)this.arg).accept(new ClientboundCustomPayloadPacket(payload));
         } else if (this.kind == ForgePacketDistributor.Kind.CUSTOM_SERVER) {
            ((Consumer<Packet<?>>)this.arg).accept(new ServerboundCustomPayloadPacket(payload));
         } else if (this.toServer()) {
            NetworkBridge.sendToServer(payload);
         } else {
            for (ServerPlayer player : this.players()) {
               NetworkBridge.sendToPlayer(player, payload);
            }
         }
      }

      /** Um pacote ja montado, do jogo ou do mod. */
      @SuppressWarnings("unchecked")
      public void send(Packet<?> packet) {
         if (this.kind == ForgePacketDistributor.Kind.CUSTOM || this.kind == ForgePacketDistributor.Kind.CUSTOM_SERVER) {
            ((Consumer<Packet<?>>)this.arg).accept(packet);
         } else if (!this.toServer()) {
            for (ServerPlayer player : this.players()) {
               player.connection.send(packet);
            }
         } else if (packet instanceof ServerboundCustomPayloadPacket custom) {
            NetworkBridge.sendToServer(custom.payload());
         }
      }

      /** Quem recebe, resolvido agora. Vazio quando o alvo nao faz sentido deste lado. */
      public Collection<ServerPlayer> players() {
         MinecraftServer server = NetworkBridge.server();
         switch (this.kind) {
            case PLAYER:
               return this.arg instanceof ServerPlayer player ? List.of(player) : List.of();
            case ALL:
               return server == null ? List.of() : List.copyOf(server.getPlayerList().getPlayers());
            case TRACKING_CHUNK:
               return this.arg instanceof LevelChunk chunk && chunk.getLevel() instanceof ServerLevel level
                  ? PlayerLookup.tracking(level, chunk.getPos())
                  : List.of();
            case TRACKING_ENTITY:
               return this.arg instanceof Entity entity ? PlayerLookup.tracking(entity) : List.of();
            case TRACKING_ENTITY_AND_SELF:
               if (this.arg instanceof Entity entity) {
                  Collection<ServerPlayer> tracking = PlayerLookup.tracking(entity);
                  if (entity instanceof ServerPlayer self && !tracking.contains(self)) {
                     List<ServerPlayer> all = new ArrayList<>(tracking);
                     all.add(self);
                     return all;
                  }

                  return tracking;
               }

               return List.of();
            case DIMENSION:
               if (server != null && this.arg instanceof ResourceKey<?> key) {
                  ServerLevel level = server.getLevel((ResourceKey<Level>)key);
                  if (level != null) {
                     return List.copyOf(level.players());
                  }
               }

               return List.of();
            case NEAR:
               if (server != null && this.arg instanceof ForgePacketDistributor.TargetPoint point) {
                  ServerLevel level = server.getLevel(point.dim());
                  if (level != null) {
                     List<ServerPlayer> near = new ArrayList<>(PlayerLookup.around(level, new Vec3(point.x(), point.y(), point.z()), point.r2()));
                     near.remove(point.excluded());
                     return near;
                  }
               }

               return List.of();
            case NMLIST:
               return this.arg instanceof List<?> connections
                  ? connections.stream().map(c -> playerFor((Connection)c)).filter(java.util.Objects::nonNull).toList()
                  : List.of();
            default:
               return List.of();
         }
      }
   }
}
