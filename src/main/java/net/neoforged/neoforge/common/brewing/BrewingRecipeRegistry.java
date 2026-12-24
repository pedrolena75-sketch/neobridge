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
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, BrewingRecipeRegistry.class, "net/neoforged/neoforge/common/brewing/BrewingRecipeRegistry", "toString");
   }
   public final int hashCode() {
      return 0;
   }
   public final boolean equals(java.lang.Object p0) {
      return false;
   }
   public java.util.List<net.neoforged.neoforge.common.brewing.IBrewingRecipe> recipes() {
      return (java.util.List<net.neoforged.neoforge.common.brewing.IBrewingRecipe>)dev.neobridge.runtime.LateLink.stub(java.util.List.class, this, BrewingRecipeRegistry.class, "net/neoforged/neoforge/common/brewing/BrewingRecipeRegistry", "recipes");
   }
}
