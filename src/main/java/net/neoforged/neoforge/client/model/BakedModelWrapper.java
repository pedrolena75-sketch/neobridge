package net.neoforged.neoforge.client.model;

import dev.neobridge.compat.client.ModelExt;
import java.util.List;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.data.ModelData;

public abstract class BakedModelWrapper<T extends BakedModel> implements BakedModel {
   protected final T originalModel;

   public BakedModelWrapper(T originalModel) {
      this.originalModel = originalModel;
   }

   @Override
   public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource rand) {
      return this.originalModel.getQuads(state, side, rand);
   }

   public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource rand, ModelData extraData, RenderType renderType) {
      return ModelExt.getQuads(this.originalModel, state, side, rand, extraData, renderType);
   }

   public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData modelData) {
      return ModelExt.getModelData(this.originalModel, level, pos, state, modelData);
   }

   public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
      return ModelExt.getRenderTypes(this.originalModel, state, rand, data);
   }

   public List<RenderType> getRenderTypes(net.minecraft.world.item.ItemStack stack, boolean fabulous) {
      return ModelExt.getRenderTypes(this.originalModel, stack, fabulous);
   }

   public List<BakedModel> getRenderPasses(net.minecraft.world.item.ItemStack stack, boolean fabulous) {
      return ModelExt.getRenderPasses(this.originalModel, stack, fabulous);
   }

   public net.neoforged.neoforge.common.util.TriState useAmbientOcclusion(BlockState state, ModelData data, RenderType renderType) {
      return ModelExt.useAmbientOcclusion(this.originalModel, state, data, renderType);
   }

   @Override
   public boolean useAmbientOcclusion() {
      return this.originalModel.useAmbientOcclusion();
   }

   @Override
   public boolean isGui3d() {
      return this.originalModel.isGui3d();
   }

   @Override
   public boolean usesBlockLight() {
      return this.originalModel.usesBlockLight();
   }

   @Override
   public boolean isCustomRenderer() {
      return this.originalModel.isCustomRenderer();
   }

   @Override
   public TextureAtlasSprite getParticleIcon() {
      return this.originalModel.getParticleIcon();
   }

   public TextureAtlasSprite getParticleIcon(ModelData data) {
      return dev.neobridge.compat.client.ModelExt.getParticleIcon(this.originalModel, data);
   }

   /** Delega para o modelo envolvido (que pode ter a sua propria transformacao NeoForge). */
   public BakedModel applyTransform(net.minecraft.world.item.ItemDisplayContext context, com.mojang.blaze3d.vertex.PoseStack poseStack, boolean applyLeftHandTransform) {
      BakedModel result = dev.neobridge.compat.client.ModelExt.applyTransform(this.originalModel, context, poseStack, applyLeftHandTransform);
      // o modelo de dentro devolve-se a si proprio; o wrapper deve continuar a ser o modelo usado
      return result == this.originalModel ? this : result;
   }

   @Override
   public ItemTransforms getTransforms() {
      return this.originalModel.getTransforms();
   }

   @Override
   public ItemOverrides getOverrides() {
      return this.originalModel.getOverrides();
   }
}
