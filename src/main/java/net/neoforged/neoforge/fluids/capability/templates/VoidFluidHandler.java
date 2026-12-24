package net.neoforged.neoforge.fluids.capability.templates;

public class VoidFluidHandler implements net.neoforged.neoforge.fluids.capability.IFluidHandler {
   public static final net.neoforged.neoforge.fluids.capability.templates.VoidFluidHandler INSTANCE = null;
   public VoidFluidHandler() {
   }
   public int getTanks() {
      return 0;
   }
   public net.neoforged.neoforge.fluids.FluidStack getFluidInTank(int p0) {
      return null;
   }
   public int getTankCapacity(int p0) {
      return 0;
   }
   public boolean isFluidValid(int p0, net.neoforged.neoforge.fluids.FluidStack p1) {
      return false;
   }
   public int fill(net.neoforged.neoforge.fluids.FluidStack p0, net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction p1) {
      return 0;
   }
   public net.neoforged.neoforge.fluids.FluidStack drain(net.neoforged.neoforge.fluids.FluidStack p0, net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction p1) {
      return null;
   }
   public net.neoforged.neoforge.fluids.FluidStack drain(int p0, net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction p1) {
      return null;
   }
}
