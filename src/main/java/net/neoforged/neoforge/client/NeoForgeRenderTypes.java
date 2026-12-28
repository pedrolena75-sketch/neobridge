package net.neoforged.neoforge.client;

import java.util.function.Supplier;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;

/**
 * Tipos de desenho extra do NeoForge.
 *
 * <p>shortcut: cada um usa o tipo vanilla mais parecido em vez de um proprio (os "unlit" ficam com o emissivo, e o
 * filtro linear do texto e ignorado); fazer os proprios se um mod se vir mal desenhado.
 */
public enum NeoForgeRenderTypes {
   ITEM_LAYERED_SOLID(() -> getItemLayeredSolid(TextureAtlas.LOCATION_BLOCKS)),
   ITEM_LAYERED_CUTOUT(() -> getItemLayeredCutout(TextureAtlas.LOCATION_BLOCKS)),
   ITEM_LAYERED_CUTOUT_MIPPED(() -> getItemLayeredCutoutMipped(TextureAtlas.LOCATION_BLOCKS)),
   ITEM_LAYERED_TRANSLUCENT(() -> getItemLayeredTranslucent(TextureAtlas.LOCATION_BLOCKS)),
   ITEM_UNSORTED_TRANSLUCENT(() -> getUnsortedTranslucent(TextureAtlas.LOCATION_BLOCKS)),
   ITEM_UNLIT_TRANSLUCENT(() -> getUnlitTranslucent(TextureAtlas.LOCATION_BLOCKS)),
   ITEM_UNSORTED_UNLIT_TRANSLUCENT(() -> getUnlitTranslucent(TextureAtlas.LOCATION_BLOCKS, false)),
   TRANSLUCENT_ON_PARTICLES_TARGET(() -> getTranslucentParticlesTarget(TextureAtlas.LOCATION_BLOCKS));

   public static boolean enableTextTextureLinearFiltering = false;
   private final Supplier<RenderType> renderTypeSupplier;

   NeoForgeRenderTypes(Supplier<RenderType> renderTypeSupplier) {
      this.renderTypeSupplier = renderTypeSupplier;
   }

   public static RenderType getItemLayeredSolid(ResourceLocation texture) {
      return RenderType.entitySolid(texture);
   }

   public static RenderType getItemLayeredCutout(ResourceLocation texture) {
      return RenderType.entityCutout(texture);
   }

   public static RenderType getItemLayeredCutoutMipped(ResourceLocation texture) {
      return RenderType.entitySmoothCutout(texture);
   }

   public static RenderType getItemLayeredTranslucent(ResourceLocation texture) {
      return RenderType.itemEntityTranslucentCull(texture);
   }

   public static RenderType getUnsortedTranslucent(ResourceLocation texture) {
      return RenderType.entityTranslucent(texture);
   }

   public static RenderType getUnlitTranslucent(ResourceLocation texture) {
      return getUnlitTranslucent(texture, true);
   }

   public static RenderType getUnlitTranslucent(ResourceLocation texture, boolean sorted) {
      return RenderType.entityTranslucentEmissive(texture);
   }

   public static RenderType getEntityCutoutMipped(ResourceLocation texture) {
      return RenderType.entitySmoothCutout(texture);
   }

   public static RenderType getText(ResourceLocation texture) {
      return RenderType.text(texture);
   }

   public static RenderType getTextIntensity(ResourceLocation texture) {
      return RenderType.textIntensity(texture);
   }

   public static RenderType getTextPolygonOffset(ResourceLocation texture) {
      return RenderType.textPolygonOffset(texture);
   }

   public static RenderType getTextIntensityPolygonOffset(ResourceLocation texture) {
      return RenderType.textIntensityPolygonOffset(texture);
   }

   public static RenderType getTextSeeThrough(ResourceLocation texture) {
      return RenderType.textSeeThrough(texture);
   }

   public static RenderType getTextIntensitySeeThrough(ResourceLocation texture) {
      return RenderType.textIntensitySeeThrough(texture);
   }

   public static RenderType getTranslucentParticlesTarget(ResourceLocation texture) {
      return RenderType.itemEntityTranslucentCull(texture);
   }

   public RenderType get() {
      return this.renderTypeSupplier.get();
   }
}
