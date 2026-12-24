package net.neoforged.neoforge.common.extensions;

public interface ICommandSourceStackExtension {
   public default net.minecraft.world.scores.Scoreboard getScoreboard() {
      return (net.minecraft.world.scores.Scoreboard)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.scores.Scoreboard.class, this, ICommandSourceStackExtension.class, "net/neoforged/neoforge/common/extensions/ICommandSourceStackExtension", "getScoreboard");
   }
   public default net.minecraft.advancements.AdvancementHolder getAdvancement(net.minecraft.resources.ResourceLocation p0) {
      return (net.minecraft.advancements.AdvancementHolder)dev.neobridge.runtime.LateLink.stub(net.minecraft.advancements.AdvancementHolder.class, this, ICommandSourceStackExtension.class, "net/neoforged/neoforge/common/extensions/ICommandSourceStackExtension", "getAdvancement");
   }
   public default net.minecraft.world.item.crafting.RecipeManager getRecipeManager() {
      return (net.minecraft.world.item.crafting.RecipeManager)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.item.crafting.RecipeManager.class, this, ICommandSourceStackExtension.class, "net/neoforged/neoforge/common/extensions/ICommandSourceStackExtension", "getRecipeManager");
   }
   public default net.minecraft.world.level.Level getUnsidedLevel() {
      return (net.minecraft.world.level.Level)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.level.Level.class, this, ICommandSourceStackExtension.class, "net/neoforged/neoforge/common/extensions/ICommandSourceStackExtension", "getUnsidedLevel");
   }
}
