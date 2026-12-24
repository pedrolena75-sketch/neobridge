package net.neoforged.neoforge.common.world;

public class BiomeSpecialEffectsBuilder extends net.minecraft.world.level.biome.BiomeSpecialEffects.Builder {
   protected BiomeSpecialEffectsBuilder(int p0, int p1, int p2, int p3) {
   }
   public static net.neoforged.neoforge.common.world.BiomeSpecialEffectsBuilder copyOf(net.minecraft.world.level.biome.BiomeSpecialEffects p0) {
      return (net.neoforged.neoforge.common.world.BiomeSpecialEffectsBuilder)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.world.BiomeSpecialEffectsBuilder.class, null, BiomeSpecialEffectsBuilder.class, "net/neoforged/neoforge/common/world/BiomeSpecialEffectsBuilder", "copyOf");
   }
   public static net.neoforged.neoforge.common.world.BiomeSpecialEffectsBuilder create(int p0, int p1, int p2, int p3) {
      return (net.neoforged.neoforge.common.world.BiomeSpecialEffectsBuilder)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.world.BiomeSpecialEffectsBuilder.class, null, BiomeSpecialEffectsBuilder.class, "net/neoforged/neoforge/common/world/BiomeSpecialEffectsBuilder", "create");
   }
   public int getFogColor() {
      return 0;
   }
   public int waterColor() {
      return 0;
   }
   public int getWaterFogColor() {
      return 0;
   }
   public int getSkyColor() {
      return 0;
   }
   public net.minecraft.world.level.biome.BiomeSpecialEffects.GrassColorModifier getGrassColorModifier() {
      return (net.minecraft.world.level.biome.BiomeSpecialEffects.GrassColorModifier)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.level.biome.BiomeSpecialEffects.GrassColorModifier.class, this, BiomeSpecialEffectsBuilder.class, "net/neoforged/neoforge/common/world/BiomeSpecialEffectsBuilder", "getGrassColorModifier");
   }
   public java.util.Optional<java.lang.Integer> getFoliageColorOverride() {
      return (java.util.Optional<java.lang.Integer>)dev.neobridge.runtime.LateLink.stub(java.util.Optional.class, this, BiomeSpecialEffectsBuilder.class, "net/neoforged/neoforge/common/world/BiomeSpecialEffectsBuilder", "getFoliageColorOverride");
   }
   public java.util.Optional<java.lang.Integer> getGrassColorOverride() {
      return (java.util.Optional<java.lang.Integer>)dev.neobridge.runtime.LateLink.stub(java.util.Optional.class, this, BiomeSpecialEffectsBuilder.class, "net/neoforged/neoforge/common/world/BiomeSpecialEffectsBuilder", "getGrassColorOverride");
   }
   public java.util.Optional<net.minecraft.world.level.biome.AmbientParticleSettings> getAmbientParticle() {
      return (java.util.Optional<net.minecraft.world.level.biome.AmbientParticleSettings>)dev.neobridge.runtime.LateLink.stub(java.util.Optional.class, this, BiomeSpecialEffectsBuilder.class, "net/neoforged/neoforge/common/world/BiomeSpecialEffectsBuilder", "getAmbientParticle");
   }
   public java.util.Optional<net.minecraft.core.Holder<net.minecraft.sounds.SoundEvent>> getAmbientLoopSound() {
      return (java.util.Optional<net.minecraft.core.Holder<net.minecraft.sounds.SoundEvent>>)dev.neobridge.runtime.LateLink.stub(java.util.Optional.class, this, BiomeSpecialEffectsBuilder.class, "net/neoforged/neoforge/common/world/BiomeSpecialEffectsBuilder", "getAmbientLoopSound");
   }
   public java.util.Optional<net.minecraft.world.level.biome.AmbientMoodSettings> getAmbientMoodSound() {
      return (java.util.Optional<net.minecraft.world.level.biome.AmbientMoodSettings>)dev.neobridge.runtime.LateLink.stub(java.util.Optional.class, this, BiomeSpecialEffectsBuilder.class, "net/neoforged/neoforge/common/world/BiomeSpecialEffectsBuilder", "getAmbientMoodSound");
   }
   public java.util.Optional<net.minecraft.world.level.biome.AmbientAdditionsSettings> getAmbientAdditionsSound() {
      return (java.util.Optional<net.minecraft.world.level.biome.AmbientAdditionsSettings>)dev.neobridge.runtime.LateLink.stub(java.util.Optional.class, this, BiomeSpecialEffectsBuilder.class, "net/neoforged/neoforge/common/world/BiomeSpecialEffectsBuilder", "getAmbientAdditionsSound");
   }
   public java.util.Optional<net.minecraft.sounds.Music> getBackgroundMusic() {
      return (java.util.Optional<net.minecraft.sounds.Music>)dev.neobridge.runtime.LateLink.stub(java.util.Optional.class, this, BiomeSpecialEffectsBuilder.class, "net/neoforged/neoforge/common/world/BiomeSpecialEffectsBuilder", "getBackgroundMusic");
   }
}
