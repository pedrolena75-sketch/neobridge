package dev.neobridge.mixin.ext;

import dev.neobridge.ext.StateCaches;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class StateCacheMixin {
   @Inject(method = "initCache", at = @At("HEAD"), cancellable = true)
   private void neobridge$hold(CallbackInfo ci) {
      if (StateCaches.holding((BlockBehaviour.BlockStateBase)(Object)this)) {
         ci.cancel();
      }
   }
}
