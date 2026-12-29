package net.neoforged.neoforge.client.gui.map;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.MapDecorationTextureManager;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

public final class MapDecorationRendererManager {
   static final Map<MapDecorationType, IMapDecorationRenderer> RENDERERS = new IdentityHashMap<>();

   private MapDecorationRendererManager() {
   }

   public static boolean neobridge$any() {
      return !RENDERERS.isEmpty();
   }

   /** true se um mod desenhou a marca e o vanilla ja nao tem de a desenhar. */
   public static boolean render(
      MapDecoration decoration, PoseStack poseStack, MultiBufferSource bufferSource, MapItemSavedData mapData,
      MapDecorationTextureManager decorationTextures, boolean inItemFrame, int packedLight, int index
   ) {
      IMapDecorationRenderer renderer = RENDERERS.get(decoration.type().value());
      return renderer != null && renderer.render(decoration, poseStack, bufferSource, mapData, decorationTextures, inItemFrame, packedLight, index);
   }

   public static void init() {
   }
}
