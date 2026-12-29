package dev.neobridge.mixin.client.event;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.gui.Gui;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.player.PlayerHeartTypeEvent;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.neobridge.client.ClientRenderBridge;
import dev.neobridge.compat.client.ModelExt;
import dev.neobridge.event.BridgeEventBus;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.model.SkullModelBase;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.event.CalculateDetachedCameraDistanceEvent;
import net.neoforged.neoforge.client.event.CalculatePlayerTurnEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Ganchos de cliente do NeoForge que existiam mas ninguem chamava. */
public final class MissedClientEventMixins {
   private MissedClientEventMixins() {
   }

   @Mixin(targets = "net.minecraft.client.gui.Gui$HeartType")
   public abstract static class Hearts {
      @ModifyReturnValue(method = "forPlayer", at = @At("RETURN"))
      private static Gui.HeartType neobridge$heart(Gui.HeartType type, Player player) {
         return BridgeEventBus.heard(PlayerHeartTypeEvent.class) ? EventHooks.firePlayerHeartTypeEvent(player, type) : type;
      }
   }

   @Mixin(Camera.class)
   public abstract static class Distance {
      /** A distancia ja vem vezes a escala da entidade; o evento quer as duas a parte. */
      @WrapOperation(method = "setup", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;getMaxZoom(F)F"))
      private float neobridge$distance(Camera self, float distance, Operation<Float> original, @Local(argsOnly = true) Entity entity, @Local(argsOnly = true, ordinal = 1) boolean flipped) {
         if (!BridgeEventBus.heard(CalculateDetachedCameraDistanceEvent.class)) {
            return original.call(self, distance);
         }

         float scale = entity instanceof LivingEntity living ? living.getScale() : 1.0F;
         return original.call(self, ClientHooks.getDetachedCameraDistance(self, flipped, scale, distance / scale) * scale);
      }
   }

   @Mixin(MouseHandler.class)
   public abstract static class Turn {
      @Unique
      private CalculatePlayerTurnEvent neobridge$turn;

      @ModifyExpressionValue(method = "turnPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/OptionInstance;get()Ljava/lang/Object;", ordinal = 0))
      private Object neobridge$sensitivity(Object sensitivity) {
         this.neobridge$turn = BridgeEventBus.heard(CalculatePlayerTurnEvent.class)
            ? ClientHooks.getTurnPlayerValues((Double)sensitivity, Minecraft.getInstance().options.smoothCamera)
            : null;
         return this.neobridge$turn == null ? sensitivity : (Object)this.neobridge$turn.getMouseSensitivity();
      }

      @ModifyExpressionValue(method = "turnPlayer", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Options;smoothCamera:Z"))
      private boolean neobridge$cinematic(boolean smooth) {
         return this.neobridge$turn == null ? smooth : this.neobridge$turn.getCinematicCameraEnabled();
      }
   }

   @Mixin(Minecraft.class)
   public abstract static class Pause {
      @Shadow
      private volatile boolean pause;

      @WrapOperation(method = "runTick", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;pause:Z", opcode = org.objectweb.asm.Opcodes.PUTFIELD))
      private void neobridge$pause(Minecraft self, boolean pause, Operation<Void> original) {
         if (pause == this.pause) {
            original.call(self, pause);
         } else if (!ClientHooks.onClientPauseChangePre(pause)) {
            original.call(self, pause);
            ClientHooks.onClientPauseChangePost(pause);
         }
      }
   }

   @Mixin(LivingEntityRenderer.class)
   public abstract static class Nameplate {
      /** O atributo neoforge:nametag_distance: ate onde se ve o nome de quem se agacha (no jogo, 32 blocos fixos). */
      @ModifyExpressionValue(
         method = "shouldShowName(Lnet/minecraft/world/entity/LivingEntity;D)Z",
         at = @At(value = "CONSTANT", args = "doubleValue=1024.0")
      )
      private double neobridge$distance(double vanilla, @Local(argsOnly = true) LivingEntity entity) {
         if (!entity.getAttributes().hasAttribute(NeoForgeMod.NAMETAG_DISTANCE)) {
            return vanilla;
         }

         double blocks = entity.getAttributeValue(NeoForgeMod.NAMETAG_DISTANCE);
         return Math.nextUp(blocks * blocks);
      }
   }

