package dev.neobridge.client;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.mojang.math.Transformation;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import net.neoforged.neoforge.client.model.geometry.IGeometryBakingContext;
import net.neoforged.neoforge.client.model.geometry.IGeometryLoader;
import net.neoforged.neoforge.client.model.geometry.IUnbakedGeometry;
import net.neoforged.neoforge.client.model.geometry.UnbakedGeometryHelper;

/**
 * O carregador "neoforge:composite": um modelo feito de varios modelos ("children", cada um um modelo JSON completo,
 * que pode ter o seu "render_type" ou outro carregador). O Create faz assim o display link e outros blocos. No NeoForge
 * cada filho desenha-se na sua camada; aqui juntam-se os quads e o bloco fica na camada que os filhos pedem
 * (ModelRenderTypes).
 */
public final class CompositeGeometry implements IUnbakedGeometry<CompositeGeometry> {
   public static final IGeometryLoader<CompositeGeometry> LOADER = (json, context) -> {
      Map<String, BlockModel> children = new LinkedHashMap<>();
      if (json.has("children")) {
         for (Map.Entry<String, JsonElement> entry : GsonHelper.getAsJsonObject(json, "children").entrySet()) {
            children.put(entry.getKey(), context.deserialize(entry.getValue(), BlockModel.class));
         }
      }

      if (children.isEmpty()) {
         throw new JsonParseException("O carregador neoforge:composite precisa de \"children\" com pelo menos um modelo");
      }

      return new CompositeGeometry(children);
   };
   private final Map<String, BlockModel> children;

   private CompositeGeometry(Map<String, BlockModel> children) {
      this.children = children;
   }

   /** Os modelos filhos, para a camada do bloco (os seus "render_type"). */
   public Iterable<BlockModel> children() {
      return this.children.values();
   }

   @Override
   public void resolveParents(Function<ResourceLocation, UnbakedModel> modelGetter, IGeometryBakingContext context) {
      for (BlockModel child : this.children.values()) {
         child.resolveParents(modelGetter);
      }
   }

   @Override
   public BakedModel bake(
      IGeometryBakingContext context, ModelBaker baker, Function<Material, TextureAtlasSprite> spriteGetter, ModelState modelState, ItemOverrides overrides
   ) {
      ModelState state = context.getRootTransform().equals(Transformation.identity())
         ? modelState
         : UnbakedGeometryHelper.composeRootTransformIntoModelState(modelState, context.getRootTransform());
      List<BakedQuad> unculled = new ArrayList<>();
      Map<Direction, List<BakedQuad>> culled = new EnumMap<>(Direction.class);
      for (Direction direction : Direction.values()) {
         culled.put(direction, new ArrayList<>());
      }

      RandomSource random = RandomSource.create(42L);
      for (Map.Entry<String, BlockModel> entry : this.children.entrySet()) {
         if (context.isComponentVisible(entry.getKey(), true)) {
            BlockModel child = entry.getValue();
            BakedModel part = child.bake(baker, child, spriteGetter, state, true);
            unculled.addAll(part.getQuads(null, null, random));
            for (Direction direction : Direction.values()) {
               culled.get(direction).addAll(part.getQuads(null, direction, random));
            }
         }
      }

      return new SimpleBakedModel(
         unculled,
         culled,
         context.useAmbientOcclusion(),
         context.useBlockLight(),
         context.isGui3d(),
         spriteGetter.apply(context.getMaterial("particle")),
         context.getTransforms(),
         overrides
      );
   }

   @Override
   public Set<String> getConfigurableComponentNames() {
      return this.children.keySet();
   }
}
