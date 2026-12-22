package dev.neobridge.mixin.client.event;

import dev.neobridge.event.BridgeEventBus;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
   @Shadow
   protected abstract void setRotation(float yRot, float xRot);

   @Shadow
   public abstract float getXRot();

   @Shadow
   public abstract float getYRot();

   @Inject(method = "setup", at = @At("TAIL"))
   private void neobridge$angles(BlockGetter level, Entity entity, boolean detached, boolean mirror, float partialTick, CallbackInfo ci) {
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (bus.hasListeners(ViewportEvent.ComputeCameraAngles.class)) {
         ViewportEvent.ComputeCameraAngles event = bus.post(
            new ViewportEvent.ComputeCameraAngles(Minecraft.getInstance().gameRenderer, (Camera)(Object)this, partialTick, this.getYRot(), this.getXRot(), 0.0F)
         );
         this.setRotation(event.getYaw(), event.getPitch());
      }
   }
}
