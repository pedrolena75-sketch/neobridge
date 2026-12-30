package dev.neobridge.mixin.event;

import com.llamalad7.mixinextras.sugar.Local;
import dev.neobridge.event.BridgeEventBus;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.player.FillBucketEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** O FillBucketEvent, que so existe no Forge. */
@Mixin(BucketItem.class)
public abstract class BucketMixin {
   @Inject(
      method = "use",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/BlockHitResult;getType()Lnet/minecraft/world/phys/HitResult$Type;", ordinal = 0),
      cancellable = true
   )
   private void neobridge$fillBucket(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir, @Local BlockHitResult hit) {
      if (BridgeEventBus.heard(FillBucketEvent.class)) {
         InteractionResult result = EventHooks.onBucketUse(player, level, player.getItemInHand(hand), hit);
         if (result != null) {
            cir.setReturnValue(result);
         }
      }
   }
}
