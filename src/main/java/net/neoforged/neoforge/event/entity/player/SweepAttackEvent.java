package net.neoforged.neoforge.event.entity.player;

public class SweepAttackEvent extends net.neoforged.neoforge.event.entity.player.PlayerEvent implements net.neoforged.bus.api.ICancellableEvent {
   private net.minecraft.world.entity.Entity target;
   private boolean isVanillaSweep;
   private boolean isSweeping;
   public SweepAttackEvent(net.minecraft.world.entity.player.Player p0, net.minecraft.world.entity.Entity p1, boolean p2) {
      super((net.minecraft.world.entity.player.Player)null);
      this.target = p1;
      this.isVanillaSweep = p2;
   }
   public net.minecraft.world.entity.Entity getTarget() {
      return this.target;
   }
   public boolean isVanillaSweep() {
      return false;
   }
   public boolean isSweeping() {
      return false;
   }
   public void setSweeping(boolean p0) {
   }
   public void setCanceled(boolean p0) {
   }
}
