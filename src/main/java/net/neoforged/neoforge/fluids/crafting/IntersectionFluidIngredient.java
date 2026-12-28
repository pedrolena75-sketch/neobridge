package net.neoforged.neoforge.fluids.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import net.neoforged.neoforge.fluids.FluidStack;

/** Aceita so o que todos os filhos aceitam. */
public final class IntersectionFluidIngredient extends FluidIngredient {
   public static final MapCodec<IntersectionFluidIngredient> CODEC = Codec.lazyInitialized(() -> FluidIngredient.CODEC_NON_EMPTY.listOf(1, Integer.MAX_VALUE))
      .fieldOf("children")
      .xmap(IntersectionFluidIngredient::new, IntersectionFluidIngredient::children);
   public static final FluidIngredientType<IntersectionFluidIngredient> TYPE = new FluidIngredientType<>(CODEC);
   private final List<FluidIngredient> children;

   public IntersectionFluidIngredient(List<FluidIngredient> children) {
      if (children.isEmpty()) {
         throw new IllegalArgumentException("Uma intersecao precisa de pelo menos um filho");
      }
      this.children = children;
   }

   public static FluidIngredient of(FluidIngredient... children) {
      if (children.length == 0) {
         throw new IllegalArgumentException("Uma intersecao precisa de pelo menos um filho");
      }
      return children.length == 1 ? children[0] : new IntersectionFluidIngredient(List.of(children));
   }

   @Override
   public boolean test(FluidStack stack) {
      return this.children.stream().allMatch(child -> child.test(stack));
   }

   @Override
   public Stream<FluidStack> generateStacks() {
      List<FluidStack> stacks = new java.util.ArrayList<>();
      for (FluidIngredient child : this.children) {
         for (FluidStack stack : child.getStacks()) {
            if (this.test(stack) && stacks.stream().noneMatch(other -> FluidStack.isSameFluidSameComponents(stack, other))) {
               stacks.add(stack);
            }
         }
      }
      return stacks.stream();
   }

   @Override
   public boolean isSimple() {
      return this.children.stream().allMatch(FluidIngredient::isSimple);
   }

   @Override
   public FluidIngredientType<?> getType() {
      return TYPE;
   }

   public List<FluidIngredient> children() {
      return this.children;
   }

   @Override
   public int hashCode() {
      return this.children.hashCode();
   }

   @Override
   public boolean equals(Object obj) {
      return this == obj || obj instanceof IntersectionFluidIngredient other && other.children.equals(this.children);
   }
}
