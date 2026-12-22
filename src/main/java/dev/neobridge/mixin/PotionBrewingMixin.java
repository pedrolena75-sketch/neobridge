package dev.neobridge.mixin;

import dev.neobridge.bridge.BrewingBridge;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionBrewing;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Receitas IBrewingRecipe de mods NeoForge somadas as do alambique vanilla. */
@Mixin(PotionBrewing.class)
public abstract class PotionBrewingMixin {
   @Inject(method = "isIngredient", at = @At("RETURN"), cancellable = true)
   private void neobridge$isIngredient(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
      if (!cir.getReturnValueZ() && BrewingBridge.isIngredient(stack)) {
         cir.setReturnValue(true);
      }
   }

   @Inject(method = "hasMix", at = @At("RETURN"), cancellable = true)
   private void neobridge$hasMix(ItemStack input, ItemStack ingredient, CallbackInfoReturnable<Boolean> cir) {
      if (!cir.getReturnValueZ() && !BrewingBridge.output(input, ingredient).isEmpty()) {
         cir.setReturnValue(true);
      }
   }

   @Inject(method = "mix", at = @At("HEAD"), cancellable = true)
   private void neobridge$mix(ItemStack ingredient, ItemStack potion, CallbackInfoReturnable<ItemStack> cir) {
      ItemStack out = BrewingBridge.output(potion, ingredient);
      if (!out.isEmpty()) {
         cir.setReturnValue(out);
      }
   }
}
