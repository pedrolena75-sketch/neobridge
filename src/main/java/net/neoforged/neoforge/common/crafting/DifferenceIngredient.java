package net.neoforged.neoforge.common.crafting;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.neobridge.compat.CustomIngredientBridge;
import java.util.stream.Stream;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/** Serve no primeiro e nao no segundo. */
public record DifferenceIngredient(Ingredient base, Ingredient subtracted) implements ICustomIngredient {
   public static final MapCodec<DifferenceIngredient> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("base").forGetter(DifferenceIngredient::base),
            Ingredient.CODEC_NONEMPTY.fieldOf("subtracted").forGetter(DifferenceIngredient::subtracted)
         )
         .apply(i, DifferenceIngredient::new)
   );
   public static final IngredientType<DifferenceIngredient> TYPE = new IngredientType<>(CODEC);

   public static Ingredient of(Ingredient base, Ingredient subtracted) {
      return new DifferenceIngredient(base, subtracted).toVanilla();
   }

   @Override
   public boolean test(ItemStack stack) {
      return this.base.test(stack) && !this.subtracted.test(stack);
   }

   @Override
   public Stream<ItemStack> getItems() {
      return Stream.of(this.base.getItems()).filter(s -> !this.subtracted.test(s));
   }

   @Override
   public boolean isSimple() {
      return CustomIngredientBridge.isSimple(this.base) && CustomIngredientBridge.isSimple(this.subtracted);
   }

   @Override
   public IngredientType<?> getType() {
      return TYPE;
   }
}
