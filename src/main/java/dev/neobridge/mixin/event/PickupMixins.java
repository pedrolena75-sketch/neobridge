package dev.neobridge.mixin.event;

import dev.neobridge.event.BridgeEventBus;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public abstract class PickupMixins {
   @Inject(method = "playerTouch", at = @At("HEAD"), cancellable = true)
   private void neobridge$pickupPre(Player player, CallbackInfo ci) {
      ItemEntity self = (ItemEntity)(Object)this;
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (!self.level().isClientSide && bus.hasListeners(ItemEntityPickupEvent.Pre.class)) {
         if (bus.post(new ItemEntityPickupEvent.Pre(player, self)).canPickup().isFalse()) {
            ci.cancel();
            return;
         }
      }

      // o do Forge, que so corre quando o item ja se pode apanhar
      if (!self.level().isClientSide
         && !self.hasPickUpDelay()
         && bus.hasListeners(net.neoforged.neoforge.event.entity.player.EntityItemPickupEvent.class)
         && net.neoforged.neoforge.event.EventHooks.onItemPickup(self, player) < 0) {
         ci.cancel();
      }
   }
}
