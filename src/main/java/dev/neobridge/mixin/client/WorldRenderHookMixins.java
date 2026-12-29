package dev.neobridge.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.framegraph.FramePass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.neobridge.compat.client.ModelExt;
import dev.neobridge.compat.client.RenderStateFields;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.FogParameters;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MapRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import net.minecraft.client.renderer.block.LiquidBlockRenderer;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.blockentity.PistonHeadRenderer;
import net.minecraft.client.renderer.entity.FallingBlockRenderer;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.ItemFrameRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.entity.state.ItemClusterRenderState;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.MapDecorationTextureManager;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.RenderTypeHelper;
import net.neoforged.neoforge.client.event.RenderBlockScreenEffectEvent;
import net.neoforged.neoforge.client.extensions.IBakedModelExtension;
import net.neoforged.neoforge.client.extensions.IDimensionSpecialEffectsExtension;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.gui.map.MapDecorationRendererManager;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.extensions.IBlockStateExtension;
import net.neoforged.neoforge.common.extensions.IEntityExtension;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Os pontos de desenho do mundo em que o NeoForge pergunta aos mods e a vanilla nao. */
public final class WorldRenderHookMixins {
   private WorldRenderHookMixins() {
   }
   @Mixin(ItemEntityRenderState.class)
   public abstract static class BobState implements RenderStateFields.Bob {
      public boolean shouldBob = true;

      @Override
      public boolean neobridge$bob() {
         return this.shouldBob;
      }

      @Override
      public void neobridge$bob(boolean bob) {
         this.shouldBob = bob;
      }
   }

   @Mixin(ItemClusterRenderState.class)
   public abstract static class SpreadState implements RenderStateFields.Spread {
      public boolean shouldSpread = true;

      @Override
      public boolean neobridge$spread() {
         return this.shouldSpread;
      }

      @Override
      public void neobridge$spread(boolean spread) {
         this.shouldSpread = spread;
      }
   }

   @Mixin(MapRenderState.MapDecorationRenderState.class)
   public abstract static class DecorationState implements RenderStateFields.Decoration {
      public Holder<MapDecorationType> type;

      @Override
      public Holder<MapDecorationType> neobridge$type() {
         return this.type;
      }

      @Override
      public void neobridge$type(Holder<MapDecorationType> type) {
         this.type = type;
      }
   }

   /** IClientItemExtensions.shouldBobAsEntity / shouldSpreadAsEntity. */
   @Mixin(ItemEntityRenderer.class)
   public abstract static class DroppedItems {
      @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/item/ItemEntity;Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;F)V", at = @At("TAIL"))
      private void neobridge$extensions(ItemEntity entity, ItemEntityRenderState state, float partialTick, CallbackInfo ci) {
         IClientItemExtensions extensions = IClientItemExtensions.of(entity.getItem());
         ((RenderStateFields.Bob)state).neobridge$bob(extensions.shouldBobAsEntity(entity.getItem()));
         ((RenderStateFields.Spread)state).neobridge$spread(extensions.shouldSpreadAsEntity(entity.getItem()));
      }

