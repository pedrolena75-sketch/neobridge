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

   /** Do Forge: a aba vista como um mapa ordenado. Le e escreve na propria aba. */
   public net.neoforged.neoforge.common.util.MutableHashedLinkedMap<ItemStack, TabVisibility> getEntries() {
      BuildCreativeModeTabContentsEvent event = this;
      return new net.neoforged.neoforge.common.util.MutableHashedLinkedMap<>() {
         @Override
         public TabVisibility get(ItemStack key) {
            boolean parent = has(event.entries.getDisplayStacks(), key);
            boolean search = has(event.entries.getSearchTabStacks(), key);
            return parent ? search ? TabVisibility.PARENT_AND_SEARCH_TABS : TabVisibility.PARENT_TAB_ONLY : search ? TabVisibility.SEARCH_TAB_ONLY : null;
         }

         private static boolean has(List<ItemStack> stacks, ItemStack key) {
            return stacks.stream().anyMatch(s -> ItemStack.isSameItemSameComponents(s, key));
         }

         @Override
         public boolean contains(ItemStack key) {
            return this.get(key) != null;
         }

         @Override
         public boolean isEmpty() {
            return event.entries.getDisplayStacks().isEmpty() && event.entries.getSearchTabStacks().isEmpty();
         }

         @Override
         public TabVisibility remove(ItemStack key) {
            TabVisibility old = this.get(key);
            event.remove(key, TabVisibility.PARENT_AND_SEARCH_TABS);
            return old;
         }

         @Override
         public TabVisibility put(ItemStack key, TabVisibility value) {
            TabVisibility old = this.get(key);
            if (old == null) {
               event.accept(key, value);
            }

            return old;
         }

         @Override
         public TabVisibility putFirst(ItemStack key, TabVisibility value) {
            TabVisibility old = this.remove(key);
            event.insertFirst(key, value);
            return old;
         }

         @Override
         public TabVisibility putAfter(ItemStack after, ItemStack key, TabVisibility value) {
            TabVisibility old = this.remove(key);
            event.insertAfter(after, key, value);
            return old;
         }

         @Override
         public TabVisibility putBefore(ItemStack before, ItemStack key, TabVisibility value) {
            TabVisibility old = this.remove(key);
            event.insertBefore(before, key, value);
            return old;
         }

         @Override
         public java.util.Iterator<java.util.Map.Entry<ItemStack, TabVisibility>> iterator() {
            java.util.Map<ItemStack, TabVisibility> all = new java.util.LinkedHashMap<>();
            event.entries.getDisplayStacks().forEach(s -> all.put(s, this.get(s)));
            event.entries.getSearchTabStacks().stream().filter(s -> !has(event.entries.getDisplayStacks(), s)).forEach(s -> all.put(s, TabVisibility.SEARCH_TAB_ONLY));
            return all.entrySet().iterator();
         }
      };
   }

   /** Do Forge. */
   public void accept(java.util.function.Supplier<? extends net.minecraft.world.level.ItemLike> item, TabVisibility visibility) {
      this.accept(new ItemStack(item.get()), visibility);
   }

   public void accept(java.util.function.Supplier<? extends net.minecraft.world.level.ItemLike> item) {
      this.accept(item, TabVisibility.PARENT_AND_SEARCH_TABS);
   }
}
