package net.neoforged.neoforge.client.event;

public class RegisterRecipeBookCategoriesEvent extends net.neoforged.bus.api.Event implements net.neoforged.fml.event.IModBusEvent {
   private java.util.Map<net.minecraft.client.RecipeBookCategories, com.google.common.collect.ImmutableList<net.minecraft.client.RecipeBookCategories>> aggregateCategories;
   private java.util.Map<net.minecraft.world.inventory.RecipeBookType, com.google.common.collect.ImmutableList<net.minecraft.client.RecipeBookCategories>> typeCategories;
   private java.util.Map<net.minecraft.world.item.crafting.RecipeType<?>, java.util.function.Function<net.minecraft.world.item.crafting.RecipeHolder<?>, net.minecraft.client.RecipeBookCategories>> recipeCategoryLookups;
   public RegisterRecipeBookCategoriesEvent(java.util.Map<net.minecraft.client.RecipeBookCategories, com.google.common.collect.ImmutableList<net.minecraft.client.RecipeBookCategories>> p0, java.util.Map<net.minecraft.world.inventory.RecipeBookType, com.google.common.collect.ImmutableList<net.minecraft.client.RecipeBookCategories>> p1, java.util.Map<net.minecraft.world.item.crafting.RecipeType<?>, java.util.function.Function<net.minecraft.world.item.crafting.RecipeHolder<?>, net.minecraft.client.RecipeBookCategories>> p2) {
      this.aggregateCategories = p0;
      this.typeCategories = p1;
      this.recipeCategoryLookups = p2;
   }
   public void registerAggregateCategory(net.minecraft.client.RecipeBookCategories p0, java.util.List<net.minecraft.client.RecipeBookCategories> p1) {
      this.aggregateCategories.put(p0, com.google.common.collect.ImmutableList.copyOf(p1));
   }
   public void registerBookCategories(net.minecraft.world.inventory.RecipeBookType p0, java.util.List<net.minecraft.client.RecipeBookCategories> p1) {
      this.typeCategories.put(p0, com.google.common.collect.ImmutableList.copyOf(p1));
   }
   public void registerRecipeCategoryFinder(net.minecraft.world.item.crafting.RecipeType<?> p0, java.util.function.Function<net.minecraft.world.item.crafting.RecipeHolder<?>, net.minecraft.client.RecipeBookCategories> p1) {
      this.recipeCategoryLookups.put(p0, p1);
   }
}
