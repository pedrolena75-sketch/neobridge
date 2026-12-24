package net.neoforged.neoforge.fluids.crafting;

public final class IntersectionFluidIngredient extends net.neoforged.neoforge.fluids.crafting.FluidIngredient {
   public static final com.mojang.serialization.MapCodec<net.neoforged.neoforge.fluids.crafting.IntersectionFluidIngredient> CODEC = null;
   private java.util.List<net.neoforged.neoforge.fluids.crafting.FluidIngredient> children;
   public IntersectionFluidIngredient(java.util.List<net.neoforged.neoforge.fluids.crafting.FluidIngredient> p0) {
      this.children = p0;
   }
   public static net.neoforged.neoforge.fluids.crafting.FluidIngredient of(net.neoforged.neoforge.fluids.crafting.FluidIngredient... p0) {
      return null;
   }
   public boolean test(net.neoforged.neoforge.fluids.FluidStack p0) {
      return false;
   }
   public java.util.stream.Stream<net.neoforged.neoforge.fluids.FluidStack> generateStacks() {
      return null;
   }
   public boolean isSimple() {
      return false;
   }
   public net.neoforged.neoforge.fluids.crafting.FluidIngredientType<?> getType() {
      return null;
   }
   public java.util.List<net.neoforged.neoforge.fluids.crafting.FluidIngredient> children() {
      return null;
   }
   public int hashCode() {
      return 0;
   }
   public boolean equals(java.lang.Object p0) {
      return false;
   }
}
