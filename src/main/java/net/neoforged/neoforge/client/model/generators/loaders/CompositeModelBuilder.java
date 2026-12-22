package net.neoforged.neoforge.client.model.generators.loaders;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.generators.CustomLoaderBuilder;
import net.neoforged.neoforge.client.model.generators.ModelBuilder;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class CompositeModelBuilder<T extends ModelBuilder<T>> extends CustomLoaderBuilder<T> {
   protected CompositeModelBuilder(T parent, ExistingFileHelper existingFileHelper) {
      super(ResourceLocation.fromNamespaceAndPath("neoforge", "composite"), parent, existingFileHelper, false);
   }

   public static <T extends ModelBuilder<T>> CompositeModelBuilder<T> begin(T parent, ExistingFileHelper existingFileHelper) {
      return new CompositeModelBuilder<>(parent, existingFileHelper);
   }

   public CompositeModelBuilder<T> child(String name, T modelBuilder) {
      return this;
   }
}
