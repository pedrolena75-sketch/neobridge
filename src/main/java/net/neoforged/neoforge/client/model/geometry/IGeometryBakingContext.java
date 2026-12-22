package net.neoforged.neoforge.client.model.geometry;

import com.mojang.math.Transformation;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/** O que uma geometria de mod sabe do modelo JSON que a declarou (dev.neobridge.client.GeometryLoaders.Context). */
public interface IGeometryBakingContext {
   String getModelName();

   boolean hasMaterial(String name);

   Material getMaterial(String name);

   boolean isGui3d();

   boolean useBlockLight();

   boolean useAmbientOcclusion();

   ItemTransforms getTransforms();

   default Transformation getRootTransform() {
      return Transformation.identity();
   }

   @Nullable
   default ResourceLocation getRenderTypeHint() {
      return null;
   }

   default boolean isComponentVisible(String component, boolean fallback) {
      return fallback;
   }

   default net.neoforged.neoforge.client.RenderTypeGroup getRenderType(ResourceLocation name) {
      return net.neoforged.neoforge.client.RenderTypeGroup.named(name);
   }
}
