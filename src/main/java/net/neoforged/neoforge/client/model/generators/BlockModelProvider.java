/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.model.generators;

import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public abstract class BlockModelProvider extends ModelProvider<BlockModelBuilder> {
   public BlockModelProvider(PackOutput output, String modid, ExistingFileHelper existingFileHelper) {
      super(output, modid, BLOCK_FOLDER, BlockModelBuilder::new, existingFileHelper);
   }

   @Override
   public String getName() {
      return "Block Models: " + this.modid;
   }
}
