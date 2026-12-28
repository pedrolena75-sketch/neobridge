package dev.neobridge.mixin.client.event;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.neobridge.event.BridgeEventBus;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** No 1.21.4 o PlayerRenderer deixou de ter render proprio: acrescenta-se um, como faz o patch do NeoForge. */
@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererMixin extends LivingEntityRenderer<AbstractClientPlayer, PlayerRenderState, PlayerModel> {
   /** O NeoForge poe o partialTick no estado; aqui guarda-se no extract, que corre sempre antes do render. */
   @Unique
   private float neobridge$playerPartialTick;

   protected PlayerRendererMixin(EntityRendererProvider.Context context, PlayerModel model, float shadowRadius) {
      super(context, model, shadowRadius);
   }

   @Inject(
      method = "extractRenderState(Lnet/minecraft/client/player/AbstractClientPlayer;Lnet/minecraft/client/renderer/entity/state/PlayerRenderState;F)V",
      at = @At("TAIL")
   )
   private void neobridge$keepPartialTick(AbstractClientPlayer player, PlayerRenderState state, float partialTick, CallbackInfo ci) {
      this.neobridge$playerPartialTick = partialTick;
   }

   @Override
   public void render(PlayerRenderState state, PoseStack poseStack, MultiBufferSource buffers, int light) {
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      PlayerRenderer self = (PlayerRenderer)(Object)this;
      float partialTick = this.neobridge$playerPartialTick;
      if (bus.hasListeners(RenderPlayerEvent.Pre.class)
         && bus.post(new RenderPlayerEvent.Pre(state, self, partialTick, poseStack, buffers, light)).isCanceled()) {
         return;
      }

      super.render(state, poseStack, buffers, light);
      if (bus.hasListeners(RenderPlayerEvent.Post.class)) {
         bus.post(new RenderPlayerEvent.Post(state, self, partialTick, poseStack, buffers, light));
      }
   }
}
