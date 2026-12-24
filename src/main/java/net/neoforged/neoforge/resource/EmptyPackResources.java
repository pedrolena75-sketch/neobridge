package net.neoforged.neoforge.resource;

public class EmptyPackResources extends net.minecraft.server.packs.AbstractPackResources {
   private net.minecraft.server.packs.metadata.pack.PackMetadataSection packMeta;
   public EmptyPackResources(net.minecraft.server.packs.PackLocationInfo p0, net.minecraft.server.packs.metadata.pack.PackMetadataSection p1) {
      super((net.minecraft.server.packs.PackLocationInfo)null);
      this.packMeta = p1;
   }
   public <T> T getMetadataSection(net.minecraft.server.packs.metadata.MetadataSectionSerializer<T> p0) {
      return null;
   }
   public void close() {
   }
   public void listResources(net.minecraft.server.packs.PackType p0, java.lang.String p1, java.lang.String p2, net.minecraft.server.packs.PackResources.ResourceOutput p3) {
   }
   public java.util.Set<java.lang.String> getNamespaces(net.minecraft.server.packs.PackType p0) {
      return null;
   }
   public net.minecraft.server.packs.resources.IoSupplier<java.io.InputStream> getRootResource(java.lang.String... p0) {
      return null;
   }
   public net.minecraft.server.packs.resources.IoSupplier<java.io.InputStream> getResource(net.minecraft.server.packs.PackType p0, net.minecraft.resources.ResourceLocation p1) {
      return null;
   }

   public static class EmptyResourcesSupplier implements net.minecraft.server.packs.repository.Pack.ResourcesSupplier {
      private net.minecraft.server.packs.metadata.pack.PackMetadataSection packMeta;
      public EmptyResourcesSupplier(net.minecraft.server.packs.metadata.pack.PackMetadataSection p0) {
         this.packMeta = p0;
      }
      public net.minecraft.server.packs.PackResources openPrimary(net.minecraft.server.packs.PackLocationInfo p0) {
         return null;
      }
      public net.minecraft.server.packs.PackResources openFull(net.minecraft.server.packs.PackLocationInfo p0, net.minecraft.server.packs.repository.Pack.Metadata p1) {
         return null;
      }
   }
}
