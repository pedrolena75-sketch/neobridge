package net.neoforged.neoforge.items;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Slot para inventarios que so entregam copias: guarda a ultima copia dada ao menu e escreve-a de volta quando muda. */
public abstract class StackCopySlot extends Slot {
   private static final Container EMPTY_INVENTORY = new SimpleContainer(0);
   private ItemStack cachedReturnedStack;

   public StackCopySlot(int x, int y) {
      super(EMPTY_INVENTORY, 0, x, y);
   }

   protected abstract ItemStack getStackCopy();

   protected abstract void setStackCopy(ItemStack stack);

   @Override
   public final ItemStack getItem() {
      return this.cachedReturnedStack = this.getStackCopy();
   }

   @Override
   public final void set(ItemStack stack) {
      this.setStackCopy(stack);
      this.cachedReturnedStack = stack;
   }

   @Override
   public final void setChanged() {
      if (this.cachedReturnedStack != null) {
         this.set(this.cachedReturnedStack);
      }
   }

   @Override
   public final ItemStack remove(int amount) {
      ItemStack stack = this.getStackCopy().copy();
      ItemStack taken = stack.split(amount);
      this.set(stack);
      this.cachedReturnedStack = null;
      return taken;
   }
}
