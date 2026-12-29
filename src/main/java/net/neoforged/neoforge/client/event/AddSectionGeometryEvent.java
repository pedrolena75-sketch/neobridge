/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.client.event;

import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.model.lighting.LightPipelineAwareModelBlockRenderer;
import net.neoforged.neoforge.client.model.lighting.QuadLighter;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.Event;

/** Geometria extra de uma seccao de 16x16x16: e assim que os DynamiDucts desenham os tubos (ver SectionGeometry). */
public class AddSectionGeometryEvent extends Event {
   private final List<AddSectionGeometryEvent.AdditionalSectionRenderer> renderers = new ArrayList<>();
   private final BlockPos sectionOrigin;
   private final Level level;

   public AddSectionGeometryEvent(BlockPos sectionOrigin, Level level) {
      this.sectionOrigin = sectionOrigin;
      this.level = level;
   }

   public void addRenderer(AddSectionGeometryEvent.AdditionalSectionRenderer renderer) {
      this.renderers.add(renderer);
   }

   public List<AddSectionGeometryEvent.AdditionalSectionRenderer> getAdditionalRenderers() {
      return List.copyOf(this.renderers);
   }

   public BlockPos getSectionOrigin() {
      return this.sectionOrigin;
   }

   public Level getLevel() {
      return this.level;
   }

   @FunctionalInterface
   public interface AdditionalSectionRenderer {
      void render(AddSectionGeometryEvent.SectionRenderingContext context);
   }

   public static final class SectionRenderingContext {
      private final Function<RenderType, VertexConsumer> getOrCreateLayer;
      private final BlockAndTintGetter region;
      private final PoseStack poseStack;

      public SectionRenderingContext(Function<RenderType, VertexConsumer> getOrCreateLayer, BlockAndTintGetter region, PoseStack poseStack) {
         this.getOrCreateLayer = getOrCreateLayer;
         this.region = region;
         this.poseStack = poseStack;
      }

      public VertexConsumer getOrCreateChunkBuffer(RenderType type) {
         return this.getOrCreateLayer.apply(type);
      }

      public PoseStack getPoseStack() {
         return this.poseStack;
      }

      public BlockAndTintGetter getRegion() {
         return this.region;
      }

        /**
         * @param smooth whether a lighter for "smooth"/"ambient occlusion" lighting should be returned rather than a
         *               "flat" one
         * @return a quad lighter usable on the current thread
         */
        public QuadLighter getQuadLighter(boolean smooth) {
            final var renderer = (LightPipelineAwareModelBlockRenderer) Minecraft.getInstance().getBlockRenderer().getModelRenderer();
            return renderer.getQuadLighter(smooth);
        }
}
}
