package dev.neobridge.bridge;

import dev.neobridge.NeoBridge;
import dev.neobridge.event.BridgeEventBus;
import net.fabricmc.fabric.api.registry.FuelRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.furnace.FurnaceFuelBurnTimeEvent;

/**
 * FurnaceFuelBurnTimeEvent e por stack no NeoForge; o FuelRegistry do Fabric e por item. Pergunta-se uma vez a cada
 * item (stack padrao) e grava o resultado no FuelRegistry.
 */
public final class FuelBridge {
   private FuelBridge() {
   }

   public static void install() {
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (!bus.hasListeners(FurnaceFuelBurnTimeEvent.class)) {
         return;
      }

      int changed = 0;
      for (Item item : BuiltInRegistries.ITEM) {
         FurnaceFuelBurnTimeEvent event = bus.post(new FurnaceFuelBurnTimeEvent(new ItemStack(item), 0, RecipeType.SMELTING));
         if (event.isCanceled()) {
            if (event.getBurnTime() > 0) {
               // a fornalha vanilla grava o tempo como short: acima de 32767 dava overflow (e um aviso do Fabric)
               FuelRegistry.INSTANCE.add(item, Math.min(event.getBurnTime(), Short.MAX_VALUE));
            } else {
               FuelRegistry.INSTANCE.remove(item);
            }

            changed++;
         }
      }

      NeoBridge.LOG.info("FurnaceFuelBurnTimeEvent: {} combustivel(is) traduzido(s) para o FuelRegistry do Fabric", changed);
   }
}
