package net.neoforged.neoforge.common.extensions;

public interface IServerChunkCacheExtension {
   public default net.minecraft.server.level.ServerChunkCache self() {
      return (net.minecraft.server.level.ServerChunkCache)dev.neobridge.runtime.LateLink.stub(net.minecraft.server.level.ServerChunkCache.class, this, IServerChunkCacheExtension.class, "net/neoforged/neoforge/common/extensions/IServerChunkCacheExtension", "self");
   }
   public default void broadcastAndSend(net.minecraft.world.entity.Entity p0, net.minecraft.network.protocol.common.custom.CustomPacketPayload p1) {
   }
   public default void broadcast(net.minecraft.world.entity.Entity p0, net.minecraft.network.protocol.common.custom.CustomPacketPayload p1) {
   }
}
