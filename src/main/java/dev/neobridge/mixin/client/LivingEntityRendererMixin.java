package dev.neobridge.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.neobridge.event.BridgeEventBus;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin<T extends LivingEntity, S extends LivingEntityRenderState, M extends EntityModel<? super S>> {
   /**
    * O NeoForge acrescenta um campo partialTick ao EntityRenderState, por patch ao proprio jogo, e o
    * RenderLivingEvent dele le-o de la. No Fabric esse campo nao existe: o render(S, PoseStack, ...) do 1.21.4
    * deixou de receber o partialTick.
    *
    * <p>O extractRenderState(T, S, float) ainda o recebe, e o despachante chama sempre extract antes de render para
    * a mesma entidade, na mesma thread. Guardar aqui e le-lo no render da o mesmo valor que o patch do NeoForge.
    */
   @Unique
   private float neobridge$partialTick;

   @SuppressWarnings("unchecked")
   private LivingEntityRenderer<T, S, M> neobridge$self() {
      return (LivingEntityRenderer<T, S, M>)(Object)this;
   }

   @Inject(
      method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
      at = @At("TAIL")
   )
   private void neobridge$guardaPartialTick(T entity, S renderState, float partialTick, CallbackInfo ci) {
      this.neobridge$partialTick = partialTick;
   }

   @Inject(
      method = "render(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
      at = @At("HEAD"),
      cancellable = true
   )
   private void neobridge$renderPre(S renderState, PoseStack poseStack, MultiBufferSource buffers, int light, CallbackInfo ci) {
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (bus.hasListeners(RenderLivingEvent.Pre.class)
         && bus.post(new RenderLivingEvent.Pre<>(renderState, this.neobridge$self(), this.neobridge$partialTick, poseStack, buffers, light)).isCanceled()) {
         ci.cancel();
      }
   }

   @Inject(
      method = "render(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
      at = @At("RETURN")
   )
   private void neobridge$renderPost(S renderState, PoseStack poseStack, MultiBufferSource buffers, int light, CallbackInfo ci) {
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (bus.hasListeners(RenderLivingEvent.Post.class)) {
         bus.post(new RenderLivingEvent.Post<>(renderState, this.neobridge$self(), this.neobridge$partialTick, poseStack, buffers, light));
      }
   }
}
