package net.neoforged.neoforge.fluids.capability.wrappers;

import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

public class FluidBucketWrapper implements IFluidHandlerItem {
   protected ItemStack container;

   public FluidBucketWrapper(ItemStack container) {
      this.container = container;
   }

   @Override
   public ItemStack getContainer() {
      return this.container;
   }

   public boolean canFillFluidType(FluidStack fluid) {
      return !fluid.getFluid().getBucket().equals(Items.AIR);
   }

   public FluidStack getFluid() {
      if (this.container.getItem() instanceof BucketItem bucket && bucket.content != Fluids.EMPTY) {
         return new FluidStack(bucket.content, FluidType.BUCKET_VOLUME);
      }

      return FluidStack.EMPTY;
   }

   protected void setFluid(FluidStack fluidStack) {
      this.container = fluidStack.isEmpty() ? new ItemStack(Items.BUCKET) : new ItemStack(fluidStack.getFluid().getBucket());
   }

   @Override
   public int getTanks() {
      return 1;
   }

   @Override
   public FluidStack getFluidInTank(int tank) {
      return this.getFluid();
   }

   @Override
   public int getTankCapacity(int tank) {
      return FluidType.BUCKET_VOLUME;
   }

   @Override
   public boolean isFluidValid(int tank, FluidStack stack) {
      return true;
   }

   @Override
   public int fill(FluidStack resource, FluidAction action) {
      if (this.container.getCount() != 1 || resource.getAmount() < FluidType.BUCKET_VOLUME || !this.getFluid().isEmpty() || !this.canFillFluidType(resource)) {
         return 0;
      }

      if (action.execute()) {
         this.setFluid(resource);
      }

      return FluidType.BUCKET_VOLUME;
   }

   @Override
   public FluidStack drain(FluidStack resource, FluidAction action) {
      if (this.container.getCount() != 1 || resource.getAmount() < FluidType.BUCKET_VOLUME) {
         return FluidStack.EMPTY;
      }

      FluidStack fluidStack = this.getFluid();
      if (!fluidStack.isEmpty() && FluidStack.isSameFluid(fluidStack, resource)) {
         if (action.execute()) {
            this.setFluid(FluidStack.EMPTY);
         }

         return fluidStack;
      }

      return FluidStack.EMPTY;
   }

   @Override
   public FluidStack drain(int maxDrain, FluidAction action) {
      if (this.container.getCount() != 1 || maxDrain < FluidType.BUCKET_VOLUME) {
         return FluidStack.EMPTY;
      }

      FluidStack fluidStack = this.getFluid();
      if (!fluidStack.isEmpty()) {
         if (action.execute()) {
            this.setFluid(FluidStack.EMPTY);
         }

         return fluidStack;
      }

      return FluidStack.EMPTY;
   }
}
