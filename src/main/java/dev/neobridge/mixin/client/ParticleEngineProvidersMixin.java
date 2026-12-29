package dev.neobridge.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.neobridge.compat.client.ParticleProvidersByKey;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import java.util.Map;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Prioridade baixa: tem de ser aplicado antes dos mixins dos mods, porque o @Accessor("providers") deles passa a
 * {@code @Invoker("neobridge$providersByKey")} (ver MixinTargets).
 */
@Mixin(value = ParticleEngine.class, priority = 100)
public abstract class ParticleEngineProvidersMixin implements ParticleProvidersByKey {
   @Shadow
   @Final
   private Int2ObjectMap<ParticleProvider<?>> providers;
   @Unique
   private Map<ResourceLocation, ParticleProvider<?>> neobridge$byKey;

   @Override
   public Map<ResourceLocation, ParticleProvider<?>> neobridge$providersByKey() {
      if (this.neobridge$byKey == null) {
         this.neobridge$byKey = new ParticleProvidersByKey.View(this.providers);
      }

      return this.neobridge$byKey;
   }

   /** O nome por que o NeoForge procura o provider no makeParticle; os mods que o trocam injetam aqui (ver MixinTargets). */
   @Unique
   private ResourceLocation neobridge$particleKey(ParticleOptions options) {
      return BuiltInRegistries.PARTICLE_TYPE.getKey(options.getType());
   }

   @ModifyExpressionValue(method = "makeParticle", at = @At(value = "INVOKE", target = "Lit/unimi/dsi/fastutil/ints/Int2ObjectMap;get(I)Ljava/lang/Object;", remap = false))
   private Object neobridge$unregistered(Object provider, @Local(argsOnly = true) ParticleOptions options) {
      return provider != null || this.neobridge$byKey == null ? provider : this.neobridge$byKey.get(this.neobridge$particleKey(options));
   }
}
