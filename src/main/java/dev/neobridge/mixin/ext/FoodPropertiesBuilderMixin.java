package dev.neobridge.mixin.ext;

import java.util.function.Supplier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(FoodProperties.Builder.class)
public abstract class FoodPropertiesBuilderMixin {
   public FoodProperties.Builder effect(Supplier<MobEffectInstance> effectIn, float probability) {
      return ((FoodProperties.Builder)(Object)this).effect(effectIn.get(), probability);
   }
}
