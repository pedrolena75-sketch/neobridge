package net.neoforged.neoforge.common.extensions;

public interface IRecipeOutputExtension {
   public abstract void accept(net.minecraft.resources.ResourceLocation p0, net.minecraft.world.item.crafting.Recipe<?> p1, net.minecraft.advancements.AdvancementHolder p2, net.neoforged.neoforge.common.conditions.ICondition... p3);
   public default net.minecraft.data.recipes.RecipeOutput withConditions(net.neoforged.neoforge.common.conditions.ICondition... p0) {
      return (net.minecraft.data.recipes.RecipeOutput)dev.neobridge.runtime.LateLink.stub(net.minecraft.data.recipes.RecipeOutput.class, this, IRecipeOutputExtension.class, "net/neoforged/neoforge/common/extensions/IRecipeOutputExtension", "withConditions");
   }
}
