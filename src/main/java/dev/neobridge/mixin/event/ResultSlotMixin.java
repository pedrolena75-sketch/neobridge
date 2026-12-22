package dev.neobridge.mixin.event;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.EventHooks;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ResultSlot.class)
public abstract class ResultSlotMixin {
   @Shadow
   @Final
   private CraftingContainer craftSlots;
   @Shadow
   @Final
   private Player player;

   @Inject(method = "checkTakeAchievements", at = @At("HEAD"))
   private void neobridge$crafted(ItemStack stack, CallbackInfo ci) {
      if (!stack.isEmpty()) {
         EventHooks.firePlayerCraftingEvent(this.player, stack, this.craftSlots);
      }
   }
}
