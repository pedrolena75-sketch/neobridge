/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.items;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Slot de menu que escreve diretamente num IItemHandlerModifiable (copiando os stacks). */
public class ItemHandlerCopySlot extends Slot {
   private static final Container EMPTY_INVENTORY = new SimpleContainer(0);
   private final IItemHandler itemHandler;
   private final int index;

   public ItemHandlerCopySlot(IItemHandler itemHandler, int index, int xPosition, int yPosition) {
      super(EMPTY_INVENTORY, index, xPosition, yPosition);
      this.itemHandler = itemHandler;
      this.index = index;
   }

   public ItemHandlerCopySlot(IItemHandlerModifiable itemHandler, int index, int xPosition, int yPosition) {
      this((IItemHandler)itemHandler, index, xPosition, yPosition);
   }

   @Override
   public boolean mayPlace(ItemStack stack) {
      return !stack.isEmpty() && this.itemHandler.isItemValid(this.index, stack);
   }

   @Override
   public ItemStack getItem() {
      return this.itemHandler.getStackInSlot(this.index);
   }

   @Override
   public void set(ItemStack stack) {
      this.setStackCopy(stack.copy());
      this.setChanged();
   }

   /** Subclasses (ex.: ComponentItemHandler no NeoForge) escrevem o stack; por omissao usa o handler. */
   protected void setStackCopy(ItemStack stack) {
      if (this.itemHandler instanceof IItemHandlerModifiable modifiable) {
         modifiable.setStackInSlot(this.index, stack);
      }
   }

   @Override
   public int getMaxStackSize() {
      return this.itemHandler.getSlotLimit(this.index);
   }

   @Override
   public boolean mayPickup(Player player) {
      return !this.itemHandler.extractItem(this.index, 1, true).isEmpty();
   }

   @Override
   public ItemStack remove(int amount) {
      ItemStack current = this.getItem().copy();
      ItemStack removed = current.split(amount);
      this.set(current);
      return removed;
   }

   public IItemHandler getItemHandler() {
      return this.itemHandler;
   }
}
