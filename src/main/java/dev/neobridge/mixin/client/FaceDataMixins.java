package dev.neobridge.mixin.client;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.neobridge.client.FaceData;
import java.lang.reflect.Type;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockElementRotation;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.client.model.ExtraFaceData;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** "neoforge_data" nas faces dos modelos: ver FaceData. */
public final class FaceDataMixins {
   private FaceDataMixins() {
   }

   @Mixin(BlockElementFace.class)
   public abstract static class Face implements FaceData.Holder {
      @Unique
      private ExtraFaceData neobridge$data;

      @Override
      public ExtraFaceData neobridge$faceData() {
         return this.neobridge$data;
      }

      @Override
      public void neobridge$setFaceData(ExtraFaceData data) {
         this.neobridge$data = data;
      }
   }

   @Mixin(BlockElementFace.Deserializer.class)
   public abstract static class ReadFace {
      @Inject(
         method = "deserialize(Lcom/google/gson/JsonElement;Ljava/lang/reflect/Type;Lcom/google/gson/JsonDeserializationContext;)Lnet/minecraft/client/renderer/block/model/BlockElementFace;",
         at = @At("RETURN")
      )
      private void neobridge$read(JsonElement json, Type type, JsonDeserializationContext context, CallbackInfoReturnable<BlockElementFace> cir) {
         ((FaceData.Holder)(Object)cir.getReturnValue()).neobridge$setFaceData(FaceData.read(json.getAsJsonObject()));
      }
   }

   @Mixin(BlockElement.Deserializer.class)
   public abstract static class ReadElement {
      @Inject(
         method = "deserialize(Lcom/google/gson/JsonElement;Ljava/lang/reflect/Type;Lcom/google/gson/JsonDeserializationContext;)Lnet/minecraft/client/renderer/block/model/BlockElement;",
         at = @At("RETURN")
      )
      private void neobridge$read(JsonElement json, Type type, JsonDeserializationContext context, CallbackInfoReturnable<BlockElement> cir) {
         ExtraFaceData data = FaceData.read(json.getAsJsonObject());
         if (data != null) {
            for (BlockElementFace face : cir.getReturnValue().faces.values()) {
               FaceData.Holder holder = (FaceData.Holder)(Object)face;
               if (holder.neobridge$faceData() == null) {
                  holder.neobridge$setFaceData(data);
               }
            }
         }
      }
   }

   @Mixin(FaceBakery.class)
   public abstract static class Bake {
      @Inject(method = "bakeQuad", at = @At("RETURN"))
      private void neobridge$apply(
         Vector3f from, Vector3f to, BlockElementFace face, TextureAtlasSprite sprite, Direction direction, ModelState state, BlockElementRotation rotation,
         boolean shade, CallbackInfoReturnable<BakedQuad> cir
      ) {
         FaceData.apply(((FaceData.Holder)(Object)face).neobridge$faceData(), cir.getReturnValue());
      }
   }

   @Mixin(ModelBlockRenderer.class)
   public abstract static class DrawBlock {
      // require = 0: o Sodium e o Indigo trocam estes desenhos pelos deles, que ja leem a luz do quad
      @WrapOperation(
         method = "putQuadData",
         at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/VertexConsumer;putBulkData(Lcom/mojang/blaze3d/vertex/PoseStack$Pose;Lnet/minecraft/client/renderer/block/model/BakedQuad;[FFFFF[IIZ)V"),
         require = 0
      )
      private void neobridge$world(
         VertexConsumer consumer, PoseStack.Pose pose, BakedQuad quad, float[] brightness, float red, float green, float blue, float alpha, int[] lights,
         int overlay, boolean readColor, Operation<Void> original
      ) {
         original.call(consumer, pose, quad, brightness, red, green, blue, alpha, FaceData.lights(quad, lights), overlay, readColor);
      }

      @WrapOperation(
         method = "renderQuadList",
         at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/VertexConsumer;putBulkData(Lcom/mojang/blaze3d/vertex/PoseStack$Pose;Lnet/minecraft/client/renderer/block/model/BakedQuad;FFFFII)V"),
         require = 0
      )
      private static void neobridge$model(
         VertexConsumer consumer, PoseStack.Pose pose, BakedQuad quad, float red, float green, float blue, float alpha, int light, int overlay,
         Operation<Void> original
      ) {
         if (!FaceData.put(consumer, pose, quad, red, green, blue, alpha, light, overlay)) {
            original.call(consumer, pose, quad, red, green, blue, alpha, light, overlay);
         }
      }
   }

   @Mixin(ItemRenderer.class)
   public abstract static class DrawItem {
      @WrapOperation(
         method = "renderQuadList",
         at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/VertexConsumer;putBulkData(Lcom/mojang/blaze3d/vertex/PoseStack$Pose;Lnet/minecraft/client/renderer/block/model/BakedQuad;FFFFII)V"),
         require = 0
      )
      private void neobridge$item(
         VertexConsumer consumer, PoseStack.Pose pose, BakedQuad quad, float red, float green, float blue, float alpha, int light, int overlay,
         Operation<Void> original
      ) {
         if (!FaceData.put(consumer, pose, quad, red, green, blue, alpha, light, overlay)) {
            original.call(consumer, pose, quad, red, green, blue, alpha, light, overlay);
         }
      }
   }
}
