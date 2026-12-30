/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.model.geometry;

import com.mojang.math.Transformation;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.NamedRenderTypeManager;
import net.neoforged.neoforge.client.RenderTypeGroup;
import org.jetbrains.annotations.Nullable;

public interface IGeometryBakingContext {
   boolean isGui3d();

   boolean useBlockLight();

   boolean useAmbientOcclusion();

   ItemTransforms getTransforms();

   Transformation getRootTransform();

   @Nullable
   ResourceLocation getRenderTypeHint();

   @Nullable
   default ResourceLocation getRenderTypeFastHint() {
      return null;
   }

   boolean isComponentVisible(String var1, boolean var2);

   default RenderTypeGroup getRenderType(ResourceLocation name) {
      return NamedRenderTypeManager.get(name);
   }

   default RenderTypeGroup getRenderType() {
      ResourceLocation hint = this.getRenderTypeHint();
      return hint == null ? RenderTypeGroup.EMPTY : this.getRenderType(hint);
   }

   default RenderTypeGroup getRenderTypeFast() {
      ResourceLocation hint = this.getRenderTypeFastHint();
      return hint == null ? RenderTypeGroup.EMPTY : this.getRenderType(hint);
   }
}
