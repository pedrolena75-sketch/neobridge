package dev.neobridge.mixin.client;

import dev.neobridge.compat.client.ParticleProvidersByKey;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import java.util.Map;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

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
}
