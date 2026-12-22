package net.neoforged.neoforge.client.event;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

public abstract class RenderPlayerEvent extends PlayerEvent {
   private final PlayerRenderer renderer;
   private final float partialTick;
   private final PoseStack poseStack;
   private final MultiBufferSource multiBufferSource;
   private final int packedLight;

   protected RenderPlayerEvent(Player player, PlayerRenderer renderer, float partialTick, PoseStack poseStack, MultiBufferSource multiBufferSource, int packedLight) {
      super(player);
      this.renderer = renderer;
      this.partialTick = partialTick;
      this.poseStack = poseStack;
      this.multiBufferSource = multiBufferSource;
      this.packedLight = packedLight;
   }

   public PlayerRenderer getRenderer() {
      return this.renderer;
   }

   public float getPartialTick() {
      return this.partialTick;
   }

   public PoseStack getPoseStack() {
      return this.poseStack;
   }

   public MultiBufferSource getMultiBufferSource() {
      return this.multiBufferSource;
   }

   public int getPackedLight() {
      return this.packedLight;
   }

   public static class Pre extends RenderPlayerEvent implements ICancellableEvent {
      public Pre(Player player, PlayerRenderer renderer, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight) {
         super(player, renderer, partialTick, poseStack, buffers, packedLight);
      }
   }

   public static class Post extends RenderPlayerEvent {
      public Post(Player player, PlayerRenderer renderer, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight) {
         super(player, renderer, partialTick, poseStack, buffers, packedLight);
      }
   }
}
