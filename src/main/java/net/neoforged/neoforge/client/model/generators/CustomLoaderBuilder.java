package net.neoforged.neoforge.client.model.generators;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public abstract class CustomLoaderBuilder<T extends ModelBuilder<T>> {
   protected final ResourceLocation loaderId;
   protected final T parent;
   protected final ExistingFileHelper existingFileHelper;

   protected CustomLoaderBuilder(ResourceLocation loaderId, T parent, ExistingFileHelper existingFileHelper, boolean allowInlineElements) {
      this.loaderId = loaderId;
      this.parent = parent;
      this.existingFileHelper = existingFileHelper;
   }

   public T end() {
      return this.parent;
   }

   public com.google.gson.JsonObject toJson(com.google.gson.JsonObject json) {
      throw ExistingFileHelper.unsupported();
   }
}
