/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.client.model.pipeline;

import com.mojang.blaze3d.vertex.VertexFormatElement;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.client.model.IQuadTransformer;

/** VertexConsumer que monta um BakedQuad (4 vertices no formato de bloco). */
public class QuadBakingVertexConsumer implements VertexConsumer {
   private final int[] quadData = new int[IQuadTransformer.STRIDE * 4];
   private int vertexIndex = -1;
   private int tintIndex = -1;
   private Direction direction = Direction.DOWN;
   private TextureAtlasSprite sprite;
   private boolean shade = true;
   private int lightEmission;

   @Override
   public VertexConsumer addVertex(float x, float y, float z) {
      this.vertexIndex++;
      if (this.vertexIndex > 3) {
         throw new IllegalStateException("QuadBakingVertexConsumer aceita so 4 vertices; chame bakeQuad()");
      }

      int offset = this.vertexIndex * IQuadTransformer.STRIDE + IQuadTransformer.POSITION;
      this.quadData[offset] = Float.floatToRawIntBits(x);
      this.quadData[offset + 1] = Float.floatToRawIntBits(y);
      this.quadData[offset + 2] = Float.floatToRawIntBits(z);
      this.setOverlay(OverlayTexture.NO_OVERLAY);
      this.setColor(-1);
      return this;
   }

   @Override
   public VertexConsumer setColor(int r, int g, int b, int a) {
      this.quadData[this.vertexIndex * IQuadTransformer.STRIDE + IQuadTransformer.COLOR] = (a & 0xFF) << 24 | (b & 0xFF) << 16 | (g & 0xFF) << 8 | r & 0xFF;
      return this;
   }

   @Override
   public VertexConsumer setUv(float u, float v) {
      int offset = this.vertexIndex * IQuadTransformer.STRIDE + IQuadTransformer.UV0;
      this.quadData[offset] = Float.floatToRawIntBits(u);
      this.quadData[offset + 1] = Float.floatToRawIntBits(v);
      return this;
   }

   /**
    * Os quads de bloco nao guardam overlay. Antes escrevia-se no v da textura: um mod que chamasse setOverlay depois
    * de setUv (como faz o addVertex com tudo de uma vez) ficava com a textura errada.
    */
   @Override
   public VertexConsumer setUv1(int u, int v) {
      return this;
   }

   @Override
   public VertexConsumer setUv2(int u, int v) {
      this.quadData[this.vertexIndex * IQuadTransformer.STRIDE + IQuadTransformer.UV2] = u & 0xFFFF | (v & 0xFFFF) << 16;
      return this;
   }

   @Override
   public VertexConsumer setNormal(float x, float y, float z) {
      this.quadData[this.vertexIndex * IQuadTransformer.STRIDE + IQuadTransformer.NORMAL] = ((int)(x * 127.0F) & 0xFF)
         | ((int)(y * 127.0F) & 0xFF) << 8
         | ((int)(z * 127.0F) & 0xFF) << 16;
      return this;
   }

   public void setTintIndex(int tintIndex) {
      this.tintIndex = tintIndex;
   }

   public void setDirection(Direction direction) {
      this.direction = direction;
   }

   public void setSprite(TextureAtlasSprite sprite) {
      this.sprite = sprite;
   }

   public void setShade(boolean shade) {
      this.shade = shade;
   }

   public void setHasAmbientOcclusion(boolean hasAmbientOcclusion) {
   }

   public void setLightEmission(int lightEmission) {
      this.lightEmission = lightEmission;
   }

   public BakedQuad bakeQuad() {
      if (this.vertexIndex != 3) {
         throw new IllegalStateException("Quad incompleto: " + (this.vertexIndex + 1) + " vertices");
      }

      BakedQuad quad = new BakedQuad(this.quadData.clone(), this.tintIndex, this.direction, this.sprite, this.shade, this.lightEmission);
      this.vertexIndex = -1;
      java.util.Arrays.fill(this.quadData, 0);
      return quad;
   }
}
