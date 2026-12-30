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

   /** Do Forge: o mesmo que o evento, sem evento. */
   public static void registerLayerDefinition(
      net.minecraft.client.model.geom.ModelLayerLocation layerLocation, java.util.function.Supplier<net.minecraft.client.model.geom.builders.LayerDefinition> supplier
   ) {
      new net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterLayerDefinitions().registerLayerDefinition(layerLocation, supplier);
   }

   public static void pushGuiLayer(net.minecraft.client.Minecraft minecraft, net.minecraft.client.gui.screens.Screen screen) {
      dev.neobridge.client.GuiLayers.push(minecraft, screen);
   }

   public static void popGuiLayer(net.minecraft.client.Minecraft minecraft) {
      dev.neobridge.client.GuiLayers.pop(minecraft);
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
      List<ClientTooltipComponent> gathered = dev.neobridge.client.TooltipGather.gather(
         stack, textElements, itemComponent, mouseX, screenWidth, screenHeight, fallbackFont
      );
      if (gathered != null) {
         return gathered;
      }

      List<Either<FormattedText, TooltipComponent>> elements = new ArrayList<>();
      textElements.forEach(t -> elements.add(Either.left(t)));
      itemComponent.ifPresent(c -> elements.add(Math.min(1, elements.size()), Either.right(c)));
      return elements.stream()
         .map(e -> e.map(text -> ClientTooltipComponent.create(net.minecraft.locale.Language.getInstance().getVisualOrder(text)), ClientTooltipComponent::create))
         .toList();
   }

   public static net.minecraft.client.resources.model.Material getBlockMaterial(net.minecraft.resources.ResourceLocation texture) {
      return new net.minecraft.client.resources.model.Material(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS, texture);
   }

   /** @return true se um mod cancelou o contorno do bloco apontado */
   public static boolean onDrawHighlight(
      net.minecraft.client.renderer.LevelRenderer renderer, net.minecraft.client.Camera camera, net.minecraft.world.phys.HitResult target,
      net.minecraft.client.DeltaTracker deltaTracker, PoseStack poseStack, net.minecraft.client.renderer.MultiBufferSource buffers
   ) {
      return target instanceof net.minecraft.world.phys.BlockHitResult hit
         && net.neoforged.neoforge.common.NeoForge.EVENT_BUS
            .post(new net.neoforged.neoforge.client.event.RenderHighlightEvent.Block(renderer, camera, hit, deltaTracker, poseStack, buffers))
            .isCanceled();
   }

   public static net.neoforged.neoforge.client.event.RenderTooltipEvent.Pre onRenderTooltipPre(
      ItemStack stack, net.minecraft.client.gui.GuiGraphics graphics, int x, int y, int screenWidth, int screenHeight,
      List<ClientTooltipComponent> components, Font font, net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner positioner
   ) {
      return net.neoforged.neoforge.common.NeoForge.EVENT_BUS
         .post(new net.neoforged.neoforge.client.event.RenderTooltipEvent.Pre(stack, graphics, x, y, screenWidth, screenHeight, font, components, positioner));
   }
}
