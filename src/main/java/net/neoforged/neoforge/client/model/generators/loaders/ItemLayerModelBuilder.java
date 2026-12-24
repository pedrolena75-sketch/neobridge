package net.neoforged.neoforge.client.model.generators.loaders;

public class ItemLayerModelBuilder<T extends net.neoforged.neoforge.client.model.generators.ModelBuilder<T>> extends net.neoforged.neoforge.client.model.generators.CustomLoaderBuilder<T> {
   private it.unimi.dsi.fastutil.ints.Int2ObjectMap<net.neoforged.neoforge.client.model.ExtraFaceData> faceData;
   private java.util.Map<net.minecraft.resources.ResourceLocation, it.unimi.dsi.fastutil.ints.IntSet> renderTypes;
   private it.unimi.dsi.fastutil.ints.IntSet layersWithRenderTypes;
   protected ItemLayerModelBuilder(T p0, net.neoforged.neoforge.common.data.ExistingFileHelper p1) {
      super((net.minecraft.resources.ResourceLocation)null, (T)null, (net.neoforged.neoforge.common.data.ExistingFileHelper)null, false);
      this.faceData = null;
      this.renderTypes = null;
      this.layersWithRenderTypes = null;
   }
   public static <T extends net.neoforged.neoforge.client.model.generators.ModelBuilder<T>> net.neoforged.neoforge.client.model.generators.loaders.ItemLayerModelBuilder<T> begin(T p0, net.neoforged.neoforge.common.data.ExistingFileHelper p1) {
      return (net.neoforged.neoforge.client.model.generators.loaders.ItemLayerModelBuilder<T>)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.model.generators.loaders.ItemLayerModelBuilder.class, null, ItemLayerModelBuilder.class, "net/neoforged/neoforge/client/model/generators/loaders/ItemLayerModelBuilder", "begin");
   }
   public net.neoforged.neoforge.client.model.generators.loaders.ItemLayerModelBuilder<T> emissive(int p0, int p1, int... p2) {
      return (net.neoforged.neoforge.client.model.generators.loaders.ItemLayerModelBuilder<T>)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.model.generators.loaders.ItemLayerModelBuilder.class, this, ItemLayerModelBuilder.class, "net/neoforged/neoforge/client/model/generators/loaders/ItemLayerModelBuilder", "emissive");
   }
   public net.neoforged.neoforge.client.model.generators.loaders.ItemLayerModelBuilder<T> color(int p0, int... p1) {
      return (net.neoforged.neoforge.client.model.generators.loaders.ItemLayerModelBuilder<T>)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.model.generators.loaders.ItemLayerModelBuilder.class, this, ItemLayerModelBuilder.class, "net/neoforged/neoforge/client/model/generators/loaders/ItemLayerModelBuilder", "color");
   }
   public net.neoforged.neoforge.client.model.generators.loaders.ItemLayerModelBuilder<T> renderType(java.lang.String p0, int... p1) {
      return (net.neoforged.neoforge.client.model.generators.loaders.ItemLayerModelBuilder<T>)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.model.generators.loaders.ItemLayerModelBuilder.class, this, ItemLayerModelBuilder.class, "net/neoforged/neoforge/client/model/generators/loaders/ItemLayerModelBuilder", "renderType");
   }
   public net.neoforged.neoforge.client.model.generators.loaders.ItemLayerModelBuilder<T> renderType(net.minecraft.resources.ResourceLocation p0, int... p1) {
      return (net.neoforged.neoforge.client.model.generators.loaders.ItemLayerModelBuilder<T>)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.model.generators.loaders.ItemLayerModelBuilder.class, this, ItemLayerModelBuilder.class, "net/neoforged/neoforge/client/model/generators/loaders/ItemLayerModelBuilder", "renderType");
   }
   public com.google.gson.JsonObject toJson(com.google.gson.JsonObject p0) {
      return (com.google.gson.JsonObject)dev.neobridge.runtime.LateLink.stub(com.google.gson.JsonObject.class, this, ItemLayerModelBuilder.class, "net/neoforged/neoforge/client/model/generators/loaders/ItemLayerModelBuilder", "toJson");
   }
}
