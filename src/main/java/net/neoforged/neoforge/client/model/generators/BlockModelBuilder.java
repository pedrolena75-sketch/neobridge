/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.model.generators;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class BlockModelBuilder extends ModelBuilder<BlockModelBuilder> {
   public BlockModelBuilder(ResourceLocation outputLocation, ExistingFileHelper existingFileHelper) {
      super(outputLocation, existingFileHelper);
   }
}
