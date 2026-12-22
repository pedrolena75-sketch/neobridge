package dev.neobridge.bridge;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.brewing.IBrewingRecipe;

/** Receitas de poções customizadas (IBrewingRecipe), consultadas pelo PotionBrewingMixin. */
public final class BrewingBridge {
   private static final List<IBrewingRecipe> RECIPES = new CopyOnWriteArrayList<>();

   private BrewingBridge() {
   }

   public static void add(IBrewingRecipe recipe) {
      RECIPES.add(recipe);
   }

   public static List<IBrewingRecipe> recipes() {
      return List.copyOf(RECIPES);
   }

   public static boolean isIngredient(ItemStack stack) {
      for (IBrewingRecipe r : RECIPES) {
         if (r.isIngredient(stack)) {
            return true;
         }
      }

      return false;
   }

   public static ItemStack output(ItemStack input, ItemStack ingredient) {
      for (IBrewingRecipe r : RECIPES) {
         ItemStack out = r.getOutput(input, ingredient);
         if (!out.isEmpty()) {
            return out;
         }
      }

      return ItemStack.EMPTY;
   }
}
