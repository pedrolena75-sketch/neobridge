package net.neoforged.neoforge.client.model;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.mojang.math.Transformation;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.GsonHelper;
import net.neoforged.neoforge.client.model.geometry.IGeometryBakingContext;
import net.neoforged.neoforge.client.model.geometry.IGeometryLoader;
import net.neoforged.neoforge.client.model.geometry.IUnbakedGeometry;

/** "neoforge:elements": os "elements" do JSON cozidos como no vanilla. O Robot do Mekanism estende esta classe. */
public class ElementsModel implements IUnbakedGeometry<ElementsModel> {
   public static final IGeometryLoader<ElementsModel> LOADER = (json, context) -> {
      if (!json.has("elements")) {
         throw new JsonParseException("Um modelo neoforge:elements precisa de \"elements\"");
      }

      List<BlockElement> elements = new ArrayList<>();
      for (JsonElement element : GsonHelper.getAsJsonArray(json, "elements")) {
         elements.add(context.deserialize(element, BlockElement.class));
      }

      return new ElementsModel(elements);
   };
   private final List<BlockElement> elements;

   public ElementsModel(List<BlockElement> elements) {
      this.elements = elements;
   }

   @Override
   public BakedModel bake(
      IGeometryBakingContext context, ModelBaker baker, Function<Material, TextureAtlasSprite> spriteGetter, ModelState modelState, ItemOverrides overrides
   ) {
      Transformation root = context.getRootTransform();
      Transformation transform = root.equals(Transformation.identity()) ? modelState.getRotation() : modelState.getRotation().compose(root);
      ModelState state = new net.minecraft.client.resources.model.ModelState() {
         @Override
         public Transformation getRotation() {
            return transform;
         }

         @Override
         public boolean isUvLocked() {
            return modelState.isUvLocked();
         }
      };
      List<BakedQuad> unculled = new ArrayList<>();
      Map<Direction, List<BakedQuad>> culled = new EnumMap<>(Direction.class);
      for (Direction direction : Direction.values()) {
         culled.put(direction, new ArrayList<>());
      }

      for (BlockElement element : this.elements) {
         for (Map.Entry<Direction, BlockElementFace> entry : element.faces.entrySet()) {
            BlockElementFace face = entry.getValue();
            BakedQuad quad = BlockModel.bakeFace(element, face, spriteGetter.apply(context.getMaterial(face.texture())), entry.getKey(), state);
            if (face.cullForDirection() == null) {
               unculled.add(quad);
            } else {
               culled.get(Direction.rotate(transform.getMatrix(), face.cullForDirection())).add(quad);
            }
         }
      }

      return new SimpleBakedModel(
         unculled, culled, context.useAmbientOcclusion(), context.useBlockLight(), context.isGui3d(), spriteGetter.apply(context.getMaterial("particle")),
         context.getTransforms(), overrides
      );
   }
}
