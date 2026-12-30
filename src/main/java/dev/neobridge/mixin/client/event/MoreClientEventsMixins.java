package dev.neobridge.mixin.client.event;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.neobridge.event.BridgeEventBus;
import java.io.File;
import java.util.function.Consumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastManager;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.ItemFrameRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.ItemFrameRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.event.AddAttributeTooltipsEvent;
import net.neoforged.neoforge.client.event.GatherSkippedAttributeTooltipsEvent;
import net.neoforged.neoforge.client.event.RenderArmEvent;
import net.neoforged.neoforge.client.event.RenderItemInFrameEvent;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.client.event.ScreenshotEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.extensions.IEntityExtension;
import net.neoforged.neoforge.common.util.AttributeTooltipContext;
import net.neoforged.neoforge.common.util.AttributeUtil;
import net.neoforged.neoforge.fluids.FluidType;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Mais eventos so do cliente, nos sitios em que o NeoForge os dispara. */
public final class MoreClientEventsMixins {
   private MoreClientEventsMixins() {
   }

   @Mixin(Minecraft.class)
   public abstract static class Clicks {
      @Shadow
      public LocalPlayer player;
      @Shadow
      public HitResult hitResult;

      @ModifyExpressionValue(method = "startAttack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/HitResult;getType()Lnet/minecraft/world/phys/HitResult$Type;"))
      private HitResult.Type neobridge$leftClickEmpty(HitResult.Type type) {
         if (type == HitResult.Type.MISS) {
            CommonHooks.onEmptyLeftClick(this.player);
         }

         return type;
      }

