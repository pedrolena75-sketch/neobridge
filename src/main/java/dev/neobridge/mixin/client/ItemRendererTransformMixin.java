package dev.neobridge.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.neobridge.compat.client.ModelExt;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Como no NeoForge (ClientHooks.handleCameraTransforms): o item e posicionado pelo applyTransform do modelo, e o modelo
 * que ele devolve e o que se desenha. So para modelos de mods que o sobrepoem ou que nao tem getTransforms; os outros
 * seguem o caminho vanilla tal como esta.
 */
@Mixin(ItemRenderer.class)
abstract class ItemRendererTransformMixin {
   @WrapOperation(
      method = "render",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/model/BakedModel;getTransforms()Lnet/minecraft/client/renderer/block/model/ItemTransforms;")
   )
   private ItemTransforms neobridge$applyTransform(
      BakedModel model,
      Operation<ItemTransforms> original,
      @Local(argsOnly = true) net.minecraft.world.item.ItemStack stack,
      @Local(argsOnly = true) ItemDisplayContext context,
      @Local(argsOnly = true) boolean leftHand,
      @Local(argsOnly = true) PoseStack poseStack,
      @Local(argsOnly = true) LocalRef<BakedModel> modelRef,
      @Share("neobridgeTransformed") LocalBooleanRef transformed
   ) {
      if (ModelExt.usesNeoForgeTransform(model)) {
         modelRef.set(ModelExt.applyTransform(model, context, poseStack, leftHand));
         transformed.set(true);
         return ItemTransforms.NO_TRANSFORMS;
      }

      transformed.set(false);
      // um mod Fabric embrulhou o modelo (o Kibe todas as botas, o Continuity quase tudo) e a Fabric API desenha-o por outro
      // caminho: o desenho proprio do item (Free Runners do Mekanism) e as passagens do modelo nunca eram chamados
      if (!model.isVanillaAdapter()
         && (ModelExt.hasRenderPasses(model)
            || model.isCustomRenderer()
               && net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent.NEOBRIDGE$CUSTOM.contains(stack.getItem()))) {
         modelRef.set(net.fabricmc.fabric.api.renderer.v1.model.WrapperBakedModel.unwrap(model));
      }

      return original.call(model);
   }

   /**
    * O Porting Lib (Fabric, embutido em mods como o Mowzie's Mobs) troca este apply pelo getTransforms do proprio modelo.
    * Com um modelo que ja se posicionou pelo applyTransform, o item ficava rodado e deslocado duas vezes (a Meka-Tool
    * aparecia aos pes do jogador e fora do ecra na primeira pessoa).
    */
   @WrapOperation(
      method = "render",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/block/model/ItemTransform;apply(ZLcom/mojang/blaze3d/vertex/PoseStack;)V")
   )
   private void neobridge$onlyOnce(
      ItemTransform transform, boolean leftHand, PoseStack poseStack, Operation<Void> original, @Share("neobridgeTransformed") LocalBooleanRef transformed
   ) {
      if (!transformed.get()) {
         original.call(transform, leftHand, poseStack);
      }
   }
}
