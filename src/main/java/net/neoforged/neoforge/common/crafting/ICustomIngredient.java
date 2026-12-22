package net.neoforged.neoforge.common.crafting;

import dev.neobridge.compat.CustomIngredientBridge;
import java.util.stream.Stream;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

public interface ICustomIngredient {
   boolean test(ItemStack stack);

   Stream<ItemStack> getItems();

   boolean isSimple();

   IngredientType<?> getType();

   /** Vira um Ingredient vanilla apoiado na API CustomIngredient do Fabric. */
   default Ingredient toVanilla() {
      return CustomIngredientBridge.toVanilla(this);
   }
}
