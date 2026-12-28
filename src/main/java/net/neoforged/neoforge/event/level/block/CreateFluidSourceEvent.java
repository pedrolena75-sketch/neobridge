package net.neoforged.neoforge.event.level.block;

public class CreateFluidSourceEvent extends net.neoforged.neoforge.event.level.BlockEvent {
   private boolean vanillaResult;
   private boolean canConvert;
   public CreateFluidSourceEvent(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2) {
      super((net.minecraft.world.level.LevelAccessor)null, (net.minecraft.core.BlockPos)null, (net.minecraft.world.level.block.state.BlockState)null);
      this.vanillaResult = false;
   }
   public net.minecraft.world.level.Level getLevel() {
      return (net.minecraft.world.level.Level)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.level.Level.class, this, CreateFluidSourceEvent.class, "net/neoforged/neoforge/event/level/block/CreateFluidSourceEvent", "getLevel");
   }
   public net.minecraft.world.level.material.FluidState getFluidState() {
      return (net.minecraft.world.level.material.FluidState)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.level.material.FluidState.class, this, CreateFluidSourceEvent.class, "net/neoforged/neoforge/event/level/block/CreateFluidSourceEvent", "getFluidState");
   }
   public boolean getVanillaResult() {
      return this.vanillaResult;
   }
   public boolean canConvert() {
      return this.canConvert;
   }
   public void setCanConvert(boolean p0) {
      this.canConvert = p0;
   }
}
