package net.neoforged.neoforge.event.level;

public class BlockGrowFeatureEvent extends net.neoforged.neoforge.event.level.LevelEvent implements net.neoforged.bus.api.ICancellableEvent {
   private net.minecraft.util.RandomSource rand;
   private net.minecraft.core.BlockPos pos;
   private net.minecraft.core.Holder<net.minecraft.world.level.levelgen.feature.ConfiguredFeature<?, ?>> feature;
   public BlockGrowFeatureEvent(net.minecraft.world.level.LevelAccessor p0, net.minecraft.util.RandomSource p1, net.minecraft.core.BlockPos p2, net.minecraft.core.Holder<net.minecraft.world.level.levelgen.feature.ConfiguredFeature<?, ?>> p3) {
      super((net.minecraft.world.level.LevelAccessor)null);
      this.rand = p1;
      this.pos = p2;
   }
   public net.minecraft.util.RandomSource getRandom() {
      return (net.minecraft.util.RandomSource)dev.neobridge.runtime.LateLink.stub(net.minecraft.util.RandomSource.class, this, BlockGrowFeatureEvent.class, "net/neoforged/neoforge/event/level/BlockGrowFeatureEvent", "getRandom");
   }
   public net.minecraft.core.BlockPos getPos() {
      return this.pos;
   }
   public net.minecraft.core.Holder<net.minecraft.world.level.levelgen.feature.ConfiguredFeature<?, ?>> getFeature() {
      return this.feature;
   }
   public void setFeature(net.minecraft.core.Holder<net.minecraft.world.level.levelgen.feature.ConfiguredFeature<?, ?>> p0) {
      this.feature = p0;
   }
   public void setFeature(net.minecraft.resources.ResourceKey<net.minecraft.world.level.levelgen.feature.ConfiguredFeature<?, ?>> p0) {
   }
   public void setCanceled(boolean p0) {
   }
}
