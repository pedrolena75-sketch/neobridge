package net.neoforged.neoforge.event.entity.living;

public class LivingDestroyBlockEvent extends net.neoforged.neoforge.event.entity.living.LivingEvent implements net.neoforged.bus.api.ICancellableEvent {
   private net.minecraft.core.BlockPos pos;
   private net.minecraft.world.level.block.state.BlockState state;
   public LivingDestroyBlockEvent(net.minecraft.world.entity.LivingEntity p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2) {
      super((net.minecraft.world.entity.LivingEntity)null);
      this.pos = p1;
      this.state = p2;
   }
   public net.minecraft.world.level.block.state.BlockState getState() {
      return this.state;
   }
   public net.minecraft.core.BlockPos getPos() {
      return this.pos;
   }
}
