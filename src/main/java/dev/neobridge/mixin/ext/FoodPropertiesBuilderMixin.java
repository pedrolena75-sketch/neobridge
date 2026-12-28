package dev.neobridge.mixin.ext;

import java.util.function.Supplier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(FoodProperties.Builder.class)
public abstract class FoodPropertiesBuilderMixin {
   public FoodProperties.Builder effect(Supplier<MobEffectInstance> effectIn, float probability) {
      // No 1.21.4 os efeitos da comida sairam do Builder e passaram a ser o componente CONSUMABLE.
      // Fica o nome na API, para as cadeias dos mods nao rebentarem; o efeito nao chega a ser aplicado.
      return (FoodProperties.Builder)(Object)this;
   }
}
