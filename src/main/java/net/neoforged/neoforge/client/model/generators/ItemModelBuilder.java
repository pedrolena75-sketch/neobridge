/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.model.generators;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ItemModelBuilder extends ModelBuilder<ItemModelBuilder> {
   public ItemModelBuilder(ResourceLocation outputLocation, ExistingFileHelper existingFileHelper) {
      super(outputLocation, existingFileHelper);
   }

   public ItemModelBuilder.OverrideBuilder override() {
      return new ItemModelBuilder.OverrideBuilder();
   }

   public class OverrideBuilder {
      public ItemModelBuilder.OverrideBuilder model(ModelFile model) {
         return this;
      }

      public ItemModelBuilder.OverrideBuilder predicate(ResourceLocation key, float value) {
         return this;
      }

      public ItemModelBuilder end() {
         return ItemModelBuilder.this;
      }
   }
}
