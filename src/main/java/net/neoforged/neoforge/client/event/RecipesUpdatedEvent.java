package net.neoforged.neoforge.client.event;

import net.minecraft.world.item.crafting.RecipeManager;
import net.neoforged.bus.api.Event;

public class RecipesUpdatedEvent extends Event {
   private final RecipeManager recipeManager;

   public RecipesUpdatedEvent(RecipeManager recipeManager) {
      this.recipeManager = recipeManager;
   }

   public RecipeManager getRecipeManager() {
      return this.recipeManager;
   }
}
