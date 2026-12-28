package dev.neobridge.mixin.client.event;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.neobridge.event.BridgeEventBus;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.FogRenderer;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.common.NeoForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
public abstract class FogMixin {
   @Inject(method = "setupFog", at = @At("RETURN"))
   private static void neobridge$renderFog(Camera camera, FogRenderer.FogMode mode, float renderDistance, boolean thickFog, float partialTick, CallbackInfo ci) {
      IClientFluidTypeExtensions fluid = IClientFluidTypeExtensions.neobridge$atCamera(camera);
      if (fluid != null) {
         fluid.modifyFogRender(
            camera, mode, renderDistance, partialTick, RenderSystem.getShaderFogStart(), RenderSystem.getShaderFogEnd(), RenderSystem.getShaderFogShape()
         );
      }

      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (bus.hasListeners(ViewportEvent.RenderFog.class)) {
         ViewportEvent.RenderFog event = bus.post(
            new ViewportEvent.RenderFog(mode, camera, partialTick, RenderSystem.getShaderFogStart(), RenderSystem.getShaderFogEnd(), RenderSystem.getShaderFogShape())
         );
         if (event.isCanceled()) {
            RenderSystem.setShaderFogStart(event.getNearPlaneDistance());
            RenderSystem.setShaderFogEnd(event.getFarPlaneDistance());
            RenderSystem.setShaderFogShape(event.getFogShape());
         }
      }
   }
}
