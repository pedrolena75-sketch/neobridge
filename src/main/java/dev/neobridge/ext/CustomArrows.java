package dev.neobridge.ext;

import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;

/** O customArrow que o SmallExtensionMixins junta ao ProjectileWeaponItem. */
public interface CustomArrows {
   AbstractArrow customArrow(AbstractArrow arrow, ItemStack projectile, ItemStack weapon);
}
