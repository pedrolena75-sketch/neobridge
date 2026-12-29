/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.event;

import net.neoforged.neoforge.common.util.InsertableLinkedOpenCustomHashSet;
import org.jetbrains.annotations.ApiStatus;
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

   public it.unimi.dsi.fastutil.objects.ObjectSortedSet<ItemStack> getParentEntries() {
      return copy(this.entries.getDisplayStacks());
   }

   public it.unimi.dsi.fastutil.objects.ObjectSortedSet<ItemStack> getSearchEntries() {
      return copy(this.entries.getSearchTabStacks());
   }

   private static it.unimi.dsi.fastutil.objects.ObjectSortedSet<ItemStack> copy(List<ItemStack> stacks) {
      var set = (it.unimi.dsi.fastutil.objects.ObjectSortedSet<ItemStack>)net.minecraft.world.item.ItemStackLinkedSet.createTypeAndComponentsSet();
      set.addAll(stacks);
      return it.unimi.dsi.fastutil.objects.ObjectSortedSets.unmodifiable(set);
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
}
