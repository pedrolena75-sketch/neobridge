/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common;

import net.neoforged.fml.loading.toposort.TopologicalSort;
import java.util.Comparator;
import dev.neobridge.ext.TabOptions;
import com.google.common.graph.MutableGraph;
import com.google.common.graph.GraphBuilder;
import com.google.common.graph.ElementOrder;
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
 * <p>shortcut: o creative_mode_tab_ordering.json dos resource packs nao se le.
 */
public final class CreativeModeTabRegistry {
   private static final int VANILLA_TABS = 10;
   private static final List<ResourceKey<CreativeModeTab>> DEFAULT_KEYS = List.of(
      CreativeModeTabs.HOTBAR, CreativeModeTabs.SEARCH, CreativeModeTabs.OP_BLOCKS, CreativeModeTabs.INVENTORY
   );

   public CreativeModeTabRegistry() {
   }

   /** Aqui a ordem calcula-se a cada pedido: nao ha nada guardado para refazer (o Universal Mod Core chama-o). */
   public static void recalculateItemCreativeModeTabs() {
   }

   /** Todos menos os fixos: barras guardadas, procura, operador e inventario. */
   public static List<CreativeModeTab> getSortedCreativeModeTabs() {
      List<CreativeModeTab> defaults = getDefaultTabs();
      List<CreativeModeTab> indexed = BuiltInRegistries.CREATIVE_MODE_TAB.stream().filter(tab -> !defaults.contains(tab)).toList();
      MutableGraph<CreativeModeTab> graph = GraphBuilder.directed().nodeOrder(ElementOrder.<CreativeModeTab>insertion()).build();
      indexed.forEach(graph::addNode);
      for (int i = 0; i < indexed.size(); i++) {
         CreativeModeTab tab = indexed.get(i);
         TabOptions options = ((TabOptions.Holder)tab).neobridge$options();
         if (options.before.isEmpty() && options.after.isEmpty()) {
            // sem ordem pedida: os do jogo pela ordem deles, e os dos mods depois do ultimo
            if (i > 0) {
               graph.putEdge(indexed.get(Math.min(i, VANILLA_TABS) - 1), tab);
            }
         } else {
            options.before.stream().map(CreativeModeTabRegistry::getTab).filter(indexed::contains).forEach(other -> graph.putEdge(other, tab));
            options.after.stream().map(CreativeModeTabRegistry::getTab).filter(indexed::contains).forEach(other -> graph.putEdge(tab, other));
         }
      }

      return TopologicalSort.topologicalSort(graph, Comparator.comparing(CreativeModeTabRegistry::getName));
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
