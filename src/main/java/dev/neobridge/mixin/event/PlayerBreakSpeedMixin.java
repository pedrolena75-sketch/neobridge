package dev.neobridge.mixin.event;

import dev.neobridge.event.BridgeEventBus;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerBreakSpeedMixin {
   @Inject(method = "getDestroySpeed", at = @At("RETURN"), cancellable = true)
   private void neobridge$breakSpeed(BlockState state, CallbackInfoReturnable<Float> cir) {
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (bus.hasListeners(PlayerEvent.BreakSpeed.class)) {
         PlayerEvent.BreakSpeed event = bus.post(new PlayerEvent.BreakSpeed((Player)(Object)this, state, cir.getReturnValueF(), null));
         cir.setReturnValue(event.isCanceled() ? 0.0F : event.getNewSpeed());
      }
   }
}
