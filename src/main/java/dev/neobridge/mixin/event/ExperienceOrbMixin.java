package dev.neobridge.mixin.event;

import dev.neobridge.event.BridgeEventBus;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerXpEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ExperienceOrb.class)
public abstract class ExperienceOrbMixin {
   @Inject(method = "playerTouch", at = @At("HEAD"), cancellable = true)
   private void neobridge$pickupXp(Player player, CallbackInfo ci) {
      ExperienceOrb self = (ExperienceOrb)(Object)this;
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (!self.level().isClientSide && player.takeXpDelay == 0 && bus.hasListeners(PlayerXpEvent.PickupXp.class)) {
         if (bus.post(new PlayerXpEvent.PickupXp(player, self)).isCanceled()) {
            ci.cancel();
         }
      }
   }
}
