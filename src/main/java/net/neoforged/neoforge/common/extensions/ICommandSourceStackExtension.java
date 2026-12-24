package net.neoforged.neoforge.common.extensions;

public interface ICommandSourceStackExtension {
   public default net.minecraft.world.scores.Scoreboard getScoreboard() {
      return null;
   }
   public default net.minecraft.advancements.AdvancementHolder getAdvancement(net.minecraft.resources.ResourceLocation p0) {
      return null;
   }
   public default net.minecraft.world.item.crafting.RecipeManager getRecipeManager() {
      return null;
   }
   public default net.minecraft.world.level.Level getUnsidedLevel() {
      return null;
   }
}
