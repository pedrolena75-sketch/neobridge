package dev.neobridge.mixin.client;

import dev.neobridge.event.BridgeEventBus;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({KeyboardHandler.class})
public abstract class KeyboardHandlerMixin {
   @Shadow
   @Final
   private Minecraft minecraft;

   @Inject(
      method = {"keyPress"},
      at = {@At("RETURN")}
   )
   private void neobridge$keyInput(long window, int key, int scanCode, int action, int modifiers, CallbackInfo ci) {
      if (window == this.minecraft.getWindow().getWindow()) {
         BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
         if (bus.hasListeners(InputEvent.Key.class)) {
            bus.post(new InputEvent.Key(key, scanCode, action, modifiers));
         }
      }
   }
}
