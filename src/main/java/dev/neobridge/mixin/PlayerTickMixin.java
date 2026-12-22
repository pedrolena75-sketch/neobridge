package dev.neobridge.mixin;

import dev.neobridge.event.BridgeEventBus;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Player.class})
public abstract class PlayerTickMixin {
   @Inject(
      method = {"tick"},
      at = {@At("HEAD")}
   )
   private void neobridge$tickPre(CallbackInfo ci) {
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (bus.hasListeners(PlayerTickEvent.Pre.class)) {
         bus.post(new PlayerTickEvent.Pre((Player)(Object)this));
      }
   }

   @Inject(
      method = {"tick"},
      at = {@At("RETURN")}
   )
   private void neobridge$tickPost(CallbackInfo ci) {
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (bus.hasListeners(PlayerTickEvent.Post.class)) {
         bus.post(new PlayerTickEvent.Post((Player)(Object)this));
      }
   }
}
