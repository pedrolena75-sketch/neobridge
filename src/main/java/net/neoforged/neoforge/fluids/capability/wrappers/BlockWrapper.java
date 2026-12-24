package net.neoforged.neoforge.fluids.capability.wrappers;

public class BlockWrapper extends net.neoforged.neoforge.fluids.capability.templates.VoidFluidHandler {
   protected net.minecraft.world.level.block.state.BlockState state;
   protected net.minecraft.world.level.Level world;
   protected net.minecraft.core.BlockPos blockPos;
   public BlockWrapper(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2) {
      this.state = p0;
      this.world = p1;
      this.blockPos = p2;
   }
   public int fill(net.neoforged.neoforge.fluids.FluidStack p0, net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction p1) {
      return 0;
   }

   public static class LiquidContainerBlockWrapper extends net.neoforged.neoforge.fluids.capability.templates.VoidFluidHandler {
      protected net.minecraft.world.level.block.LiquidBlockContainer liquidContainer;
      protected net.minecraft.world.level.Level world;
      protected net.minecraft.core.BlockPos blockPos;
      public LiquidContainerBlockWrapper(net.minecraft.world.level.block.LiquidBlockContainer p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2) {
         this.liquidContainer = p0;
         this.world = p1;
         this.blockPos = p2;
      }
      public int fill(net.neoforged.neoforge.fluids.FluidStack p0, net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction p1) {
         return 0;
      }
   }
}
