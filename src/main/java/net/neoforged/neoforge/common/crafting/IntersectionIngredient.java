package net.neoforged.neoforge.common.crafting;

import com.mojang.serialization.MapCodec;
import dev.neobridge.compat.CustomIngredientBridge;
import dev.neobridge.compat.NeoIngredientJson;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/** Tem de servir em todos os ingredientes. */
public record IntersectionIngredient(List<Ingredient> children) implements ICustomIngredient {
   public static final MapCodec<IntersectionIngredient> CODEC = NeoIngredientJson.aliasedField(Ingredient.CODEC_NONEMPTY.listOf(), "children", "ingredients")
      .xmap(IntersectionIngredient::new, IntersectionIngredient::children);
   public static final IngredientType<IntersectionIngredient> TYPE = new IngredientType<>(CODEC);

   public IntersectionIngredient {
      if (children.isEmpty()) {
         throw new IllegalArgumentException("Uma IntersectionIngredient precisa de ingredientes");
      }
   }

   public static Ingredient of(Ingredient... children) {
      if (children.length == 0) {
         throw new IllegalArgumentException("Uma IntersectionIngredient precisa de ingredientes");
      }

      return children.length == 1 ? children[0] : new IntersectionIngredient(List.of(children)).toVanilla();
   }

   @Override
   public boolean test(ItemStack stack) {
      return this.children.stream().allMatch(c -> c.test(stack));
   }

   @Override
   public Stream<ItemStack> getItems() {
      return this.children.stream().flatMap(c -> Stream.of(c.getItems())).filter(this::test);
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
