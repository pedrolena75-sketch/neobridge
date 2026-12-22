package net.neoforged.neoforge.items;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.wrapper.PlayerMainInvWrapper;

public final class ItemHandlerHelper {
   private ItemHandlerHelper() {
   }

   public static ItemStack insertItem(IItemHandler dest, ItemStack stack, boolean simulate) {
      if (dest != null && !stack.isEmpty()) {
         for (int i = 0; i < dest.getSlots(); i++) {
            stack = dest.insertItem(i, stack, simulate);
            if (stack.isEmpty()) {
               return ItemStack.EMPTY;
            }
         }

         return stack;
      } else {
         return stack;
      }
   }

   public static boolean canItemStacksStack(ItemStack a, ItemStack b) {
      return !a.isEmpty() && a.isStackable() && ItemStack.isSameItemSameComponents(a, b);
   }

   public static boolean canItemStacksStackRelaxed(ItemStack a, ItemStack b) {
      return !a.isEmpty() && !b.isEmpty() && a.getItem() == b.getItem() && a.isStackable() && ItemStack.isSameItemSameComponents(a, b);
   }

   public static ItemStack copyStackWithSize(ItemStack itemStack, int size) {
      return size == 0 ? ItemStack.EMPTY : itemStack.copyWithCount(size);
   }

   public static ItemStack insertItemStacked(IItemHandler inventory, ItemStack stack, boolean simulate) {
      if (inventory != null && !stack.isEmpty()) {
         if (!stack.isStackable()) {
            return insertItem(inventory, stack, simulate);
         } else {
            int sizeInventory = inventory.getSlots();

            for (int i = 0; i < sizeInventory; i++) {
               ItemStack slot = inventory.getStackInSlot(i);
               if (canItemStacksStackRelaxed(slot, stack)) {
                  stack = inventory.insertItem(i, stack, simulate);
                  if (stack.isEmpty()) {
                     break;
                  }
               }
            }

            if (!stack.isEmpty()) {
               for (int ix = 0; ix < sizeInventory; ix++) {
                  if (inventory.getStackInSlot(ix).isEmpty()) {
                     stack = inventory.insertItem(ix, stack, simulate);
                     if (stack.isEmpty()) {
                        break;
                     }
                  }
               }
            }

            return stack;
         }
      } else {
         return stack;
      }
   }

   public static void giveItemToPlayer(Player player, ItemStack stack) {
      giveItemToPlayer(player, stack, -1);
   }

   public static void giveItemToPlayer(Player player, ItemStack stack, int preferredSlot) {
      if (!stack.isEmpty()) {
         IItemHandler inventory = new PlayerMainInvWrapper(player.getInventory());
         Level level = player.level();
         ItemStack remainder = stack;
         if (preferredSlot >= 0 && preferredSlot < inventory.getSlots()) {
            remainder = inventory.insertItem(preferredSlot, stack, false);
         }

         if (!remainder.isEmpty()) {
            remainder = insertItemStacked(inventory, remainder, false);
         }

         if (remainder.isEmpty() || remainder.getCount() != stack.getCount()) {
            level.playSound(
               null,
               player.getX(),
               player.getY() + 0.5,
               player.getZ(),
               SoundEvents.ITEM_PICKUP,
               SoundSource.PLAYERS,
               0.2F,
               ((level.random.nextFloat() - level.random.nextFloat()) * 0.7F + 1.0F) * 2.0F
            );
         }

         if (!remainder.isEmpty() && !level.isClientSide) {
            ItemEntity entityitem = new ItemEntity(level, player.getX(), player.getY() + 0.5, player.getZ(), remainder);
            entityitem.setPickUpDelay(40);
            entityitem.setDeltaMovement(entityitem.getDeltaMovement().multiply(0.0, 1.0, 0.0));
            level.addFreshEntity(entityitem);
         }
      }
   }

   public static int calcRedstoneFromInventory(IItemHandler inv) {
      if (inv == null) {
         return 0;
      } else {
         int itemsFound = 0;
         float proportion = 0.0F;

         for (int j = 0; j < inv.getSlots(); j++) {
            ItemStack itemstack = inv.getStackInSlot(j);
            if (!itemstack.isEmpty()) {
               proportion += (float)itemstack.getCount() / (float)Math.min(inv.getSlotLimit(j), itemstack.getMaxStackSize());
               itemsFound++;
            }
         }

         proportion /= (float)inv.getSlots();
         return Mth.floor(proportion * 14.0F) + (itemsFound > 0 ? 1 : 0);
      }
   }
}
