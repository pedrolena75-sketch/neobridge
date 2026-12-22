package dev.neobridge.mixin.client.event;

import dev.neobridge.event.BridgeEventBus;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.InteractionHand;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftEventsMixin {
   @Shadow
   public Screen screen;
   @Shadow
   @Final
   public Options options;
   private boolean neobridge$redirecting;

   @Shadow
   public abstract void setScreen(Screen screen);

   private static BridgeEventBus neobridge$bus() {
      return (BridgeEventBus)NeoForge.EVENT_BUS;
   }

   @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
   private void neobridge$screenOpening(Screen newScreen, CallbackInfo ci) {
      if (this.neobridge$redirecting) {
         return;
      }

      BridgeEventBus bus = neobridge$bus();
      if (this.screen != null && newScreen != this.screen && bus.hasListeners(ScreenEvent.Closing.class)) {
         bus.post(new ScreenEvent.Closing(this.screen));
      }

      if (newScreen != null && bus.hasListeners(ScreenEvent.Opening.class)) {
         ScreenEvent.Opening event = bus.post(new ScreenEvent.Opening(this.screen, newScreen));
         if (event.isCanceled()) {
            ci.cancel();
         } else if (event.getNewScreen() != newScreen) {
            ci.cancel();
            this.neobridge$redirecting = true;
            try {
               this.setScreen(event.getNewScreen());
            } finally {
               this.neobridge$redirecting = false;
            }
         }
      }
   }

   private boolean neobridge$interaction(int button, KeyMapping key) {
      BridgeEventBus bus = neobridge$bus();
      return bus.hasListeners(InputEvent.InteractionKeyMappingTriggered.class)
         && bus.post(new InputEvent.InteractionKeyMappingTriggered(button, key, InteractionHand.MAIN_HAND)).isCanceled();
   }

   @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
   private void neobridge$attack(CallbackInfoReturnable<Boolean> cir) {
      if (this.neobridge$interaction(0, this.options.keyAttack)) {
         cir.setReturnValue(false);
      }
   }

   @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
   private void neobridge$use(CallbackInfo ci) {
      if (this.neobridge$interaction(1, this.options.keyUse)) {
         ci.cancel();
      }
   }

   @Inject(method = "pickBlock", at = @At("HEAD"), cancellable = true)
   private void neobridge$pick(CallbackInfo ci) {
      if (this.neobridge$interaction(2, this.options.keyPickItem)) {
         ci.cancel();
      }
   }
}
