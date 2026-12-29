/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common;

import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;

/**
 * Os separadores do modo criativo, lidos do registo do jogo.
 *
 * <p>shortcut: a ordem e a do registo (o withTabsBefore/withTabsAfter nao conta), trocar se um mod depender dela.
 */
public final class CreativeModeTabRegistry {
   private static final List<ResourceKey<CreativeModeTab>> DEFAULT_KEYS = List.of(
      CreativeModeTabs.HOTBAR, CreativeModeTabs.SEARCH, CreativeModeTabs.OP_BLOCKS, CreativeModeTabs.INVENTORY
   );

   public CreativeModeTabRegistry() {
   }

   /** Todos menos os fixos: barras guardadas, procura, operador e inventario. */
   public static List<CreativeModeTab> getSortedCreativeModeTabs() {
      List<CreativeModeTab> defaults = getDefaultTabs();
      return BuiltInRegistries.CREATIVE_MODE_TAB.stream().filter(tab -> !defaults.contains(tab)).toList();
   }

   public static List<CreativeModeTab> getDefaultTabs() {
      Stream<CreativeModeTab> tabs = DEFAULT_KEYS.stream().map(BuiltInRegistries.CREATIVE_MODE_TAB::getValue);
      return tabs.filter(Objects::nonNull).toList();
   }

   public static CreativeModeTab getTab(ResourceLocation name) {
      return BuiltInRegistries.CREATIVE_MODE_TAB.getValue(name);
   }

   public static ResourceLocation getName(CreativeModeTab tab) {
      return BuiltInRegistries.CREATIVE_MODE_TAB.getKey(tab);
   }

   public static void sortTabs() {
   }
}
