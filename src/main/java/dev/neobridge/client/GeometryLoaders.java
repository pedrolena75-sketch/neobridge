package dev.neobridge.client;

import dev.neobridge.NeoBridge;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.ExtraFaceData;
import net.neoforged.neoforge.client.model.geometry.IGeometryBakingContext;
import net.neoforged.neoforge.client.model.geometry.IGeometryLoader;
import net.neoforged.neoforge.client.model.geometry.IUnbakedGeometry;
import net.neoforged.neoforge.client.model.geometry.UnbakedGeometryHelper;
import org.jetbrains.annotations.Nullable;

/**
 * Carregadores de geometria dos mods NeoForge ("loader" no JSON do modelo): o CodeChickenLib desenha assim as ferramentas
 * e armaduras do Draconic. O JSON continua a ser lido pelo vanilla; a geometria fica presa ao BlockModel
 * (BlockModelGeometryMixin) e e ela que coze o modelo, como no NeoForge. Sem isto esses itens ficavam invisiveis.
 */
public final class GeometryLoaders {
   private static final Map<ResourceLocation, IGeometryLoader<?>> LOADERS = new ConcurrentHashMap<>();
   private static final Set<ResourceLocation> WARNED = ConcurrentHashMap.newKeySet();

   static {
      // os carregadores que o proprio NeoForge traz
      register(ResourceLocation.fromNamespaceAndPath("neoforge", "obj"), net.neoforged.neoforge.client.model.obj.ObjLoader.INSTANCE);
      register(ResourceLocation.fromNamespaceAndPath("neoforge", "elements"), net.neoforged.neoforge.client.model.ElementsModel.LOADER);
      register(ResourceLocation.fromNamespaceAndPath("neoforge", "composite"), CompositeGeometry.LOADER);
      register(ResourceLocation.fromNamespaceAndPath("neoforge", "separate_transforms"), net.neoforged.neoforge.client.model.SeparateTransformsModel.Loader.INSTANCE);
      register(ResourceLocation.fromNamespaceAndPath("neoforge", "empty"), (IGeometryLoader<Empty>)(json, context) -> new Empty());
      register(ResourceLocation.fromNamespaceAndPath("neoforge", "fluid_container"), (IGeometryLoader<FluidBucket>)(json, context) -> new FluidBucket());
      register(ResourceLocation.fromNamespaceAndPath("neoforge", "item_layers"), (IGeometryLoader<ItemLayers>)(json, context) -> ItemLayers.read(json));
   }

   private GeometryLoaders() {
   }

   /**
    * "neoforge:fluid_container": o balde com a mascara do fluido, pintada pelo DynamicFluidContainerModel.Colors. Nao depende
    * das texturas do modelo pai, que podem vir do Porting Lib (com "base" e "fluid", que o vanilla ignora: o item ficava vazio).
    */
   private static final class FluidBucket implements IUnbakedGeometry<FluidBucket> {
      private static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath("neobridge", "item/fluid_bucket");

      @Override
      public BakedModel bake(
         IGeometryBakingContext context, ModelBaker baker, Function<Material, TextureAtlasSprite> spriteGetter, ModelState modelState, ItemOverrides overrides
      ) {
         return baker.bake(MODEL, modelState);
      }

      @Override
      public void resolveParents(Function<ResourceLocation, net.minecraft.client.resources.model.UnbakedModel> modelGetter, IGeometryBakingContext context) {
         modelGetter.apply(MODEL).resolveParents(modelGetter);
      }
   }

   /** "neoforge:item_layers": um item/generated em que cada camada pode ter cor e luz suas (os LEDs do painel QIO do Mekanism). */
   private record ItemLayers(Map<Integer, ExtraFaceData> layers) implements IUnbakedGeometry<ItemLayers> {
      static ItemLayers read(com.google.gson.JsonObject json) {
         Map<Integer, ExtraFaceData> layers = new java.util.HashMap<>();
         com.google.gson.JsonObject data = json.has("neoforge_data") ? json.getAsJsonObject("neoforge_data") : new com.google.gson.JsonObject();
         if (data.has("layers")) {
            data.getAsJsonObject("layers").entrySet().forEach(e -> layers.put(Integer.parseInt(e.getKey()), ExtraFaceData.read(e.getValue(), ExtraFaceData.DEFAULT)));
         }

         return new ItemLayers(layers);
      }

