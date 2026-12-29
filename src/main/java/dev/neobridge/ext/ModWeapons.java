package dev.neobridge.ext;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Um arco ou uma besta de um mod serve onde o jogo pede os dele. */
public final class ModWeapons {
   private ModWeapons() {
   }

   public static boolean matches(ItemStack stack, Item wanted) {
      return wanted == Items.BOW && stack.getItem() instanceof BowItem || wanted == Items.CROSSBOW && stack.getItem() instanceof CrossbowItem;
   }

   public static boolean holds(LivingEntity mob, Item wanted) {
      return mob.isHolding(stack -> matches(stack, wanted));
   }
}
