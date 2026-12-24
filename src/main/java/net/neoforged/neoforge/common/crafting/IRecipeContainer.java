package net.neoforged.neoforge.common.crafting;

public interface IRecipeContainer {
   public abstract net.minecraft.world.inventory.ResultContainer getCraftResult();
   public abstract net.minecraft.world.inventory.CraftingContainer getCraftMatrix();
}
