package dev.neobridge.mixin.client.event;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import dev.neobridge.client.Visuals;
import dev.neobridge.NeoModManager;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.SequencedMap;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.ItemFrameRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.neoforged.neoforge.client.event.CalculateDetachedCameraDistanceEvent;
import net.neoforged.neoforge.client.event.GatherEffectScreenTooltipsEvent;
import net.neoforged.neoforge.client.event.RegisterMaterialAtlasesEvent;
import net.neoforged.neoforge.client.event.RegisterRenderBuffersEvent;
import net.neoforged.neoforge.client.event.RenderBlockScreenEffectEvent;
import net.neoforged.neoforge.client.event.RenderItemInFrameEvent;
import net.neoforged.neoforge.client.extensions.IDimensionSpecialEffectsExtension;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions;
import net.neoforged.neoforge.client.gui.map.MapDecorationRendererManager;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Os sitios onde o NeoForge deixa um mod mudar o que se ve e que aqui ninguem chamava. Os que se prendem a uma chamada que
 * outro mod pode trocar por outra levam require = 0: perder um enfeite e melhor do que o jogo nao abrir.
 */
public final class VisualMixins {
   private VisualMixins() {
   }

   /** Efeitos no inventario: escondidos, com icone ou texto do mod, e com mais linhas na caixa de ajuda. */
   @Mixin(EffectRenderingInventoryScreen.class)
   public abstract static class EffectScreen {
      @ModifyExpressionValue(
         method = "renderEffects",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getActiveEffects()Ljava/util/Collection;")
      )
      private Collection<MobEffectInstance> neobridge$visible(Collection<MobEffectInstance> effects) {
         return Visuals.inInventory(effects);
      }

      @WrapOperation(
         method = "renderIcons",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blit(IIIIILnet/minecraft/client/renderer/texture/TextureAtlasSprite;)V")
      )
      private void neobridge$icon(
         GuiGraphics graphics, int x, int y, int z, int width, int height, TextureAtlasSprite sprite, Operation<Void> original, @Local MobEffectInstance effect
      ) {
         if (!IClientMobEffectExtensions.of(effect).renderInventoryIcon(effect, (EffectRenderingInventoryScreen<?>)(Object)this, graphics, x, y - 7, z)) {
            original.call(graphics, x, y, z, width, height, sprite);
         }
      }

      @WrapOperation(
         method = "renderLabels",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;III)I", ordinal = 0)
      )
      private int neobridge$name(
         GuiGraphics graphics, Font font, Component text, int x, int y, int color, Operation<Integer> original, @Local MobEffectInstance effect,
         @Share("drawn") LocalBooleanRef drawn
      ) {
         drawn.set(IClientMobEffectExtensions.of(effect).renderInventoryText(effect, (EffectRenderingInventoryScreen<?>)(Object)this, graphics, x, y, 0));
         return drawn.get() ? 0 : original.call(graphics, font, text, x, y, color);
      }

