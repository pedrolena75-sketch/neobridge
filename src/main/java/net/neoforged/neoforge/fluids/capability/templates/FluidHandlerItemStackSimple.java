package net.neoforged.neoforge.fluids.capability.templates;

public class FluidHandlerItemStackSimple implements net.neoforged.neoforge.fluids.capability.IFluidHandlerItem {
   protected java.util.function.Supplier<net.minecraft.core.component.DataComponentType<net.neoforged.neoforge.fluids.SimpleFluidContent>> componentType;
   protected net.minecraft.world.item.ItemStack container;
   protected int capacity;
   public FluidHandlerItemStackSimple(java.util.function.Supplier<net.minecraft.core.component.DataComponentType<net.neoforged.neoforge.fluids.SimpleFluidContent>> p0, net.minecraft.world.item.ItemStack p1, int p2) {
      this.componentType = p0;
   }
   public net.minecraft.world.item.ItemStack getContainer() {
      return this.container;
   }
   public net.neoforged.neoforge.fluids.FluidStack getFluid() {
      return (net.neoforged.neoforge.fluids.FluidStack)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.fluids.FluidStack.class, this, FluidHandlerItemStackSimple.class, "net/neoforged/neoforge/fluids/capability/templates/FluidHandlerItemStackSimple", "getFluid");
   }
   protected void setFluid(net.neoforged.neoforge.fluids.FluidStack p0) {
   }
   public int getTanks() {
      return 0;
   }
   public net.neoforged.neoforge.fluids.FluidStack getFluidInTank(int p0) {
      return (net.neoforged.neoforge.fluids.FluidStack)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.fluids.FluidStack.class, this, FluidHandlerItemStackSimple.class, "net/neoforged/neoforge/fluids/capability/templates/FluidHandlerItemStackSimple", "getFluidInTank");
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
      return (net.neoforged.neoforge.fluids.FluidStack)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.fluids.FluidStack.class, this, FluidHandlerItemStackSimple.class, "net/neoforged/neoforge/fluids/capability/templates/FluidHandlerItemStackSimple", "drain");
   }
   public net.neoforged.neoforge.fluids.FluidStack drain(int p0, net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction p1) {
      return (net.neoforged.neoforge.fluids.FluidStack)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.fluids.FluidStack.class, this, FluidHandlerItemStackSimple.class, "net/neoforged/neoforge/fluids/capability/templates/FluidHandlerItemStackSimple", "drain");
   }
   public boolean canFillFluidType(net.neoforged.neoforge.fluids.FluidStack p0) {
      return false;
   }
   public boolean canDrainFluidType(net.neoforged.neoforge.fluids.FluidStack p0) {
      return false;
   }
   protected void setContainerToEmpty() {
   }

   public static class Consumable extends net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStackSimple {
      public Consumable(java.util.function.Supplier<net.minecraft.core.component.DataComponentType<net.neoforged.neoforge.fluids.SimpleFluidContent>> p0, net.minecraft.world.item.ItemStack p1, int p2) {
         super((java.util.function.Supplier<net.minecraft.core.component.DataComponentType<net.neoforged.neoforge.fluids.SimpleFluidContent>>)null, (net.minecraft.world.item.ItemStack)null, 0);
      }
      protected void setContainerToEmpty() {
      }
   }

   public static class SwapEmpty extends net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStackSimple {
      protected net.minecraft.world.item.ItemStack emptyContainer;
      public SwapEmpty(java.util.function.Supplier<net.minecraft.core.component.DataComponentType<net.neoforged.neoforge.fluids.SimpleFluidContent>> p0, net.minecraft.world.item.ItemStack p1, net.minecraft.world.item.ItemStack p2, int p3) {
         super((java.util.function.Supplier<net.minecraft.core.component.DataComponentType<net.neoforged.neoforge.fluids.SimpleFluidContent>>)null, (net.minecraft.world.item.ItemStack)null, 0);
         this.emptyContainer = p1;
      }
      protected void setContainerToEmpty() {
      }
   }
}
