/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.fluids.capability.templates;

import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

/** Tanque guardado num item: enche e esvazia aos bocados. */
public class FluidHandlerItemStack implements IFluidHandlerItem {
   protected final Supplier<DataComponentType<SimpleFluidContent>> componentType;
   protected ItemStack container;
   protected int capacity;

   public FluidHandlerItemStack(Supplier<DataComponentType<SimpleFluidContent>> componentType, ItemStack container, int capacity) {
      this.componentType = componentType;
      this.container = container;
      this.capacity = capacity;
   }

   @Override
   public ItemStack getContainer() {
      return this.container;
   }

   public FluidStack getFluid() {
      return this.container.getOrDefault(this.componentType.get(), SimpleFluidContent.EMPTY).copy();
   }

   protected void setFluid(FluidStack fluid) {
      this.container.set(this.componentType.get(), SimpleFluidContent.copyOf(fluid));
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
      return this.capacity;
   }

   @Override
   public boolean isFluidValid(int tank, FluidStack stack) {
      return true;
   }

   @Override
   public int fill(FluidStack resource, FluidAction action) {
      if (this.container.getCount() != 1 || resource.isEmpty() || !this.canFillFluidType(resource)) {
         return 0;
      }
      FluidStack contained = this.getFluid();
      if (!contained.isEmpty() && !FluidStack.isSameFluidSameComponents(contained, resource)) {
         return 0;
      }
      int filled = Math.min(this.capacity - contained.getAmount(), resource.getAmount());
      if (filled <= 0) {
         return 0;
      }
      if (action.execute()) {
         this.setFluid(resource.copyWithAmount(contained.getAmount() + filled));
      }
      return filled;
   }

   @Override
   public FluidStack drain(FluidStack resource, FluidAction action) {
      if (this.container.getCount() != 1 || resource.isEmpty() || !FluidStack.isSameFluidSameComponents(resource, this.getFluid())) {
         return FluidStack.EMPTY;
      }
      return this.drain(resource.getAmount(), action);
   }

   @Override
   public FluidStack drain(int maxDrain, FluidAction action) {
      if (this.container.getCount() != 1 || maxDrain <= 0) {
         return FluidStack.EMPTY;
      }
      FluidStack contained = this.getFluid();
      if (contained.isEmpty() || !this.canDrainFluidType(contained)) {
         return FluidStack.EMPTY;
      }
      FluidStack drained = contained.copyWithAmount(Math.min(contained.getAmount(), maxDrain));
      if (action.execute()) {
         contained.shrink(drained.getAmount());
         if (contained.isEmpty()) {
            this.setContainerToEmpty();
         } else {
            this.setFluid(contained);
         }
      }
      return drained;
   }

   public boolean canFillFluidType(FluidStack fluid) {
      return true;
   }

   public boolean canDrainFluidType(FluidStack fluid) {
      return true;
   }

   protected void setContainerToEmpty() {
      this.container.remove(this.componentType.get());
   }

   /** Gasta o item quando fica vazio. */
   public static class Consumable extends FluidHandlerItemStack {
      public Consumable(Supplier<DataComponentType<SimpleFluidContent>> componentType, ItemStack container, int capacity) {
         super(componentType, container, capacity);
      }

      @Override
      protected void setContainerToEmpty() {
         super.setContainerToEmpty();
         this.container.shrink(1);
      }
   }

   /** Troca o item por outro quando fica vazio. */
   public static class SwapEmpty extends FluidHandlerItemStack {
      protected final ItemStack emptyContainer;

      public SwapEmpty(Supplier<DataComponentType<SimpleFluidContent>> componentType, ItemStack container, ItemStack emptyContainer, int capacity) {
         super(componentType, container, capacity);
         this.emptyContainer = emptyContainer;
      }

      @Override
      protected void setContainerToEmpty() {
         super.setContainerToEmpty();
         this.container = this.emptyContainer;
      }
   }
}
