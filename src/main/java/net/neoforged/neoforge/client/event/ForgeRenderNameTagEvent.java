/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.event;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.Event;

/** O RenderNameTagEvent do Forge, que e um so; o NeoForge partiu-o em dois (CanRender e DoRender). */
@Event.HasResult
public class ForgeRenderNameTagEvent extends Event {
   private final EntityRenderState state;
   private final Component originalContent;
   private Component content;
   private final EntityRenderer<?, ?> renderer;
   private final PoseStack poseStack;
   private final MultiBufferSource buffers;
   private final int light;
   private final float partialTick;

   public ForgeRenderNameTagEvent(
      EntityRenderState state, Component content, EntityRenderer<?, ?> renderer, PoseStack poseStack, MultiBufferSource buffers, int light, float partialTick
   ) {
      this.state = state;
      this.originalContent = content;
      this.content = content;
      this.renderer = renderer;
      this.poseStack = poseStack;
      this.buffers = buffers;
      this.light = light;
      this.partialTick = partialTick;
   }

   public EntityRenderState getState() {
      return this.state;
   }

   public Component getContent() {
      return this.content;
   }

   public void setContent(Component content) {
      this.content = content;
   }

   public Component getOriginalContent() {
      return this.originalContent;
   }

   public EntityRenderer<?, ?> getEntityRenderer() {
      return this.renderer;
   }

   public PoseStack getPoseStack() {
      return this.poseStack;
   }

   public MultiBufferSource getMultiBufferSource() {
      return this.buffers;
   }

   public int getPackedLight() {
      return this.light;
   }

   public float getPartialTick() {
      return this.partialTick;
   }
}
