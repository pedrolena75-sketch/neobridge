package net.neoforged.neoforge.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.datafixers.util.Either;
import dev.neobridge.compat.client.ModelExt;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

// Parcial: os ganchos de cliente que mods chamam diretamente.
public final class ClientHooks {
   private ClientHooks() {
   }

   public static net.minecraft.client.resources.sounds.SoundInstance playSound(
      net.minecraft.client.sounds.SoundEngine engine, net.minecraft.client.resources.sounds.SoundInstance sound
   ) {
      net.neoforged.neoforge.client.event.sound.PlaySoundEvent event = new net.neoforged.neoforge.client.event.sound.PlaySoundEvent(engine, sound);
      net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(event);
      return event.getSound();
   }

   @SuppressWarnings({"unchecked", "rawtypes"})
   public static void copyModelProperties(HumanoidModel<?> original, HumanoidModel<?> replacement) {
      ((HumanoidModel)original).copyPropertiesTo(replacement);
      replacement.head.visible = original.head.visible;
      replacement.hat.visible = original.hat.visible;
      replacement.body.visible = original.body.visible;
      replacement.rightArm.visible = original.rightArm.visible;
      replacement.leftArm.visible = original.leftArm.visible;
      replacement.rightLeg.visible = original.rightLeg.visible;
      replacement.leftLeg.visible = original.leftLeg.visible;
   }

   /**
    * O renderer do bloco esta dentro do campo de visao? O Brandon's Core so desenha assim os efeitos dos blocos do
    * Draconic; pela resolucao em tempo real dava sempre false e esses efeitos nunca apareciam.
    */
   public static boolean isBlockEntityRendererVisible(
      net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher dispatcher,
      net.minecraft.world.level.block.entity.BlockEntity blockEntity,
      net.minecraft.client.renderer.culling.Frustum frustum
   ) {
      Object renderer = dispatcher.getRenderer(blockEntity);
      return renderer != null && frustum.isVisible(ModelExt.renderBoundingBox(renderer, blockEntity));
   }

   public static BakedModel handleCameraTransforms(PoseStack poseStack, BakedModel model, ItemDisplayContext cameraTransformType, boolean applyLeftHandTransform) {
      return ModelExt.applyTransform(model, cameraTransformType, poseStack, applyLeftHandTransform);
   }

   public static List<ClientTooltipComponent> gatherTooltipComponents(
      ItemStack stack, List<? extends FormattedText> textElements, Optional<TooltipComponent> itemComponent, int mouseX, int screenWidth, int screenHeight, Font fallbackFont
   ) {
      List<Either<FormattedText, TooltipComponent>> elements = new ArrayList<>();
      textElements.forEach(t -> elements.add(Either.left(t)));
      itemComponent.ifPresent(c -> elements.add(1, Either.right(c)));
      return elements.stream()
         .map(e -> e.map(text -> ClientTooltipComponent.create(net.minecraft.locale.Language.getInstance().getVisualOrder(text)), ClientTooltipComponent::create))
         .toList();
   }

    public static net.minecraft.client.resources.model.Material getBlockMaterial(net.minecraft.resources.ResourceLocation loc) {
        return new net.minecraft.client.resources.model.Material(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS, loc);
    }

    public static java.util.List<net.minecraft.client.renderer.block.model.BlockElement> fixItemModelSeams(java.util.List<net.minecraft.client.renderer.block.model.BlockElement> elements, net.minecraft.client.renderer.texture.TextureAtlasSprite sprite) {
        float expand = -sprite.uvShrinkRatio();
        for (net.minecraft.client.renderer.block.model.BlockElement element : elements) {
            // Edge elements are guaranteed to have exactly one face, anything else is either invalid or the front/back
            if (element.faces.size() != 1) continue;

            var faceEntry = element.faces.entrySet().iterator().next();
            if (faceEntry.getKey().getAxis() == net.minecraft.core.Direction.Axis.Z) continue;

            // Move edge quads to account for sprite expansion of the front and back quads
            element.from.x = net.minecraft.util.Mth.clamp(net.minecraft.util.Mth.lerp(expand, element.from.x, 8F), 0F, 16F);
            element.from.y = net.minecraft.util.Mth.clamp(net.minecraft.util.Mth.lerp(expand, element.from.y, 8F), 0F, 16F);
            element.to.x = net.minecraft.util.Mth.clamp(net.minecraft.util.Mth.lerp(expand, element.to.x, 8F), 0F, 16F);
            element.to.y = net.minecraft.util.Mth.clamp(net.minecraft.util.Mth.lerp(expand, element.to.y, 8F), 0F, 16F);

            float[] uv = faceEntry.getValue().uv().uvs;
            // Counteract sprite expansion on edge quads to ensure alignment with pixels on the front and back quads
            if (faceEntry.getKey().getAxis() == net.minecraft.core.Direction.Axis.Y) {
                float centerU = (uv[0] + uv[0] + uv[2] + uv[2]) / 4.0F;
                uv[0] = net.minecraft.util.Mth.clamp(net.minecraft.util.Mth.lerp(expand, uv[0], centerU), 0F, 16F);
                uv[2] = net.minecraft.util.Mth.clamp(net.minecraft.util.Mth.lerp(expand, uv[2], centerU), 0F, 16F);
            } else {
                float centerV = (uv[1] + uv[1] + uv[3] + uv[3]) / 4.0F;
                uv[1] = net.minecraft.util.Mth.clamp(net.minecraft.util.Mth.lerp(expand, uv[1], centerV), 0F, 16F);
                uv[3] = net.minecraft.util.Mth.clamp(net.minecraft.util.Mth.lerp(expand, uv[3], centerV), 0F, 16F);
            }
        }
        return elements;
    }
}
