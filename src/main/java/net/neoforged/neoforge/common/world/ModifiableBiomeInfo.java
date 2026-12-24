package net.neoforged.neoforge.common.world;

public class ModifiableBiomeInfo {
   private static final org.slf4j.Logger LOGGER = null;
   private net.neoforged.neoforge.common.world.ModifiableBiomeInfo.BiomeInfo originalBiomeInfo;
   private net.neoforged.neoforge.common.world.ModifiableBiomeInfo.BiomeInfo modifiedBiomeInfo;
   public ModifiableBiomeInfo(net.neoforged.neoforge.common.world.ModifiableBiomeInfo.BiomeInfo p0) {
      this.originalBiomeInfo = p0;
   }
   public net.neoforged.neoforge.common.world.ModifiableBiomeInfo.BiomeInfo get() {
      return (net.neoforged.neoforge.common.world.ModifiableBiomeInfo.BiomeInfo)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.world.ModifiableBiomeInfo.BiomeInfo.class, this, ModifiableBiomeInfo.class, "net/neoforged/neoforge/common/world/ModifiableBiomeInfo", "get");
   }
   public net.neoforged.neoforge.common.world.ModifiableBiomeInfo.BiomeInfo getOriginalBiomeInfo() {
      return this.originalBiomeInfo;
   }
   public net.neoforged.neoforge.common.world.ModifiableBiomeInfo.BiomeInfo getModifiedBiomeInfo() {
      return this.modifiedBiomeInfo;
   }
   public boolean applyBiomeModifiers(net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> p0, java.util.List<net.neoforged.neoforge.common.world.BiomeModifier> p1, net.minecraft.core.RegistryAccess p2) {
      return false;
   }

   public final static class BiomeInfo {
      private net.minecraft.world.level.biome.Biome.ClimateSettings climateSettings;
      private net.minecraft.world.level.biome.BiomeSpecialEffects effects;
      private net.minecraft.world.level.biome.BiomeGenerationSettings generationSettings;
      private net.minecraft.world.level.biome.MobSpawnSettings mobSpawnSettings;
      public BiomeInfo(net.minecraft.world.level.biome.Biome.ClimateSettings p0, net.minecraft.world.level.biome.BiomeSpecialEffects p1, net.minecraft.world.level.biome.BiomeGenerationSettings p2, net.minecraft.world.level.biome.MobSpawnSettings p3) {
         this.climateSettings = p0;
         this.effects = p1;
         this.generationSettings = p2;
         this.mobSpawnSettings = p3;
      }
      public final java.lang.String toString() {
         return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, ModifiableBiomeInfo.BiomeInfo.class, "net/neoforged/neoforge/common/world/ModifiableBiomeInfo$BiomeInfo", "toString");
      }
      public final int hashCode() {
         return 0;
      }
      public final boolean equals(java.lang.Object p0) {
         return false;
      }
      public net.minecraft.world.level.biome.Biome.ClimateSettings climateSettings() {
         return (net.minecraft.world.level.biome.Biome.ClimateSettings)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.level.biome.Biome.ClimateSettings.class, this, ModifiableBiomeInfo.BiomeInfo.class, "net/neoforged/neoforge/common/world/ModifiableBiomeInfo$BiomeInfo", "climateSettings");
      }
      public net.minecraft.world.level.biome.BiomeSpecialEffects effects() {
         return (net.minecraft.world.level.biome.BiomeSpecialEffects)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.level.biome.BiomeSpecialEffects.class, this, ModifiableBiomeInfo.BiomeInfo.class, "net/neoforged/neoforge/common/world/ModifiableBiomeInfo$BiomeInfo", "effects");
      }
      public net.minecraft.world.level.biome.BiomeGenerationSettings generationSettings() {
         return (net.minecraft.world.level.biome.BiomeGenerationSettings)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.level.biome.BiomeGenerationSettings.class, this, ModifiableBiomeInfo.BiomeInfo.class, "net/neoforged/neoforge/common/world/ModifiableBiomeInfo$BiomeInfo", "generationSettings");
      }
      public net.minecraft.world.level.biome.MobSpawnSettings mobSpawnSettings() {
         return (net.minecraft.world.level.biome.MobSpawnSettings)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.level.biome.MobSpawnSettings.class, this, ModifiableBiomeInfo.BiomeInfo.class, "net/neoforged/neoforge/common/world/ModifiableBiomeInfo$BiomeInfo", "mobSpawnSettings");
      }

      public static class Builder {
         private net.neoforged.neoforge.common.world.ClimateSettingsBuilder climateSettings;
         private net.neoforged.neoforge.common.world.BiomeSpecialEffectsBuilder effects;
         private net.neoforged.neoforge.common.world.BiomeGenerationSettingsBuilder generationSettings;
         private net.neoforged.neoforge.common.world.MobSpawnSettingsBuilder mobSpawnSettings;
         private Builder(net.neoforged.neoforge.common.world.ClimateSettingsBuilder p0, net.neoforged.neoforge.common.world.BiomeSpecialEffectsBuilder p1, net.neoforged.neoforge.common.world.BiomeGenerationSettingsBuilder p2, net.neoforged.neoforge.common.world.MobSpawnSettingsBuilder p3) {
         }
         public static net.neoforged.neoforge.common.world.ModifiableBiomeInfo.BiomeInfo.Builder copyOf(net.neoforged.neoforge.common.world.ModifiableBiomeInfo.BiomeInfo p0) {
            return (net.neoforged.neoforge.common.world.ModifiableBiomeInfo.BiomeInfo.Builder)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.world.ModifiableBiomeInfo.BiomeInfo.Builder.class, null, ModifiableBiomeInfo.BiomeInfo.Builder.class, "net/neoforged/neoforge/common/world/ModifiableBiomeInfo$BiomeInfo$Builder", "copyOf");
         }
         public net.neoforged.neoforge.common.world.ModifiableBiomeInfo.BiomeInfo build() {
            return (net.neoforged.neoforge.common.world.ModifiableBiomeInfo.BiomeInfo)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.world.ModifiableBiomeInfo.BiomeInfo.class, this, ModifiableBiomeInfo.BiomeInfo.Builder.class, "net/neoforged/neoforge/common/world/ModifiableBiomeInfo$BiomeInfo$Builder", "build");
         }
         public net.neoforged.neoforge.common.world.ClimateSettingsBuilder getClimateSettings() {
            return this.climateSettings;
         }
         public net.neoforged.neoforge.common.world.BiomeSpecialEffectsBuilder getSpecialEffects() {
            return (net.neoforged.neoforge.common.world.BiomeSpecialEffectsBuilder)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.world.BiomeSpecialEffectsBuilder.class, this, ModifiableBiomeInfo.BiomeInfo.Builder.class, "net/neoforged/neoforge/common/world/ModifiableBiomeInfo$BiomeInfo$Builder", "getSpecialEffects");
         }
         public net.neoforged.neoforge.common.world.BiomeGenerationSettingsBuilder getGenerationSettings() {
            return this.generationSettings;
         }
         public net.neoforged.neoforge.common.world.MobSpawnSettingsBuilder getMobSpawnSettings() {
            return this.mobSpawnSettings;
         }
      }
   }
}
