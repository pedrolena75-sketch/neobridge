/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.model.generators;

import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public abstract class ItemModelProvider extends ModelProvider<ItemModelBuilder> {
   public ItemModelProvider(PackOutput output, String modid, ExistingFileHelper existingFileHelper) {
      super(output, modid, ITEM_FOLDER, ItemModelBuilder::new, existingFileHelper);
   }

   @Override
   public String getName() {
      return "Item Models: " + this.modid;
   }
}
