package dev.neobridge.compat;

import dev.neobridge.loader.EnumExtender;
import net.minecraft.world.item.ItemDisplayContext;

/** O que o NeoForge junta ao ItemDisplayContext. Os mods chegam ca pelo LateLink. */
public interface DisplayContextExt {
   default boolean isModded() {
      return EnumExtender.isAdded(this);
   }

   default ItemDisplayContext fallback() {
      return EnumExtender.extra(this) instanceof String name ? ItemDisplayContext.valueOf(name) : null;
   }
}
