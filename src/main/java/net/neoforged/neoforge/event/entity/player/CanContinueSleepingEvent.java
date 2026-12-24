package net.neoforged.neoforge.event.entity.player;

public class CanContinueSleepingEvent extends net.neoforged.neoforge.event.entity.living.LivingEvent {
   protected net.minecraft.world.entity.player.Player.BedSleepingProblem problem;
   protected boolean mayContinueSleeping;
   public CanContinueSleepingEvent(net.minecraft.world.entity.LivingEntity p0, net.minecraft.world.entity.player.Player.BedSleepingProblem p1) {
      super((net.minecraft.world.entity.LivingEntity)null);
      this.problem = p1;
   }
   java.util.Optional<net.minecraft.core.BlockPos> getSleepingPos() {
      return (java.util.Optional<net.minecraft.core.BlockPos>)dev.neobridge.runtime.LateLink.stub(java.util.Optional.class, this, CanContinueSleepingEvent.class, "net/neoforged/neoforge/event/entity/player/CanContinueSleepingEvent", "getSleepingPos");
   }
   public net.minecraft.world.entity.player.Player.BedSleepingProblem getProblem() {
      return this.problem;
   }
   public boolean mayContinueSleeping() {
      return false;
   }
   public void setContinueSleeping(boolean p0) {
   }
}