      // seno a -1 da altura 0, que e onde o NeoForge deixa o item que nao baloica
      @ModifyExpressionValue(
         method = "render(Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;sin(F)F")
      )
      private float neobridge$bob(float sin, @Local(argsOnly = true) ItemEntityRenderState state) {
         return ((RenderStateFields.Bob)state).neobridge$bob() ? sin : -1.0F;
      }

      @WrapWithCondition(
         method = "renderMultipleFromCount",
         at = {
            @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V", ordinal = 1),
            @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V", ordinal = 2)
         }
      )
      private static boolean neobridge$spread(PoseStack poseStack, float x, float y, float z, @Local(argsOnly = true) ItemClusterRenderState state) {
         return ((RenderStateFields.Spread)state).neobridge$spread();
      }
   }

   @Mixin(FallingBlockRenderer.class)
   public abstract static class FallingBlocks {
      @WrapOperation(
         method = "render(Lnet/minecraft/client/renderer/entity/state/FallingBlockRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/block/ModelBlockRenderer;tesselateBlock(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/client/resources/model/BakedModel;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;ZLnet/minecraft/util/RandomSource;JI)V"
         )
      )
      private void neobridge$layers(
         ModelBlockRenderer renderer, BlockAndTintGetter level, BakedModel model, BlockState state, BlockPos pos, PoseStack poseStack, VertexConsumer consumer,
         boolean checkSides, RandomSource random, long seed, int overlay, Operation<Void> original, @Local(argsOnly = true) MultiBufferSource buffers
      ) {
         if (!ModelExt.tesselateLayers(renderer, level, model, state, pos, poseStack, buffers, checkSides, random, seed, overlay)) {
            original.call(renderer, level, model, state, pos, poseStack, consumer, checkSides, random, seed, overlay);
         }
      }
   }

   @Mixin(PistonHeadRenderer.class)
   public abstract static class PushedBlocks {
      @WrapOperation(
         method = "renderBlock",
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/block/ModelBlockRenderer;tesselateBlock(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/client/resources/model/BakedModel;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;ZLnet/minecraft/util/RandomSource;JI)V"
         )
      )
      private void neobridge$layers(
         ModelBlockRenderer renderer, BlockAndTintGetter level, BakedModel model, BlockState state, BlockPos pos, PoseStack poseStack, VertexConsumer consumer,
         boolean checkSides, RandomSource random, long seed, int overlay, Operation<Void> original, @Local(argsOnly = true) MultiBufferSource buffers
      ) {
         if (!ModelExt.tesselateLayers(renderer, level, model, state, pos, poseStack, buffers, checkSides, random, seed, overlay)) {
            original.call(renderer, level, model, state, pos, poseStack, consumer, checkSides, random, seed, overlay);
         }
      }
   }

   /** IClientItemExtensions.getArmPose. */
   @Mixin(PlayerRenderer.class)
   public abstract static class ArmPoses {
      @WrapOperation(
         method = "getArmPose(Lnet/minecraft/client/player/AbstractClientPlayer;Lnet/minecraft/world/entity/HumanoidArm;)Lnet/minecraft/client/model/HumanoidModel$ArmPose;",
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/player/PlayerRenderer;getArmPose(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/client/model/HumanoidModel$ArmPose;"
         )
      )
      private static HumanoidModel.ArmPose neobridge$pose(Player player, ItemStack stack, InteractionHand hand, Operation<HumanoidModel.ArmPose> original) {
         HumanoidModel.ArmPose pose = IClientItemExtensions.of(stack).getArmPose(player, hand, stack);
         return pose != null ? pose : original.call(player, stack, hand);
      }
   }

   @Mixin(ItemFrameRenderer.class)
   public abstract static class FramedMaps {
      @WrapOperation(
         method = "extractRenderState(Lnet/minecraft/world/entity/decoration/ItemFrame;Lnet/minecraft/client/renderer/entity/state/ItemFrameRenderState;F)V",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getMapData(Lnet/minecraft/world/level/saveddata/maps/MapId;)Lnet/minecraft/world/level/saveddata/maps/MapItemSavedData;")
      )
      private MapItemSavedData neobridge$mapData(Level level, MapId id, Operation<MapItemSavedData> original, @Local ItemStack stack) {
         return MapItem.getSavedData(stack, level);
      }
   }

   /** IClientItemExtensions.applyForgeHandTransform, e as bestas dos mods seguram-se como a da vanilla. */
   @Mixin(ItemInHandRenderer.class)
   public abstract static class Hands {
      @Shadow
      public abstract void renderItem(LivingEntity entity, ItemStack stack, ItemDisplayContext context, boolean left, PoseStack poseStack, MultiBufferSource buffers, int light);

      @ModifyExpressionValue(method = "renderArmWithItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"))
      private boolean neobridge$crossbow(boolean vanilla, @Local(argsOnly = true) ItemStack stack) {
         return vanilla || stack.getItem() instanceof CrossbowItem;
      }

      /** Um mapa ainda sem numero tambem se segura aberto, e nao como um item qualquer. */
      @ModifyExpressionValue(
         method = "renderArmWithItem",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;has(Lnet/minecraft/core/component/DataComponentType;)Z", ordinal = 0)
      )
      private boolean neobridge$map(boolean numbered, @Local(argsOnly = true) ItemStack stack) {
         return stack.getItem() instanceof MapItem;
      }

      @WrapOperation(
         method = "renderMap",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/MapItem;getSavedData(Lnet/minecraft/world/level/saveddata/maps/MapId;Lnet/minecraft/world/level/Level;)Lnet/minecraft/world/level/saveddata/maps/MapItemSavedData;")
      )
      private MapItemSavedData neobridge$mapData(MapId id, Level level, Operation<MapItemSavedData> original, @Local(argsOnly = true) ItemStack stack) {
         return MapItem.getSavedData(stack, level);
      }

      @Inject(
         method = "renderArmWithItem",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/AbstractClientPlayer;isUsingItem()Z", ordinal = 1),
         cancellable = true
      )
      private void neobridge$transform(
         AbstractClientPlayer player, float partialTick, float pitch, InteractionHand hand, float swing, ItemStack stack, float equip, PoseStack poseStack,
         MultiBufferSource buffers, int light, CallbackInfo ci, @Local HumanoidArm arm
      ) {
         if (IClientItemExtensions.of(stack).applyForgeHandTransform(poseStack, Minecraft.getInstance().player, arm, stack, partialTick, equip, swing)) {
            boolean right = arm == HumanoidArm.RIGHT;
            this.renderItem(player, stack, right ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND, !right, poseStack, buffers, light);
            poseStack.popPose();
            ci.cancel();
         }
      }
   }

   /** Ceu, nuvens, chuva e contorno proprios das dimensoes e entidades dos mods. */
   @Mixin(LevelRenderer.class)
   public abstract static class Dimensions {
      @Shadow
      private ClientLevel level;
      @Shadow
      private int ticks;
      @Shadow
      @Final
      private Minecraft minecraft;

      @WrapOperation(method = "addSkyPass", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/framegraph/FramePass;executes(Ljava/lang/Runnable;)V"))
      private void neobridge$sky(
         FramePass pass, Runnable vanilla, Operation<Void> original, @Local(argsOnly = true) Camera camera, @Local(argsOnly = true) float partialTick,
         @Local(argsOnly = true) FogParameters fog
      ) {
         original.call(pass, (Runnable)() -> {
            RenderSystem.setShaderFog(fog);
            if (!((IDimensionSpecialEffectsExtension)this.level.effects()).renderSky(
               this.level, this.ticks, partialTick, new Matrix4f(RenderSystem.getModelViewMatrix()), camera, new Matrix4f(RenderSystem.getProjectionMatrix()), () -> RenderSystem.setShaderFog(fog)
            )) {
               vanilla.run();
            }
         });
      }

      @WrapOperation(method = "addCloudsPass", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/framegraph/FramePass;executes(Ljava/lang/Runnable;)V"))
      private void neobridge$clouds(
         FramePass pass, Runnable vanilla, Operation<Void> original, @Local(argsOnly = true, ordinal = 0) Matrix4f modelView,
         @Local(argsOnly = true, ordinal = 1) Matrix4f projection, @Local(argsOnly = true) Vec3 camera, @Local(argsOnly = true, ordinal = 0) float time
      ) {
         original.call(pass, (Runnable)() -> {
            if (!((IDimensionSpecialEffectsExtension)this.level.effects()).renderClouds(
               this.level, this.ticks, time, camera.x, camera.y, camera.z, modelView, projection
            )) {
               vanilla.run();
            }
         });
      }

      @ModifyExpressionValue(
         method = "collectVisibleEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;shouldEntityAppearGlowing(Lnet/minecraft/world/entity/Entity;)Z")
      )
      private boolean neobridge$outline(boolean glowing, @Local Entity entity) {
         return glowing || ((IEntityExtension)entity).hasCustomOutlineRendering(this.minecraft.player);
      }
   }

   @Mixin(WeatherEffectRenderer.class)
   public abstract static class Weather {
      @Inject(method = "render(Lnet/minecraft/world/level/Level;Lnet/minecraft/client/renderer/MultiBufferSource;IFLnet/minecraft/world/phys/Vec3;)V", at = @At("HEAD"), cancellable = true)
      private void neobridge$render(Level level, MultiBufferSource buffers, int ticks, float partialTick, Vec3 camera, CallbackInfo ci) {
         if (level instanceof ClientLevel client
            && ((IDimensionSpecialEffectsExtension)client.effects()).renderSnowAndRain(client, ticks, partialTick, camera.x, camera.y, camera.z)) {
            ci.cancel();
         }
      }

      @Inject(method = "tickRainParticles", at = @At("HEAD"), cancellable = true)
      private void neobridge$tick(ClientLevel level, Camera camera, int ticks, ParticleStatus status, CallbackInfo ci) {
         if (((IDimensionSpecialEffectsExtension)level.effects()).tickRain(level, ticks, camera)) {
            ci.cancel();
         }
      }
   }

   /** RenderBlockScreenEffectEvent para o bloco que tapa os olhos. */
   @Mixin(ScreenEffectRenderer.class)
   public abstract static class BlockOverlay {
      @WrapWithCondition(
         method = "renderScreenEffect",
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;renderTex(Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;)V"
         )
      )
      private static boolean neobridge$block(
         TextureAtlasSprite sprite, PoseStack poseStack, MultiBufferSource buffers, @Local(argsOnly = true) Minecraft minecraft, @Local BlockState state
      ) {
         return !ClientHooks.renderBlockOverlay(
            minecraft.player, poseStack, RenderBlockScreenEffectEvent.OverlayType.BLOCK, state, BlockPos.containing(minecraft.player.getEyePosition())
         );
      }
   }

   /** Tag neoforge:no_flinch: o ecra nao abana. */
   @Mixin(GameRenderer.class)
   public abstract static class Flinch {
      @Shadow
      @Final
      private Minecraft minecraft;

      @Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
      private void neobridge$noFlinch(PoseStack poseStack, float partialTick, CallbackInfo ci) {
         if (this.minecraft.getCameraEntity() instanceof LivingEntity entity && entity.getLastDamageSource() != null
            && entity.getLastDamageSource().is(Tags.DamageTypes.NO_FLINCH)) {
            ci.cancel();
         }
      }
   }

   /** IBlockExtension.shouldHideAdjacentFluidFace: vidros que escondem a face do fluido encostado. */
   @Mixin(LiquidBlockRenderer.class)
   public abstract static class FluidFaces {
      @WrapOperation(
         method = "tesselate",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/block/LiquidBlockRenderer;isNeighborSameFluid(Lnet/minecraft/world/level/material/FluidState;Lnet/minecraft/world/level/material/FluidState;)Z")
      )
      private static boolean neobridge$top(
         FluidState fluid, FluidState other, Operation<Boolean> original, @Local(argsOnly = true) BlockAndTintGetter level, @Local(argsOnly = true) BlockPos pos
      ) {
         return original.call(fluid, neobridge$neighbor(level, pos, fluid, Direction.UP));
      }

      @WrapOperation(
         method = "tesselate",
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/block/LiquidBlockRenderer;shouldRenderFace(Lnet/minecraft/world/level/material/FluidState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;Lnet/minecraft/world/level/material/FluidState;)Z"
         )
      )
      private static boolean neobridge$side(
         FluidState fluid, BlockState state, Direction side, FluidState other, Operation<Boolean> original, @Local(argsOnly = true) BlockAndTintGetter level,
         @Local(argsOnly = true) BlockPos pos
      ) {
         return original.call(fluid, state, side, neobridge$neighbor(level, pos, fluid, side));
      }

      /** O proprio fluido se o vizinho esconde a face, nenhum se nao: e o que a vanilla compara. */
      @Unique
      private static FluidState neobridge$neighbor(BlockAndTintGetter level, BlockPos pos, FluidState fluid, Direction side) {
         return ((IBlockStateExtension)level.getBlockState(pos.relative(side))).shouldHideAdjacentFluidFace(side.getOpposite(), fluid) ? fluid : Fluids.EMPTY.defaultFluidState();
      }
   }

   /** Icones de mapa com desenho proprio (RegisterMapDecorationRenderersEvent). */
   @Mixin(MapRenderer.class)
   public abstract static class MapIcons {
      @Shadow
      @Final
      private MapDecorationTextureManager decorationTextures;

      @ModifyReturnValue(method = "extractDecorationRenderState", at = @At("RETURN"))
      private MapRenderState.MapDecorationRenderState neobridge$type(MapRenderState.MapDecorationRenderState state, @Local(argsOnly = true) MapDecoration decoration) {
         ((RenderStateFields.Decoration)state).neobridge$type(decoration.type());
         return state;
      }

      @ModifyExpressionValue(method = "render", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/state/MapRenderState;decorations:Ljava/util/List;"))
      private List<MapRenderState.MapDecorationRenderState> neobridge$custom(
         List<MapRenderState.MapDecorationRenderState> decorations, MapRenderState map, PoseStack poseStack, MultiBufferSource buffers, boolean inFrame, int light
      ) {
         List<MapRenderState.MapDecorationRenderState> vanilla = new ArrayList<>();
         for (MapRenderState.MapDecorationRenderState state : decorations) {
            if (inFrame && !state.renderOnFrame || !MapDecorationRendererManager.render(state, poseStack, buffers, map, this.decorationTextures, inFrame, light, vanilla.size())) {
               vanilla.add(state);
            }
         }

         return vanilla;
      }
   }
}
