package dev.neobridge.mixin;

import dev.neobridge.event.BridgeEventBus;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingJumpMixin {
   @Inject(method = "jumpFromGround", at = @At("TAIL"))
   private void neobridge$jump(CallbackInfo ci) {
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (bus.hasListeners(LivingEvent.LivingJumpEvent.class)) {
         bus.post(new LivingEvent.LivingJumpEvent((LivingEntity)(Object)this));
      }
   }
}
