/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 *
 * Portado da fonte do NeoForge 1.21.4. A forma do evento mudou face ao 1.21.1:
 * leva o estado de render em vez da entidade, porque o render passou a receber
 * so o estado.
 */

package net.neoforged.neoforge.client.event;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

public abstract class RenderLivingEvent<T extends LivingEntity, S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends Event {
   private final S renderState;
   private final LivingEntityRenderer<T, S, M> renderer;
   private final float partialTick;
   private final PoseStack poseStack;
   private final MultiBufferSource multiBufferSource;
   private final int packedLight;

   protected RenderLivingEvent(
      S renderState, LivingEntityRenderer<T, S, M> renderer, float partialTick, PoseStack poseStack, MultiBufferSource multiBufferSource, int packedLight
   ) {
      this.renderState = renderState;
      this.renderer = renderer;
      this.partialTick = partialTick;
      this.poseStack = poseStack;
      this.multiBufferSource = multiBufferSource;
      this.packedLight = packedLight;
   }

   public S getRenderState() {
      return this.renderState;
   }

   public LivingEntityRenderer<T, S, M> getRenderer() {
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

   public static class Pre<T extends LivingEntity, S extends LivingEntityRenderState, M extends EntityModel<? super S>>
      extends RenderLivingEvent<T, S, M>
      implements ICancellableEvent {
      public Pre(S renderState, LivingEntityRenderer<T, S, M> renderer, float partialTick, PoseStack poseStack, MultiBufferSource multiBufferSource, int packedLight) {
         super(renderState, renderer, partialTick, poseStack, multiBufferSource, packedLight);
      }
   }

   public static class Post<T extends LivingEntity, S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends RenderLivingEvent<T, S, M> {
      public Post(S renderState, LivingEntityRenderer<T, S, M> renderer, float partialTick, PoseStack poseStack, MultiBufferSource multiBufferSource, int packedLight) {
         super(renderState, renderer, partialTick, poseStack, multiBufferSource, packedLight);
      }
   }
}
