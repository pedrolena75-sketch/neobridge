package net.neoforged.neoforge.event.entity.player;

public class PlayerRespawnPositionEvent extends net.neoforged.neoforge.event.entity.player.PlayerEvent {
   private net.minecraft.world.level.portal.DimensionTransition dimensionTransition;
   private net.minecraft.world.level.portal.DimensionTransition originalDimensionTransition;
   private boolean fromEndFight;
   private boolean copyOriginalSpawnPosition;
   public PlayerRespawnPositionEvent(net.minecraft.server.level.ServerPlayer p0, net.minecraft.world.level.portal.DimensionTransition p1, boolean p2) {
      super(p0);
      this.originalDimensionTransition = p1;
      this.fromEndFight = p2;
      this.dimensionTransition = p1;
      this.copyOriginalSpawnPosition = p2;
   }
   public net.minecraft.world.level.portal.DimensionTransition getDimensionTransition() {
      return this.dimensionTransition;
   }
   public void setDimensionTransition(net.minecraft.world.level.portal.DimensionTransition p0) {
      this.dimensionTransition = p0;
   }
   public void setRespawnLevel(net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> p0) {
   }
   public net.minecraft.world.level.portal.DimensionTransition getOriginalDimensionTransition() {
      return this.originalDimensionTransition;
   }
   public boolean copyOriginalSpawnPosition() {
      return this.copyOriginalSpawnPosition;
   }
   public void setCopyOriginalSpawnPosition(boolean p0) {
      this.copyOriginalSpawnPosition = p0;
   }
   public boolean isFromEndFight() {
      return this.fromEndFight;
   }
}
