package net.neoforged.neoforge.common;

import dev.neobridge.ext.TabOptions;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;

/**
 * Os separadores do modo criativo, lidos do registo do jogo.
 *
 * <p>A ordem e a do registo, com o withTabsBefore/withTabsAfter de cada um cumprido.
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
      Map<CreativeModeTab, Set<CreativeModeTab>> earlier = new LinkedHashMap<>();
      BuiltInRegistries.CREATIVE_MODE_TAB.stream().filter(tab -> !defaults.contains(tab)).forEach(tab -> earlier.put(tab, new LinkedHashSet<>()));
      for (CreativeModeTab tab : earlier.keySet()) {
         TabOptions options = ((TabOptions.Holder)tab).neobridge$options();
         options.before.stream().map(CreativeModeTabRegistry::getTab).filter(earlier::containsKey).forEach(earlier.get(tab)::add);
         options.after.stream().map(CreativeModeTabRegistry::getTab).filter(earlier::containsKey).forEach(other -> earlier.get(other).add(tab));
      }

      Set<CreativeModeTab> sorted = new LinkedHashSet<>();
      Set<CreativeModeTab> visiting = new HashSet<>();
      earlier.keySet().forEach(tab -> place(tab, earlier, visiting, sorted));
      return List.copyOf(sorted);
   }

   /** Primeiro os que tem de vir antes. Dois que se mandem um ao outro ficam pela ordem do registo. */
   private static void place(CreativeModeTab tab, Map<CreativeModeTab, Set<CreativeModeTab>> earlier, Set<CreativeModeTab> visiting, Set<CreativeModeTab> sorted) {
      if (visiting.add(tab)) {
         earlier.get(tab).forEach(before -> place(before, earlier, visiting, sorted));
         sorted.add(tab);
      }
   }

   public static List<CreativeModeTab> getDefaultTabs() {
      Stream<CreativeModeTab> tabs = DEFAULT_KEYS.stream().map(BuiltInRegistries.CREATIVE_MODE_TAB::get);
      return tabs.filter(Objects::nonNull).toList();
   }

   public static CreativeModeTab getTab(ResourceLocation name) {
      return BuiltInRegistries.CREATIVE_MODE_TAB.get(name);
   }

   public static ResourceLocation getName(CreativeModeTab tab) {
      return BuiltInRegistries.CREATIVE_MODE_TAB.getKey(tab);
   }

   public static void sortTabs() {
   }
}
