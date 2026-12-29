package dev.neobridge.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.neobridge.client.DynamicModels;
import dev.neobridge.client.ModelRenderTypes;
import dev.neobridge.compat.client.ModelExt;
import dev.neobridge.compat.client.ModelParts;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.renderer.v1.model.FabricBakedModel;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.renderer.item.BlockModelWrapper;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.DelegateBakedModel;
import net.minecraft.client.resources.model.MultiPartBakedModel;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.client.resources.model.WeightedBakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.RenderTypeGroup;
import net.neoforged.neoforge.client.RenderTypeHelper;
import net.neoforged.neoforge.client.extensions.IBakedModelExtension;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.MultipartModelData;
import net.neoforged.neoforge.common.util.ConcatenatedListView;
import net.neoforged.neoforge.common.util.TriState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Os modelos do jogo com o que o IBakedModelExtension do NeoForge lhes junta. Ver DynamicModels. */
public final class DynamicModelMixins {
   private DynamicModelMixins() {
   }
   /** Na propria interface do jogo: ganha ao valor por omissao da Fabric API e perde para um modelo que diga o seu. */
   @Mixin(BakedModel.class)
   public interface Models extends FabricBakedModel, IBakedModelExtension {
      @Override
      default boolean isVanillaAdapter() {
         return !DynamicModels.is((BakedModel)this);
      }

      @Override
      default void emitBlockQuads(
         QuadEmitter emitter, BlockAndTintGetter view, BlockState state, BlockPos pos, Supplier<RandomSource> random, Predicate<Direction> cullTest
      ) {
         if (DynamicModels.is((BakedModel)this)) {
            DynamicModels.emit((BakedModel)this, emitter, view, state, pos, random, cullTest);
         } else {
            FabricBakedModel.super.emitBlockQuads(emitter, view, state, pos, random, cullTest);
         }
      }
   }

   /** Prioridade acima da Fabric API: um modelo de mod que embrulhe outro tem de ser perguntado antes do de dentro. */
   @Mixin(value = DelegateBakedModel.class, priority = 1500)
   public abstract static class Delegate implements FabricBakedModel, IBakedModelExtension {
      @Shadow
      @Final
      protected BakedModel parent;

      @Override
      public boolean isVanillaAdapter() {
         return !DynamicModels.is((BakedModel)(Object)this) && this.parent.isVanillaAdapter();
      }

      @Override
      public void emitBlockQuads(
         QuadEmitter emitter, BlockAndTintGetter view, BlockState state, BlockPos pos, Supplier<RandomSource> random, Predicate<Direction> cullTest
      ) {
         if (DynamicModels.is((BakedModel)(Object)this)) {
            DynamicModels.emit((BakedModel)(Object)this, emitter, view, state, pos, random, cullTest);
         } else {
            this.parent.emitBlockQuads(emitter, view, state, pos, random, cullTest);
         }
      }

      @Unique
      private IBakedModelExtension neobridge$parent() {
         return (IBakedModelExtension)this.parent;
      }

      @Override
      public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random, ModelData data, @Nullable RenderType type) {
         return this.neobridge$parent().getQuads(state, side, random, data, type);
      }

      @Override
      public TriState useAmbientOcclusion(BlockState state, ModelData data, RenderType type) {
         return this.neobridge$parent().useAmbientOcclusion(state, data, type);
      }

      @Override
      public TextureAtlasSprite getParticleIcon(ModelData data) {
         return this.neobridge$parent().getParticleIcon(data);
      }

      @Override
      public void applyTransform(ItemDisplayContext context, PoseStack pose, boolean leftHand) {
         this.neobridge$parent().applyTransform(context, pose, leftHand);
      }

