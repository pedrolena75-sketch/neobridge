package net.neoforged.neoforge.common.crafting;

public class CraftingHelper {
   public CraftingHelper() {
   }
   public static com.mojang.serialization.Codec<net.minecraft.world.item.crafting.Ingredient> makeIngredientCodec(boolean p0) {
      return p0 ? net.minecraft.world.item.crafting.Ingredient.CODEC : net.minecraft.world.item.crafting.Ingredient.CODEC_NONEMPTY;
   }
   public static com.mojang.serialization.MapCodec<net.minecraft.world.item.crafting.Ingredient> makeIngredientMapCodec() {
      return com.mojang.serialization.MapCodec.assumeMapUnsafe(net.minecraft.world.item.crafting.Ingredient.CODEC_NONEMPTY);
   }
}
