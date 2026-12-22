package dev.neobridge.mixin.client;

import dev.neobridge.event.BridgeEventBus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({MouseHandler.class})
public abstract class MouseHandlerMixin {
   @Shadow
   @Final
   private Minecraft minecraft;

   @Shadow
   public abstract boolean isLeftPressed();

   @Shadow
   public abstract boolean isRightPressed();

   @Shadow
   public abstract boolean isMiddlePressed();

   @Shadow
   public abstract double xpos();

   @Shadow
   public abstract double ypos();

   @Inject(
      method = {"onPress"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void neobridge$mousePre(long window, int button, int action, int modifiers, CallbackInfo ci) {
      if (window == this.minecraft.getWindow().getWindow()) {
         BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
         if (bus.hasListeners(InputEvent.MouseButton.Pre.class) && bus.post(new InputEvent.MouseButton.Pre(button, action, modifiers)).isCanceled()) {
            ci.cancel();
         }
      }
   }

   @Inject(
      method = {"onPress"},
      at = {@At("RETURN")}
   )
   private void neobridge$mousePost(long window, int button, int action, int modifiers, CallbackInfo ci) {
      if (window == this.minecraft.getWindow().getWindow()) {
         BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
         if (bus.hasListeners(InputEvent.MouseButton.Post.class)) {
            bus.post(new InputEvent.MouseButton.Post(button, action, modifiers));
         }
      }
   }

   @Inject(
      method = {"onScroll"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void neobridge$scroll(long window, double xOffset, double yOffset, CallbackInfo ci) {
      if (window == this.minecraft.getWindow().getWindow() && this.minecraft.screen == null) {
         BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
         if (bus.hasListeners(InputEvent.MouseScrollingEvent.class)
            && bus.post(
                  new InputEvent.MouseScrollingEvent(
                     xOffset, yOffset, this.isLeftPressed(), this.isRightPressed(), this.isMiddlePressed(), this.xpos(), this.ypos()
                  )
               )
               .isCanceled()) {
            ci.cancel();
         }
      }
   }
}
