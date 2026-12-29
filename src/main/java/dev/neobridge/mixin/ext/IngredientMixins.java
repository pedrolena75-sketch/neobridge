package dev.neobridge.mixin.ext;

import net.minecraft.core.HolderSet;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** O Ingredient.getValues do NeoForge. */
public final class IngredientMixins {
   private IngredientMixins() {
   }
   @Mixin(Ingredient.class)
   public abstract static class Values {
      @Shadow
      @Final
      private HolderSet<Item> values;

      public HolderSet<Item> getValues() {
         return this.values;
      }
   }
}
