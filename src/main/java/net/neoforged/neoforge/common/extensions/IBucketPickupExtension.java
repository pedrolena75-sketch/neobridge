package net.neoforged.neoforge.common.extensions;

public interface IBucketPickupExtension {
   public default java.util.Optional<net.minecraft.sounds.SoundEvent> getPickupSound(net.minecraft.world.level.block.state.BlockState p0) {
      return null;
   }
}
