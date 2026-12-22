package net.neoforged.neoforge.client.gui;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.CreativeModeTab;

/** Uma pagina de abas do inventario criativo. No NeoBridge as paginas sao as da Fabric API (FabricCreativeInventoryScreen). */
public class CreativeTabsScreenPage {
   private final List<CreativeModeTab> tabs;
   private final List<CreativeModeTab> topTabs = new ArrayList<>();
   private final List<CreativeModeTab> bottomTabs = new ArrayList<>();

   public CreativeTabsScreenPage(List<CreativeModeTab> tabs) {
      this.tabs = List.copyOf(tabs);
      for (CreativeModeTab tab : this.tabs) {
         (tab.row() == CreativeModeTab.Row.TOP ? this.topTabs : this.bottomTabs).add(tab);
      }
   }

   public List<CreativeModeTab> getVisibleTabs() {
      return this.tabs;
   }

   public boolean isTop(CreativeModeTab tab) {
      return this.topTabs.contains(tab);
   }

   public int getColumn(CreativeModeTab tab) {
      int top = this.topTabs.indexOf(tab);
      return top >= 0 ? top : this.bottomTabs.indexOf(tab);
   }

   public CreativeModeTab getDefaultTab() {
      return this.tabs.isEmpty() ? null : this.tabs.get(0);
   }
}
