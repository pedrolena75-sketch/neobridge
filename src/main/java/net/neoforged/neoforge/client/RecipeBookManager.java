package net.neoforged.neoforge.client;

public final class RecipeBookManager {
   private static final java.util.Map<net.minecraft.client.RecipeBookCategories, java.util.List<net.minecraft.client.RecipeBookCategories>> AGGREGATE_CATEGORIES = null;
   private static final java.util.Map<net.minecraft.world.inventory.RecipeBookType, java.util.List<net.minecraft.client.RecipeBookCategories>> TYPE_CATEGORIES = null;
   private static final java.util.Map<net.minecraft.world.item.crafting.RecipeType<?>, java.util.function.Function<net.minecraft.world.item.crafting.RecipeHolder<?>, net.minecraft.client.RecipeBookCategories>> RECIPE_CATEGORY_LOOKUPS = null;
   private static final java.util.Map<net.minecraft.client.RecipeBookCategories, java.util.List<net.minecraft.client.RecipeBookCategories>> AGGREGATE_CATEGORIES_VIEW = null;
   public RecipeBookManager() {
   }
   public static <T extends net.minecraft.world.item.crafting.Recipe<?>> net.minecraft.client.RecipeBookCategories findCategories(net.minecraft.world.item.crafting.RecipeType<T> p0, net.minecraft.world.item.crafting.RecipeHolder<T> p1) {
      return (net.minecraft.client.RecipeBookCategories)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.RecipeBookCategories.class, null, RecipeBookManager.class, "net/neoforged/neoforge/client/RecipeBookManager", "findCategories");
   }
   public static java.util.Map<net.minecraft.client.RecipeBookCategories, java.util.List<net.minecraft.client.RecipeBookCategories>> getAggregateCategories() {
      return (java.util.Map<net.minecraft.client.RecipeBookCategories, java.util.List<net.minecraft.client.RecipeBookCategories>>)dev.neobridge.runtime.LateLink.stub(java.util.Map.class, null, RecipeBookManager.class, "net/neoforged/neoforge/client/RecipeBookManager", "getAggregateCategories");
   }
   public static java.util.List<net.minecraft.client.RecipeBookCategories> getCustomCategoriesOrEmpty(net.minecraft.world.inventory.RecipeBookType p0) {
      return (java.util.List<net.minecraft.client.RecipeBookCategories>)dev.neobridge.runtime.LateLink.stub(java.util.List.class, null, RecipeBookManager.class, "net/neoforged/neoforge/client/RecipeBookManager", "getCustomCategoriesOrEmpty");
   }
   public static void init() {
   }
}
