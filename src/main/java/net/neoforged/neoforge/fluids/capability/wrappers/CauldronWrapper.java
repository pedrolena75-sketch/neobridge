package net.neoforged.neoforge.fluids.capability.wrappers;

public class CauldronWrapper implements net.neoforged.neoforge.fluids.capability.IFluidHandler {
   private net.minecraft.world.level.Level level;
   private net.minecraft.core.BlockPos pos;
   public CauldronWrapper(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1) {
      this.level = p0;
      this.pos = p1;
   }
   public int getTanks() {
      return 0;
   }
   private net.neoforged.neoforge.fluids.CauldronFluidContent getContent(net.minecraft.world.level.block.state.BlockState p0) {
      return (net.neoforged.neoforge.fluids.CauldronFluidContent)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.fluids.CauldronFluidContent.class, this, CauldronWrapper.class, "net/neoforged/neoforge/fluids/capability/wrappers/CauldronWrapper", "getContent");
   }
   public net.neoforged.neoforge.fluids.FluidStack getFluidInTank(int p0) {
      return (net.neoforged.neoforge.fluids.FluidStack)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.fluids.FluidStack.class, this, CauldronWrapper.class, "net/neoforged/neoforge/fluids/capability/wrappers/CauldronWrapper", "getFluidInTank");
   }
   public int getTankCapacity(int p0) {
      return 0;
   }
   public boolean isFluidValid(int p0, net.neoforged.neoforge.fluids.FluidStack p1) {
      return false;
   }
   private void updateLevel(net.neoforged.neoforge.fluids.CauldronFluidContent p0, int p1, net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction p2) {
   }
   public int fill(net.neoforged.neoforge.fluids.FluidStack p0, net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction p1) {
      return 0;
   }
   public net.neoforged.neoforge.fluids.FluidStack drain(net.neoforged.neoforge.fluids.FluidStack p0, net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction p1) {
      return (net.neoforged.neoforge.fluids.FluidStack)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.fluids.FluidStack.class, this, CauldronWrapper.class, "net/neoforged/neoforge/fluids/capability/wrappers/CauldronWrapper", "drain");
   }
   public net.neoforged.neoforge.fluids.FluidStack drain(int p0, net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction p1) {
      return (net.neoforged.neoforge.fluids.FluidStack)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.fluids.FluidStack.class, this, CauldronWrapper.class, "net/neoforged/neoforge/fluids/capability/wrappers/CauldronWrapper", "drain");
   }
   private net.neoforged.neoforge.fluids.FluidStack drain(net.minecraft.world.level.block.state.BlockState p0, int p1, net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction p2) {
      return (net.neoforged.neoforge.fluids.FluidStack)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.fluids.FluidStack.class, this, CauldronWrapper.class, "net/neoforged/neoforge/fluids/capability/wrappers/CauldronWrapper", "drain");
   }
}
