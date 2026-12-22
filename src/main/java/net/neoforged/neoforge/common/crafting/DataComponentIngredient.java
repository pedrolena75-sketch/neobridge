package net.neoforged.neoforge.common.crafting;

import net.fabricmc.fabric.api.recipe.v1.ingredient.DefaultCustomIngredients;
import net.minecraft.core.component.DataComponentPredicate;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

/** Ingredientes com componentes: o Fabric compara o patch de componentes (equivale ao modo nao estrito). */
public final class DataComponentIngredient {
   private DataComponentIngredient() {
   }

   public static Ingredient of(boolean strict, ItemStack stack) {
      return DefaultCustomIngredients.components(stack);
   }

   public static Ingredient of(boolean strict, DataComponentPredicate predicate, ItemLike... items) {
      Ingredient base = Ingredient.of(items);
      var patch = net.minecraft.core.component.DataComponentPatch.builder();
      for (var typed : predicate.asPatch().entrySet()) {
         typed.getValue().ifPresent(v -> patch.set(rawType(typed.getKey()), v));
      }

      return DefaultCustomIngredients.components(base, patch.build());
   }

   @SafeVarargs
   public static Ingredient of(boolean strict, DataComponentPredicate predicate, net.minecraft.core.Holder<net.minecraft.world.item.Item>... items) {
      return of(strict, predicate, java.util.Arrays.stream(items).map(net.minecraft.core.Holder::value).toArray(ItemLike[]::new));
   }

   @SuppressWarnings({"unchecked", "rawtypes"})
   private static net.minecraft.core.component.DataComponentType<Object> rawType(net.minecraft.core.component.DataComponentType type) {
      return type;
   }
}
