package dev.neobridge.mixin.client.event;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.neobridge.event.BridgeEventBus;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderArmEvent;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** O que o jogador ve e faz: braco, nevoeiro, campo de visao, nomes, clicar no vazio e andar. */
public final class PlayerViewMixins {
   private PlayerViewMixins() {
   }

   @Mixin(PlayerRenderer.class)
   public abstract static class Arm {
      @Inject(method = "renderRightHand", at = @At("HEAD"), cancellable = true)
      private void neobridge$right(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, CallbackInfo ci) {
         if (NeoForge.EVENT_BUS.post(new RenderArmEvent(pose, buffers, light, player, HumanoidArm.RIGHT)).isCanceled()) {
            ci.cancel();
         }
      }

      @Inject(method = "renderLeftHand", at = @At("HEAD"), cancellable = true)
      private void neobridge$left(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, CallbackInfo ci) {
         if (NeoForge.EVENT_BUS.post(new RenderArmEvent(pose, buffers, light, player, HumanoidArm.LEFT)).isCanceled()) {
            ci.cancel();
         }
      }
   }

   @Mixin(FogRenderer.class)
   public abstract static class FogColor {
      @Shadow
      private static float fogRed;
      @Shadow
      private static float fogGreen;
      @Shadow
      private static float fogBlue;

      @WrapOperation(
         method = "setupColor", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;clearColor(FFFF)V", ordinal = 1, remap = false)
      )
      private static void neobridge$color(
         float red,
         float green,
         float blue,
         float alpha,
         Operation<Void> original,
         @Local(argsOnly = true) Camera camera,
         @Local(argsOnly = true, ordinal = 0) float partialTick,
         @Local(argsOnly = true) net.minecraft.client.multiplayer.ClientLevel level,
         @Local(argsOnly = true) int renderDistance,
         @Local(argsOnly = true, ordinal = 1) float darken
      ) {
         IClientFluidTypeExtensions fluid = IClientFluidTypeExtensions.neobridge$atCamera(camera);
         if (fluid != null) {
            org.joml.Vector3f color = fluid.modifyFogColor(camera, partialTick, level, renderDistance, darken, new org.joml.Vector3f(red, green, blue));
            fogRed = red = color.x();
            fogGreen = green = color.y();
            fogBlue = blue = color.z();
         }

         if (((BridgeEventBus)NeoForge.EVENT_BUS).hasListeners(ViewportEvent.ComputeFogColor.class)) {
            ViewportEvent.ComputeFogColor event = NeoForge.EVENT_BUS.post(new ViewportEvent.ComputeFogColor(camera, partialTick, red, green, blue));
            fogRed = red = event.getRed();
            fogGreen = green = event.getGreen();
            fogBlue = blue = event.getBlue();
         }

         original.call(red, green, blue, alpha);
      }
   }

   @Mixin(GameRenderer.class)
   public abstract static class Fov {
      /** O primeiro return e o modo panorama (sempre 90): o NeoForge tambem nao o deixa mudar. */
      @ModifyReturnValue(method = "getFov", at = @At(value = "RETURN", ordinal = 1))
      private double neobridge$fov(double fov, Camera camera, float partialTick, boolean useSetting) {
         return ((BridgeEventBus)NeoForge.EVENT_BUS).hasListeners(ViewportEvent.ComputeFov.class)
            ? NeoForge.EVENT_BUS.post(new ViewportEvent.ComputeFov((GameRenderer)(Object)this, camera, partialTick, fov, useSetting)).getFOV()
            : fov;
      }
   }

   @Mixin(EntityRenderer.class)
   public abstract static class NameTag {
      @WrapOperation(
         method = "render",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;shouldShowName(Lnet/minecraft/world/entity/Entity;)Z")
      )
      private boolean neobridge$show(
         EntityRenderer<?> self,
         Entity entity,
         Operation<Boolean> original,
         @Local(argsOnly = true, ordinal = 1) float partialTick,
         @Local(argsOnly = true) PoseStack pose,
         @Local(argsOnly = true) MultiBufferSource buffers,
         @Local(argsOnly = true) int light,
         @Share("nome") LocalRef<RenderNameTagEvent> event
      ) {
         if (!((BridgeEventBus)NeoForge.EVENT_BUS).hasListeners(RenderNameTagEvent.class)) {
            return original.call(self, entity);
         }

         event.set(NeoForge.EVENT_BUS.post(new RenderNameTagEvent(entity, entity.getDisplayName(), self, pose, buffers, light, partialTick)));
         return event.get().canRender().isTrue() || event.get().canRender().isDefault() && original.call(self, entity);
      }

      @ModifyExpressionValue(
         method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getDisplayName()Lnet/minecraft/network/chat/Component;")
      )
      private Component neobridge$name(Component name, @Share("nome") LocalRef<RenderNameTagEvent> event) {
         return event.get() == null ? name : event.get().getContent();
      }
   }

   @Mixin(Minecraft.class)
   public abstract static class EmptyClicks {
      @Shadow
      public LocalPlayer player;
      @Shadow
      public HitResult hitResult;

      @Inject(
         method = "startAttack",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;resetAttackStrengthTicker()V", shift = At.Shift.AFTER)
      )
      private void neobridge$left(CallbackInfoReturnable<Boolean> cir) {
         NeoForge.EVENT_BUS.post(new PlayerInteractEvent.LeftClickEmpty(this.player));
      }

      @ModifyExpressionValue(method = "startUseItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isEmpty()Z", ordinal = 1))
      private boolean neobridge$right(boolean empty, @Local InteractionHand hand) {
         if (empty && (this.hitResult == null || this.hitResult.getType() == HitResult.Type.MISS)) {
            NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickEmpty(this.player, hand));
         }

         return empty;
      }
   }

   @Mixin(LocalPlayer.class)
   public abstract static class Movement {
      @Inject(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/Input;tick(ZF)V", shift = At.Shift.AFTER))
      private void neobridge$input(CallbackInfo ci) {
         LocalPlayer self = (LocalPlayer)(Object)this;
         NeoForge.EVENT_BUS.post(new MovementInputUpdateEvent(self, self.input));
      }
   }
}
