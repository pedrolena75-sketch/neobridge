package dev.neobridge.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.platform.NativeImage;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.ItemModelGenerator;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.block.model.TextureSlots;
import net.minecraft.client.renderer.texture.MipmapGenerator;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.SpriteLoader;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.SpriteGetter;
import net.minecraft.client.resources.model.UnbakedModel;
import dev.neobridge.compat.client.RenderTypedModel;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextMap;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.RenderTypeGroup;
import net.neoforged.neoforge.client.extensions.IUnbakedModelExtension;
import net.neoforged.neoforge.client.model.NeoForgeModelProperties;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** O que os patches do NeoForge mudam nas texturas: os niveis ao longe e as arestas dos itens. */
public final class TextureMixins {
   private TextureMixins() {
   }
   /** O NeoForge nao baixa os mipmaps de todas as texturas por causa de uma pequena ou de tamanho estranho (15x15): sem isto o jogo inteiro cintila ao longe. */
   @Mixin(SpriteLoader.class)
   public abstract static class Levels {
      @ModifyExpressionValue(method = "stitch", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;log2(I)I", ordinal = 2))
      private int neobridge$keepLevel(int level, @Local(argsOnly = true) int wanted) {
         return Math.max(level, wanted);
      }
   }

   /** Os niveis que uma textura pequena nao tem ficam com imagens minimas, que nunca se enviam. */
   @Mixin(MipmapGenerator.class)
   public abstract static class Generator {
      @WrapMethod(method = "generateMipLevels")
      private static NativeImage[] neobridge$small(NativeImage[] images, int level, Operation<NativeImage[]> original) {
         int width = images[0].getWidth(), height = images[0].getHeight();
         int most = Math.min(level, Mth.log2(Math.min(width, height)));
         NativeImage[] made = original.call(images, most);
         if (made.length > level) {
            return made;
         }

         NativeImage[] all = Arrays.copyOf(made, level + 1);
         for (int i = made.length; i <= level; i++) {
            all[i] = new NativeImage(Math.max(1, width >> i), Math.max(1, height >> i), false);
         }

         return all;
      }
   }

   @Mixin(SpriteContents.class)
   public abstract static class Contents {
      @WrapWithCondition(method = "upload", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/NativeImage;upload(IIIIIIIZ)V"))
      private boolean neobridge$exists(NativeImage image, int level, int x, int y, int fromX, int fromY, int width, int height, boolean close) {
         return width > 0 && height > 0;
      }
   }

   @Mixin(targets = "net.minecraft.client.renderer.texture.SpriteContents$InterpolationData")
   public abstract static class Interpolated {
      @WrapOperation(method = "<init>", at = @At(value = "NEW", target = "(IIZ)Lcom/mojang/blaze3d/platform/NativeImage;"))
      private NativeImage neobridge$atLeastOne(int width, int height, boolean zero, Operation<NativeImage> original) {
         return original.call(Math.max(1, width), Math.max(1, height), zero);
      }
   }

   /** As arestas dos itens planos acompanham a frente e as costas, que o jogo encolhe um pouco: sem isto veem-se frestas. */
   @Mixin(ItemModelGenerator.class)
   public abstract static class Seams implements IUnbakedModelExtension {
      /** O "render_type" de um item plano (item/generated). */
      @Override
      public BakedModel bake(
         TextureSlots slots, ModelBaker baker, ModelState state, boolean ambientOcclusion, boolean blockLight, ItemTransforms transforms, ContextMap properties
      ) {
         return RenderTypedModel.of(
            ((UnbakedModel)(Object)this).bake(slots, baker, state, ambientOcclusion, blockLight, transforms), properties.getOrDefault(NeoForgeModelProperties.RENDER_TYPE, RenderTypeGroup.EMPTY)
         );
      }

      @WrapOperation(
         method = "bake(Lnet/minecraft/client/renderer/block/model/TextureSlots;Lnet/minecraft/client/resources/model/SpriteGetter;Lnet/minecraft/client/resources/model/ModelState;ZZLnet/minecraft/client/renderer/block/model/ItemTransforms;)Lnet/minecraft/client/resources/model/BakedModel;",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/block/model/ItemModelGenerator;processFrames(ILjava/lang/String;Lnet/minecraft/client/renderer/texture/SpriteContents;)Ljava/util/List;")
      )
      private List<BlockElement> neobridge$seams(
         ItemModelGenerator self, int layer, String name, SpriteContents contents, Operation<List<BlockElement>> original, @Local(argsOnly = true) SpriteGetter sprites, @Local Material material
      ) {
         return ClientHooks.fixItemModelSeams(original.call(self, layer, name, contents), sprites.get(material));
      }
   }
}
