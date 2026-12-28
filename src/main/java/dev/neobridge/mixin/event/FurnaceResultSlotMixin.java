package dev.neobridge.mixin.event;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.FurnaceResultSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.EventHooks;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FurnaceResultSlot.class)
public abstract class FurnaceResultSlotMixin {
   @Shadow
   @Final
   private Player player;
   @Shadow
   private int removeCount;

   @Inject(method = "checkTakeAchievements", at = @At("HEAD"))
   private void neobridge$smelted(ItemStack stack, CallbackInfo ci) {
      if (!stack.isEmpty()) {
         EventHooks.firePlayerSmeltedEvent(this.player, stack, this.removeCount);
      }
   }
}
