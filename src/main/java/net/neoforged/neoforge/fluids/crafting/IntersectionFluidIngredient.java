package net.neoforged.neoforge.fluids.crafting;

public final class IntersectionFluidIngredient extends net.neoforged.neoforge.fluids.crafting.FluidIngredient {
   public static final com.mojang.serialization.MapCodec<net.neoforged.neoforge.fluids.crafting.IntersectionFluidIngredient> CODEC = null;
   private java.util.List<net.neoforged.neoforge.fluids.crafting.FluidIngredient> children;
   public IntersectionFluidIngredient(java.util.List<net.neoforged.neoforge.fluids.crafting.FluidIngredient> p0) {
      this.children = p0;
   }
   public static net.neoforged.neoforge.fluids.crafting.FluidIngredient of(net.neoforged.neoforge.fluids.crafting.FluidIngredient... p0) {
      return (net.neoforged.neoforge.fluids.crafting.FluidIngredient)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.fluids.crafting.FluidIngredient.class, null, IntersectionFluidIngredient.class, "net/neoforged/neoforge/fluids/crafting/IntersectionFluidIngredient", "of");
   }
   public boolean test(net.neoforged.neoforge.fluids.FluidStack p0) {
      return false;
   }
   public java.util.stream.Stream<net.neoforged.neoforge.fluids.FluidStack> generateStacks() {
      return (java.util.stream.Stream<net.neoforged.neoforge.fluids.FluidStack>)dev.neobridge.runtime.LateLink.stub(java.util.stream.Stream.class, this, IntersectionFluidIngredient.class, "net/neoforged/neoforge/fluids/crafting/IntersectionFluidIngredient", "generateStacks");
   }
   public boolean isSimple() {
      return false;
   }
   public net.neoforged.neoforge.fluids.crafting.FluidIngredientType<?> getType() {
      return (net.neoforged.neoforge.fluids.crafting.FluidIngredientType<?>)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.fluids.crafting.FluidIngredientType.class, this, IntersectionFluidIngredient.class, "net/neoforged/neoforge/fluids/crafting/IntersectionFluidIngredient", "getType");
   }
   public java.util.List<net.neoforged.neoforge.fluids.crafting.FluidIngredient> children() {
      return (java.util.List<net.neoforged.neoforge.fluids.crafting.FluidIngredient>)dev.neobridge.runtime.LateLink.stub(java.util.List.class, this, IntersectionFluidIngredient.class, "net/neoforged/neoforge/fluids/crafting/IntersectionFluidIngredient", "children");
   }
   public int hashCode() {
      return 0;
   }
   public boolean equals(java.lang.Object p0) {
      return false;
   }
   
   // Gerado para o 1.21.4: o IntersectionFluidIngredient so declarava a forma publica e este
   // metodo abstrato do supertipo ficou por implementar.
   protected java.util.stream.Stream<net.minecraft.core.Holder<net.minecraft.world.level.material.Fluid>> generateFluids() {
      return java.util.stream.Stream.empty();
   }
}
