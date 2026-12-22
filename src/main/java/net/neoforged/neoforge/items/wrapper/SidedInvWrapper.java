package net.neoforged.neoforge.items.wrapper;

import net.minecraft.core.Direction;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemHandlerHelper;

public class SidedInvWrapper implements IItemHandlerModifiable {
   protected final WorldlyContainer inv;
   protected final Direction side;

   public SidedInvWrapper(WorldlyContainer inv, Direction side) {
      this.inv = inv;
      this.side = side;
   }

   public static int getSlot(WorldlyContainer inv, int slot, Direction side) {
      int[] slots = inv.getSlotsForFace(side);
      return slot < slots.length ? slots[slot] : -1;
   }

   @Override
   public int getSlots() {
      return this.inv.getSlotsForFace(this.side).length;
   }

   @Override
   public ItemStack getStackInSlot(int slot) {
      int i = getSlot(this.inv, slot, this.side);
      return i == -1 ? ItemStack.EMPTY : this.inv.getItem(i);
   }

   @Override
   public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
      if (stack.isEmpty()) {
         return ItemStack.EMPTY;
      }

      int slot1 = getSlot(this.inv, slot, this.side);
      if (slot1 == -1) {
         return stack;
      }

      ItemStack stackInSlot = this.inv.getItem(slot1);
      if (!stackInSlot.isEmpty()) {
         if (stackInSlot.getCount() >= Math.min(stackInSlot.getMaxStackSize(), this.getSlotLimit(slot))) {
            return stack;
         } else if (!ItemHandlerHelper.canItemStacksStack(stack, stackInSlot)) {
            return stack;
         } else if (!this.inv.canPlaceItemThroughFace(slot1, stack, this.side) || !this.inv.canPlaceItem(slot1, stack)) {
            return stack;
         } else {
            int m = Math.min(stack.getMaxStackSize(), this.getSlotLimit(slot)) - stackInSlot.getCount();
            if (stack.getCount() <= m) {
               if (!simulate) {
                  ItemStack copy = stack.copy();
                  copy.grow(stackInSlot.getCount());
                  this.setInventorySlotContents(slot1, copy);
               }

               return ItemStack.EMPTY;
            } else {
               stack = stack.copy();
               if (!simulate) {
                  ItemStack copy = stack.split(m);
                  copy.grow(stackInSlot.getCount());
                  this.setInventorySlotContents(slot1, copy);
               } else {
                  stack.shrink(m);
               }

               return stack;
            }
         }
      } else if (!this.inv.canPlaceItemThroughFace(slot1, stack, this.side) || !this.inv.canPlaceItem(slot1, stack)) {
         return stack;
      } else {
         int m = Math.min(stack.getMaxStackSize(), this.getSlotLimit(slot));
         if (m < stack.getCount()) {
            stack = stack.copy();
            if (!simulate) {
               this.setInventorySlotContents(slot1, stack.split(m));
            } else {
               stack.shrink(m);
            }

            return stack;
         } else {
            if (!simulate) {
               this.setInventorySlotContents(slot1, stack);
            }

            return ItemStack.EMPTY;
         }
      }
   }

   private void setInventorySlotContents(int slot, ItemStack stack) {
      this.inv.setChanged();
      this.inv.setItem(slot, stack);
   }

   @Override
   public void setStackInSlot(int slot, ItemStack stack) {
      int slot1 = getSlot(this.inv, slot, this.side);
      if (slot1 != -1) {
         this.inv.setItem(slot1, stack);
      }
   }

   @Override
   public ItemStack extractItem(int slot, int amount, boolean simulate) {
      if (amount == 0) {
         return ItemStack.EMPTY;
      }

      int slot1 = getSlot(this.inv, slot, this.side);
      if (slot1 == -1) {
         return ItemStack.EMPTY;
      }

      ItemStack stackInSlot = this.inv.getItem(slot1);
      if (stackInSlot.isEmpty()) {
         return ItemStack.EMPTY;
      } else if (!this.inv.canTakeItemThroughFace(slot1, stackInSlot, this.side)) {
         return ItemStack.EMPTY;
      } else if (simulate) {
         return stackInSlot.getCount() < amount ? stackInSlot.copy() : stackInSlot.copyWithCount(amount);
      } else {
         int m = Math.min(stackInSlot.getCount(), amount);
         ItemStack ret = this.inv.removeItem(slot1, m);
         this.inv.setChanged();
         return ret;
      }
   }

   @Override
   public int getSlotLimit(int slot) {
      return this.inv.getMaxStackSize();
   }

   @Override
   public boolean isItemValid(int slot, ItemStack stack) {
      int slot1 = getSlot(this.inv, slot, this.side);
      return slot1 == -1 ? false : this.inv.canPlaceItem(slot1, stack);
   }
}
