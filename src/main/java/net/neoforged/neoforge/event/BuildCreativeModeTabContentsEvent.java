package net.neoforged.neoforge.event;

import java.util.List;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroupEntries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTab.ItemDisplayParameters;
import net.minecraft.world.item.CreativeModeTab.Output;
import net.minecraft.world.item.CreativeModeTab.TabVisibility;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

public final class BuildCreativeModeTabContentsEvent extends Event implements IModBusEvent, Output {
   private final CreativeModeTab tab;
   private final ResourceKey<CreativeModeTab> tabKey;
   private final FabricItemGroupEntries entries;

   public BuildCreativeModeTabContentsEvent(CreativeModeTab tab, ResourceKey<CreativeModeTab> tabKey, FabricItemGroupEntries entries) {
      this.tab = tab;
      this.tabKey = tabKey;
      this.entries = entries;
   }

   public CreativeModeTab getTab() {
      return this.tab;
   }

   public ResourceKey<CreativeModeTab> getTabKey() {
      return this.tabKey;
   }

   public ItemDisplayParameters getParameters() {
      return this.entries.getContext();
   }

   public FeatureFlagSet getFlags() {
      return this.entries.getEnabledFeatures();
   }

   public boolean hasPermissions() {
      return this.entries.shouldShowOpRestrictedItems();
   }

   public void accept(ItemStack stack, TabVisibility visibility) {
      this.entries.accept(stack, visibility);
   }

   public void insertAfter(ItemStack existingEntry, ItemStack newEntry, TabVisibility visibility) {
      this.entries.addAfter(existingEntry, List.of(newEntry), visibility);
   }

   public void insertBefore(ItemStack existingEntry, ItemStack newEntry, TabVisibility visibility) {
      this.entries.addBefore(existingEntry, List.of(newEntry), visibility);
   }

   public void insertFirst(ItemStack newEntry, TabVisibility visibility) {
      this.entries.prepend(newEntry, visibility);
   }

   public void remove(ItemStack existingEntry, TabVisibility visibility) {
      if (visibility != TabVisibility.SEARCH_TAB_ONLY) {
         this.entries.getDisplayStacks().removeIf(s -> ItemStack.isSameItemSameComponents(s, existingEntry));
      }

      if (visibility != TabVisibility.PARENT_TAB_ONLY) {
         this.entries.getSearchTabStacks().removeIf(s -> ItemStack.isSameItemSameComponents(s, existingEntry));
      }
   }

   /** Do Forge. */
   public void accept(java.util.function.Supplier<? extends net.minecraft.world.level.ItemLike> item, TabVisibility visibility) {
      this.accept(new ItemStack(item.get()), visibility);
   }

   public void accept(java.util.function.Supplier<? extends net.minecraft.world.level.ItemLike> item) {
      this.accept(item, TabVisibility.PARENT_AND_SEARCH_TABS);
   }
}
