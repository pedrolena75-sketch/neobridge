package net.neoforged.neoforge.items;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class SlotItemHandler extends Slot {
   private static final Container EMPTY_INVENTORY = new SimpleContainer(0);
   private final IItemHandler itemHandler;
   private final int index;

   public SlotItemHandler(IItemHandler itemHandler, int index, int xPosition, int yPosition) {
      super(EMPTY_INVENTORY, index, xPosition, yPosition);
      this.itemHandler = itemHandler;
      this.index = index;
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
      ((IItemHandlerModifiable)this.itemHandler).setStackInSlot(this.index, stack);
      this.setChanged();
   }

   public void initialize(ItemStack stack) {
      ((IItemHandlerModifiable)this.itemHandler).setStackInSlot(this.index, stack);
      this.setChanged();
   }

   @Override
   public void onQuickCraft(ItemStack oldStackIn, ItemStack newStackIn) {
   }

   @Override
   public int getMaxStackSize() {
      return this.itemHandler.getSlotLimit(this.index);
   }

   @Override
   public int getMaxStackSize(ItemStack stack) {
      ItemStack maxAdd = stack.copyWithCount(stack.getMaxStackSize());
      IItemHandler handler = this.getItemHandler();
      ItemStack currentStack = handler.getStackInSlot(this.index);
      if (handler instanceof IItemHandlerModifiable modifiable) {
         modifiable.setStackInSlot(this.index, ItemStack.EMPTY);
         ItemStack remainder = modifiable.insertItem(this.index, maxAdd, true);
         modifiable.setStackInSlot(this.index, currentStack);
         return maxAdd.getCount() - remainder.getCount();
      } else {
         ItemStack remainder = handler.insertItem(this.index, maxAdd, true);
         int current = currentStack.getCount();
         int added = maxAdd.getCount() - remainder.getCount();
         return current + added;
      }
   }

   @Override
   public boolean mayPickup(Player playerIn) {
      return !this.itemHandler.extractItem(this.index, 1, true).isEmpty();
   }

   @Override
   public ItemStack remove(int amount) {
      return this.itemHandler.extractItem(this.index, amount, false);
   }

   public IItemHandler getItemHandler() {
      return this.itemHandler;
   }
}
