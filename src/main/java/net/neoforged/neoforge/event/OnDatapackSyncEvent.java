package net.neoforged.neoforge.event;

import java.util.stream.Stream;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.neoforged.bus.api.Event;

public class OnDatapackSyncEvent extends Event {
   private final PlayerList playerList;
   private final ServerPlayer player;

   public OnDatapackSyncEvent(PlayerList playerList, ServerPlayer player) {
      this.playerList = playerList;
      this.player = player;
   }

   public PlayerList getPlayerList() {
      return this.playerList;
   }

   public ServerPlayer getPlayer() {
      return this.player;
   }

   public Stream<ServerPlayer> getRelevantPlayers() {
      return this.player == null ? this.playerList.getPlayers().stream() : Stream.of(this.player);
   }
}
