package net.neoforged.neoforge.common.crafting;

import com.mojang.serialization.MapCodec;
import dev.neobridge.compat.CustomIngredientBridge;
import dev.neobridge.compat.NeoIngredientJson;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/** Serve qualquer um dos ingredientes. */
public record CompoundIngredient(List<Ingredient> children) implements ICustomIngredient {
   public static final MapCodec<CompoundIngredient> CODEC = NeoIngredientJson.aliasedField(Ingredient.CODEC_NONEMPTY.listOf(), "children", "ingredients")
      .xmap(CompoundIngredient::new, CompoundIngredient::children);
   public static final IngredientType<CompoundIngredient> TYPE = new IngredientType<>(CODEC);

   public static Ingredient of(Ingredient... children) {
      return switch (children.length) {
         case 0 -> Ingredient.EMPTY;
         case 1 -> children[0];
         default -> new CompoundIngredient(List.of(children)).toVanilla();
      };
   }

   @Override
   public boolean test(ItemStack stack) {
      return this.children.stream().anyMatch(c -> c.test(stack));
   }

   @Override
   public Stream<ItemStack> getItems() {
      return this.children.stream().flatMap(c -> Stream.of(c.getItems()));
   }

   @Override
   public boolean isSimple() {
      return this.children.stream().allMatch(CustomIngredientBridge::isSimple);
   }

   @Override
   public IngredientType<?> getType() {
      return TYPE;
   }
}
