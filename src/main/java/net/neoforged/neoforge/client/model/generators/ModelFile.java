/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.model.generators;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public abstract class ModelFile {
   protected ResourceLocation location;

   protected ModelFile(ResourceLocation location) {
      this.location = location;
   }

   protected abstract boolean exists();

   public ResourceLocation getLocation() {
      return this.location;
   }

   public ResourceLocation getUncheckedLocation() {
      return this.location;
   }

   public void assertExistence() {
   }

   public static class UncheckedModelFile extends ModelFile {
      public UncheckedModelFile(String location) {
         this(ResourceLocation.parse(location));
      }

      public UncheckedModelFile(ResourceLocation location) {
         super(location);
      }

      @Override
      protected boolean exists() {
         return true;
      }
   }

   public static class ExistingModelFile extends ModelFile {
      public ExistingModelFile(ResourceLocation location, ExistingFileHelper existingHelper) {
         super(location);
      }

      @Override
      protected boolean exists() {
         return true;
      }
   }
}
