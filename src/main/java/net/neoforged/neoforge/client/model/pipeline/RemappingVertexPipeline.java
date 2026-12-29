/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.client.model.pipeline;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import java.util.HashMap;
import java.util.Map;
import org.joml.Vector3f;

/** Guarda um vertice e, no endVertex, entrega-o pela ordem do formato de destino, so com o que esse formato tem. */
public class RemappingVertexPipeline implements VertexConsumer {
   private static final int[] EMPTY_INT_ARRAY = new int[0];
   private final VertexConsumer parent;
   private final VertexFormat targetFormat;
   private final Vector3f position = new Vector3f();
   private final Vector3f normal = new Vector3f();
   private final int[] color = {255, 255, 255, 255};
   private final float[] uv0 = {0.0F, 0.0F};
   private final int[] uv1 = {0, 10};
   private final int[] uv2 = {0, 0};
   private final Map<VertexFormatElement, int[]> misc = new HashMap<>();

   public RemappingVertexPipeline(VertexConsumer parent, VertexFormat targetFormat) {
      this.parent = parent;
      this.targetFormat = targetFormat;
   }

   @Override
   public VertexConsumer addVertex(float x, float y, float z) {
      this.position.set(x, y, z);
      return this;
   }

   @Override
   public VertexConsumer setNormal(float x, float y, float z) {
      this.normal.set(x, y, z);
      return this;
   }

   @Override
   public VertexConsumer setColor(int r, int g, int b, int a) {
      this.color[0] = r;
      this.color[1] = g;
      this.color[2] = b;
      this.color[3] = a;
      return this;
   }

   @Override
   public VertexConsumer setUv(float u, float v) {
      this.uv0[0] = u;
      this.uv0[1] = v;
      return this;
   }

   @Override
   public VertexConsumer setUv1(int u, int v) {
      this.uv1[0] = u;
      this.uv1[1] = v;
      return this;
   }

   @Override
   public VertexConsumer setUv2(int u, int v) {
      this.uv2[0] = u;
      this.uv2[1] = v;
      return this;
   }

   public VertexConsumer misc(VertexFormatElement element, int... rawData) {
      if (this.targetFormat.contains(element)) {
         this.misc.put(element, rawData.clone());
      }
      return this;
   }

   public void endVertex() {
      for (VertexFormatElement element : this.targetFormat.getElements()) {
         if (element == VertexFormatElement.POSITION) {
            this.parent.addVertex(this.position.x, this.position.y, this.position.z);
         } else if (element == VertexFormatElement.NORMAL) {
            this.parent.setNormal(this.normal.x, this.normal.y, this.normal.z);
         } else if (element == VertexFormatElement.COLOR) {
            this.parent.setColor(this.color[0], this.color[1], this.color[2], this.color[3]);
         } else if (element == VertexFormatElement.UV0) {
            this.parent.setUv(this.uv0[0], this.uv0[1]);
         } else if (element == VertexFormatElement.UV1) {
            this.parent.setUv1(this.uv1[0], this.uv1[1]);
         } else if (element == VertexFormatElement.UV2) {
            this.parent.setUv2(this.uv2[0], this.uv2[1]);
         } else {
            VertexConsumerWrapper.neobridge$misc(this.parent, element, this.misc.getOrDefault(element, EMPTY_INT_ARRAY));
         }
      }
   }
}
