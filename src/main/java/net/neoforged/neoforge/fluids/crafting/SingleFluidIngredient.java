package net.neoforged.neoforge.fluids.crafting;

public class SingleFluidIngredient extends net.neoforged.neoforge.fluids.crafting.FluidIngredient {
   public static final com.mojang.serialization.MapCodec<net.neoforged.neoforge.fluids.crafting.SingleFluidIngredient> CODEC = null;
   private net.minecraft.core.Holder<net.minecraft.world.level.material.Fluid> fluid;
   public SingleFluidIngredient(net.minecraft.core.Holder<net.minecraft.world.level.material.Fluid> p0) {
      this.fluid = p0;
   }
   public boolean test(net.neoforged.neoforge.fluids.FluidStack p0) {
      return false;
   }
   protected java.util.stream.Stream<net.neoforged.neoforge.fluids.FluidStack> generateStacks() {
      return null;
   }
   public boolean isSimple() {
      return false;
   }
   public net.neoforged.neoforge.fluids.crafting.FluidIngredientType<?> getType() {
      return null;
   }
   public int hashCode() {
      return 0;
   }
   public boolean equals(java.lang.Object p0) {
      return false;
   }
   public net.minecraft.core.Holder<net.minecraft.world.level.material.Fluid> fluid() {
      return null;
   }
}
