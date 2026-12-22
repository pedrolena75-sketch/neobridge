package dev.neobridge.compat;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab.Builder;

public final class CreativeTabCompat {
   private CreativeTabCompat() {
   }

   public static Builder builder() {
      return FabricItemGroup.builder();
   }

   public static Builder withTabsBefore(Builder builder, ResourceKey<?>[] tabs) {
      return builder;
   }

   public static Builder withTabsAfter(Builder builder, ResourceKey<?>[] tabs) {
      return builder;
   }

   public static Builder withSearchBar(Builder builder) {
      return builder;
   }

   public static Builder withSearchBar(Builder builder, int width) {
      return builder;
   }

   public static Builder withBackgroundLocation(Builder builder, ResourceLocation location) {
      return builder;
   }

   public static Builder withLabelColor(Builder builder, int color) {
      return builder;
   }

   public static Builder withSlotColor(Builder builder, int color) {
      return builder;
   }
}
