package net.neoforged.neoforge.client.model.generators.loaders;

public class SeparateTransformsModelBuilder<T extends net.neoforged.neoforge.client.model.generators.ModelBuilder<T>> extends net.neoforged.neoforge.client.model.generators.CustomLoaderBuilder<T> {
   private T base;
   private java.util.Map<java.lang.String, T> childModels;
   protected SeparateTransformsModelBuilder(T p0, net.neoforged.neoforge.common.data.ExistingFileHelper p1) {
      super((net.minecraft.resources.ResourceLocation)null, (T)null, (net.neoforged.neoforge.common.data.ExistingFileHelper)null, false);
      this.childModels = null;
   }
   public static <T extends net.neoforged.neoforge.client.model.generators.ModelBuilder<T>> net.neoforged.neoforge.client.model.generators.loaders.SeparateTransformsModelBuilder<T> begin(T p0, net.neoforged.neoforge.common.data.ExistingFileHelper p1) {
      return (net.neoforged.neoforge.client.model.generators.loaders.SeparateTransformsModelBuilder<T>)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.model.generators.loaders.SeparateTransformsModelBuilder.class, null, SeparateTransformsModelBuilder.class, "net/neoforged/neoforge/client/model/generators/loaders/SeparateTransformsModelBuilder", "begin");
   }
   public net.neoforged.neoforge.client.model.generators.loaders.SeparateTransformsModelBuilder<T> base(T p0) {
      return (net.neoforged.neoforge.client.model.generators.loaders.SeparateTransformsModelBuilder<T>)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.model.generators.loaders.SeparateTransformsModelBuilder.class, this, SeparateTransformsModelBuilder.class, "net/neoforged/neoforge/client/model/generators/loaders/SeparateTransformsModelBuilder", "base");
   }
   public net.neoforged.neoforge.client.model.generators.loaders.SeparateTransformsModelBuilder<T> perspective(net.minecraft.world.item.ItemDisplayContext p0, T p1) {
      return (net.neoforged.neoforge.client.model.generators.loaders.SeparateTransformsModelBuilder<T>)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.model.generators.loaders.SeparateTransformsModelBuilder.class, this, SeparateTransformsModelBuilder.class, "net/neoforged/neoforge/client/model/generators/loaders/SeparateTransformsModelBuilder", "perspective");
   }
   public com.google.gson.JsonObject toJson(com.google.gson.JsonObject p0) {
      return (com.google.gson.JsonObject)dev.neobridge.runtime.LateLink.stub(com.google.gson.JsonObject.class, this, SeparateTransformsModelBuilder.class, "net/neoforged/neoforge/client/model/generators/loaders/SeparateTransformsModelBuilder", "toJson");
   }
}
