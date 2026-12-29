package dev.neobridge.mixin.ext.client;

import org.spongepowered.asm.mixin.injection.ModifyArg;
import net.minecraft.resources.ResourceLocation;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.neobridge.ext.TabOptions;
import java.util.Collection;
import java.util.List;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.multiplayer.SessionSearchTrees;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Separadores de mods com barra de procura (withSearchBar) e cor de titulo propria. */
@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeSearchMixin extends AbstractContainerScreen<CreativeModeInventoryScreen.ItemPickerMenu> {
   @Shadow
   private static CreativeModeTab selectedTab;
   @Shadow
   private EditBox searchBox;
   @Unique
   private Collection<ItemStack> neobridge$indexed;
   @Unique
   private SessionSearchTrees neobridge$index;

   private CreativeSearchMixin() {
      super(null, null, null);
   }

   @Unique
   private static TabOptions neobridge$options() {
      return ((TabOptions.Holder)selectedTab).neobridge$options();
   }

   /** Para o ecra, um separador com barra de procura e do tipo da procura. */
   @ModifyExpressionValue(
      method = {"refreshCurrentTabContents", "charTyped", "keyPressed"},
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/CreativeModeTab;getType()Lnet/minecraft/world/item/CreativeModeTab$Type;")
   )
   private CreativeModeTab.Type neobridge$search(CreativeModeTab.Type type) {
      return neobridge$options().searchBar ? CreativeModeTab.Type.SEARCH : type;
   }

   /** O ultimo dos cinco: os outros decidem o que se mostra, e isso nao muda. */
   @ModifyExpressionValue(
      method = "selectTab",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/CreativeModeTab;getType()Lnet/minecraft/world/item/CreativeModeTab$Type;", ordinal = 4)
   )
   private CreativeModeTab.Type neobridge$showBox(CreativeModeTab.Type type) {
      return this.neobridge$search(type);
   }

   @Inject(method = "selectTab", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen;refreshSearchResults()V"))
   private void neobridge$boxWidth(CreativeModeTab tab, CallbackInfo ci) {
      int right = this.leftPos + 171;
      this.searchBox.setWidth(neobridge$options().searchBarWidth);
      this.searchBox.setX(right - this.searchBox.getWidth());
   }

   /** Procura so nos itens deste separador, incluindo os que nao estao na procura geral. O jogo troca a lista quando a refaz. */
   @ModifyExpressionValue(
      method = "refreshSearchResults",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientPacketListener;searchTrees()Lnet/minecraft/client/multiplayer/SessionSearchTrees;")
   )
   private SessionSearchTrees neobridge$ownIndex(SessionSearchTrees all) {
      if (!neobridge$options().searchBar) {
         return all;
      }

      Collection<ItemStack> items = selectedTab.getDisplayItems();
      if (this.neobridge$indexed != items) {
         this.neobridge$indexed = items;
         this.neobridge$index = new SessionSearchTrees();
         this.neobridge$index.updateCreativeTooltips(this.minecraft.level.registryAccess(), List.copyOf(items));
         this.neobridge$index.updateCreativeTags(List.copyOf(items));
      }

      return this.neobridge$index;
   }

   @ModifyConstant(method = "renderLabels", constant = @Constant(intValue = 4210752))
   private int neobridge$labelColor(int color) {
      return neobridge$options().labelColor;
   }

   @ModifyArg(
      method = "renderBg",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Ljava/util/function/Function;Lnet/minecraft/resources/ResourceLocation;IIII)V"),
      index = 1
   )
   private ResourceLocation neobridge$scroller(ResourceLocation sprite) {
      ResourceLocation own = neobridge$options().scroller;
      return own == null ? sprite : own;
   }

   public int getSlotColor(int index) {
      return neobridge$options().slotColor;
   }
}
