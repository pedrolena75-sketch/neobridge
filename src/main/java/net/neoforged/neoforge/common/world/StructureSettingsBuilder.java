package net.neoforged.neoforge.common.world;

public class StructureSettingsBuilder {
   private net.minecraft.core.HolderSet<net.minecraft.world.level.biome.Biome> biomes;
   private java.util.Map<net.minecraft.world.entity.MobCategory, net.neoforged.neoforge.common.world.StructureSettingsBuilder.StructureSpawnOverrideBuilder> spawnOverrides;
   private net.minecraft.world.level.levelgen.GenerationStep.Decoration step;
   private net.minecraft.world.level.levelgen.structure.TerrainAdjustment terrainAdaptation;
   private StructureSettingsBuilder(net.minecraft.core.HolderSet<net.minecraft.world.level.biome.Biome> p0, java.util.Map<net.minecraft.world.entity.MobCategory, net.minecraft.world.level.levelgen.structure.StructureSpawnOverride> p1, net.minecraft.world.level.levelgen.GenerationStep.Decoration p2, net.minecraft.world.level.levelgen.structure.TerrainAdjustment p3) {
      this.spawnOverrides = null;
   }
   public static net.neoforged.neoforge.common.world.StructureSettingsBuilder copyOf(net.minecraft.world.level.levelgen.structure.Structure.StructureSettings p0) {
      return (net.neoforged.neoforge.common.world.StructureSettingsBuilder)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.world.StructureSettingsBuilder.class, null, StructureSettingsBuilder.class, "net/neoforged/neoforge/common/world/StructureSettingsBuilder", "copyOf");
   }
   public net.minecraft.world.level.levelgen.structure.Structure.StructureSettings build() {
      return (net.minecraft.world.level.levelgen.structure.Structure.StructureSettings)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.level.levelgen.structure.Structure.StructureSettings.class, this, StructureSettingsBuilder.class, "net/neoforged/neoforge/common/world/StructureSettingsBuilder", "build");
   }
   public net.minecraft.core.HolderSet<net.minecraft.world.level.biome.Biome> getBiomes() {
      return this.biomes;
   }
   public void setBiomes(net.minecraft.core.HolderSet<net.minecraft.world.level.biome.Biome> p0) {
      this.biomes = p0;
   }
   public net.neoforged.neoforge.common.world.StructureSettingsBuilder.StructureSpawnOverrideBuilder getSpawnOverrides(net.minecraft.world.entity.MobCategory p0) {
      return (net.neoforged.neoforge.common.world.StructureSettingsBuilder.StructureSpawnOverrideBuilder)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.world.StructureSettingsBuilder.StructureSpawnOverrideBuilder.class, this, StructureSettingsBuilder.class, "net/neoforged/neoforge/common/world/StructureSettingsBuilder", "getSpawnOverrides");
   }
   public net.neoforged.neoforge.common.world.StructureSettingsBuilder.StructureSpawnOverrideBuilder getOrAddSpawnOverrides(net.minecraft.world.entity.MobCategory p0) {
      return (net.neoforged.neoforge.common.world.StructureSettingsBuilder.StructureSpawnOverrideBuilder)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.world.StructureSettingsBuilder.StructureSpawnOverrideBuilder.class, this, StructureSettingsBuilder.class, "net/neoforged/neoforge/common/world/StructureSettingsBuilder", "getOrAddSpawnOverrides");
   }
   public void removeSpawnOverrides(net.minecraft.world.entity.MobCategory p0) {
   }
   public net.minecraft.world.level.levelgen.GenerationStep.Decoration getDecorationStep() {
      return (net.minecraft.world.level.levelgen.GenerationStep.Decoration)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.level.levelgen.GenerationStep.Decoration.class, this, StructureSettingsBuilder.class, "net/neoforged/neoforge/common/world/StructureSettingsBuilder", "getDecorationStep");
   }
   public void setDecorationStep(net.minecraft.world.level.levelgen.GenerationStep.Decoration p0) {
   }
   public net.minecraft.world.level.levelgen.structure.TerrainAdjustment getTerrainAdaptation() {
      return this.terrainAdaptation;
   }
   public void setTerrainAdaptation(net.minecraft.world.level.levelgen.structure.TerrainAdjustment p0) {
      this.terrainAdaptation = p0;
   }

   public static class StructureSpawnOverrideBuilder {
      private net.minecraft.world.level.levelgen.structure.StructureSpawnOverride.BoundingBoxType boundingBox;
      private java.util.List<net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData> spawns;
      private java.util.List<net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData> spawnsView;
      private StructureSpawnOverrideBuilder(net.minecraft.world.level.levelgen.structure.StructureSpawnOverride.BoundingBoxType p0, java.util.List<net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData> p1) {
         this.spawns = p1;
         this.spawnsView = null;
      }
      public static net.neoforged.neoforge.common.world.StructureSettingsBuilder.StructureSpawnOverrideBuilder copyOf(net.minecraft.world.level.levelgen.structure.StructureSpawnOverride p0) {
         return (net.neoforged.neoforge.common.world.StructureSettingsBuilder.StructureSpawnOverrideBuilder)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.world.StructureSettingsBuilder.StructureSpawnOverrideBuilder.class, null, StructureSettingsBuilder.StructureSpawnOverrideBuilder.class, "net/neoforged/neoforge/common/world/StructureSettingsBuilder$StructureSpawnOverrideBuilder", "copyOf");
      }
      public net.minecraft.world.level.levelgen.structure.StructureSpawnOverride.BoundingBoxType getBoundingBox() {
         return this.boundingBox;
      }
      public void setBoundingBox(net.minecraft.world.level.levelgen.structure.StructureSpawnOverride.BoundingBoxType p0) {
         this.boundingBox = p0;
      }
      public java.util.List<net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData> getSpawns() {
         return this.spawns;
      }
      public void addSpawn(net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData p0) {
      }
      public void removeSpawn(net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData p0) {
      }
      public void removeSpawns(java.util.function.Predicate<net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData> p0) {
      }
      public net.minecraft.world.level.levelgen.structure.StructureSpawnOverride build() {
         return (net.minecraft.world.level.levelgen.structure.StructureSpawnOverride)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.level.levelgen.structure.StructureSpawnOverride.class, this, StructureSettingsBuilder.StructureSpawnOverrideBuilder.class, "net/neoforged/neoforge/common/world/StructureSettingsBuilder$StructureSpawnOverrideBuilder", "build");
      }
   }
}
