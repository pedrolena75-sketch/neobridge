/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.model.geometry;

import com.mojang.math.Transformation;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.client.renderer.block.model.ItemModelGenerator;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.SimpleModelState;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Ajudas do NeoForge para gerar e cozer geometria (o CodeChickenLib faz assim os modelos de itens do ItemQuadBakery).
 * Sem elas os itens desses mods ficavam sem quads.
 */
public final class UnbakedGeometryHelper {
   private static final ItemModelGenerator ITEM_MODEL_GENERATOR = new ItemModelGenerator();
   private static final FaceBakery FACE_BAKERY = new FaceBakery();

   private UnbakedGeometryHelper() {
   }

   /** Os elementos que o modelo "item/generated" vanilla faz a partir de uma camada (o sprite com relevo). */
   public static List<BlockElement> createUnbakedItemElements(int layerIndex, TextureAtlasSprite sprite) {
      return ITEM_MODEL_GENERATOR.processFrames(layerIndex, "layer" + layerIndex, sprite.contents());
   }

   public static List<BakedQuad> bakeElements(List<BlockElement> elements, Function<Material, TextureAtlasSprite> spriteGetter, ModelState modelState) {
      List<BakedQuad> quads = new ArrayList<>();
      bakeElements(quads::add, elements, spriteGetter, modelState);
      return quads;
   }

   public static void bakeElements(
      Consumer<BakedQuad> quadConsumer, List<BlockElement> elements, Function<Material, TextureAtlasSprite> spriteGetter, ModelState modelState
   ) {
      for (BlockElement element : elements) {
         element.faces.forEach((side, face) -> {
            TextureAtlasSprite sprite = spriteGetter.apply(new Material(TextureAtlas.LOCATION_BLOCKS, ResourceLocation.parse(face.texture())));
            quadConsumer.accept(bakeElementFace(element, face, sprite, side, modelState));
         });
      }
   }

   public static BakedQuad bakeElementFace(BlockElement element, BlockElementFace face, TextureAtlasSprite sprite, Direction direction, ModelState state) {
      return FACE_BAKERY.bakeQuad(element.from, element.to, face, sprite, direction, state, element.rotation, element.shade, element.lightEmission);
   }

   /**
    * Junta a transformacao da raiz do modelo a do ModelState, com a origem no canto negativo do bloco, que e como o
    * FaceBakery aplica a transformacao (como no NeoForge).
    */
   public static ModelState composeRootTransformIntoModelState(ModelState modelState, Transformation rootTransform) {
      return new SimpleModelState(modelState.getRotation().compose(applyOrigin(rootTransform, new Vector3f(-0.5F, -0.5F, -0.5F))), modelState.isUvLocked());
   }

   /** Transformation.applyOrigin do NeoForge: a transformacao feita em volta de outra origem. */
   private static Transformation applyOrigin(Transformation transform, Vector3f origin) {
      if (transform.equals(Transformation.identity())) {
         return Transformation.identity();
      }

      Matrix4f matrix = new Matrix4f().translation(origin);
      matrix.mul(transform.getMatrix());
      matrix.translate(-origin.x(), -origin.y(), -origin.z());
      return new Transformation(matrix);
   }
}
