package dev.neobridge.compat;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.world.item.CreativeModeTab.Builder;

public final class CreativeTabCompat {
   private CreativeTabCompat() {
   }

   public static Builder builder() {
      return FabricItemGroup.builder();
   }
}
