package dev.neobridge.mixin.ext;

import net.minecraft.core.HolderSet;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** O Ingredient do NeoForge. */
public final class IngredientMixins {
   private IngredientMixins() {
   }
   @Mixin(Ingredient.class)
   public abstract static class Values {
      @Shadow
      @Final
      private HolderSet<Item> values;

      public HolderSet<Item> getValues() {
         return this.values;
      }
   }

   /**
    * A Fabric API responde "diferentes" a um ingrediente dela sem ter marcado a injecao como cancelavel, e rebenta: uma
    * receita com forma com um ingrediente normal e outro especial fechava o mundo. Prioridade baixa: corre antes dela.
    */
   @Mixin(value = Ingredient.class, priority = 500)
   public abstract static class CustomEquals {
      @Inject(method = "equals", at = @At("HEAD"), cancellable = true)
      private void neobridge$customIsNeverEqual(Object other, CallbackInfoReturnable<Boolean> cir) {
         if (other instanceof Ingredient i && i.getCustomIngredient() != null) {
            cir.setReturnValue((Object)this == other);
         }
      }
   }
}
