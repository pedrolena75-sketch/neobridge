package net.neoforged.neoforge.common.crafting;

public class CraftingHelper {
   public CraftingHelper() {
   }
   public static com.mojang.serialization.Codec<net.minecraft.world.item.crafting.Ingredient> makeIngredientCodec(boolean p0) {
      return (com.mojang.serialization.Codec<net.minecraft.world.item.crafting.Ingredient>)dev.neobridge.runtime.LateLink.stub(com.mojang.serialization.Codec.class, null, CraftingHelper.class, "net/neoforged/neoforge/common/crafting/CraftingHelper", "makeIngredientCodec");
   }
   public static com.mojang.serialization.MapCodec<net.minecraft.world.item.crafting.Ingredient> makeIngredientMapCodec() {
      return (com.mojang.serialization.MapCodec<net.minecraft.world.item.crafting.Ingredient>)dev.neobridge.runtime.LateLink.stub(com.mojang.serialization.MapCodec.class, null, CraftingHelper.class, "net/neoforged/neoforge/common/crafting/CraftingHelper", "makeIngredientMapCodec");
   }
}
