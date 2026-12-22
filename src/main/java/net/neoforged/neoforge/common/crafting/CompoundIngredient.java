package net.neoforged.neoforge.common.crafting;

import net.fabricmc.fabric.api.recipe.v1.ingredient.DefaultCustomIngredients;
import net.minecraft.world.item.crafting.Ingredient;

/** Equivalente ao "any" da API de ingredientes do Fabric. */
public final class CompoundIngredient {
   private CompoundIngredient() {
   }

   public static Ingredient of(Ingredient... children) {
      return children.length == 1 ? children[0] : DefaultCustomIngredients.any(children);
   }
}
