package net.neoforged.neoforge.fluids.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import net.neoforged.neoforge.fluids.FluidStack;

public final class CompoundFluidIngredient extends FluidIngredient {
   public static final MapCodec<CompoundFluidIngredient> CODEC = dev.neobridge.compat.NeoIngredientJson.aliasedField(
         Codec.lazyInitialized(() -> FluidIngredient.CODEC_NON_EMPTY.listOf()), "children", "ingredients"
      )
      .xmap(l -> new CompoundFluidIngredient(List.copyOf(l)), c -> c.children);
   public static final FluidIngredientType<CompoundFluidIngredient> TYPE = new FluidIngredientType<>(CODEC);
   private final List<FluidIngredient> children;

   public CompoundFluidIngredient(List<? extends FluidIngredient> children) {
      if (children.isEmpty()) {
         throw new IllegalArgumentException("Compound fluid ingredient must have at least one child");
      }

      this.children = List.copyOf(children);
   }

   public static FluidIngredient of(FluidIngredient... children) {
      return of(List.of(children));
   }

   public static FluidIngredient of(List<FluidIngredient> children) {
      if (children.isEmpty()) {
         return FluidIngredient.empty();
      }

      return children.size() == 1 ? children.get(0) : new CompoundFluidIngredient(children);
   }

   public static FluidIngredient of(Stream<FluidIngredient> stream) {
      return of(stream.toList());
   }

   public List<FluidIngredient> children() {
      return this.children;
   }

   @Override
   public boolean test(FluidStack stack) {
      return this.children.stream().anyMatch(c -> c.test(stack));
   }

   @Override
   protected Stream<FluidStack> generateStacks() {
      return this.children.stream().flatMap(c -> Arrays.stream(c.getStacks()));
   }

   @Override
   public boolean isSimple() {
      return this.children.stream().allMatch(FluidIngredient::isSimple);
   }

   @Override
   public FluidIngredientType<?> getType() {
      return TYPE;
   }

   @Override
   public int hashCode() {
      return this.children.hashCode();
   }

   @Override
   public boolean equals(Object obj) {
      return this == obj || obj instanceof CompoundFluidIngredient other && other.children.equals(this.children);
   }
}
