package net.neoforged.neoforge.event.entity.player;

public class PermissionsChangedEvent extends net.neoforged.neoforge.event.entity.player.PlayerEvent implements net.neoforged.bus.api.ICancellableEvent {
   private int newLevel;
   private int oldLevel;
   public PermissionsChangedEvent(net.minecraft.server.level.ServerPlayer p0, int p1, int p2) {
      super((net.minecraft.world.entity.player.Player)null);
      this.newLevel = p1;
      this.oldLevel = p2;
   }
   public int getNewLevel() {
      return this.newLevel;
   }
   public int getOldLevel() {
      return this.oldLevel;
   }
}
