package dev.neobridge.mixin.ext;

import org.spongepowered.asm.mixin.Shadow;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Items;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.Holder;
import java.util.stream.Stream;
import java.util.List;
import java.util.Collection;
import dev.neobridge.ext.TabOptions;
import java.util.function.Function;
import net.minecraft.world.item.CreativeModeTab;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// CreativeModeTab.Builder.withTabFactory do NeoForge: abas com classe propria (o construtor super(builder) e
// traduzido pelo JarPatcher para o construtor vanilla)
@Mixin(CreativeModeTab.Builder.class)
public abstract class CreativeTabBuilderMixin {
   @Shadow
   private ResourceLocation backgroundTexture;
   @Unique
   private final TabOptions neobridge$options = new TabOptions();
   @Unique
   private Function<CreativeModeTab.Builder, CreativeModeTab> neobridge$tabFactory;

   public CreativeModeTab.Builder withTabFactory(Function<CreativeModeTab.Builder, CreativeModeTab> tabFactory) {
      this.neobridge$tabFactory = tabFactory;
      return (CreativeModeTab.Builder)(Object)this;
   }

   public CreativeModeTab.Builder withSearchBar() {
      this.neobridge$options.searchBar = true;
      if (this.backgroundTexture.equals(ResourceLocation.withDefaultNamespace("textures/gui/container/creative_inventory/tab_items.png"))) {
         this.backgroundTexture = ResourceLocation.withDefaultNamespace("textures/gui/container/creative_inventory/tab_item_search.png");
      }

      return (CreativeModeTab.Builder)(Object)this;
   }

   public CreativeModeTab.Builder withSearchBar(int width) {
      this.neobridge$options.searchBarWidth = width;
      return this.withSearchBar();
   }

   public CreativeModeTab.Builder withBackgroundLocation(ResourceLocation location) {
      this.backgroundTexture = location;
      return (CreativeModeTab.Builder)(Object)this;
   }

   // shortcut: a barra e a imagem do separador ficam as do jogo; desenhar as do mod quando algum as pedir
   public CreativeModeTab.Builder withScrollBarSpriteLocation(ResourceLocation location) {
      return (CreativeModeTab.Builder)(Object)this;
   }

   public CreativeModeTab.Builder withTabsImage(ResourceLocation location) {
      return (CreativeModeTab.Builder)(Object)this;
   }

   public CreativeModeTab.Builder withLabelColor(int color) {
      this.neobridge$options.labelColor = color;
      return (CreativeModeTab.Builder)(Object)this;
   }

   public CreativeModeTab.Builder withSlotColor(int color) {
      this.neobridge$options.slotColor = color;
      return (CreativeModeTab.Builder)(Object)this;
   }

   public CreativeModeTab.Builder withTabsBefore(ResourceLocation... tabs) {
      this.neobridge$options.before.addAll(List.of(tabs));
      return (CreativeModeTab.Builder)(Object)this;
   }

   public CreativeModeTab.Builder withTabsAfter(ResourceLocation... tabs) {
      this.neobridge$options.after.addAll(List.of(tabs));
      return (CreativeModeTab.Builder)(Object)this;
   }

   public CreativeModeTab.Builder withTabsBefore(ResourceKey<?>... tabs) {
      return this.withTabsBefore(Stream.of(tabs).map(ResourceKey::location).toArray(ResourceLocation[]::new));
   }

   public CreativeModeTab.Builder withTabsAfter(ResourceKey<?>... tabs) {
      return this.withTabsAfter(Stream.of(tabs).map(ResourceKey::location).toArray(ResourceLocation[]::new));
   }

   public CreativeModeTab.Builder displayItems(Collection<? extends Holder<? extends ItemLike>> items) {
      return ((CreativeModeTab.Builder)(Object)this).displayItems((parameters, output) -> items.stream()
         .map(holder -> holder.value().asItem())
         .filter(item -> item != Items.AIR && item.isEnabled(parameters.enabledFeatures()))
         .forEach(output::accept));
   }

   @Inject(method = "build", at = @At("RETURN"))
   private void neobridge$keepOptions(CallbackInfoReturnable<CreativeModeTab> cir) {
      ((TabOptions.Holder)cir.getReturnValue()).neobridge$options(this.neobridge$options);
   }

   @Inject(method = "build", at = @At("HEAD"), cancellable = true)
   private void neobridge$useTabFactory(CallbackInfoReturnable<CreativeModeTab> cir) {
      Function<CreativeModeTab.Builder, CreativeModeTab> factory = this.neobridge$tabFactory;
      if (factory != null) {
         this.neobridge$tabFactory = null;
         CreativeModeTab tab = factory.apply((CreativeModeTab.Builder)(Object)this);
         ((TabOptions.Holder)tab).neobridge$options(this.neobridge$options);
         cir.setReturnValue(tab);
      }
   }
}
