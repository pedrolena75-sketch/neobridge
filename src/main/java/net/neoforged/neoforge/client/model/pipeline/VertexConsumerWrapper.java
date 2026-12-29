/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.client.model.pipeline;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import net.neoforged.neoforge.client.extensions.IVertexConsumerExtension;

/** Passa tudo ao de baixo; os mods estendem-no para mudar so uma parte (a cor, a posicao...). */
public abstract class VertexConsumerWrapper implements VertexConsumer {
   protected final VertexConsumer parent;

   public VertexConsumerWrapper(VertexConsumer parent) {
      this.parent = parent;
   }

   @Override
   public VertexConsumer addVertex(float x, float y, float z) {
      this.parent.addVertex(x, y, z);
      return this;
   }

   @Override
   public VertexConsumer setColor(int r, int g, int b, int a) {
      this.parent.setColor(r, g, b, a);
      return this;
   }

   @Override
   public VertexConsumer setUv(float u, float v) {
      this.parent.setUv(u, v);
      return this;
   }

   @Override
   public VertexConsumer setUv1(int u, int v) {
      this.parent.setUv1(u, v);
      return this;
   }

   @Override
   public VertexConsumer setUv2(int u, int v) {
      this.parent.setUv2(u, v);
      return this;
   }

   @Override
   public VertexConsumer setNormal(float x, float y, float z) {
      this.parent.setNormal(x, y, z);
      return this;
   }

   public VertexConsumer misc(VertexFormatElement element, int... rawData) {
      neobridge$misc(this.parent, element, rawData);
      return this;
   }

   /** Os elementos extra so chegam a quem os sabe receber: o buffer vanilla nao tem onde os por. */
   static void neobridge$misc(VertexConsumer parent, VertexFormatElement element, int... rawData) {
      if (parent instanceof VertexConsumerWrapper wrapper) {
         wrapper.misc(element, rawData);
      } else if (parent instanceof RemappingVertexPipeline pipeline) {
         pipeline.misc(element, rawData);
      } else if (parent instanceof IVertexConsumerExtension extension) {
         extension.misc(element, rawData);
      }
   }
}
