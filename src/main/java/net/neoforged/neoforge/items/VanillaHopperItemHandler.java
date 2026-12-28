package net.neoforged.neoforge.items;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

/** Um funil vazio que recebe um item espera 8 ticks antes de o passar, como quando o item vem de outro funil. */
public class VanillaHopperItemHandler extends InvWrapper {
   private final HopperBlockEntity hopper;

   public VanillaHopperItemHandler(HopperBlockEntity hopper) {
      super(hopper);
      this.hopper = hopper;
   }

   @Override
   public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
      if (simulate) {
         return super.insertItem(slot, stack, true);
      }
      boolean wasEmpty = this.getInv().isEmpty();
      int before = stack.getCount();
      ItemStack left = super.insertItem(slot, stack, false);
      if (wasEmpty && left.getCount() < before && !this.hopper.isOnCustomCooldown()) {
         this.hopper.setCooldown(HopperBlockEntity.MOVE_ITEM_SPEED);
      }
      return left;
   }
}
