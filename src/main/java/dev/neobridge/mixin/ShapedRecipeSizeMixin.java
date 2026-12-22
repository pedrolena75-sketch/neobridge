package dev.neobridge.mixin;

import dev.neobridge.compat.VanillaStatics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * ShapedRecipePattern.setCraftingSize do NeoForge: o limite de 3x3 na leitura de padroes passa a ser o pedido pelos
 * mods (ex.: Mechanical Crafter do Create, ate 9x9). A grelha de crafting vanilla continua 3x3.
 */
// o limite esta no codec do padrao (lambda em ShapedRecipePattern.Data), unico sitio com a constante 3
@Mixin(targets = "net.minecraft.world.item.crafting.ShapedRecipePattern$Data")
public abstract class ShapedRecipeSizeMixin {
   @ModifyConstant(method = "*", constant = @Constant(intValue = 3), require = 0)
   private static int neobridge$maxSize(int original) {
      return Math.max(original, VanillaStatics.craftingSize());
   }
}
