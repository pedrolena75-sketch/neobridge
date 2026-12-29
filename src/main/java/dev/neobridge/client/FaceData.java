package dev.neobridge.client;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.neoforged.neoforge.client.model.ExtraFaceData;
import net.neoforged.neoforge.client.model.IQuadTransformer;
import net.neoforged.neoforge.client.model.QuadTransformers;
import org.jetbrains.annotations.Nullable;

/**
 * A cor e a luz que um modelo pode dar a uma face ("neoforge_data"): os LEDs das maquinas do Mekanism, as luzes do AE2. Ficam
 * nos vertices do quad, como no NeoForge. O Sodium e o Indigo ja leem a luz dai; o desenho do vanilla nao, e e put que o faz.
 */
public final class FaceData {
   private static final int LIGHT_BITS = LightTexture.pack(15, 15);

   private FaceData() {
   }

   /** Posta em BlockElementFace (FaceDataMixins). */
   public interface Holder {
      @Nullable
      ExtraFaceData neobridge$faceData();

      void neobridge$setFaceData(ExtraFaceData data);
   }

   @Nullable
   public static ExtraFaceData read(JsonObject json) {
      String key = json.has("neoforge_data") ? "neoforge_data" : json.has("forge_data") ? "forge_data" : null;
      return key == null ? null : ExtraFaceData.read(json.get(key), null);
   }

   public static void apply(@Nullable ExtraFaceData data, BakedQuad quad) {
      if (data == null) {
         return;
      }

      if (data.color() != -1) {
         QuadTransformers.applyingColor(data.color()).processInPlace(quad);
      }

      if (data.blockLight() > 0 || data.skyLight() > 0) {
         QuadTransformers.applyingLightmap(LightTexture.pack(data.blockLight(), data.skyLight())).processInPlace(quad);
      }
   }

   private static int light(BakedQuad quad, int vertex) {
      int[] vertices = quad.getVertices();
      int index = vertex * IQuadTransformer.STRIDE + IQuadTransformer.UV2;
      int light = index < vertices.length ? vertices[index] : 0;
      return (light & ~LIGHT_BITS) == 0 ? light : 0;
   }

   /** A luz do sitio e a da face: fica a mais forte. */
   public static int[] lights(BakedQuad quad, int[] lights) {
      int[] merged = lights;
      for (int i = 0; i < 4; i++) {
         int own = light(quad, i);
         if (own != 0) {
            merged = merged == lights ? lights.clone() : merged;
            merged[i] = LightTexture.pack(
               Math.max(LightTexture.block(own), LightTexture.block(lights[i])), Math.max(LightTexture.sky(own), LightTexture.sky(lights[i]))
            );
         }
      }

      return merged;
   }

   /** Desenha um quad com luz ou cor suas; false se nao tem nenhuma e o vanilla o desenha bem. */
   public static boolean put(VertexConsumer consumer, PoseStack.Pose pose, BakedQuad quad, float red, float green, float blue, float alpha, int light, int overlay) {
      int color = quad.getVertices()[IQuadTransformer.COLOR];
      // so cores opacas: ha modelos feitos em codigo que deixam a cor a 0 porque o vanilla nao a le nos itens
      boolean colored = color != -1 && color >>> 24 == 255;
      if (light(quad, 0) == 0 && !colored) {
         return false;
      }

      consumer.putBulkData(
         pose, quad, new float[]{1.0F, 1.0F, 1.0F, 1.0F}, red, green, blue, alpha, lights(quad, new int[]{light, light, light, light}), overlay, colored
      );
      return true;
   }
}
