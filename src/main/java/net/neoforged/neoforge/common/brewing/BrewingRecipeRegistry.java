package net.neoforged.neoforge.common.brewing;

public final class BrewingRecipeRegistry {
   private java.util.List<net.neoforged.neoforge.common.brewing.IBrewingRecipe> recipes;
   public BrewingRecipeRegistry(java.util.List<net.neoforged.neoforge.common.brewing.IBrewingRecipe> p0) {
      this.recipes = p0;
   }
   public net.minecraft.world.item.ItemStack getOutput(net.minecraft.world.item.ItemStack p0, net.minecraft.world.item.ItemStack p1) {
      return (net.minecraft.world.item.ItemStack)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.item.ItemStack.class, this, BrewingRecipeRegistry.class, "net/neoforged/neoforge/common/brewing/BrewingRecipeRegistry", "getOutput");
   }
   public boolean hasOutput(net.minecraft.world.item.ItemStack p0, net.minecraft.world.item.ItemStack p1) {
      return false;
   }
   public boolean isValidIngredient(net.minecraft.world.item.ItemStack p0) {
      return false;
   }
   public boolean isValidInput(net.minecraft.world.item.ItemStack p0) {
      return false;
   }
   public final java.lang.String toString() {
      return "BrewingRecipeRegistry[recipes=" + this.recipes + "]";
   }
   public final int hashCode() {
      return java.util.Objects.hash(this.recipes);
   }
   public final boolean equals(java.lang.Object p0) {
      return p0 instanceof BrewingRecipeRegistry other && java.util.Objects.equals(this.recipes, other.recipes);
   }
   public java.util.List<net.neoforged.neoforge.common.brewing.IBrewingRecipe> recipes() {
      return this.recipes;
   }
}
