package net.neoforged.neoforge.event.level;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

/** O BlockGrowFeatureEvent do Forge. O setResult(DENY) impede a arvore. */
public class SaplingGrowTreeEvent extends LevelEvent {
   private final RandomSource random;
   private final BlockPos pos;
   private Holder<ConfiguredFeature<?, ?>> feature;

   public SaplingGrowTreeEvent(LevelAccessor level, RandomSource random, BlockPos pos, Holder<ConfiguredFeature<?, ?>> feature) {
      super(level);
      this.random = random;
      this.pos = pos;
      this.feature = feature;
   }

   public RandomSource getRandomSource() {
      return this.random;
   }

   public BlockPos getPos() {
      return this.pos;
   }

   public Holder<ConfiguredFeature<?, ?>> getFeature() {
      return this.feature;
   }

   public void setFeature(Holder<ConfiguredFeature<?, ?>> feature) {
      this.feature = feature;
   }

   public void setFeature(ResourceKey<ConfiguredFeature<?, ?>> feature) {
      this.feature = this.getLevel().registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).getHolder(feature).orElse(null);
   }
}
