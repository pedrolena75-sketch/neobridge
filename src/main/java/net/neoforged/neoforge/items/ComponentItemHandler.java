/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.items;

import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentHolder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.neoforge.common.MutableDataComponentHolder;

/** Inventario guardado num componente ItemContainerContents (ex.: mochilas). */
public class ComponentItemHandler implements IItemHandlerModifiable {
   protected final MutableDataComponentHolder parent;
   protected final DataComponentType<ItemContainerContents> component;
   protected final int size;

   public ComponentItemHandler(MutableDataComponentHolder parent, DataComponentType<ItemContainerContents> component, int size) {
      this.parent = parent;
      this.component = component;
      this.size = size;
   }

   @Override
   public int getSlots() {
      return this.size;
   }

   @Override
   public ItemStack getStackInSlot(int slot) {
      return this.getStackFromContents(this.getContents(), slot);
   }

   @Override
   public void setStackInSlot(int slot, ItemStack stack) {
      this.validateSlotIndex(slot);
      if (!this.isItemValid(slot, stack)) {
         throw new RuntimeException("Item invalido " + stack + " no slot " + slot);
      }

      ItemContainerContents contents = this.getContents();
      ItemStack existing = this.getStackFromContents(contents, slot);
      if (!ItemStack.matches(stack, existing)) {
         this.updateContents(contents, stack, slot);
      }
   }

   @Override
   public ItemStack insertItem(int slot, ItemStack toInsert, boolean simulate) {
      this.validateSlotIndex(slot);
      if (toInsert.isEmpty() || !this.isItemValid(slot, toInsert)) {
         return toInsert;
      }

      ItemContainerContents contents = this.getContents();
      ItemStack existing = this.getStackFromContents(contents, slot);
      int insertLimit = Math.min(this.getSlotLimit(slot), toInsert.getMaxStackSize());
      if (!existing.isEmpty()) {
         if (!ItemStack.isSameItemSameComponents(toInsert, existing)) {
            return toInsert;
         }

         insertLimit -= existing.getCount();
      }

      if (insertLimit <= 0) {
         return toInsert;
      }

      int inserted = Math.min(insertLimit, toInsert.getCount());
      if (!simulate) {
         this.updateContents(contents, toInsert.copyWithCount(existing.getCount() + inserted), slot);
      }

      return toInsert.copyWithCount(toInsert.getCount() - inserted);
   }

   @Override
   public ItemStack extractItem(int slot, int amount, boolean simulate) {
      this.validateSlotIndex(slot);
      if (amount == 0) {
         return ItemStack.EMPTY;
      }

      ItemContainerContents contents = this.getContents();
      ItemStack existing = this.getStackFromContents(contents, slot);
      if (existing.isEmpty()) {
         return ItemStack.EMPTY;
      }

      int toExtract = Math.min(amount, existing.getMaxStackSize());
      if (!simulate) {
         this.updateContents(contents, existing.copyWithCount(existing.getCount() - toExtract), slot);
      }

      return existing.copyWithCount(toExtract);
   }

   @Override
   public int getSlotLimit(int slot) {
      return 99;
   }

   @Override
   public boolean isItemValid(int slot, ItemStack stack) {
      return stack.getItem().canFitInsideContainerItems();
   }

   protected void onContentsChanged(int slot, ItemStack oldStack, ItemStack newStack) {
   }

   protected ItemContainerContents getContents() {
      return ((DataComponentHolder)this.parent).getOrDefault(this.component, ItemContainerContents.EMPTY);
   }

   protected ItemStack getStackFromContents(ItemContainerContents contents, int slot) {
      this.validateSlotIndex(slot);
      return slot < contents.items.size() ? contents.items.get(slot) : ItemStack.EMPTY;
   }

   protected void updateContents(ItemContainerContents contents, ItemStack stack, int slot) {
      this.validateSlotIndex(slot);
      NonNullList<ItemStack> list = NonNullList.withSize(Math.max(contents.items.size(), this.getSlots()), ItemStack.EMPTY);
      for (int i = 0; i < contents.items.size(); i++) {
         list.set(i, contents.items.get(i));
      }

      ItemStack oldStack = list.get(slot);
      list.set(slot, stack);
      this.parent.set(this.component, ItemContainerContents.fromItems(List.copyOf(list)));
      this.onContentsChanged(slot, oldStack, stack);
   }

   protected final void validateSlotIndex(int slot) {
      if (slot < 0 || slot >= this.getSlots()) {
         throw new RuntimeException("Slot " + slot + " fora do intervalo [0," + this.getSlots() + ")");
      }
   }
}
