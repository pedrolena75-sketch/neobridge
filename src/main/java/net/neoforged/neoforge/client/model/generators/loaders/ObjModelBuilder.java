package net.neoforged.neoforge.client.model.generators.loaders;

public class ObjModelBuilder<T extends net.neoforged.neoforge.client.model.generators.ModelBuilder<T>> extends net.neoforged.neoforge.client.model.generators.CustomLoaderBuilder<T> {
   private net.minecraft.resources.ResourceLocation modelLocation;
   private java.lang.Boolean automaticCulling;
   private java.lang.Boolean shadeQuads;
   private java.lang.Boolean flipV;
   private java.lang.Boolean emissiveAmbient;
   private net.minecraft.resources.ResourceLocation mtlOverride;
   protected ObjModelBuilder(T p0, net.neoforged.neoforge.common.data.ExistingFileHelper p1) {
      super((net.minecraft.resources.ResourceLocation)null, (T)null, (net.neoforged.neoforge.common.data.ExistingFileHelper)null, false);
   }
   public static <T extends net.neoforged.neoforge.client.model.generators.ModelBuilder<T>> net.neoforged.neoforge.client.model.generators.loaders.ObjModelBuilder<T> begin(T p0, net.neoforged.neoforge.common.data.ExistingFileHelper p1) {
      return null;
   }
   public net.neoforged.neoforge.client.model.generators.loaders.ObjModelBuilder<T> modelLocation(net.minecraft.resources.ResourceLocation p0) {
      return null;
   }
   public net.neoforged.neoforge.client.model.generators.loaders.ObjModelBuilder<T> automaticCulling(boolean p0) {
      return null;
   }
   public net.neoforged.neoforge.client.model.generators.loaders.ObjModelBuilder<T> shadeQuads(boolean p0) {
      return null;
   }
   public net.neoforged.neoforge.client.model.generators.loaders.ObjModelBuilder<T> flipV(boolean p0) {
      return null;
   }
   public net.neoforged.neoforge.client.model.generators.loaders.ObjModelBuilder<T> emissiveAmbient(boolean p0) {
      return null;
   }
   public net.neoforged.neoforge.client.model.generators.loaders.ObjModelBuilder<T> overrideMaterialLibrary(net.minecraft.resources.ResourceLocation p0) {
      return null;
   }
   public com.google.gson.JsonObject toJson(com.google.gson.JsonObject p0) {
      return null;
   }
}
