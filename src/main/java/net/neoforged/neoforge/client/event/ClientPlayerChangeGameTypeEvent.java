package net.neoforged.neoforge.client.event;

public class ClientPlayerChangeGameTypeEvent extends net.neoforged.bus.api.Event {
   private net.minecraft.client.multiplayer.PlayerInfo info;
   private net.minecraft.world.level.GameType currentGameType;
   private net.minecraft.world.level.GameType newGameType;
   public ClientPlayerChangeGameTypeEvent(net.minecraft.client.multiplayer.PlayerInfo p0, net.minecraft.world.level.GameType p1, net.minecraft.world.level.GameType p2) {
      this.info = p0;
      this.currentGameType = p1;
      this.newGameType = p2;
   }
   public net.minecraft.client.multiplayer.PlayerInfo getInfo() {
      return this.info;
   }
   public net.minecraft.world.level.GameType getCurrentGameType() {
      return this.currentGameType;
   }
   public net.minecraft.world.level.GameType getNewGameType() {
      return this.newGameType;
   }
}
