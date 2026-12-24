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
      return (java.util.stream.Stream<net.neoforged.neoforge.fluids.FluidStack>)dev.neobridge.runtime.LateLink.stub(java.util.stream.Stream.class, this, DifferenceFluidIngredient.class, "net/neoforged/neoforge/fluids/crafting/DifferenceFluidIngredient", "generateStacks");
   }
   public boolean test(net.neoforged.neoforge.fluids.FluidStack p0) {
      return false;
   }
   public boolean isSimple() {
      return false;
   }
   public net.neoforged.neoforge.fluids.crafting.FluidIngredientType<?> getType() {
      return (net.neoforged.neoforge.fluids.crafting.FluidIngredientType<?>)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.fluids.crafting.FluidIngredientType.class, this, DifferenceFluidIngredient.class, "net/neoforged/neoforge/fluids/crafting/DifferenceFluidIngredient", "getType");
   }
   public static net.neoforged.neoforge.fluids.crafting.FluidIngredient of(net.neoforged.neoforge.fluids.crafting.FluidIngredient p0, net.neoforged.neoforge.fluids.crafting.FluidIngredient p1) {
      return (net.neoforged.neoforge.fluids.crafting.FluidIngredient)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.fluids.crafting.FluidIngredient.class, null, DifferenceFluidIngredient.class, "net/neoforged/neoforge/fluids/crafting/DifferenceFluidIngredient", "of");
   }
   public net.neoforged.neoforge.fluids.crafting.FluidIngredient base() {
      return (net.neoforged.neoforge.fluids.crafting.FluidIngredient)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.fluids.crafting.FluidIngredient.class, this, DifferenceFluidIngredient.class, "net/neoforged/neoforge/fluids/crafting/DifferenceFluidIngredient", "base");
   }
   public net.neoforged.neoforge.fluids.crafting.FluidIngredient subtracted() {
      return (net.neoforged.neoforge.fluids.crafting.FluidIngredient)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.fluids.crafting.FluidIngredient.class, this, DifferenceFluidIngredient.class, "net/neoforged/neoforge/fluids/crafting/DifferenceFluidIngredient", "subtracted");
   }
   public int hashCode() {
      return 0;
   }
   public boolean equals(java.lang.Object p0) {
      return false;
   }
   
   // Gerado para o 1.21.4: o DifferenceFluidIngredient so declarava a forma publica e este
   // metodo abstrato do supertipo ficou por implementar.
   protected java.util.stream.Stream<net.minecraft.core.Holder<net.minecraft.world.level.material.Fluid>> generateFluids() {
      return java.util.stream.Stream.empty();
   }
}
