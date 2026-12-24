package net.neoforged.neoforge.client.model.geometry;

public final class GeometryLoaderManager {
   private static com.google.common.collect.ImmutableMap<net.minecraft.resources.ResourceLocation, net.neoforged.neoforge.client.model.geometry.IGeometryLoader<?>> LOADERS;
   private static java.lang.String LOADER_LIST;
   private GeometryLoaderManager() {
   }
   public static net.neoforged.neoforge.client.model.geometry.IGeometryLoader<?> get(net.minecraft.resources.ResourceLocation p0) {
      return (net.neoforged.neoforge.client.model.geometry.IGeometryLoader<?>)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.model.geometry.IGeometryLoader.class, null, GeometryLoaderManager.class, "net/neoforged/neoforge/client/model/geometry/GeometryLoaderManager", "get");
   }
   public static java.lang.String getLoaderList() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, null, GeometryLoaderManager.class, "net/neoforged/neoforge/client/model/geometry/GeometryLoaderManager", "getLoaderList");
   }
   public static void init() {
   }
}
