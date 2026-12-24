package net.neoforged.neoforge.client.model;

import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.neobridge.compat.client.ModelExt;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.geometry.IGeometryBakingContext;
import net.neoforged.neoforge.client.model.geometry.IGeometryLoader;
import net.neoforged.neoforge.client.model.geometry.IUnbakedGeometry;
import org.jetbrains.annotations.Nullable;

/**
 * O carregador "neoforge:separate_transforms": um modelo "base" e, para algumas vistas (mao esquerda, inventario...), um
 * modelo proprio em "perspectives". A Meka-Tool do Mekanism usa-o: a base e o modelo OBJ da mao direita e a mao esquerda
 * tem o modelo espelhado. Sem isto o item ficava com o JSON de fora, que nao tem texturas, e nao se via. Os nomes da classe
 * e dos campos do Baked sao os do NeoForge: o Mekanism procura-os por reflexao para dar luz propria a cada vista.
 */
public class SeparateTransformsModel implements IUnbakedGeometry<SeparateTransformsModel> {
   private final BlockModel baseModel;
   private final ImmutableMap<ItemDisplayContext, BlockModel> perspectives;

   public SeparateTransformsModel(BlockModel baseModel, ImmutableMap<ItemDisplayContext, BlockModel> perspectives) {
      this.baseModel = baseModel;
      this.perspectives = perspectives;
   }

   @Override
   public BakedModel bake(
      IGeometryBakingContext context, ModelBaker baker, Function<Material, TextureAtlasSprite> spriteGetter, ModelState modelState, ItemOverrides overrides
   ) {
      boolean blockLight = context.useBlockLight();
      BakedModel base = this.baseModel.bake(baker, this.baseModel, spriteGetter, modelState, blockLight);
      Map<ItemDisplayContext, BakedModel> baked = new EnumMap<>(ItemDisplayContext.class);
      for (Map.Entry<ItemDisplayContext, BlockModel> entry : this.perspectives.entrySet()) {
         BlockModel perspective = entry.getValue();
         baked.put(entry.getKey(), perspective.bake(baker, perspective, spriteGetter, modelState, blockLight));
      }

      TextureAtlasSprite particle = context.hasMaterial("particle") ? spriteGetter.apply(context.getMaterial("particle")) : base.getParticleIcon();
      return new Baked(context.useAmbientOcclusion(), context.isGui3d(), blockLight, particle, overrides, base, ImmutableMap.copyOf(baked));
   }

   @Override
   public void resolveParents(Function<ResourceLocation, UnbakedModel> modelGetter, IGeometryBakingContext context) {
      this.baseModel.resolveParents(modelGetter);
      for (BlockModel perspective : this.perspectives.values()) {
         perspective.resolveParents(modelGetter);
      }
   }

   /** Desenha a base; o applyTransform escolhe o modelo da vista, como no NeoForge. */
   public static class Baked implements IDynamicBakedModel {
      private final boolean isAmbientOcclusion;
      private final boolean isGui3d;
      private final boolean isSideLit;
      private final TextureAtlasSprite particle;
      private final ItemOverrides overrides;
      // nao final: o Mekanism troca-os por reflexao (ClientRegistration.lightBakedModel)
      private BakedModel baseModel;
      private ImmutableMap<ItemDisplayContext, BakedModel> perspectives;

      public Baked(
         boolean isAmbientOcclusion,
         boolean isGui3d,
         boolean isSideLit,
         TextureAtlasSprite particle,
         ItemOverrides overrides,
         BakedModel baseModel,
         ImmutableMap<ItemDisplayContext, BakedModel> perspectives
      ) {
         this.isAmbientOcclusion = isAmbientOcclusion;
         this.isGui3d = isGui3d;
         this.isSideLit = isSideLit;
         this.particle = particle;
         this.overrides = overrides;
         this.baseModel = baseModel;
         this.perspectives = perspectives;
      }

      @Override
      public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand, ModelData data, @Nullable RenderType renderType) {
         return ModelExt.getQuads(this.baseModel, state, side, rand, data, renderType);
      }

      @Override
      public boolean useAmbientOcclusion() {
         return this.isAmbientOcclusion;
      }

      @Override
      public boolean isGui3d() {
         return this.isGui3d;
      }

      @Override
      public boolean usesBlockLight() {
         return this.isSideLit;
      }

      @Override
      public boolean isCustomRenderer() {
         return false;
      }

      @Override
      public TextureAtlasSprite getParticleIcon() {
         return this.particle;
      }

      @Override
      public ItemOverrides getOverrides() {
         return this.overrides;
      }

      @Override
      public ItemTransforms getTransforms() {
         return this.baseModel.getTransforms();
      }

      /** O modelo desta vista ja posicionado (chamado pelo ModelExt, que o ItemRenderer usa). */
      public BakedModel applyTransform(ItemDisplayContext context, PoseStack poseStack, boolean applyLeftHandTransform) {
         BakedModel perspective = this.perspectives.get(context);
         return ModelExt.applyTransform(perspective != null ? perspective : this.baseModel, context, poseStack, applyLeftHandTransform);
      }
   }

   public static final class Loader implements IGeometryLoader<SeparateTransformsModel> {
      public static final Loader INSTANCE = new Loader();

      private Loader() {
      }

      @Override
      public SeparateTransformsModel read(JsonObject json, JsonDeserializationContext context) {
         BlockModel base = context.deserialize(GsonHelper.getAsJsonObject(json, "base"), BlockModel.class);
         JsonObject data = GsonHelper.getAsJsonObject(json, "perspectives", new JsonObject());
         ImmutableMap.Builder<ItemDisplayContext, BlockModel> perspectives = ImmutableMap.builder();
         for (ItemDisplayContext display : ItemDisplayContext.values()) {
            JsonObject perspective = perspective(data, display);
            if (perspective != null) {
               perspectives.put(display, context.deserialize(perspective, BlockModel.class));
            }
         }

         return new SeparateTransformsModel(base, perspectives.build());
      }

      /** A vista pelo nome do jogo ("firstperson_lefthand") ou pelo da constante ("first_person_left_hand", o do Mekanism). */
      @Nullable
      private static JsonObject perspective(JsonObject data, ItemDisplayContext display) {
         String serialized = display.getSerializedName();
         if (data.has(serialized)) {
            return GsonHelper.getAsJsonObject(data, serialized);
         }

         String constant = display.name().toLowerCase(Locale.ROOT);
         return data.has(constant) ? GsonHelper.getAsJsonObject(data, constant) : null;
      }
   }
}
