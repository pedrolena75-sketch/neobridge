package dev.neobridge.bridge;

import dev.neobridge.NeoModManager;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents.ModifyEntriesAll;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

public final class CreativeTabBridge {
   private CreativeTabBridge() {
   }

   public static void install() {
      ItemGroupEvents.MODIFY_ENTRIES_ALL.register((ModifyEntriesAll)(tab, entries) -> {
         ResourceKey<CreativeModeTab> key = (ResourceKey<CreativeModeTab>)BuiltInRegistries.CREATIVE_MODE_TAB.getResourceKey(tab).orElse(null);
         if (key != null) {
            NeoModManager.postToAll(c -> new BuildCreativeModeTabContentsEvent(tab, key, entries), "montar abas do criativo");
         }
      });
   }
}
