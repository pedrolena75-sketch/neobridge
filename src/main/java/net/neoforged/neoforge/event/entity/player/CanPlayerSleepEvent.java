package net.neoforged.neoforge.event.entity.player;

public class CanPlayerSleepEvent extends net.neoforged.neoforge.event.entity.player.PlayerEvent {
   private net.minecraft.core.BlockPos pos;
   private net.minecraft.world.level.block.state.BlockState state;
   private net.minecraft.world.entity.player.Player.BedSleepingProblem vanillaProblem;
   private net.minecraft.world.entity.player.Player.BedSleepingProblem problem;
   public CanPlayerSleepEvent(net.minecraft.server.level.ServerPlayer p0, net.minecraft.core.BlockPos p1, net.minecraft.world.entity.player.Player.BedSleepingProblem p2) {
      super(p0);
      this.pos = p1;
      this.state = p0.level().getBlockState(p1);
      this.vanillaProblem = p2;
      this.problem = p2;
   }
   public net.minecraft.server.level.ServerPlayer getEntity() {
      return (net.minecraft.server.level.ServerPlayer)super.getEntity();
   }
   public net.minecraft.world.level.Level getLevel() {
      return this.getEntity().level();
   }
   public net.minecraft.core.BlockPos getPos() {
      return this.pos;
   }
   public net.minecraft.world.level.block.state.BlockState getState() {
      return this.state;
   }
   public net.minecraft.world.entity.player.Player.BedSleepingProblem getProblem() {
      return this.problem;
   }
   public void setProblem(net.minecraft.world.entity.player.Player.BedSleepingProblem p0) {
      this.problem = p0;
   }
   public net.minecraft.world.entity.player.Player.BedSleepingProblem getVanillaProblem() {
      return this.vanillaProblem;
   }
}
