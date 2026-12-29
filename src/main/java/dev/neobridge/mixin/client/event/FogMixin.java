package dev.neobridge.mixin.client.event;

import dev.neobridge.event.BridgeEventBus;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.FogParameters;
import net.minecraft.client.renderer.FogRenderer;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FogRenderer.class)
public abstract class FogMixin {
   // No 1.21.4 o setupFog deixou de mexer no RenderSystem e passou a devolver um FogParameters,
   // por isso o evento le e reescreve o valor de retorno em vez de chamar getShaderFog*/setShaderFog*.
   @Inject(method = "setupFog", at = @At("RETURN"), cancellable = true)
   private static void neobridge$renderFog(
      Camera camera,
      FogRenderer.FogMode mode,
      Vector4f fogColor,
      float renderDistance,
      boolean thickFog,
      float partialTick,
      CallbackInfoReturnable<FogParameters> cir
   ) {
      net.minecraft.world.level.material.FluidState fluid = camera.getEntity().level().getFluidState(camera.getBlockPosition());
      if (cir.getReturnValue() != null && !fluid.isEmpty()
         && camera.getPosition().y < camera.getBlockPosition().getY() + fluid.getHeight(camera.getEntity().level(), camera.getBlockPosition())) {
         cir.setReturnValue(
            net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions.of(fluid).modifyFogRender(camera, mode, renderDistance, partialTick, cir.getReturnValue())
         );
      }

      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (bus.hasListeners(ViewportEvent.RenderFog.class)) {
         FogParameters fog = cir.getReturnValue();
         if (fog == null) {
            return;
         }

         ViewportEvent.RenderFog event = bus.post(
            new ViewportEvent.RenderFog(mode, camera.getFluidInCamera(), camera, partialTick, fog)
         );
         if (event.isCanceled()) {
            cir.setReturnValue(
               new FogParameters(
                  event.getNearPlaneDistance(),
                  event.getFarPlaneDistance(),
                  event.getFogShape(),
                  fog.red(),
                  fog.green(),
                  fog.blue(),
                  fog.alpha()
               )
            );
         }
      }
   }
}
