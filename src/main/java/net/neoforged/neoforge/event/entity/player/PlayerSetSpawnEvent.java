package net.neoforged.neoforge.event.entity.player;

public class PlayerSetSpawnEvent extends net.neoforged.neoforge.event.entity.player.PlayerEvent implements net.neoforged.bus.api.ICancellableEvent {
   private net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> spawnLevel;
   private boolean forced;
   private net.minecraft.core.BlockPos newSpawn;
   public PlayerSetSpawnEvent(net.minecraft.world.entity.player.Player p0, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> p1, net.minecraft.core.BlockPos p2, boolean p3) {
      super((net.minecraft.world.entity.player.Player)null);
      this.spawnLevel = p1;
      this.forced = p3;
      this.newSpawn = p2;
   }
   public boolean isForced() {
      return this.forced;
   }
   public net.minecraft.core.BlockPos getNewSpawn() {
      return this.newSpawn;
   }
   public net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> getSpawnLevel() {
      return this.spawnLevel;
   }
}
