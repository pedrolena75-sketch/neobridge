package dev.neobridge.mixin.client.event;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.neobridge.event.BridgeEventBus;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererMixin {
   private static final String RENDER = "render(Lnet/minecraft/client/player/AbstractClientPlayer;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V";

   @Inject(method = RENDER, at = @At("HEAD"), cancellable = true)
   private void neobridge$pre(AbstractClientPlayer player, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, CallbackInfo ci) {
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (bus.hasListeners(RenderPlayerEvent.Pre.class)
         && bus.post(new RenderPlayerEvent.Pre(player, (PlayerRenderer)(Object)this, partialTick, poseStack, buffers, light)).isCanceled()) {
         ci.cancel();
      }
   }

   @Inject(method = RENDER, at = @At("RETURN"))
   private void neobridge$post(AbstractClientPlayer player, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, CallbackInfo ci) {
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (bus.hasListeners(RenderPlayerEvent.Post.class)) {
         bus.post(new RenderPlayerEvent.Post(player, (PlayerRenderer)(Object)this, partialTick, poseStack, buffers, light));
      }
   }
}
