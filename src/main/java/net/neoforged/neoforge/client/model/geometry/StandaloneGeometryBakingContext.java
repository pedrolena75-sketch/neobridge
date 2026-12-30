/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.model.geometry;

import com.mojang.math.Transformation;
import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import java.util.function.BiPredicate;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class StandaloneGeometryBakingContext implements IGeometryBakingContext {
   public static final ResourceLocation LOCATION = ResourceLocation.fromNamespaceAndPath("forge", "standalone");
   public static final StandaloneGeometryBakingContext INSTANCE = builder().build();
   private final boolean isGui3d;
   private final boolean useBlockLight;
   private final boolean useAmbientOcclusion;
   private final ItemTransforms transforms;
   private final Transformation rootTransform;
   @Nullable
   private final ResourceLocation renderTypeHint;
   @Nullable
   private final ResourceLocation renderTypeFastHint;
   private final BiPredicate<String, Boolean> visibilityTest;

   private StandaloneGeometryBakingContext(
      boolean isGui3d,
      boolean useBlockLight,
      boolean useAmbientOcclusion,
      ItemTransforms transforms,
      Transformation rootTransform,
      @Nullable ResourceLocation renderTypeHint,
      BiPredicate<String, Boolean> visibilityTest
   ) {
      this(isGui3d, useBlockLight, useAmbientOcclusion, transforms, rootTransform, renderTypeHint, null, visibilityTest);
   }

   private StandaloneGeometryBakingContext(
      boolean isGui3d,
      boolean useBlockLight,
      boolean useAmbientOcclusion,
      ItemTransforms transforms,
      Transformation rootTransform,
      @Nullable ResourceLocation renderTypeHint,
      @Nullable ResourceLocation renderTypeFastHint,
      BiPredicate<String, Boolean> visibilityTest
   ) {
      this.isGui3d = isGui3d;
      this.useBlockLight = useBlockLight;
      this.useAmbientOcclusion = useAmbientOcclusion;
      this.transforms = transforms;
      this.rootTransform = rootTransform;
      this.renderTypeHint = renderTypeHint;
      this.renderTypeFastHint = renderTypeFastHint;
      this.visibilityTest = visibilityTest;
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

   @Nullable
   @Override
   public ResourceLocation getRenderTypeFastHint() {
      return this.renderTypeFastHint;
   }

   @Override
   public boolean isComponentVisible(String component, boolean fallback) {
      return this.visibilityTest.test(component, fallback);
   }

   public static StandaloneGeometryBakingContext.Builder builder() {
      return new StandaloneGeometryBakingContext.Builder();
   }

   public static StandaloneGeometryBakingContext.Builder builder(IGeometryBakingContext parent) {
      return new StandaloneGeometryBakingContext.Builder(parent);
   }

   public static final class Builder {
      private boolean isGui3d = true;
      private boolean useBlockLight = true;
      private boolean useAmbientOcclusion = true;
      private ItemTransforms transforms = ItemTransforms.NO_TRANSFORMS;
      private Transformation rootTransform = Transformation.identity();
      @Nullable
      private ResourceLocation renderTypeHint;
      @Nullable
      private ResourceLocation renderTypeFastHint;
      private BiPredicate<String, Boolean> visibilityTest = (c, def) -> def;

      private Builder() {
      }

      private Builder(IGeometryBakingContext parent) {
         this.isGui3d = parent.isGui3d();
         this.useBlockLight = parent.useBlockLight();
         this.useAmbientOcclusion = parent.useAmbientOcclusion();
         this.transforms = parent.getTransforms();
         this.rootTransform = parent.getRootTransform();
         this.renderTypeHint = parent.getRenderTypeHint();
         this.renderTypeFastHint = parent.getRenderTypeFastHint();
         this.visibilityTest = parent::isComponentVisible;
      }

      public StandaloneGeometryBakingContext.Builder withGui3d(boolean isGui3d) {
         this.isGui3d = isGui3d;
         return this;
      }

      public StandaloneGeometryBakingContext.Builder withUseBlockLight(boolean useBlockLight) {
         this.useBlockLight = useBlockLight;
         return this;
      }

      public StandaloneGeometryBakingContext.Builder withUseAmbientOcclusion(boolean useAmbientOcclusion) {
         this.useAmbientOcclusion = useAmbientOcclusion;
         return this;
      }

      public StandaloneGeometryBakingContext.Builder withTransforms(ItemTransforms transforms) {
         this.transforms = transforms;
         return this;
      }

      public StandaloneGeometryBakingContext.Builder withRootTransform(Transformation rootTransform) {
         this.rootTransform = rootTransform;
         return this;
      }

      public StandaloneGeometryBakingContext.Builder withRenderTypeHint(ResourceLocation renderTypeHint) {
         this.renderTypeHint = renderTypeHint;
         return this;
      }

      public StandaloneGeometryBakingContext.Builder withRenderTypeHint(ResourceLocation renderTypeHint, ResourceLocation renderTypeFastHint) {
         this.renderTypeHint = renderTypeHint;
         this.renderTypeFastHint = renderTypeFastHint;
         return this;
      }

      public StandaloneGeometryBakingContext.Builder withVisibleComponents(Object2BooleanMap<String> parts) {
         this.visibilityTest = parts::getOrDefault;
         return this;
      }

      public StandaloneGeometryBakingContext build() {
         return new StandaloneGeometryBakingContext(
            this.isGui3d,
            this.useBlockLight,
            this.useAmbientOcclusion,
            this.transforms,
            this.rootTransform,
            this.renderTypeHint,
            this.renderTypeFastHint,
            this.visibilityTest
         );
      }
   }
}
