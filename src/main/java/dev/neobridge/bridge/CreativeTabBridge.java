package dev.neobridge.bridge;

import dev.neobridge.NeoModManager;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents.ModifyEntriesAll;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackLinkedSet;
import net.neoforged.neoforge.common.util.InsertableLinkedOpenCustomHashSet;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

public final class CreativeTabBridge {
   private CreativeTabBridge() {
   }

   public static void install() {
      ItemGroupEvents.MODIFY_ENTRIES_ALL.register((ModifyEntriesAll)(tab, entries) -> {
         ResourceKey<CreativeModeTab> key = (ResourceKey<CreativeModeTab>)BuiltInRegistries.CREATIVE_MODE_TAB.getResourceKey(tab).orElse(null);
         if (key != null) {
            var parent = new InsertableLinkedOpenCustomHashSet<ItemStack>(ItemStackLinkedSet.TYPE_AND_TAG);
            var search = new InsertableLinkedOpenCustomHashSet<ItemStack>(ItemStackLinkedSet.TYPE_AND_TAG);
            parent.addAll(entries.getDisplayStacks());
            search.addAll(entries.getSearchTabStacks());
            NeoModManager.postToAll(
               c -> new BuildCreativeModeTabContentsEvent(tab, key, entries.getContext(), parent, search), "montar abas do criativo"
            );
            entries.getDisplayStacks().clear();
            entries.getDisplayStacks().addAll(parent);
            entries.getSearchTabStacks().clear();
            entries.getSearchTabStacks().addAll(search);
         }
      });
   }
}
