package net.neoforged.neoforge.event.entity.living;

public class BabyEntitySpawnEvent extends net.neoforged.bus.api.Event implements net.neoforged.bus.api.ICancellableEvent {
   private net.minecraft.world.entity.Mob parentA;
   private net.minecraft.world.entity.Mob parentB;
   private net.minecraft.world.entity.player.Player causedByPlayer;
   private net.minecraft.world.entity.AgeableMob child;
   public BabyEntitySpawnEvent(net.minecraft.world.entity.Mob p0, net.minecraft.world.entity.Mob p1, net.minecraft.world.entity.AgeableMob p2) {
      this.parentA = p0;
      this.parentB = p1;
      this.causedByPlayer = null;
      this.child = p2;
   }
   public net.minecraft.world.entity.Mob getParentA() {
      return this.parentA;
   }
   public net.minecraft.world.entity.Mob getParentB() {
      return this.parentB;
   }
   public net.minecraft.world.entity.player.Player getCausedByPlayer() {
      return this.causedByPlayer;
   }
   public net.minecraft.world.entity.AgeableMob getChild() {
      return this.child;
   }
   public void setChild(net.minecraft.world.entity.AgeableMob p0) {
      this.child = p0;
   }
}
