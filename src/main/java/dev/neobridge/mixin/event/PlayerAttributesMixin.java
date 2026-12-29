package dev.neobridge.mixin.event;

import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.NeoForgeMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** O voo criativo; os atributos que o NeoForge da a todas as criaturas estao no FluidMixins (createLivingAttributes). */
@Mixin(Player.class)
public abstract class PlayerAttributesMixin {
   @Inject(method = "createAttributes", at = @At("RETURN"))
   private static void neobridge$neoforgeAttributes(CallbackInfoReturnable<AttributeSupplier.Builder> cir) {
      cir.getReturnValue().add(NeoForgeMod.CREATIVE_FLIGHT);
   }
}
