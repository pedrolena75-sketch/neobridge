package net.neoforged.neoforge.common.extensions;

public interface IServerChunkCacheExtension {
   public default net.minecraft.server.level.ServerChunkCache self() {
      return null;
   }
   public default void broadcastAndSend(net.minecraft.world.entity.Entity p0, net.minecraft.network.protocol.common.custom.CustomPacketPayload p1) {
   }
   public default void broadcast(net.minecraft.world.entity.Entity p0, net.minecraft.network.protocol.common.custom.CustomPacketPayload p1) {
   }
}
