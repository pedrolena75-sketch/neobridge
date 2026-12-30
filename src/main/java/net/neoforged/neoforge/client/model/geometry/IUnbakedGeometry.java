/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.model.geometry;

import java.util.Set;
import net.minecraft.client.renderer.block.model.TextureSlots;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.ResolvableModel.Resolver;

public interface IUnbakedGeometry<T extends IUnbakedGeometry<T>> {
   BakedModel bake(IGeometryBakingContext var1, ModelBaker var2, TextureSlots var3, ModelState var4);

   default void resolveDependencies(Resolver resolver, IGeometryBakingContext context) {
   }

   default Set<String> getConfigurableComponentNames() {
      return Set.of();
   }
}