   @Mixin(LevelRenderer.class)
   public abstract static class Outline {
      @Shadow
      private ClientLevel level;

      /** A moldura de um bloco vai com os translucidos se alguma camada do modelo o for, e nao so a do bloco. */
      @ModifyExpressionValue(method = "renderBlockOutline", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/RenderType;sortOnUpload()Z"))
      private boolean neobridge$translucent(boolean sorted, @Local BlockPos pos, @Local BlockState state) {
         if (sorted) {
            return true;
         }

         var model = Minecraft.getInstance().getBlockRenderer().getBlockModel(state);
         ChunkRenderTypeSet types = ModelExt.getRenderTypes(model, state, RandomSource.create(42L), ModelExt.levelModelData(this.level, pos));
         return types.contains(RenderType.translucent()) || types.contains(RenderType.tripwire());
      }
   }

   @Mixin(LevelRenderer.class)
   public abstract static class Visible {
      @Shadow
      private net.minecraft.client.renderer.culling.Frustum cullingFrustum;
      @Shadow
      private net.minecraft.client.renderer.culling.Frustum capturedFrustum;

      /** So se desenha o que a caixa do renderer (getRenderBoundingBox) tem dentro do campo de visao. */
      @WrapOperation(
         method = "renderBlockEntities",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/blockentity/BlockEntityRenderDispatcher;render(Lnet/minecraft/world/level/block/entity/BlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;)V")
      )
      private void neobridge$visible(
         net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher dispatcher, net.minecraft.world.level.block.entity.BlockEntity blockEntity, float partialTick,
         com.mojang.blaze3d.vertex.PoseStack pose, net.minecraft.client.renderer.MultiBufferSource buffers, Operation<Void> original
      ) {
         var frustum = this.capturedFrustum != null ? this.capturedFrustum : this.cullingFrustum;
         if (frustum == null || ClientHooks.isBlockEntityRendererVisible(dispatcher, blockEntity, frustum)) {
            original.call(dispatcher, blockEntity, partialTick, pose, buffers);
         }
      }
   }

   /** A linha sai da mao que tem a cana, tambem com canas de mods que nao herdam da do jogo. */
   @Mixin(net.minecraft.client.renderer.entity.FishingHookRenderer.class)
   public abstract static class FishingLine {
      @Inject(method = "getHoldingArm", at = @At("HEAD"), cancellable = true)
      private static void neobridge$rod(net.minecraft.world.entity.player.Player player, CallbackInfoReturnable<net.minecraft.world.entity.HumanoidArm> cir) {
         if (((net.neoforged.neoforge.common.extensions.IItemStackExtension)(Object)player.getMainHandItem()).canPerformAction(net.neoforged.neoforge.common.ItemAbilities.FISHING_ROD_CAST)) {
            cir.setReturnValue(player.getMainArm());
         }
      }
   }

   /** Uma caixa infinita esta sempre a vista; a conta do jogo com infinitos falha em certos angulos e o raio desaparecia. */
   @Mixin(net.minecraft.client.renderer.culling.Frustum.class)
   public abstract static class InfiniteBoxes {
      @Inject(method = "isVisible", at = @At("HEAD"), cancellable = true)
      private void neobridge$infinite(net.minecraft.world.phys.AABB box, CallbackInfoReturnable<Boolean> cir) {
         if (Double.isInfinite(box.minX) && Double.isInfinite(box.minY) && Double.isInfinite(box.minZ)
            && Double.isInfinite(box.maxX) && Double.isInfinite(box.maxY) && Double.isInfinite(box.maxZ)) {
            cir.setReturnValue(true);
         }
      }
   }

   @Mixin(SkullBlockRenderer.class)
   public abstract static class Skulls {
      @Inject(method = "createModel", at = @At("RETURN"), cancellable = true)
      private static void neobridge$modded(EntityModelSet models, SkullBlock.Type type, CallbackInfoReturnable<SkullModelBase> cir) {
         if (cir.getReturnValue() == null && ClientRenderBridge.SKULLS.get(type) != null) {
            cir.setReturnValue(ClientRenderBridge.SKULLS.get(type).apply(models));
         }
      }
   }
}
