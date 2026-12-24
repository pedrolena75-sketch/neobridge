package net.neoforged.neoforge.common.world;

public class MobSpawnSettingsBuilder extends net.minecraft.world.level.biome.MobSpawnSettings.Builder {
   private java.util.Set<net.minecraft.world.entity.MobCategory> typesView;
   private java.util.Set<net.minecraft.world.entity.EntityType<?>> costView;
   public MobSpawnSettingsBuilder(net.minecraft.world.level.biome.MobSpawnSettings p0) {
      this.typesView = null;
      this.costView = null;
   }
   public java.util.Set<net.minecraft.world.entity.MobCategory> getSpawnerTypes() {
      return (java.util.Set<net.minecraft.world.entity.MobCategory>)dev.neobridge.runtime.LateLink.stub(java.util.Set.class, this, MobSpawnSettingsBuilder.class, "net/neoforged/neoforge/common/world/MobSpawnSettingsBuilder", "getSpawnerTypes");
   }
   public java.util.List<net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData> getSpawner(net.minecraft.world.entity.MobCategory p0) {
      return (java.util.List<net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData>)dev.neobridge.runtime.LateLink.stub(java.util.List.class, this, MobSpawnSettingsBuilder.class, "net/neoforged/neoforge/common/world/MobSpawnSettingsBuilder", "getSpawner");
   }
   public java.util.Set<net.minecraft.world.entity.EntityType<?>> getEntityTypes() {
      return (java.util.Set<net.minecraft.world.entity.EntityType<?>>)dev.neobridge.runtime.LateLink.stub(java.util.Set.class, this, MobSpawnSettingsBuilder.class, "net/neoforged/neoforge/common/world/MobSpawnSettingsBuilder", "getEntityTypes");
   }
   public net.minecraft.world.level.biome.MobSpawnSettings.MobSpawnCost getCost(net.minecraft.world.entity.EntityType<?> p0) {
      return (net.minecraft.world.level.biome.MobSpawnSettings.MobSpawnCost)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.level.biome.MobSpawnSettings.MobSpawnCost.class, this, MobSpawnSettingsBuilder.class, "net/neoforged/neoforge/common/world/MobSpawnSettingsBuilder", "getCost");
   }
   public float getProbability() {
      return 0.0F;
   }
   public net.neoforged.neoforge.common.world.MobSpawnSettingsBuilder disablePlayerSpawn() {
      return (net.neoforged.neoforge.common.world.MobSpawnSettingsBuilder)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.world.MobSpawnSettingsBuilder.class, this, MobSpawnSettingsBuilder.class, "net/neoforged/neoforge/common/world/MobSpawnSettingsBuilder", "disablePlayerSpawn");
   }
   public net.neoforged.neoforge.common.world.MobSpawnSettingsBuilder removeSpawnCost(net.minecraft.world.entity.EntityType<?>... p0) {
      return (net.neoforged.neoforge.common.world.MobSpawnSettingsBuilder)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.world.MobSpawnSettingsBuilder.class, this, MobSpawnSettingsBuilder.class, "net/neoforged/neoforge/common/world/MobSpawnSettingsBuilder", "removeSpawnCost");
   }
}
