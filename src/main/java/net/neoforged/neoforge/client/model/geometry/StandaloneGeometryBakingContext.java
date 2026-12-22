package net.neoforged.neoforge.client.model.geometry;

import com.mojang.math.Transformation;
import java.util.Map;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/** Contexto de geometria sem modelo JSON por tras, para os modelos que os mods cozem eles proprios. */
public class StandaloneGeometryBakingContext implements IGeometryBakingContext {
   public static final ResourceLocation LOCATION = ResourceLocation.fromNamespaceAndPath("neoforge", "standalone");
   public static final StandaloneGeometryBakingContext INSTANCE = create(LOCATION);
   private final ResourceLocation modelName;
   private final Predicate<String> materialCheck;
   private final Function<String, Material> materialLookup;
   private final boolean isGui3d;
   private final boolean useBlockLight;
   private final boolean useAmbientOcclusion;
   private final ItemTransforms transforms;
   private final Transformation rootTransform;
   @Nullable
   private final ResourceLocation renderTypeHint;
   private final BiPredicate<String, Boolean> visibilityTest;

   public static StandaloneGeometryBakingContext create(ResourceLocation modelName) {
      return builder().build(modelName);
   }

   public static StandaloneGeometryBakingContext create(Map<String, ResourceLocation> textures) {
      return create(LOCATION, textures);
   }

   public static StandaloneGeometryBakingContext create(ResourceLocation modelName, Map<String, ResourceLocation> textures) {
      return builder().withTextures(textures, MissingTextureAtlasSprite.getLocation()).build(modelName);
   }

   private StandaloneGeometryBakingContext(ResourceLocation modelName, Builder b) {
      this.modelName = modelName;
      this.materialCheck = b.materialCheck;
      this.materialLookup = b.materialLookup;
      this.isGui3d = b.isGui3d;
      this.useBlockLight = b.useBlockLight;
      this.useAmbientOcclusion = b.useAmbientOcclusion;
      this.transforms = b.transforms;
      this.rootTransform = b.rootTransform;
      this.renderTypeHint = b.renderTypeHint;
      this.visibilityTest = b.visibilityTest;
   }

   @Override
   public String getModelName() {
      return this.modelName.toString();
   }

   @Override
   public boolean hasMaterial(String name) {
      return this.materialCheck.test(name);
   }

   @Override
   public Material getMaterial(String name) {
      return this.materialLookup.apply(name);
   }

   @Override
   public boolean isGui3d() {
      return this.isGui3d;
   }

   @Override
   public boolean useBlockLight() {
      return this.useBlockLight;
   }

   @Override
   public boolean useAmbientOcclusion() {
      return this.useAmbientOcclusion;
   }

   @Override
   public ItemTransforms getTransforms() {
      return this.transforms;
   }

   @Override
   public Transformation getRootTransform() {
      return this.rootTransform;
   }

   @Nullable
   @Override
   public ResourceLocation getRenderTypeHint() {
      return this.renderTypeHint;
   }

   @Override
   public boolean isComponentVisible(String component, boolean fallback) {
      return this.visibilityTest.test(component, fallback);
   }

   public static Builder builder() {
      return new Builder();
   }

   public static Builder builder(IGeometryBakingContext parent) {
      Builder b = new Builder();
      b.materialCheck = parent::hasMaterial;
      b.materialLookup = parent::getMaterial;
      b.isGui3d = parent.isGui3d();
      b.useBlockLight = parent.useBlockLight();
      b.useAmbientOcclusion = parent.useAmbientOcclusion();
      b.transforms = parent.getTransforms();
      b.rootTransform = parent.getRootTransform();
      b.renderTypeHint = parent.getRenderTypeHint();
      b.visibilityTest = parent::isComponentVisible;
      return b;
   }

   public static final class Builder {
      private static final Material NO_MATERIAL = new Material(TextureAtlas.LOCATION_BLOCKS, MissingTextureAtlasSprite.getLocation());
      private Predicate<String> materialCheck = name -> false;
      private Function<String, Material> materialLookup = name -> NO_MATERIAL;
      private boolean isGui3d = true;
      private boolean useBlockLight = true;
      private boolean useAmbientOcclusion = true;
      private ItemTransforms transforms = ItemTransforms.NO_TRANSFORMS;
      private Transformation rootTransform = Transformation.identity();
      @Nullable
      private ResourceLocation renderTypeHint;
      private BiPredicate<String, Boolean> visibilityTest = (component, fallback) -> fallback;

      private Builder() {
      }

      public Builder withTextures(Map<String, ResourceLocation> textures, ResourceLocation defaultTexture) {
         return this.withTextures(TextureAtlas.LOCATION_BLOCKS, textures, defaultTexture);
      }

      public Builder withTextures(ResourceLocation atlasLocation, Map<String, ResourceLocation> textures, ResourceLocation defaultTexture) {
         this.materialCheck = textures::containsKey;
         this.materialLookup = name -> new Material(atlasLocation, textures.getOrDefault(name, defaultTexture));
         return this;
      }

      public Builder withMaterials(Map<String, Material> materials, Material defaultMaterial) {
         this.materialCheck = materials::containsKey;
         this.materialLookup = name -> materials.getOrDefault(name, defaultMaterial);
         return this;
      }

      public Builder withGui3d(boolean isGui3d) {
         this.isGui3d = isGui3d;
         return this;
      }

      public Builder withUseBlockLight(boolean useBlockLight) {
         this.useBlockLight = useBlockLight;
         return this;
      }

      public Builder withUseAmbientOcclusion(boolean useAmbientOcclusion) {
         this.useAmbientOcclusion = useAmbientOcclusion;
         return this;
      }

      public Builder withTransforms(ItemTransforms transforms) {
         this.transforms = transforms;
         return this;
      }

      public Builder withRootTransform(Transformation rootTransform) {
         this.rootTransform = rootTransform;
         return this;
      }

      public Builder withRenderTypeHint(ResourceLocation renderTypeHint) {
         this.renderTypeHint = renderTypeHint;
         return this;
      }

      public Builder withVisibleComponents(Object2BooleanLike visibility) {
         this.visibilityTest = visibility::test;
         return this;
      }

      public StandaloneGeometryBakingContext build(ResourceLocation modelName) {
         return new StandaloneGeometryBakingContext(modelName, this);
      }
   }

   @FunctionalInterface
   public interface Object2BooleanLike {
      boolean test(String component, boolean fallback);
   }
}
