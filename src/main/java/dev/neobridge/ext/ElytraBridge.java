package dev.neobridge.ext;

import net.fabricmc.fabric.api.entity.event.v1.EntityElytraEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.extensions.IItemExtension;

/** O vanilla so conhece Items.ELYTRA; no NeoForge cada item decide se voa, e aqui isso passa pelo evento da Fabric API. */
public final class ElytraBridge {
   private ElytraBridge() {
   }

   public static void install() {
      EntityElytraEvents.CUSTOM.register((entity, tickElytra) -> {
         ItemStack chest = entity.getItemBySlot(EquipmentSlot.CHEST);
         if (!chest.isEmpty() && !chest.is(Items.ELYTRA) && chest.getItem() instanceof IItemExtension item && item.canElytraFly(chest, entity)) {
            return !tickElytra || item.elytraFlightTick(chest, entity, entity.getFallFlyingTicks());
         }

         return false;
      });
   }
}
