package net.neoforged.neoforge.common.extensions;

public interface IBucketPickupExtension {
   public default java.util.Optional<net.minecraft.sounds.SoundEvent> getPickupSound(net.minecraft.world.level.block.state.BlockState p0) {
      return (java.util.Optional<net.minecraft.sounds.SoundEvent>)dev.neobridge.runtime.LateLink.stub(java.util.Optional.class, this, IBucketPickupExtension.class, "net/neoforged/neoforge/common/extensions/IBucketPickupExtension", "getPickupSound");
   }
}