      @ModifyExpressionValue(method = "startUseItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isEmpty()Z", ordinal = 1))
      private boolean neobridge$rightClickEmpty(boolean empty, @Local InteractionHand hand) {
         if (empty && (this.hitResult == null || this.hitResult.getType() == HitResult.Type.MISS)) {
            CommonHooks.onEmptyClick(this.player, hand);
         }

         return empty;
      }
   }

   @Mixin(Screenshot.class)
   public abstract static class Screenshots {
      @Inject(method = "method_1661", at = @At("HEAD"), cancellable = true)
      private static void neobridge$screenshot(NativeImage image, File file, Consumer<Component> feedback, CallbackInfo ci, @Local(argsOnly = true) LocalRef<File> target) {
         if (!BridgeEventBus.heard(ScreenshotEvent.class)) {
            return;
         }

         ScreenshotEvent event = ClientHooks.onScreenshot(image, file);
         if (event.isCanceled()) {
            feedback.accept(event.getCancelMessage());
            image.close();
            ci.cancel();
         } else {
            target.set(event.getScreenshotFile());
            if (event.getResultMessage() != null) {
               feedback.accept(event.getResultMessage());
            }
         }
      }
   }

   @Mixin(EntityRenderer.class)
   public abstract static class NameTags<T extends Entity, S extends EntityRenderState> {
      @Shadow
      protected abstract Component getNameTag(T entity);

      @WrapOperation(
         method = "extractRenderState",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;shouldShowName(Lnet/minecraft/world/entity/Entity;D)Z")
      )
      private boolean neobridge$canRender(
         EntityRenderer<T, S> self, Entity entity, double distance, Operation<Boolean> original, @Local(argsOnly = true) S state, @Local(argsOnly = true) float partialTick,
         @Share("nome") LocalRef<Component> name
      ) {
         boolean shows = original.call(self, entity, distance);
         if (!BridgeEventBus.heard(RenderNameTagEvent.CanRender.class)) {
            return shows;
         }

         @SuppressWarnings("unchecked")
         RenderNameTagEvent.CanRender event = new RenderNameTagEvent.CanRender(entity, state, this.getNameTag((T)entity), self, partialTick);
         NeoForge.EVENT_BUS.post(event);
         name.set(event.getContent());
         return event.canRender().isTrue() || event.canRender().isDefault() && shows;
      }

      @ModifyExpressionValue(
         method = "extractRenderState",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;getNameTag(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/network/chat/Component;")
      )
      private Component neobridge$content(Component original, @Share("nome") LocalRef<Component> name) {
         return name.get() != null ? name.get() : original;
      }

      @WrapOperation(
         method = "render",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;renderNameTag(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lnet/minecraft/network/chat/Component;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V")
      )
      private void neobridge$doRender(
         EntityRenderer<T, S> self, EntityRenderState state, Component name, PoseStack poseStack, MultiBufferSource buffers, int light, Operation<Void> original
      ) {
         if (BridgeEventBus.heard(net.neoforged.neoforge.client.event.ForgeRenderNameTagEvent.class)) {
            // shortcut: so corre para quem ja tem nome a vista; no Forge o ALLOW mostra tambem o de quem nao tem
            var forge = NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.client.event.ForgeRenderNameTagEvent(
               state, name, self, poseStack, buffers, light, Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true)
            ));
            if (forge.neobridge$getResult() == net.neoforged.bus.api.Event.Result.DENY) {
               return;
            }

            name = forge.getContent();
         }

         if (!BridgeEventBus.heard(RenderNameTagEvent.DoRender.class)
            || !NeoForge.EVENT_BUS.post(new RenderNameTagEvent.DoRender(state, name, self, poseStack, buffers, light, Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true))).isCanceled()) {
            original.call(self, state, name, poseStack, buffers, light);
         }
      }
   }

   @Mixin(PlayerRenderer.class)
   public abstract static class Arms {
      @WrapOperation(
         method = {"renderRightHand", "renderLeftHand"},
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/player/PlayerRenderer;renderHand(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/resources/ResourceLocation;Lnet/minecraft/client/model/geom/ModelPart;Z)V")
      )
      private void neobridge$arm(
         PlayerRenderer self, PoseStack poseStack, MultiBufferSource buffers, int light, ResourceLocation skin, ModelPart arm, boolean sleeve, Operation<Void> original
      ) {
         HumanoidArm side = arm == self.getModel().rightArm ? HumanoidArm.RIGHT : HumanoidArm.LEFT;
         if (!BridgeEventBus.heard(RenderArmEvent.class)
            || !ClientHooks.renderSpecificFirstPersonArm(poseStack, buffers, light, Minecraft.getInstance().player, side)) {
            original.call(self, poseStack, buffers, light, skin, arm, sleeve);
         }
      }
   }

   @Mixin(FogRenderer.class)
   public abstract static class FogColors {
      @ModifyReturnValue(method = "computeFogColor", at = @At("RETURN"))
      private static Vector4f neobridge$fogColor(
         Vector4f color, @Local(argsOnly = true) Camera camera, @Local(argsOnly = true, ordinal = 0) float partialTick, @Local(argsOnly = true) ClientLevel level,
         @Local(argsOnly = true) int renderDistance, @Local(argsOnly = true, ordinal = 1) float darken
      ) {
         return ClientHooks.getFogColor(camera, partialTick, level, renderDistance, darken, color.x(), color.y(), color.z());
      }
   }

   @Mixin(GameRenderer.class)
   public abstract static class Fovs {
      @ModifyReturnValue(method = "getFov", at = @At("RETURN"))
      private float neobridge$fov(float fov, @Local(argsOnly = true) Camera camera, @Local(argsOnly = true) float partialTick, @Local(argsOnly = true) boolean configured) {
         return BridgeEventBus.heard(ViewportEvent.ComputeFov.class) ? ClientHooks.getFieldOfView((GameRenderer)(Object)this, camera, partialTick, fov, configured) : fov;
      }
   }

   @Mixin(ToastManager.class)
   public abstract static class Toasts {
      @Inject(method = "addToast", at = @At("HEAD"), cancellable = true)
      private void neobridge$toast(Toast toast, CallbackInfo ci) {
         if (ClientHooks.onToastAdd(toast)) {
            ci.cancel();
         }
      }
   }

   @Mixin(PlayerInfo.class)
   public abstract static class GameTypes {
      @Shadow
      public abstract GameType getGameMode();

      @Inject(method = "setGameMode", at = @At("HEAD"))
      private void neobridge$gameType(GameType type, CallbackInfo ci) {
         ClientHooks.onClientChangeGameType((PlayerInfo)(Object)this, this.getGameMode(), type);
      }
   }

   @Mixin(LocalPlayer.class)
   public abstract static class Movement {
      @Shadow
      public ClientInput input;

      @Inject(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/ClientInput;tick()V", shift = At.Shift.AFTER))
      private void neobridge$input(CallbackInfo ci) {
         ClientHooks.onMovementInputUpdate((LocalPlayer)(Object)this, this.input);
      }
   }

   @Mixin(ItemFrameRenderer.class)
   public abstract static class FramedItems {
      @WrapOperation(
         method = "render(Lnet/minecraft/client/renderer/entity/state/ItemFrameRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V")
      )
      private void neobridge$framed(
         ItemStackRenderState item, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay, Operation<Void> original, @Local(argsOnly = true) ItemFrameRenderState state
      ) {
         if (!NeoForge.EVENT_BUS.post(new RenderItemInFrameEvent(state, (ItemFrameRenderer<?>)(Object)this, poseStack, buffers, light)).isCanceled()) {
            original.call(item, poseStack, buffers, light, overlay);
         }
      }
   }

   @Mixin(ScreenEffectRenderer.class)
   public abstract static class ScreenEffects {
      @WrapWithCondition(
         method = "renderScreenEffect",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;renderWater(Lnet/minecraft/client/Minecraft;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;)V")
      )
      private static boolean neobridge$water(Minecraft minecraft, PoseStack poseStack, MultiBufferSource buffers) {
         return !ClientHooks.renderWaterOverlay(minecraft.player, poseStack);
      }

      @ModifyExpressionValue(method = "renderScreenEffect", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isEyeInFluid(Lnet/minecraft/tags/TagKey;)Z"))
      private static boolean neobridge$modFluid(
         boolean water, @Local(argsOnly = true) Minecraft minecraft, @Local(argsOnly = true) PoseStack poseStack, @Local(argsOnly = true) MultiBufferSource buffers
      ) {
         if (!water) {
            FluidType type = ((IEntityExtension)minecraft.player).getEyeInFluidType();
            if (!type.isAir()) {
               IClientFluidTypeExtensions.of(type).renderOverlay(minecraft, poseStack, buffers);
            }
         }

         return water;
      }

      @WrapWithCondition(
         method = "renderScreenEffect",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;renderFire(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;)V")
      )
      private static boolean neobridge$fire(PoseStack poseStack, MultiBufferSource buffers) {
         return !ClientHooks.renderFireOverlay(Minecraft.getInstance().player, poseStack);
      }
   }

   @Mixin(ItemStack.class)
   public abstract static class AttributeTooltips {
      /** O texto do NeoForge: com percentagens, os atributos que o item so da em codigo (EvilCraft), e os mods a esconder ou acrescentar. */
      @WrapOperation(
         method = "getTooltipLines",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;addAttributeTooltips(Ljava/util/function/Consumer;Lnet/minecraft/world/entity/player/Player;)V")
      )
      private void neobridge$attributes(
         ItemStack self, Consumer<Component> lines, Player player, Operation<Void> original, @Local(argsOnly = true) Item.TooltipContext context, @Local(argsOnly = true) TooltipFlag flag
      ) {
         AttributeUtil.addAttributeTooltips(self, lines, AttributeTooltipContext.of(player, context, flag));
      }
   }
}
