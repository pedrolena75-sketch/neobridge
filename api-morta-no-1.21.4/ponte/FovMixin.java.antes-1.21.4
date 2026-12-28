package dev.neobridge.mixin.client.event;

import dev.neobridge.event.BridgeEventBus;
import net.minecraft.client.player.AbstractClientPlayer;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public abstract class FovMixin {
   @Inject(method = "getFieldOfViewModifier", at = @At("RETURN"), cancellable = true)
   private void neobridge$fov(CallbackInfoReturnable<Float> cir) {
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (bus.hasListeners(ComputeFovModifierEvent.class)) {
         cir.setReturnValue(bus.post(new ComputeFovModifierEvent((AbstractClientPlayer)(Object)this, cir.getReturnValueF())).getNewFovModifier());
      }
   }
}
