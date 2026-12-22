package net.neoforged.neoforge.common.crafting;

import net.fabricmc.fabric.api.recipe.v1.ingredient.DefaultCustomIngredients;
import net.minecraft.world.item.crafting.Ingredient;

public final class IntersectionIngredient {
   private IntersectionIngredient() {
   }

   public static Ingredient of(Ingredient... children) {
      return DefaultCustomIngredients.all(children);
   }
}
