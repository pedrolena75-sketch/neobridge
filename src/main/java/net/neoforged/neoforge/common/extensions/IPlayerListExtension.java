package net.neoforged.neoforge.common.extensions;

public interface IPlayerListExtension {
   public default net.minecraft.server.players.PlayerList self() {
      return (net.minecraft.server.players.PlayerList)dev.neobridge.runtime.LateLink.stub(net.minecraft.server.players.PlayerList.class, this, IPlayerListExtension.class, "net/neoforged/neoforge/common/extensions/IPlayerListExtension", "self");
   }
   public default void broadcastAll(net.minecraft.network.protocol.common.custom.CustomPacketPayload p0) {
   }
   public default void broadcastAll(net.minecraft.network.protocol.common.custom.CustomPacketPayload p0, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> p1) {
   }
   public default void broadcast(double p0, double p1, double p2, double p3, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> p4, net.minecraft.network.protocol.common.custom.CustomPacketPayload p5) {
   }
   public default void broadcast(net.minecraft.world.entity.player.Player p0, double p1, double p2, double p3, double p4, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> p5, net.minecraft.network.protocol.common.custom.CustomPacketPayload p6) {
   }
}
