package net.neoforged.neoforge.resource;

import java.io.IOException;
import java.util.Optional;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.neoforged.fml.loading.moddiscovery.ModFileInfo;
import net.neoforged.neoforgespi.language.IModFileInfo;

public final class ResourcePackLoader {
   private ResourcePackLoader() {
   }

   public static Pack.ResourcesSupplier createPackForMod(IModFileInfo info) {
      try {
         return new PathPackResources.PathResourcesSupplier(((ModFileInfo)info).neobridge$jar().root());
      } catch (IOException e) {
         throw new java.io.UncheckedIOException(e);
      }
   }

   public static Optional<Pack.ResourcesSupplier> getPackFor(String modId) {
      return Optional.ofNullable(net.neoforged.fml.ModList.get().getModFileById(modId)).map(ResourcePackLoader::createPackForMod);
   }

   /** Nada a fazer: o PackRepositoryMixin ja poe os packs dos mods em todos os PackRepository que se criem. */
   public static void populatePackRepository(net.minecraft.server.packs.repository.PackRepository resourcePacks, net.minecraft.server.packs.PackType packType, boolean trusted) {
   }
}