      @Override
      public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
         return this.neobridge$parent().getModelData(level, pos, state, data);
      }

      @Override
      public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource random, ModelData data) {
         return this.neobridge$parent().getRenderTypes(state, random, data);
      }

      @Override
      public RenderType getRenderType(ItemStack stack) {
         return this.neobridge$parent().getRenderType(stack);
      }

      @Override
      public List<BakedModel> getRenderPasses(ItemStack stack) {
         return this.neobridge$parent().getRenderPasses(stack);
      }
   }

   @Mixin(WeightedBakedModel.class)
   public abstract static class Weighted implements IBakedModelExtension {
      @Shadow
      @Final
      private SimpleWeightedRandomList<BakedModel> list;

      @Override
      public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random, ModelData data, @Nullable RenderType type) {
         return this.list.getRandomValue(random).map(model -> ((IBakedModelExtension)model).getQuads(state, side, random, data, type)).orElse(List.of());
      }

      @Override
      public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource random, ModelData data) {
         return this.list.getRandomValue(random).map(model -> ((IBakedModelExtension)model).getRenderTypes(state, random, data)).orElse(ChunkRenderTypeSet.none());
      }
   }

   @Mixin(MultiPartBakedModel.class)
   public abstract static class MultiPart implements IBakedModelExtension {
      @Shadow
      @Final
      private List<MultiPartBakedModel.Selector> selectors;
      @Shadow
      @Final
      private Map<BlockState, BitSet> selectorCache;

      public BitSet getSelectors(@Nullable BlockState state) {
         BitSet active = this.selectorCache.get(state);
         if (active == null) {
            active = new BitSet();
            for (int i = 0; i < this.selectors.size(); i++) {
               active.set(i, this.selectors.get(i).condition().test(state));
            }

            this.selectorCache.put(state, active);
         }

         return active;
      }

      @Override
      public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random, ModelData data, @Nullable RenderType type) {
         if (state == null) {
            return List.of();
         }

         List<List<BakedQuad>> quads = new ArrayList<>();
         long seed = random.nextLong();
         BitSet active = this.getSelectors(state);
         for (int i = active.nextSetBit(0); i >= 0; i = active.nextSetBit(i + 1)) {
            BakedModel model = this.selectors.get(i).model();
            if (type == null || ((IBakedModelExtension)model).getRenderTypes(state, random, data).contains(type)) {
               random.setSeed(seed);
               quads.add(((IBakedModelExtension)model).getQuads(state, side, random, MultipartModelData.resolve(data, model), type));
            }
         }

         return ConcatenatedListView.of(quads);
      }

      @Override
      public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
         return MultipartModelData.create(this.selectors, this.getSelectors(state), level, pos, state, data);
      }

      @Override
      public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource random, ModelData data) {
         List<ChunkRenderTypeSet> types = new ArrayList<>();
         this.getSelectors(state).stream().forEach(i -> types.add(((IBakedModelExtension)this.selectors.get(i).model()).getRenderTypes(state, random, data)));
         return ChunkRenderTypeSet.union(types);
      }
   }

   /** O "render_type" do JSON, guardado no modelo cozido (ver ModelPartsMixins). */
   @Mixin(SimpleBakedModel.class)
   public abstract static class Simple implements IBakedModelExtension {
      @Unique
      private RenderTypeGroup neobridge$group() {
         return ((ModelParts.Baked)this).neobridge$renderTypes();
      }

      @Override
      public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource random, ModelData data) {
         RenderTypeGroup group = this.neobridge$group();
         return group.isEmpty() ? ModelExt.getRenderLayers(state) : ChunkRenderTypeSet.of(group.block());
      }

      @Override
      public RenderType getRenderType(ItemStack stack) {
         RenderTypeGroup group = this.neobridge$group();
         return group.isEmpty() ? RenderTypeHelper.getFallbackItemRenderType(stack, (BakedModel)(Object)this) : group.entity();
      }
   }

   @Mixin(BlockModelWrapper.class)
   public abstract static class Item {
      @Shadow
      @Final
      private BakedModel model;
      @Shadow
      @Final
      private List<ItemTintSource> tints;

      @Shadow
      private static boolean hasSpecialAnimatedTexture(ItemStack stack) {
         throw new AssertionError();
      }

      @Inject(method = "update", at = @At("HEAD"), cancellable = true)
      private void neobridge$passes(
         ItemStackRenderState output, ItemStack stack, ItemModelResolver resolver, ItemDisplayContext context, @Nullable ClientLevel level, @Nullable LivingEntity entity,
         int seed, CallbackInfo ci
      ) {
         if (!ModelExt.hasItemLayers(this.model) && !(stack.getItem() instanceof BlockItem block && ModelRenderTypes.inferred(block.getBlock()))) {
            return;
         }

         for (BakedModel pass : ((IBakedModelExtension)this.model).getRenderPasses(stack)) {
            ItemStackRenderState.LayerRenderState layer = output.newLayer();
            if (stack.hasFoil()) {
               layer.setFoilType(hasSpecialAnimatedTexture(stack) ? ItemStackRenderState.FoilType.SPECIAL : ItemStackRenderState.FoilType.STANDARD);
            }

            int[] colors = layer.prepareTintLayers(this.tints.size());
            for (int i = 0; i < this.tints.size(); i++) {
               colors[i] = this.tints.get(i).calculate(stack, level, entity);
            }

            layer.setupBlockModel(pass, ((IBakedModelExtension)pass).getRenderType(stack));
         }

         ci.cancel();
      }
   }

   @Mixin(ItemStackRenderState.class)
   public abstract static class ItemParticle {
      @WrapOperation(
         method = "pickParticleIcon",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/model/BakedModel;getParticleIcon()Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;")
      )
      private TextureAtlasSprite neobridge$icon(BakedModel model, Operation<TextureAtlasSprite> original) {
         return ((IBakedModelExtension)model).getParticleIcon(ModelData.EMPTY);
      }
   }

   @Mixin(ItemStackRenderState.LayerRenderState.class)
   public abstract static class ItemLayer {
      @Shadow
      @Nullable
      private BakedModel model;
      @Shadow(aliases = "this$0")
      @Final
      ItemStackRenderState field_55345;

      @WrapOperation(
         method = "render",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/block/model/ItemTransform;apply(ZLcom/mojang/blaze3d/vertex/PoseStack;)V")
      )
      private void neobridge$transform(ItemTransform transform, boolean leftHand, PoseStack pose, Operation<Void> original) {
         if (this.model != null) {
            ((IBakedModelExtension)this.model).applyTransform(this.field_55345.displayContext, pose, leftHand);
         } else {
            original.call(transform, leftHand, pose);
         }
      }
   }

   /** As particulas de um bloco disfarcado tem a textura do disfarce. */
   @Mixin(TerrainParticle.class)
   public abstract static class Particle {
      @Inject(
         method = "<init>(Lnet/minecraft/client/multiplayer/ClientLevel;DDDDDDLnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)V",
         at = @At("TAIL")
      )
      private void neobridge$sprite(
         ClientLevel level, double x, double y, double z, double xd, double yd, double zd, BlockState state, BlockPos pos, CallbackInfo ci
      ) {
         ModelExt.updateSprite((TerrainParticle)(Object)this, state, pos);
      }
   }
}
