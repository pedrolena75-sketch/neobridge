package net.neoforged.neoforge.common.data;

import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.data.PackOutput;
import net.minecraft.data.registries.RegistriesDatapackGenerator;

public class DatapackBuiltinEntriesProvider extends RegistriesDatapackGenerator {
   public DatapackBuiltinEntriesProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries, RegistrySetBuilder datapackEntriesBuilder, Set<String> modIds) {
      super(output, registries);
   }

   public CompletableFuture<HolderLookup.Provider> getRegistryProvider() {
      throw ExistingFileHelper.unsupported();
   }
}
