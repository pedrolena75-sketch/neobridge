package net.neoforged.neoforge.items.wrapper;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemHandlerHelper;

public class InvWrapper implements IItemHandlerModifiable {
   private final Container inv;

   public InvWrapper(Container inv) {
      this.inv = inv;
   }

   public Container getInv() {
      return this.inv;
   }

   @Override
   public boolean equals(Object o) {
      return this == o || o != null && this.getClass() == o.getClass() && ((InvWrapper)o).inv.equals(this.inv);
   }

   @Override
   public int hashCode() {
      return this.inv.hashCode();
   }

   @Override
   public int getSlots() {
      return this.inv.getContainerSize();
   }

   @Override
   public ItemStack getStackInSlot(int slot) {
      return this.inv.getItem(slot);
   }

   @Override
   public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
      if (stack.isEmpty()) {
         return ItemStack.EMPTY;
      }

      ItemStack stackInSlot = this.inv.getItem(slot);
      if (!stackInSlot.isEmpty()) {
         if (stackInSlot.getCount() >= Math.min(stackInSlot.getMaxStackSize(), this.getSlotLimit(slot))) {
            return stack;
         } else if (!ItemHandlerHelper.canItemStacksStack(stack, stackInSlot)) {
            return stack;
         } else if (!this.inv.canPlaceItem(slot, stack)) {
            return stack;
         } else {
            int m = Math.min(stack.getMaxStackSize(), this.getSlotLimit(slot)) - stackInSlot.getCount();
            if (stack.getCount() <= m) {
               if (!simulate) {
                  ItemStack copy = stack.copy();
                  copy.grow(stackInSlot.getCount());
                  this.inv.setItem(slot, copy);
                  this.inv.setChanged();
               }

               return ItemStack.EMPTY;
            } else {
               stack = stack.copy();
               if (!simulate) {
                  ItemStack copy = stack.split(m);
                  copy.grow(stackInSlot.getCount());
                  this.inv.setItem(slot, copy);
                  this.inv.setChanged();
               } else {
                  stack.shrink(m);
               }

               return stack;
            }
         }
      } else if (!this.inv.canPlaceItem(slot, stack)) {
         return stack;
      } else {
         int m = Math.min(stack.getMaxStackSize(), this.getSlotLimit(slot));
         if (m < stack.getCount()) {
            stack = stack.copy();
            if (!simulate) {
               this.inv.setItem(slot, stack.split(m));
               this.inv.setChanged();
            } else {
               stack.shrink(m);
            }

            return stack;
         } else {
            if (!simulate) {
               this.inv.setItem(slot, stack);
               this.inv.setChanged();
            }

            return ItemStack.EMPTY;
         }
      }
   }

   @Override
   public ItemStack extractItem(int slot, int amount, boolean simulate) {
      if (amount == 0) {
         return ItemStack.EMPTY;
      }

      ItemStack stackInSlot = this.inv.getItem(slot);
      if (stackInSlot.isEmpty()) {
         return ItemStack.EMPTY;
      } else if (simulate) {
         return stackInSlot.getCount() < amount ? stackInSlot.copy() : stackInSlot.copyWithCount(amount);
      } else {
         int m = Math.min(stackInSlot.getCount(), amount);
         ItemStack decrStackSize = this.inv.removeItem(slot, m);
         this.inv.setChanged();
         return decrStackSize;
      }
   }

   @Override
   public void setStackInSlot(int slot, ItemStack stack) {
      this.inv.setItem(slot, stack);
   }

   @Override
   public int getSlotLimit(int slot) {
      return this.inv.getMaxStackSize();
   }

   @Override
   public boolean isItemValid(int slot, ItemStack stack) {
      return this.inv.canPlaceItem(slot, stack);
   }
}
