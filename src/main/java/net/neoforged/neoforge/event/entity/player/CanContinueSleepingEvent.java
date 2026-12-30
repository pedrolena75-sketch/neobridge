package net.neoforged.neoforge.event.entity.player;

public class CanContinueSleepingEvent extends net.neoforged.neoforge.event.entity.living.LivingEvent {
   protected net.minecraft.world.entity.player.Player.BedSleepingProblem problem;
   protected boolean mayContinueSleeping;
   public CanContinueSleepingEvent(net.minecraft.world.entity.LivingEntity p0, net.minecraft.world.entity.player.Player.BedSleepingProblem p1) {
      super(p0);
      this.problem = p1;
      this.mayContinueSleeping = p1 == null;
   }
   public java.util.Optional<net.minecraft.core.BlockPos> getSleepingPos() {
      return this.getEntity().getSleepingPos();
   }
   public net.minecraft.world.entity.player.Player.BedSleepingProblem getProblem() {
      return this.problem;
   }
   public boolean mayContinueSleeping() {
      return this.mayContinueSleeping;
   }
   public void setContinueSleeping(boolean p0) {
      this.mayContinueSleeping = p0;
   }
}
