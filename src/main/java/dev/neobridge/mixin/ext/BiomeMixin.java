package dev.neobridge.mixin.ext;

import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

// Sem BiomeModifiers no NeoBridge: o clima/efeitos "modificados" sao os originais.
@Mixin(Biome.class)
public abstract class BiomeMixin {
   @Shadow
   @Final
   private Biome.ClimateSettings climateSettings;
   @Shadow
   @Final
   private BiomeSpecialEffects specialEffects;

   public Biome.ClimateSettings getModifiedClimateSettings() {
      return this.climateSettings;
   }

   public BiomeSpecialEffects getModifiedSpecialEffects() {
      return this.specialEffects;
   }
}
