package net.neoforged.neoforge.network;

import dev.neobridge.compat.VanillaStatics;
import dev.neobridge.network.NetworkBridge;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.minecraft.network.Connection;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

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

   private final ForgePacketDistributor.Kind kind;

   private ForgePacketDistributor(ForgePacketDistributor.Kind kind) {
      this.kind = kind;
   }

   public ForgePacketDistributor.PacketTarget with(T arg) {
      return new ForgePacketDistributor.PacketTarget(this.kind, arg);
   }

   /** A forma antiga, em que o alvo chegava dentro de um fornecedor. */
   public ForgePacketDistributor.PacketTarget with(Supplier<T> arg) {
      return new ForgePacketDistributor.PacketTarget(this.kind, arg == null ? null : arg.get());
   }

   public ForgePacketDistributor.PacketTarget noArg() {
      return new ForgePacketDistributor.PacketTarget(this.kind, null);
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
      DIMENSION;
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
            default:
               return List.of();
         }
      }
   }
}
