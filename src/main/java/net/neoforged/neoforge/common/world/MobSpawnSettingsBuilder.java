package net.neoforged.neoforge.common.world;

public class MobSpawnSettingsBuilder extends net.minecraft.world.level.biome.MobSpawnSettings.Builder {
   private java.util.Set<net.minecraft.world.entity.MobCategory> typesView;
   private java.util.Set<net.minecraft.world.entity.EntityType<?>> costView;
   public MobSpawnSettingsBuilder(net.minecraft.world.level.biome.MobSpawnSettings p0) {
      this.typesView = null;
      this.costView = null;
   }
   public java.util.Set<net.minecraft.world.entity.MobCategory> getSpawnerTypes() {
      return null;
   }
   public java.util.List<net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData> getSpawner(net.minecraft.world.entity.MobCategory p0) {
      return null;
   }
   public java.util.Set<net.minecraft.world.entity.EntityType<?>> getEntityTypes() {
      return null;
   }
   public net.minecraft.world.level.biome.MobSpawnSettings.MobSpawnCost getCost(net.minecraft.world.entity.EntityType<?> p0) {
      return null;
   }
   public float getProbability() {
      return 0.0F;
   }
   public net.neoforged.neoforge.common.world.MobSpawnSettingsBuilder disablePlayerSpawn() {
      return null;
   }
   public net.neoforged.neoforge.common.world.MobSpawnSettingsBuilder removeSpawnCost(net.minecraft.world.entity.EntityType<?>... p0) {
      return null;
   }
}
