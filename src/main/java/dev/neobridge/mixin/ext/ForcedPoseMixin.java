package dev.neobridge.mixin.ext;

import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Player.setForcedPose, que os patches do NeoForge e do Forge acrescentam. */
@Mixin(Player.class)
public abstract class ForcedPoseMixin {
   @Unique
   private Pose neobridge$forcedPose;

   public void setForcedPose(Pose pose) {
      this.neobridge$forcedPose = pose;
   }

   public Pose getForcedPose() {
      return this.neobridge$forcedPose;
   }

   @Inject(method = "updatePlayerPose", at = @At("HEAD"), cancellable = true)
   private void neobridge$forcedPose(CallbackInfo ci) {
      if (this.neobridge$forcedPose != null) {
         ((Player)(Object)this).setPose(this.neobridge$forcedPose);
         ci.cancel();
      }
   }
}
