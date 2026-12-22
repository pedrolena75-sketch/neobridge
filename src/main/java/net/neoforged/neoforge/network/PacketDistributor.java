package net.neoforged.neoforge.network;

import dev.neobridge.network.NetworkBridge;
import java.util.Collection;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;

public final class PacketDistributor {
   private PacketDistributor() {
   }

   public static void sendToServer(CustomPacketPayload payload, CustomPacketPayload... payloads) {
      NetworkBridge.sendToServer(payload);

      for (CustomPacketPayload p : payloads) {
         NetworkBridge.sendToServer(p);
      }
   }

   public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload, CustomPacketPayload... payloads) {
      NetworkBridge.sendToPlayer(player, payload);

      for (CustomPacketPayload p : payloads) {
         NetworkBridge.sendToPlayer(player, p);
      }
   }

   public static void sendToPlayersInDimension(ServerLevel level, CustomPacketPayload payload, CustomPacketPayload... payloads) {
      sendToAll(level.players(), payload, payloads);
   }

   public static void sendToPlayersNear(
      ServerLevel level, ServerPlayer excluded, double x, double y, double z, double radius, CustomPacketPayload payload, CustomPacketPayload... payloads
   ) {
      double r2 = radius * radius;

      for (ServerPlayer player : level.players()) {
         if (player != excluded && player.distanceToSqr(x, y, z) < r2) {
            sendToPlayer(player, payload, payloads);
         }
      }
   }

   public static void sendToAllPlayers(CustomPacketPayload payload, CustomPacketPayload... payloads) {
      MinecraftServer server = NetworkBridge.server();
      if (server == null) {
         throw new IllegalStateException("sendToAllPlayers chamado sem servidor rodando");
      } else {
         sendToAll(server.getPlayerList().getPlayers(), payload, payloads);
      }
   }

   public static void sendToPlayersTrackingEntity(Entity entity, CustomPacketPayload payload, CustomPacketPayload... payloads) {
      sendToAll(PlayerLookup.tracking(entity), payload, payloads);
   }

   public static void sendToPlayersTrackingEntityAndSelf(Entity entity, CustomPacketPayload payload, CustomPacketPayload... payloads) {
      sendToPlayersTrackingEntity(entity, payload, payloads);
      if (entity instanceof ServerPlayer self && !PlayerLookup.tracking(entity).contains(self)) {
         sendToPlayer(self, payload, payloads);
      }
   }

   public static void sendToPlayersTrackingChunk(ServerLevel level, ChunkPos chunkPos, CustomPacketPayload payload, CustomPacketPayload... payloads) {
      sendToAll(PlayerLookup.tracking(level, chunkPos), payload, payloads);
   }

   private static void sendToAll(Collection<ServerPlayer> players, CustomPacketPayload payload, CustomPacketPayload... payloads) {
      for (ServerPlayer player : players) {
         sendToPlayer(player, payload, payloads);
      }
   }
}
