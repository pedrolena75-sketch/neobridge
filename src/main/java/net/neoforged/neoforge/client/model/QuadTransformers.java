package net.neoforged.neoforge.client.model;

import net.minecraft.client.renderer.LightTexture;

public final class QuadTransformers {
   private static final IQuadTransformer EMPTY = quad -> {
   };
   private static final IQuadTransformer MAX_EMISSIVITY = applyingLightmap(LightTexture.FULL_BRIGHT);

   private QuadTransformers() {
   }

   public static IQuadTransformer empty() {
      return EMPTY;
   }

   public static IQuadTransformer settingMaxEmissivity() {
      return MAX_EMISSIVITY;
   }

   public static IQuadTransformer settingEmissivity(int emissivity) {
      return emissivity == 0 ? EMPTY : applyingLightmap(LightTexture.pack(emissivity, emissivity));
   }

   public static IQuadTransformer applyingLightmap(int lightmap) {
      return quad -> {
         int[] vertices = quad.getVertices();
         for (int i = 0; i < 4; i++) {
            vertices[i * IQuadTransformer.STRIDE + IQuadTransformer.UV2] = lightmap;
         }
      };
   }

   public static IQuadTransformer applyingColor(int color) {
      return quad -> {
         int[] vertices = quad.getVertices();
         int abgr = (color & 0xFF00FF00) | ((color >> 16) & 0xFF) | ((color & 0xFF) << 16);
         for (int i = 0; i < 4; i++) {
            vertices[i * IQuadTransformer.STRIDE + IQuadTransformer.COLOR] = abgr;
         }
      };
   }
}
