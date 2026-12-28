package net.neoforged.neoforge.client;

public enum NeoForgeRenderTypes {
   ITEM_LAYERED_SOLID((java.util.function.Supplier<net.minecraft.client.renderer.RenderType>)null), ITEM_LAYERED_CUTOUT((java.util.function.Supplier<net.minecraft.client.renderer.RenderType>)null), ITEM_LAYERED_CUTOUT_MIPPED((java.util.function.Supplier<net.minecraft.client.renderer.RenderType>)null), ITEM_LAYERED_TRANSLUCENT((java.util.function.Supplier<net.minecraft.client.renderer.RenderType>)null), ITEM_UNSORTED_TRANSLUCENT((java.util.function.Supplier<net.minecraft.client.renderer.RenderType>)null), ITEM_UNLIT_TRANSLUCENT((java.util.function.Supplier<net.minecraft.client.renderer.RenderType>)null), ITEM_UNSORTED_UNLIT_TRANSLUCENT((java.util.function.Supplier<net.minecraft.client.renderer.RenderType>)null), TRANSLUCENT_ON_PARTICLES_TARGET((java.util.function.Supplier<net.minecraft.client.renderer.RenderType>)null);
   public static boolean enableTextTextureLinearFiltering;
   private java.util.function.Supplier<net.minecraft.client.renderer.RenderType> renderTypeSupplier;
   private NeoForgeRenderTypes(java.util.function.Supplier<net.minecraft.client.renderer.RenderType> p0) {
      this.renderTypeSupplier = p0;
   }
   public static net.minecraft.client.renderer.RenderType getItemLayeredSolid(net.minecraft.resources.ResourceLocation p0) {
      return (net.minecraft.client.renderer.RenderType)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.renderer.RenderType.class, null, NeoForgeRenderTypes.class, "net/neoforged/neoforge/client/NeoForgeRenderTypes", "getItemLayeredSolid");
   }
   public static net.minecraft.client.renderer.RenderType getItemLayeredCutout(net.minecraft.resources.ResourceLocation p0) {
      return (net.minecraft.client.renderer.RenderType)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.renderer.RenderType.class, null, NeoForgeRenderTypes.class, "net/neoforged/neoforge/client/NeoForgeRenderTypes", "getItemLayeredCutout");
   }
   public static net.minecraft.client.renderer.RenderType getItemLayeredCutoutMipped(net.minecraft.resources.ResourceLocation p0) {
      return (net.minecraft.client.renderer.RenderType)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.renderer.RenderType.class, null, NeoForgeRenderTypes.class, "net/neoforged/neoforge/client/NeoForgeRenderTypes", "getItemLayeredCutoutMipped");
   }
   public static net.minecraft.client.renderer.RenderType getItemLayeredTranslucent(net.minecraft.resources.ResourceLocation p0) {
      return (net.minecraft.client.renderer.RenderType)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.renderer.RenderType.class, null, NeoForgeRenderTypes.class, "net/neoforged/neoforge/client/NeoForgeRenderTypes", "getItemLayeredTranslucent");
   }
   public static net.minecraft.client.renderer.RenderType getUnsortedTranslucent(net.minecraft.resources.ResourceLocation p0) {
      return (net.minecraft.client.renderer.RenderType)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.renderer.RenderType.class, null, NeoForgeRenderTypes.class, "net/neoforged/neoforge/client/NeoForgeRenderTypes", "getUnsortedTranslucent");
   }
   public static net.minecraft.client.renderer.RenderType getUnlitTranslucent(net.minecraft.resources.ResourceLocation p0) {
      return (net.minecraft.client.renderer.RenderType)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.renderer.RenderType.class, null, NeoForgeRenderTypes.class, "net/neoforged/neoforge/client/NeoForgeRenderTypes", "getUnlitTranslucent");
   }
   public static net.minecraft.client.renderer.RenderType getUnlitTranslucent(net.minecraft.resources.ResourceLocation p0, boolean p1) {
      return (net.minecraft.client.renderer.RenderType)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.renderer.RenderType.class, null, NeoForgeRenderTypes.class, "net/neoforged/neoforge/client/NeoForgeRenderTypes", "getUnlitTranslucent");
   }
   public static net.minecraft.client.renderer.RenderType getEntityCutoutMipped(net.minecraft.resources.ResourceLocation p0) {
      return (net.minecraft.client.renderer.RenderType)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.renderer.RenderType.class, null, NeoForgeRenderTypes.class, "net/neoforged/neoforge/client/NeoForgeRenderTypes", "getEntityCutoutMipped");
   }
   public static net.minecraft.client.renderer.RenderType getText(net.minecraft.resources.ResourceLocation p0) {
      return (net.minecraft.client.renderer.RenderType)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.renderer.RenderType.class, null, NeoForgeRenderTypes.class, "net/neoforged/neoforge/client/NeoForgeRenderTypes", "getText");
   }
   public static net.minecraft.client.renderer.RenderType getTextIntensity(net.minecraft.resources.ResourceLocation p0) {
      return (net.minecraft.client.renderer.RenderType)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.renderer.RenderType.class, null, NeoForgeRenderTypes.class, "net/neoforged/neoforge/client/NeoForgeRenderTypes", "getTextIntensity");
   }
   public static net.minecraft.client.renderer.RenderType getTextPolygonOffset(net.minecraft.resources.ResourceLocation p0) {
      return (net.minecraft.client.renderer.RenderType)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.renderer.RenderType.class, null, NeoForgeRenderTypes.class, "net/neoforged/neoforge/client/NeoForgeRenderTypes", "getTextPolygonOffset");
   }
   public static net.minecraft.client.renderer.RenderType getTextIntensityPolygonOffset(net.minecraft.resources.ResourceLocation p0) {
      return (net.minecraft.client.renderer.RenderType)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.renderer.RenderType.class, null, NeoForgeRenderTypes.class, "net/neoforged/neoforge/client/NeoForgeRenderTypes", "getTextIntensityPolygonOffset");
   }
   public static net.minecraft.client.renderer.RenderType getTextSeeThrough(net.minecraft.resources.ResourceLocation p0) {
      return (net.minecraft.client.renderer.RenderType)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.renderer.RenderType.class, null, NeoForgeRenderTypes.class, "net/neoforged/neoforge/client/NeoForgeRenderTypes", "getTextSeeThrough");
   }
   public static net.minecraft.client.renderer.RenderType getTextIntensitySeeThrough(net.minecraft.resources.ResourceLocation p0) {
      return (net.minecraft.client.renderer.RenderType)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.renderer.RenderType.class, null, NeoForgeRenderTypes.class, "net/neoforged/neoforge/client/NeoForgeRenderTypes", "getTextIntensitySeeThrough");
   }
   public static net.minecraft.client.renderer.RenderType getTranslucentParticlesTarget(net.minecraft.resources.ResourceLocation p0) {
      return (net.minecraft.client.renderer.RenderType)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.renderer.RenderType.class, null, NeoForgeRenderTypes.class, "net/neoforged/neoforge/client/NeoForgeRenderTypes", "getTranslucentParticlesTarget");
   }
   public net.minecraft.client.renderer.RenderType get() {
      return (net.minecraft.client.renderer.RenderType)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.renderer.RenderType.class, this, NeoForgeRenderTypes.class, "net/neoforged/neoforge/client/NeoForgeRenderTypes", "get");
   }

   static class CustomizableTextureState extends net.minecraft.client.renderer.RenderStateShard.TextureStateShard {
      private java.util.function.BooleanSupplier blurSupplier;
      private java.util.function.BooleanSupplier mipmapSupplier;
      private CustomizableTextureState(net.minecraft.resources.ResourceLocation p0, java.util.function.BooleanSupplier p1, java.util.function.BooleanSupplier p2) {
         super((net.minecraft.resources.ResourceLocation)null, net.minecraft.util.TriState.DEFAULT, false);
         this.blurSupplier = p1;
         this.mipmapSupplier = p2;
      }
      public void setupRenderState() {
      }
   }

   static class Internal {
      private static final net.minecraft.client.renderer.RenderStateShard.ShaderStateShard RENDERTYPE_ENTITY_TRANSLUCENT_UNLIT_SHADER = null;
      public static java.util.function.Function<net.minecraft.resources.ResourceLocation, net.minecraft.client.renderer.RenderType> UNSORTED_TRANSLUCENT;
      public static java.util.function.Function<net.minecraft.resources.ResourceLocation, net.minecraft.client.renderer.RenderType> UNLIT_TRANSLUCENT_SORTED;
      public static java.util.function.Function<net.minecraft.resources.ResourceLocation, net.minecraft.client.renderer.RenderType> UNLIT_TRANSLUCENT_UNSORTED;
      public static java.util.function.Function<net.minecraft.resources.ResourceLocation, net.minecraft.client.renderer.RenderType> LAYERED_ITEM_SOLID;
      public static java.util.function.Function<net.minecraft.resources.ResourceLocation, net.minecraft.client.renderer.RenderType> LAYERED_ITEM_CUTOUT;
      public static java.util.function.Function<net.minecraft.resources.ResourceLocation, net.minecraft.client.renderer.RenderType> LAYERED_ITEM_CUTOUT_MIPPED;
      public static java.util.function.Function<net.minecraft.resources.ResourceLocation, net.minecraft.client.renderer.RenderType> LAYERED_ITEM_TRANSLUCENT;
      public static java.util.function.Function<net.minecraft.resources.ResourceLocation, net.minecraft.client.renderer.RenderType> TEXT;
      public static java.util.function.Function<net.minecraft.resources.ResourceLocation, net.minecraft.client.renderer.RenderType> TEXT_INTENSITY;
      public static java.util.function.Function<net.minecraft.resources.ResourceLocation, net.minecraft.client.renderer.RenderType> TEXT_POLYGON_OFFSET;
      public static java.util.function.Function<net.minecraft.resources.ResourceLocation, net.minecraft.client.renderer.RenderType> TEXT_INTENSITY_POLYGON_OFFSET;
      public static java.util.function.Function<net.minecraft.resources.ResourceLocation, net.minecraft.client.renderer.RenderType> TEXT_SEETHROUGH;
      public static java.util.function.Function<net.minecraft.resources.ResourceLocation, net.minecraft.client.renderer.RenderType> TEXT_INTENSITY_SEETHROUGH;
      public static java.util.function.Function<net.minecraft.resources.ResourceLocation, net.minecraft.client.renderer.RenderType> TRANSLUCENT_PARTICLES_TARGET;
      private Internal() {
      }
      private static net.minecraft.client.renderer.RenderType unsortedTranslucent(net.minecraft.resources.ResourceLocation p0) {
         return (net.minecraft.client.renderer.RenderType)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.renderer.RenderType.class, null, NeoForgeRenderTypes.Internal.class, "net/neoforged/neoforge/client/NeoForgeRenderTypes$Internal", "unsortedTranslucent");
      }
      private static net.minecraft.client.renderer.RenderType unlitTranslucent(net.minecraft.resources.ResourceLocation p0, boolean p1) {
         return (net.minecraft.client.renderer.RenderType)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.renderer.RenderType.class, null, NeoForgeRenderTypes.Internal.class, "net/neoforged/neoforge/client/NeoForgeRenderTypes$Internal", "unlitTranslucent");
      }
      private static net.minecraft.client.renderer.RenderType layeredItemSolid(net.minecraft.resources.ResourceLocation p0) {
         return (net.minecraft.client.renderer.RenderType)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.renderer.RenderType.class, null, NeoForgeRenderTypes.Internal.class, "net/neoforged/neoforge/client/NeoForgeRenderTypes$Internal", "layeredItemSolid");
      }
      private static net.minecraft.client.renderer.RenderType layeredItemCutout(net.minecraft.resources.ResourceLocation p0) {
         return (net.minecraft.client.renderer.RenderType)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.renderer.RenderType.class, null, NeoForgeRenderTypes.Internal.class, "net/neoforged/neoforge/client/NeoForgeRenderTypes$Internal", "layeredItemCutout");
      }
      private static net.minecraft.client.renderer.RenderType layeredItemCutoutMipped(net.minecraft.resources.ResourceLocation p0) {
         return (net.minecraft.client.renderer.RenderType)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.renderer.RenderType.class, null, NeoForgeRenderTypes.Internal.class, "net/neoforged/neoforge/client/NeoForgeRenderTypes$Internal", "layeredItemCutoutMipped");
      }
      private static net.minecraft.client.renderer.RenderType layeredItemTranslucent(net.minecraft.resources.ResourceLocation p0) {
         return (net.minecraft.client.renderer.RenderType)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.renderer.RenderType.class, null, NeoForgeRenderTypes.Internal.class, "net/neoforged/neoforge/client/NeoForgeRenderTypes$Internal", "layeredItemTranslucent");
      }
      private static net.minecraft.client.renderer.RenderType getText(net.minecraft.resources.ResourceLocation p0) {
         return (net.minecraft.client.renderer.RenderType)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.renderer.RenderType.class, null, NeoForgeRenderTypes.Internal.class, "net/neoforged/neoforge/client/NeoForgeRenderTypes$Internal", "getText");
      }
      private static net.minecraft.client.renderer.RenderType getTextIntensity(net.minecraft.resources.ResourceLocation p0) {
         return (net.minecraft.client.renderer.RenderType)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.renderer.RenderType.class, null, NeoForgeRenderTypes.Internal.class, "net/neoforged/neoforge/client/NeoForgeRenderTypes$Internal", "getTextIntensity");
      }
      private static net.minecraft.client.renderer.RenderType getTextPolygonOffset(net.minecraft.resources.ResourceLocation p0) {
         return (net.minecraft.client.renderer.RenderType)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.renderer.RenderType.class, null, NeoForgeRenderTypes.Internal.class, "net/neoforged/neoforge/client/NeoForgeRenderTypes$Internal", "getTextPolygonOffset");
      }
      private static net.minecraft.client.renderer.RenderType getTextIntensityPolygonOffset(net.minecraft.resources.ResourceLocation p0) {
         return (net.minecraft.client.renderer.RenderType)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.renderer.RenderType.class, null, NeoForgeRenderTypes.Internal.class, "net/neoforged/neoforge/client/NeoForgeRenderTypes$Internal", "getTextIntensityPolygonOffset");
      }
      private static net.minecraft.client.renderer.RenderType getTextSeeThrough(net.minecraft.resources.ResourceLocation p0) {
         return (net.minecraft.client.renderer.RenderType)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.renderer.RenderType.class, null, NeoForgeRenderTypes.Internal.class, "net/neoforged/neoforge/client/NeoForgeRenderTypes$Internal", "getTextSeeThrough");
      }
      private static net.minecraft.client.renderer.RenderType getTextIntensitySeeThrough(net.minecraft.resources.ResourceLocation p0) {
         return (net.minecraft.client.renderer.RenderType)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.renderer.RenderType.class, null, NeoForgeRenderTypes.Internal.class, "net/neoforged/neoforge/client/NeoForgeRenderTypes$Internal", "getTextIntensitySeeThrough");
      }
      private static net.minecraft.client.renderer.RenderType getTranslucentParticlesTarget(net.minecraft.resources.ResourceLocation p0) {
         return (net.minecraft.client.renderer.RenderType)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.renderer.RenderType.class, null, NeoForgeRenderTypes.Internal.class, "net/neoforged/neoforge/client/NeoForgeRenderTypes$Internal", "getTranslucentParticlesTarget");
      }
   }
}
