package dev.neobridge.compat.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.math.Transformation;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.block.model.TextureSlots;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.client.resources.model.SpriteGetter;
import net.minecraft.util.GsonHelper;
import net.neoforged.neoforge.client.RenderTypeGroup;
import net.neoforged.neoforge.client.model.ExtraFaceData;
import net.neoforged.neoforge.client.model.UnbakedElementsHelper;
import org.apache.commons.lang3.mutable.MutableObject;
import org.joml.Vector3f;

/**
 * O que o NeoForge junta as pecas dos modelos e a vanilla nao tem onde guardar. Os construtores a mais passam pelo
 * JarPatcher.CTOR_ARG_ADAPTERS: os argumentos novos ficam aqui ate o construtor da vanilla acabar, e o ModelPartsMixins
 * vem busca-los.
 */
public interface ModelParts {
   ThreadLocal<Object[]> PENDING = new ThreadLocal<>();

   interface Element {
      ExtraFaceData getFaceData();

      void setFaceData(ExtraFaceData data);
   }

   interface Face {
      ExtraFaceData faceData();

      MutableObject<BlockElement> parent();

      void neobridge$setFaceData(ExtraFaceData data);
   }

   interface Quad {
      boolean hasAmbientOcclusion();

      void neobridge$setAmbientOcclusion(boolean value);
   }

   interface Block {
      void neobridge$setProperties(Transformation root, RenderTypeGroup renderType, Map<String, Boolean> visibility);
   }

   interface Baked {
      RenderTypeGroup neobridge$renderTypes();

      void neobridge$setRenderTypes(RenderTypeGroup group);
   }

   interface Display {
      void neobridge$setRightRotation(Vector3f rotation);
   }

   /** Os argumentos que um construtor do NeoForge deixou, so se forem para este tipo de peca. */
   static Object[] take(Class<?> owner) {
      Object[] pending = PENDING.get();
      if (pending == null || pending[0] != owner) {
         return null;
      }

      PENDING.remove();
      return pending;
   }

   static ItemTransforms baked(ItemTransforms last, RenderTypeGroup group) {
      PENDING.set(new Object[]{Baked.class, group});
      return last;
   }

   static ItemTransforms block(ItemTransforms last, Transformation root, RenderTypeGroup group, Map<String, Boolean> visibility) {
      PENDING.set(new Object[]{Block.class, root, group, visibility});
      return last;
   }

   static int element(int last, ExtraFaceData data) {
      PENDING.set(new Object[]{Element.class, data});
      return last;
   }

   static int quad(int last, boolean ambientOcclusion) {
      PENDING.set(new Object[]{Quad.class, ambientOcclusion});
      return last;
   }

   static BlockFaceUV face(BlockFaceUV last, ExtraFaceData data, MutableObject<BlockElement> parent) {
      PENDING.set(new Object[]{Face.class, data, parent});
      return last;
   }

   static Vector3f display(Vector3f last, Vector3f rightRotation) {
      PENDING.set(new Object[]{Display.class, rightRotation});
      return last;
   }

   /** SimpleBakedModel.bakeElements do NeoForge: com a transformacao da raiz e a camada em que se desenha. */
   static BakedModel bakeElements(
      List<BlockElement> elements, TextureSlots slots, SpriteGetter sprites, ModelState state, boolean ambientOcclusion, boolean blockLight, boolean gui3d,
      ItemTransforms transforms, Transformation root, RenderTypeGroup group
   ) {
      ModelState composed = root.equals(Transformation.identity()) ? state : UnbakedElementsHelper.composeRootTransformIntoModelState(state, root);
      return RenderTypedModel.of(SimpleBakedModel.bakeElements(elements, slots, sprites, composed, ambientOcclusion, blockLight, gui3d, transforms), group);
   }

   static Vector3f vector(JsonObject json, String key) {
      JsonArray values = GsonHelper.getAsJsonArray(json, key);
      return new Vector3f(values.get(0).getAsFloat(), values.get(1).getAsFloat(), values.get(2).getAsFloat());
   }
}
