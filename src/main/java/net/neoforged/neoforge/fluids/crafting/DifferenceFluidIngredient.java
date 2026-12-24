package net.neoforged.neoforge.fluids.crafting;

public final class DifferenceFluidIngredient extends net.neoforged.neoforge.fluids.crafting.FluidIngredient {
   public static final com.mojang.serialization.MapCodec<net.neoforged.neoforge.fluids.crafting.DifferenceFluidIngredient> CODEC = null;
   private net.neoforged.neoforge.fluids.crafting.FluidIngredient base;
   private net.neoforged.neoforge.fluids.crafting.FluidIngredient subtracted;
   public DifferenceFluidIngredient(net.neoforged.neoforge.fluids.crafting.FluidIngredient p0, net.neoforged.neoforge.fluids.crafting.FluidIngredient p1) {
      this.base = p0;
      this.subtracted = p1;
   }
   public java.util.stream.Stream<net.neoforged.neoforge.fluids.FluidStack> generateStacks() {
      return null;
   }
   public boolean test(net.neoforged.neoforge.fluids.FluidStack p0) {
      return false;
   }
   public boolean isSimple() {
      return false;
   }
   public net.neoforged.neoforge.fluids.crafting.FluidIngredientType<?> getType() {
      return null;
   }
   public static net.neoforged.neoforge.fluids.crafting.FluidIngredient of(net.neoforged.neoforge.fluids.crafting.FluidIngredient p0, net.neoforged.neoforge.fluids.crafting.FluidIngredient p1) {
      return null;
   }
   public net.neoforged.neoforge.fluids.crafting.FluidIngredient base() {
      return null;
   }
   public net.neoforged.neoforge.fluids.crafting.FluidIngredient subtracted() {
      return null;
   }
   public int hashCode() {
      return 0;
   }
   public boolean equals(java.lang.Object p0) {
      return false;
   }
}
