package net.neoforged.neoforge.fluids.crafting;

import com.mojang.serialization.MapCodec;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;

public class SingleFluidIngredient extends FluidIngredient {
   public static final MapCodec<SingleFluidIngredient> CODEC = BuiltInRegistries.FLUID.holderByNameCodec().fieldOf("fluid")
      .xmap(SingleFluidIngredient::new, SingleFluidIngredient::fluid);
   public static final FluidIngredientType<SingleFluidIngredient> TYPE = new FluidIngredientType<>(CODEC);
   private final Holder<Fluid> fluid;

   public SingleFluidIngredient(Holder<Fluid> fluid) {
      if (fluid.is(BuiltInRegistries.FLUID.getDefaultKey())) {
         throw new IllegalStateException("SingleFluidIngredient nao aceita minecraft:empty");
      }
      this.fluid = fluid;
   }

   @Override
   public boolean test(FluidStack stack) {
      return stack.is(this.fluid);
   }

   @Override
   protected Stream<FluidStack> generateStacks() {
      return Stream.of(new FluidStack(this.fluid, FluidType.BUCKET_VOLUME));
   }

   @Override
   public boolean isSimple() {
      return true;
   }

   @Override
   public FluidIngredientType<?> getType() {
      return TYPE;
   }

   public Holder<Fluid> fluid() {
      return this.fluid;
   }

   @Override
   public int hashCode() {
      return this.fluid.value().hashCode();
   }

   @Override
   public boolean equals(Object obj) {
      return this == obj || obj instanceof SingleFluidIngredient other && other.fluid.value() == this.fluid.value();
   }
}
