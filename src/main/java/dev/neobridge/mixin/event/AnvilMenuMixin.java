package dev.neobridge.mixin.event;

import dev.neobridge.event.BridgeEventBus;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** AnvilUpdateEvent: quando um mod define o resultado, ele substitui o calculo vanilla. */
@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin {
   @Inject(method = "createResult", at = @At("HEAD"), cancellable = true)
   private void neobridge$anvilUpdate(CallbackInfo ci) {
      AnvilMenu self = (AnvilMenu)(Object)this;
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      ItemStack left = self.inputSlots.getItem(0);
      ItemStack right = self.inputSlots.getItem(1);
      if (left.isEmpty() || right.isEmpty() || !bus.hasListeners(AnvilUpdateEvent.class)) {
         return;
      }

      AnvilUpdateEvent event = bus.post(new AnvilUpdateEvent(left, right, self.itemName, self.cost.get(), self.player));
      if (event.isCanceled()) {
         self.resultSlots.setItem(0, ItemStack.EMPTY);
         self.cost.set(0);
         ci.cancel();
      } else if (!event.getOutput().isEmpty()) {
         self.resultSlots.setItem(0, event.getOutput());
         self.cost.set((int)event.getCost());
         self.repairItemCountCost = event.getMaterialCost();
         self.broadcastChanges();
         ci.cancel();
      }
   }
}
