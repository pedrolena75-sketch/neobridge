package net.neoforged.neoforge.items.wrapper;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;
import net.neoforged.neoforge.items.IItemHandler;

/** IItemHandler visto como RecipeInput, para testar receitas contra um inventario. */
public class RecipeWrapper implements RecipeInput {
   protected final IItemHandler inv;

   public RecipeWrapper(IItemHandler inv) {
      this.inv = inv;
   }

   @Override
   public int size() {
      return this.inv.getSlots();
   }

   @Override
   public ItemStack getItem(int slot) {
      return this.inv.getStackInSlot(slot);
   }

   @Override
   public boolean isEmpty() {
      for (int i = 0; i < this.inv.getSlots(); i++) {
         if (!this.inv.getStackInSlot(i).isEmpty()) {
            return false;
         }
      }

      return true;
   }
}
