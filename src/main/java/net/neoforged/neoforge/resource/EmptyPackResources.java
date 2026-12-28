package net.neoforged.neoforge.resource;

import java.io.InputStream;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.AbstractPackResources;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.MetadataSectionSerializer;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.resources.IoSupplier;

/** Pacote de recursos sem ficheiros: so tem a descricao. */
public class EmptyPackResources extends AbstractPackResources {
   private final PackMetadataSection packMeta;

   public EmptyPackResources(PackLocationInfo location, PackMetadataSection packMeta) {
      super(location);
      this.packMeta = packMeta;
   }

   @SuppressWarnings("unchecked")
   @Override
   public <T> T getMetadataSection(MetadataSectionSerializer<T> serializer) {
      return serializer.getMetadataSectionName().equals("pack") ? (T)this.packMeta : null;
   }

   @Override
   public void close() {
   }

   @Override
   public void listResources(PackType type, String namespace, String path, PackResources.ResourceOutput output) {
   }

   @Override
   public Set<String> getNamespaces(PackType type) {
      return Set.of();
   }

   @Override
   public IoSupplier<InputStream> getRootResource(String... path) {
      return null;
   }

   @Override
   public IoSupplier<InputStream> getResource(PackType type, ResourceLocation location) {
      return null;
   }

   public static class EmptyResourcesSupplier implements Pack.ResourcesSupplier {
      private final PackMetadataSection packMeta;

      public EmptyResourcesSupplier(PackMetadataSection packMeta) {
         this.packMeta = packMeta;
      }

      @Override
      public PackResources openPrimary(PackLocationInfo location) {
         return new EmptyPackResources(location, this.packMeta);
      }

      @Override
      public PackResources openFull(PackLocationInfo location, Pack.Metadata metadata) {
         return this.openPrimary(location);
      }
   }
}
