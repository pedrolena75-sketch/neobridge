package net.neoforged.neoforge.common.world;

public class ClimateSettingsBuilder {
   private boolean hasPrecipitation;
   private float temperature;
   private net.minecraft.world.level.biome.Biome.TemperatureModifier temperatureModifier;
   private float downfall;
   private ClimateSettingsBuilder(boolean p0, float p1, net.minecraft.world.level.biome.Biome.TemperatureModifier p2, float p3) {
   }
   public static net.neoforged.neoforge.common.world.ClimateSettingsBuilder copyOf(net.minecraft.world.level.biome.Biome.ClimateSettings p0) {
      return null;
   }
   public static net.neoforged.neoforge.common.world.ClimateSettingsBuilder create(boolean p0, float p1, net.minecraft.world.level.biome.Biome.TemperatureModifier p2, float p3) {
      return null;
   }
   public net.minecraft.world.level.biome.Biome.ClimateSettings build() {
      return null;
   }
   public boolean hasPrecipitation() {
      return false;
   }
   public void setHasPrecipitation(boolean p0) {
      this.hasPrecipitation = p0;
   }
   public float getTemperature() {
      return this.temperature;
   }
   public void setTemperature(float p0) {
      this.temperature = p0;
   }
   public net.minecraft.world.level.biome.Biome.TemperatureModifier getTemperatureModifier() {
      return this.temperatureModifier;
   }
   public void setTemperatureModifier(net.minecraft.world.level.biome.Biome.TemperatureModifier p0) {
      this.temperatureModifier = p0;
   }
   public float getDownfall() {
      return this.downfall;
   }
   public void setDownfall(float p0) {
      this.downfall = p0;
   }
}