      @Override
      public BakedModel bake(
         IGeometryBakingContext context, ModelBaker baker, Function<Material, TextureAtlasSprite> spriteGetter, ModelState modelState, ItemOverrides overrides
      ) {
         List<BakedQuad> quads = new java.util.ArrayList<>();
         for (int i = 0; context.hasMaterial("layer" + i); i++) {
            TextureAtlasSprite sprite = spriteGetter.apply(context.getMaterial("layer" + i));
            List<BakedQuad> layer = UnbakedGeometryHelper.bakeElements(UnbakedGeometryHelper.createUnbakedItemElements(i, sprite), material -> sprite, modelState);
            ExtraFaceData data = this.layers.getOrDefault(i, ExtraFaceData.DEFAULT);
            layer.forEach(quad -> FaceData.apply(data, quad));
            quads.addAll(layer);
         }

         Map<Direction, List<BakedQuad>> culled = new EnumMap<>(Direction.class);
         for (Direction direction : Direction.values()) {
            culled.put(direction, List.of());
         }

         TextureAtlasSprite particle = spriteGetter.apply(context.getMaterial(context.hasMaterial("particle") ? "particle" : "layer0"));
         return new SimpleBakedModel(
            quads, culled, context.useAmbientOcclusion(), context.useBlockLight(), context.isGui3d(), particle, context.getTransforms(), overrides
         );
      }
   }

   /** "neoforge:empty": um modelo sem nada (so as particulas, se o JSON tiver "particle"). */
   private static final class Empty implements IUnbakedGeometry<Empty> {
      @Override
      public BakedModel bake(
         IGeometryBakingContext context, ModelBaker baker, Function<Material, TextureAtlasSprite> spriteGetter, ModelState modelState, ItemOverrides overrides
      ) {
         Map<Direction, List<BakedQuad>> culled = new EnumMap<>(Direction.class);
         for (Direction direction : Direction.values()) {
            culled.put(direction, List.of());
         }

         Material particle = context.hasMaterial("particle")
            ? context.getMaterial("particle")
            : new Material(TextureAtlas.LOCATION_BLOCKS, MissingTextureAtlasSprite.getLocation());
         return new SimpleBakedModel(List.of(), culled, false, false, false, spriteGetter.apply(particle), ItemTransforms.NO_TRANSFORMS, ItemOverrides.EMPTY);
      }
   }

   public static void register(ResourceLocation id, IGeometryLoader<?> loader) {
      LOADERS.put(id, loader);
   }

   @Nullable
   public static IGeometryLoader<?> get(ResourceLocation id) {
      IGeometryLoader<?> loader = LOADERS.get(id);
      // so os carregadores de mods NeoForge: os de mods Fabric (ex.: Sophisticated Core) sao do Porting Lib
      if (loader == null && dev.neobridge.NeoModManager.isNeoForgeMod(id.getNamespace()) && WARNED.add(id)) {
         NeoBridge.LOG.warn("Modelos com o carregador {} ficam com a forma do JSON: nenhum mod NeoForge o registou", id);
      }

      return loader;
   }

   /** BlockModel com a geometria de um mod e o "render_type" do JSON (os dois herdam-se do modelo pai). */
   public interface Holder {
      void neobridge$setGeometry(IUnbakedGeometry<?> geometry);

      void neobridge$setRenderType(@Nullable ResourceLocation renderType);

      @Nullable
      IUnbakedGeometry<?> neobridge$ownGeometry();

      @Nullable
      ResourceLocation neobridge$ownRenderType();

      @Nullable
      BlockModel neobridge$parent();
   }

   /** O "render_type" do modelo ou do pai mais proximo que o tenha, como no BlockGeometryBakingContext do NeoForge. */
   @Nullable
   public static ResourceLocation renderType(@Nullable BlockModel model) {
      for (BlockModel m = model; m != null; m = ((Holder)m).neobridge$parent()) {
         ResourceLocation type = ((Holder)m).neobridge$ownRenderType();
         if (type != null) {
            return type;
         }
      }

      return null;
   }

   /** A geometria do modelo ou do pai mais proximo que a tenha, com o modelo onde estava. */
   @Nullable
   public static BlockModel withGeometry(@Nullable BlockModel model) {
      for (BlockModel m = model; m != null; m = ((Holder)m).neobridge$parent()) {
         if (((Holder)m).neobridge$ownGeometry() != null) {
            return m;
         }
      }

      return null;
   }

   /** Como o BlockGeometryBakingContext do NeoForge: o que o JSON do modelo diz. */
   public record Context(BlockModel model, boolean gui3d, @Nullable ResourceLocation renderType) implements IGeometryBakingContext {
      @Override
      public String getModelName() {
         return this.model.name;
      }

      @Override
      public boolean hasMaterial(String name) {
         return this.model.hasTexture(name);
      }

      @Override
      public Material getMaterial(String name) {
         return this.model.getMaterial(name);
      }

      @Override
      public boolean isGui3d() {
         return this.gui3d;
      }

      @Override
      public boolean useBlockLight() {
         return this.model.getGuiLight().lightLikeBlock();
      }

      @Override
      public boolean useAmbientOcclusion() {
         return this.model.hasAmbientOcclusion();
      }

      @Override
      public ItemTransforms getTransforms() {
         return this.model.getTransforms();
      }

      @Override
      public ResourceLocation getRenderTypeHint() {
         return this.renderType;
      }
   }
}
