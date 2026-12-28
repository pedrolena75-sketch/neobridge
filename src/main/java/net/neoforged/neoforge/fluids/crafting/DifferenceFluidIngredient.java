package net.neoforged.neoforge.fluids.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Stream;
import net.neoforged.neoforge.fluids.FluidStack;

/** Aceita o que a base aceita, menos o que foi subtraido. */
public final class DifferenceFluidIngredient extends FluidIngredient {
   public static final MapCodec<DifferenceFluidIngredient> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            Codec.lazyInitialized(() -> FluidIngredient.CODEC_NON_EMPTY).fieldOf("base").forGetter(DifferenceFluidIngredient::base),
            Codec.lazyInitialized(() -> FluidIngredient.CODEC_NON_EMPTY).fieldOf("subtracted").forGetter(DifferenceFluidIngredient::subtracted)
         )
         .apply(i, DifferenceFluidIngredient::new)
   );
   public static final FluidIngredientType<DifferenceFluidIngredient> TYPE = new FluidIngredientType<>(CODEC);
   private final FluidIngredient base;
   private final FluidIngredient subtracted;

   public DifferenceFluidIngredient(FluidIngredient base, FluidIngredient subtracted) {
      this.base = base;
      this.subtracted = subtracted;
   }

   public static FluidIngredient of(FluidIngredient base, FluidIngredient subtracted) {
      return new DifferenceFluidIngredient(base, subtracted);
   }

   @Override
   public Stream<FluidStack> generateStacks() {
      return Arrays.stream(this.base.getStacks()).filter(stack -> !this.subtracted.test(stack));
   }

   @Override
   public boolean test(FluidStack stack) {
      return this.base.test(stack) && !this.subtracted.test(stack);
   }

   @Override
   public boolean isSimple() {
      return this.base.isSimple() && this.subtracted.isSimple();
   }

   @Override
   public FluidIngredientType<?> getType() {
      return TYPE;
   }

   public FluidIngredient base() {
      return this.base;
   }

   public FluidIngredient subtracted() {
      return this.subtracted;
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.base, this.subtracted);
   }

   @Override
   public boolean equals(Object obj) {
      return this == obj || obj instanceof DifferenceFluidIngredient other && other.base.equals(this.base) && other.subtracted.equals(this.subtracted);
   }
}
