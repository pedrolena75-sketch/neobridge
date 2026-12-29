package dev.neobridge.mixin.ext;

import net.minecraft.resources.ResourceLocation;
import dev.neobridge.NeoModManager;
import dev.neobridge.ext.TabOptions;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.fabricmc.fabric.impl.itemgroup.FabricItemGroupImpl;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.neoforge.common.CreativeModeTabRegistry;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public final class CreativeTabMixins {
   private CreativeTabMixins() {
   }

   @Mixin(CreativeModeTab.class)
   public abstract static class Tab implements TabOptions.Holder {
      @Shadow
      @Final
      @Mutable
      private CreativeModeTab.Row row;
      @Shadow
      @Final
      @Mutable
      private int column;
      @Shadow
      @Final
      private CreativeModeTab.Type type;
      @Shadow
      public abstract boolean canScroll();

      @Unique
      private TabOptions neobridge$options = new TabOptions();

      @Override
      public TabOptions neobridge$options() {
         return this.neobridge$options;
      }

      @Override
      public void neobridge$options(TabOptions options) {
         this.neobridge$options = options;
      }

      @Override
      public void neobridge$place(int page, int index) {
         ((FabricItemGroupImpl)this).fabric_setPage(page);
         int perRow = FabricItemGroupImpl.TABS_PER_PAGE / 2;
         this.row = index < perRow ? CreativeModeTab.Row.TOP : CreativeModeTab.Row.BOTTOM;
         this.column = index % perRow;
      }

      public boolean hasSearchBar() {
         return this.type == CreativeModeTab.Type.SEARCH || this.neobridge$options.searchBar;
      }

      public int getSearchBarWidth() {
         return this.neobridge$options.searchBarWidth;
      }

      public int getLabelColor() {
         return this.neobridge$options.labelColor;
      }

      public ResourceLocation getTabsImage() {
         return this.neobridge$options.tabsImage;
      }

      public ResourceLocation getScrollerSprite() {
         if (this.neobridge$options.scroller != null) {
            return this.neobridge$options.scroller;
         }

         return ResourceLocation.withDefaultNamespace(this.canScroll() ? "container/creative_inventory/scroller" : "container/creative_inventory/scroller_disabled");
      }

      public int getSlotColor() {
         return this.neobridge$options.slotColor;
      }
   }

   /** Depois da Fabric (prioridade 1000), que arruma os separadores dos mods por ordem alfabetica do mod. */
   @Mixin(value = CreativeModeTabs.class, priority = 1500)
   public abstract static class Order {
      @Inject(method = "buildAllTabContents", at = @At("TAIL"))
      private static void neobridge$order(CallbackInfo ci) {
         if (NeoModManager.hasMods()) {
            List<CreativeModeTab> tabs = new ArrayList<>(CreativeModeTabRegistry.getSortedCreativeModeTabs());
            tabs.removeIf(tab -> ((FabricItemGroupImpl)tab).fabric_getPage() == 0);
            tabs.sort(Comparator.comparing(tab -> !tab.shouldDisplay()));
            for (int i = 0; i < tabs.size(); i++) {
               ((TabOptions.Holder)tabs.get(i)).neobridge$place(i / FabricItemGroupImpl.TABS_PER_PAGE + 1, i % FabricItemGroupImpl.TABS_PER_PAGE);
            }
         }
      }
   }
}
