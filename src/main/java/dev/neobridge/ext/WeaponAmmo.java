package dev.neobridge.ext;

import java.util.function.Predicate;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;

/** O que o NeoForge junta ao ProjectileWeaponItem: a municao pode depender da arma que se tem na mao. */
public interface WeaponAmmo {
   default Predicate<ItemStack> getSupportedHeldProjectiles(ItemStack weapon) {
      return this.getAllSupportedProjectiles(weapon).or(((ProjectileWeaponItem)this).getSupportedHeldProjectiles());
   }

   default Predicate<ItemStack> getAllSupportedProjectiles(ItemStack weapon) {
      return ((ProjectileWeaponItem)this).getAllSupportedProjectiles();
   }

   default ItemStack getDefaultCreativeAmmo(Player player, ItemStack weapon) {
      return Items.ARROW.getDefaultInstance();
   }
}
