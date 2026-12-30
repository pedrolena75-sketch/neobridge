package dev.neobridge.mixin.ext;

import dev.neobridge.compat.VanillaStatics;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** SwordItem(Item.Properties) do NeoForge: as propriedades ficam como o mod as deu. */
@Mixin(ToolMaterial.class)
public abstract class ToolMaterialMixin {
   @Inject(method = "applySwordProperties", at = @At("HEAD"), cancellable = true)
   private void neobridge$ready(Item.Properties properties, float damage, float speed, CallbackInfoReturnable<Item.Properties> cir) {
      if ((Object)this == VanillaStatics.READY_SWORD) {
         cir.setReturnValue(properties);
      }
   }
}