      @WrapOperation(
         method = "renderLabels",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;III)I", ordinal = 1)
      )
      private int neobridge$time(
         GuiGraphics graphics, Font font, Component text, int x, int y, int color, Operation<Integer> original, @Share("drawn") LocalBooleanRef drawn
      ) {
         return drawn.get() ? 0 : original.call(graphics, font, text, x, y, color);
      }

      @ModifyExpressionValue(
         method = "renderEffects",
         at = @At(value = "INVOKE", target = "Ljava/util/List;of(Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/List;")
      )
      private List<Component> neobridge$tooltip(List<Component> lines, @Local MobEffectInstance effect) {
         return Visuals.bus().hasListeners(GatherEffectScreenTooltipsEvent.class)
            ? Visuals.bus().post(new GatherEffectScreenTooltipsEvent((EffectRenderingInventoryScreen<?>)(Object)this, effect, lines)).getTooltip()
            : lines;
      }
   }

   /** Efeitos no canto do ecra. */
   @Mixin(Gui.class)
   public abstract static class EffectHud {
      @WrapOperation(method = "renderEffects", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/effect/MobEffectInstance;showIcon()Z"))
      private boolean neobridge$visible(MobEffectInstance effect, Operation<Boolean> original) {
         return original.call(effect) && IClientMobEffectExtensions.of(effect).isVisibleInGui(effect);
      }

      @WrapOperation(method = "renderEffects", at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z"))
      private boolean neobridge$icon(
         List<Runnable> icons, Object icon, Operation<Boolean> original, @Local(argsOnly = true) GuiGraphics graphics, @Local MobEffectInstance effect,
         @Local(index = 11) int x, @Local(index = 12) int y, @Local(index = 13) float alpha
      ) {
         return IClientMobEffectExtensions.of(effect).renderGuiIcon(effect, (Gui)(Object)this, graphics, x, y, 0.0F, alpha) || original.call(icons, icon);
      }
   }

   /** As marcas que os mods desenham eles proprios nos mapas (as estacoes do Create). */
   @Mixin(targets = "net.minecraft.client.gui.MapRenderer$MapInstance")
   public abstract static class MapMarks {
      @Shadow
      private MapItemSavedData data;

      @ModifyExpressionValue(
         method = "draw",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/saveddata/maps/MapItemSavedData;getDecorations()Ljava/lang/Iterable;")
      )
      private Iterable<MapDecoration> neobridge$own(
         Iterable<MapDecoration> marks, @Local(argsOnly = true) PoseStack poseStack, @Local(argsOnly = true) MultiBufferSource buffers,
         @Local(argsOnly = true) boolean inFrame, @Local(argsOnly = true) int light
      ) {
         if (!MapDecorationRendererManager.neobridge$any()) {
            return marks;
         }

         List<MapDecoration> left = new ArrayList<>();
         int index = 0;
         for (MapDecoration mark : marks) {
            if (inFrame && !mark.renderOnFrame()) {
               continue;
            }

            if (!MapDecorationRendererManager.render(
               mark, poseStack, buffers, this.data, Minecraft.getInstance().gameRenderer.getMapRenderer().decorationTextures, inFrame, light, index
            )) {
               left.add(mark);
            }

            index++;
         }

         return left;
      }
   }

   /** O que tapa os olhos: o veu dos fluidos dos mods, e o evento que deixa nao desenhar nenhum. */
   @Mixin(ScreenEffectRenderer.class)
   public abstract static class InFront {
      @Inject(
         method = "renderScreenEffect",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isOnFire()Z"),
         require = 0
      )
      private static void neobridge$fluid(Minecraft mc, PoseStack poseStack, CallbackInfo ci) {
         if (!mc.player.isEyeInFluid(net.minecraft.tags.FluidTags.WATER)) {
            net.neoforged.neoforge.fluids.FluidType type = ((net.neoforged.neoforge.common.extensions.IEntityExtension)mc.player).getEyeInFluidType();
            if (!type.isAir()) {
               IClientFluidTypeExtensions.of(type).renderOverlay(mc, poseStack);
            }
         }
      }

      @ModifyExpressionValue(
         method = "renderWater",
         at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;UNDERWATER_LOCATION:Lnet/minecraft/resources/ResourceLocation;")
      )
      private static ResourceLocation neobridge$texture(ResourceLocation water) {
         return Visuals.overlayOr(water);
      }

      @WrapOperation(
         method = "renderScreenEffect",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;renderTex(Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;Lcom/mojang/blaze3d/vertex/PoseStack;)V")
      )
      private static void neobridge$block(TextureAtlasSprite sprite, PoseStack poseStack, Operation<Void> original, @Local BlockState state) {
         BlockPos eyes = BlockPos.containing(Minecraft.getInstance().player.getEyePosition());
         if (!Visuals.screenEffectDenied(poseStack, RenderBlockScreenEffectEvent.OverlayType.BLOCK, state, eyes)) {
            original.call(sprite, poseStack);
         }
      }

      @WrapOperation(
         method = "renderScreenEffect",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;renderWater(Lnet/minecraft/client/Minecraft;Lcom/mojang/blaze3d/vertex/PoseStack;)V")
      )
      private static void neobridge$water(Minecraft mc, PoseStack poseStack, Operation<Void> original) {
         if (!Visuals.screenEffectDenied(poseStack, RenderBlockScreenEffectEvent.OverlayType.WATER, Blocks.WATER.defaultBlockState(), mc.player.blockPosition())) {
            original.call(mc, poseStack);
         }
      }

      @WrapOperation(
         method = "renderScreenEffect",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;renderFire(Lnet/minecraft/client/Minecraft;Lcom/mojang/blaze3d/vertex/PoseStack;)V")
      )
      private static void neobridge$fire(Minecraft mc, PoseStack poseStack, Operation<Void> original) {
         if (!Visuals.screenEffectDenied(poseStack, RenderBlockScreenEffectEvent.OverlayType.FIRE, Blocks.FIRE.defaultBlockState(), mc.player.blockPosition())) {
            original.call(mc, poseStack);
         }
      }
   }

   /** Itens que se seguram de outra maneira na primeira pessoa. */
   @Mixin(ItemInHandRenderer.class)
   public abstract static class HandPose {
      @Shadow
      public abstract void renderItem(
         net.minecraft.world.entity.LivingEntity entity, ItemStack stack, ItemDisplayContext context, boolean leftHand, PoseStack poseStack, MultiBufferSource buffers, int light
      );

      // a primeira pergunta e a do besteiro; a segunda abre o ramo dos itens normais
      @Inject(
         method = "renderArmWithItem",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/AbstractClientPlayer;isUsingItem()Z", ordinal = 1),
         require = 0,
         cancellable = true
      )
      private void neobridge$own(
         AbstractClientPlayer player, float partialTick, float pitch, InteractionHand hand, float swing, ItemStack stack, float equip, PoseStack poseStack,
         MultiBufferSource buffers, int light, CallbackInfo ci
      ) {
         HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
         if (IClientItemExtensions.of(stack).applyForgeHandTransform(poseStack, Minecraft.getInstance().player, arm, stack, partialTick, equip, swing)) {
            boolean right = arm == HumanoidArm.RIGHT;
            this.renderItem(
               player, stack, right ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND, !right, poseStack, buffers, light
            );
            poseStack.popPose();
            ci.cancel();
         }
      }
   }

   /** Itens no chao que nao baloicam ou que nao se espalham em monte. */
   @Mixin(ItemEntityRenderer.class)
   public abstract static class Dropped {
      @ModifyExpressionValue(
         method = "render(Lnet/minecraft/world/entity/item/ItemEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;sin(F)F")
      )
      private float neobridge$bob(float sin, @Local(argsOnly = true) ItemEntity entity) {
         // a altura e sin * 0.1 + 0.1: com -1 fica pousado
         return IClientItemExtensions.of(entity.getItem()).shouldBobAsEntity(entity.getItem()) ? sin : -1.0F;
      }

      @WrapOperation(
         method = "renderMultipleFromCount(Lnet/minecraft/client/renderer/entity/ItemRenderer;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/item/ItemStack;Lnet/minecraft/client/resources/model/BakedModel;ZLnet/minecraft/util/RandomSource;)V",
         at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V")
      )
      private static void neobridge$spread(PoseStack poseStack, float x, float y, float z, Operation<Void> original, @Local(argsOnly = true) ItemStack stack) {
         if (IClientItemExtensions.of(stack).shouldSpreadAsEntity(stack)) {
            original.call(poseStack, x, y, z);
         }
      }
   }

   /** Dimensoes que mudam a cor da luz. */
   @Mixin(LightTexture.class)
   public abstract static class Light {
      // um ramo e o das dimensoes sempre claras, o outro o normal; o gamma() que vem a seguir e trocado pelo BadOptimizations
      @Inject(
         method = "updateLightTexture",
         at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LightTexture;clampColor(Lorg/joml/Vector3f;)V", ordinal = 0),
            @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LightTexture;clampColor(Lorg/joml/Vector3f;)V", ordinal = 1)
         },
         require = 0
      )
      private void neobridge$colors(
         float partialTick, CallbackInfo ci, @Local ClientLevel level, @Local(index = 3) float skyDarken, @Local(index = 11) float flicker,
         @Local(index = 15) float skyLight, @Local(index = 14) int x, @Local(index = 13) int y, @Local(index = 12) Vector3f colors
      ) {
         ((IDimensionSpecialEffectsExtension)level.effects()).adjustLightmapColors(level, partialTick, skyDarken, flicker, skyLight, x, y, colors);
      }
   }

   @Mixin(ItemFrameRenderer.class)
   public abstract static class Framed {
      // a terceira rotacao e a do item, ja com tudo no sitio
      @Inject(
         method = "render(Lnet/minecraft/world/entity/decoration/ItemFrame;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
         at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;mulPose(Lorg/joml/Quaternionf;)V", ordinal = 2, shift = At.Shift.AFTER),
         require = 0,
         cancellable = true
      )
      private void neobridge$event(ItemFrame frame, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, CallbackInfo ci) {
         if (Visuals.bus().hasListeners(RenderItemInFrameEvent.class)
            && Visuals.bus().post(new RenderItemInFrameEvent(frame, (ItemFrameRenderer<?>)(Object)this, poseStack, buffers, light)).isCanceled()) {
            poseStack.popPose();
            ci.cancel();
         }
      }
   }

   @Mixin(Camera.class)
   public abstract static class Detached {
      @WrapOperation(method = "setup", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;getMaxZoom(F)F"))
      private float neobridge$distance(Camera camera, float distance, Operation<Float> original, @Local(argsOnly = true, ordinal = 1) boolean mirrored) {
         if (Visuals.bus().hasListeners(CalculateDetachedCameraDistanceEvent.class)) {
            float scale = distance / 4.0F;
            distance = Visuals.bus().post(new CalculateDetachedCameraDistanceEvent(camera, mirrored, scale, 4.0F)).getDistance() * scale;
         }

         return original.call(camera, distance);
      }
   }

   @Mixin(ModelManager.class)
   public abstract static class Atlases {
      @ModifyExpressionValue(
         method = "<init>",
         at = @At(value = "FIELD", target = "Lnet/minecraft/client/resources/model/ModelManager;VANILLA_ATLASES:Ljava/util/Map;")
      )
      private Map<ResourceLocation, ResourceLocation> neobridge$own(Map<ResourceLocation, ResourceLocation> vanilla) {
         if (!NeoModManager.hasMods()) {
            return vanilla;
         }

         Map<ResourceLocation, ResourceLocation> all = new HashMap<>(vanilla);
         NeoModManager.postToAll(c -> new RegisterMaterialAtlasesEvent(all), "registrar atlas de texturas");
         return all;
      }
   }

   @Mixin(RenderBuffers.class)
   public abstract static class Buffers {
      @WrapOperation(
         method = "<init>",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/MultiBufferSource;immediateWithBuffers(Ljava/util/SequencedMap;Lcom/mojang/blaze3d/vertex/ByteBufferBuilder;)Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;")
      )
      private MultiBufferSource.BufferSource neobridge$own(
         SequencedMap<RenderType, ByteBufferBuilder> buffers, ByteBufferBuilder shared, Operation<MultiBufferSource.BufferSource> original
      ) {
         if (NeoModManager.hasMods()) {
            NeoModManager.postToAll(c -> new RegisterRenderBuffersEvent(buffers), "registrar buffers de desenho");
         }

         return original.call(buffers, shared);
      }
   }

   @Mixin(GameRenderer.class)
   public abstract static class Spectator {
      @Shadow
      protected abstract void loadEffect(ResourceLocation shader);

      @Inject(method = "checkEntityPostEffect", at = @At("TAIL"))
      private void neobridge$shader(Entity entity, CallbackInfo ci) {
         ResourceLocation shader = entity == null ? null : Visuals.SPECTATOR_SHADERS.get(entity.getType());
         if (shader != null) {
            this.loadEffect(shader);
         }
      }
   }
}
