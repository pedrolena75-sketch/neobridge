package dev.neobridge.mixin.ext;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.neoforge.common.PercentageAttribute;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Atributos do jogo que o NeoForge troca pelos seus. */
public final class AttributeMixins {
   private AttributeMixins() {
   }
   /** O NeoForge mostra em percentagem a resistencia a empurroes e a velocidade ("+20%" em vez de "+0.2"). */
   @Mixin(Attributes.class)
   public abstract static class Percentages {
      @WrapOperation(method = "<clinit>", at = @At(value = "NEW", target = "(Ljava/lang/String;DDD)Lnet/minecraft/world/entity/ai/attributes/RangedAttribute;"))
      private static RangedAttribute neobridge$percentage(String name, double value, double min, double max, Operation<RangedAttribute> original) {
         return switch (name) {
            case "attribute.name.knockback_resistance" -> new PercentageAttribute(name, value, min, max);
            case "attribute.name.movement_speed" -> new PercentageAttribute(name, value, min, max, 1000.0);
            default -> original.call(name, value, min, max);
         };
      }
   }
}
