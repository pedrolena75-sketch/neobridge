package dev.neobridge.mixin.client.event;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.neobridge.event.BridgeEventBus;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public abstract class RenderEventsMixins {
   @Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
   private void neobridge$renderHand(
      AbstractClientPlayer player,
      float partialTicks,
      float pitch,
      InteractionHand hand,
      float swingProgress,
      ItemStack stack,
      float equippedProgress,
      PoseStack poseStack,
      MultiBufferSource buffer,
      int combinedLight,
      CallbackInfo ci
   ) {
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (bus.hasListeners(RenderHandEvent.class)
         && bus.post(new RenderHandEvent(hand, poseStack, buffer, combinedLight, partialTicks, pitch, swingProgress, equippedProgress, stack)).isCanceled()) {
         ci.cancel();
      }
   }
}
