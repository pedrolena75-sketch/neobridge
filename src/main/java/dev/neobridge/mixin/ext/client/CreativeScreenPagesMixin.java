package dev.neobridge.mixin.ext.client;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.itemgroup.v1.FabricCreativeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.neoforged.neoforge.client.gui.CreativeTabsScreenPage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Paginas do inventario criativo do NeoForge (getCurrentPage/setCurrentPage e o campo "pages", lido por
 * {@code @Accessor} em mods como o Controlify) em cima da paginacao da Fabric API, que e a que o ecra mostra.
 */
@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeScreenPagesMixin {
   private final List<CreativeTabsScreenPage> pages = new ArrayList<>();

   private FabricCreativeInventoryScreen neobridge$fabric() {
      return (FabricCreativeInventoryScreen)(Object)this;
   }

   private List<CreativeTabsScreenPage> neobridge$pages() {
      FabricCreativeInventoryScreen fabric = this.neobridge$fabric();
      if (this.pages.size() != fabric.getPageCount()) {
         this.pages.clear();
         for (int i = 0; i < fabric.getPageCount(); i++) {
            this.pages.add(new CreativeTabsScreenPage(fabric.getItemGroupsOnPage(i)));
         }
      }

      return this.pages;
   }

   @Inject(method = "init", at = @At("TAIL"))
   private void neobridge$buildPages(CallbackInfo ci) {
      this.pages.clear();
      this.neobridge$pages();
   }

   public CreativeTabsScreenPage getCurrentPage() {
      List<CreativeTabsScreenPage> all = this.neobridge$pages();
      int index = this.neobridge$fabric().getCurrentPage();
      return index >= 0 && index < all.size() ? all.get(index) : (all.isEmpty() ? null : all.get(0));
   }

   public void setCurrentPage(CreativeTabsScreenPage page) {
      int index = this.neobridge$pages().indexOf(page);
      if (index >= 0) {
         this.neobridge$fabric().switchToPage(index);
      }
   }
}
