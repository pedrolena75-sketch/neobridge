package net.neoforged.neoforge.common.world;

public class ClimateSettingsBuilder {
   private boolean hasPrecipitation;
   private float temperature;
   private net.minecraft.world.level.biome.Biome.TemperatureModifier temperatureModifier;
   private float downfall;
   private ClimateSettingsBuilder(boolean p0, float p1, net.minecraft.world.level.biome.Biome.TemperatureModifier p2, float p3) {
   }
   public static net.neoforged.neoforge.common.world.ClimateSettingsBuilder copyOf(net.minecraft.world.level.biome.Biome.ClimateSettings p0) {
      return (net.neoforged.neoforge.common.world.ClimateSettingsBuilder)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.world.ClimateSettingsBuilder.class, null, ClimateSettingsBuilder.class, "net/neoforged/neoforge/common/world/ClimateSettingsBuilder", "copyOf");
   }
   public static net.neoforged.neoforge.common.world.ClimateSettingsBuilder create(boolean p0, float p1, net.minecraft.world.level.biome.Biome.TemperatureModifier p2, float p3) {
      return (net.neoforged.neoforge.common.world.ClimateSettingsBuilder)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.world.ClimateSettingsBuilder.class, null, ClimateSettingsBuilder.class, "net/neoforged/neoforge/common/world/ClimateSettingsBuilder", "create");
   }
   public net.minecraft.world.level.biome.Biome.ClimateSettings build() {
      return (net.minecraft.world.level.biome.Biome.ClimateSettings)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.level.biome.Biome.ClimateSettings.class, this, ClimateSettingsBuilder.class, "net/neoforged/neoforge/common/world/ClimateSettingsBuilder", "build");
   }
   public boolean hasPrecipitation() {
      return this.hasPrecipitation;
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
