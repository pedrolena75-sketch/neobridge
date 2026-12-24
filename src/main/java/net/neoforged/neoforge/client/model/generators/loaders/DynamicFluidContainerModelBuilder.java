package net.neoforged.neoforge.client.model.generators.loaders;

public class DynamicFluidContainerModelBuilder<T extends net.neoforged.neoforge.client.model.generators.ModelBuilder<T>> extends net.neoforged.neoforge.client.model.generators.CustomLoaderBuilder<T> {
   private net.minecraft.resources.ResourceLocation fluid;
   private java.lang.Boolean flipGas;
   private java.lang.Boolean applyTint;
   private java.lang.Boolean coverIsMask;
   private java.lang.Boolean applyFluidLuminosity;
   protected DynamicFluidContainerModelBuilder(T p0, net.neoforged.neoforge.common.data.ExistingFileHelper p1) {
      super((net.minecraft.resources.ResourceLocation)null, (T)null, (net.neoforged.neoforge.common.data.ExistingFileHelper)null, false);
   }
   public static <T extends net.neoforged.neoforge.client.model.generators.ModelBuilder<T>> net.neoforged.neoforge.client.model.generators.loaders.DynamicFluidContainerModelBuilder<T> begin(T p0, net.neoforged.neoforge.common.data.ExistingFileHelper p1) {
      return (net.neoforged.neoforge.client.model.generators.loaders.DynamicFluidContainerModelBuilder<T>)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.model.generators.loaders.DynamicFluidContainerModelBuilder.class, null, DynamicFluidContainerModelBuilder.class, "net/neoforged/neoforge/client/model/generators/loaders/DynamicFluidContainerModelBuilder", "begin");
   }
   public net.neoforged.neoforge.client.model.generators.loaders.DynamicFluidContainerModelBuilder<T> fluid(net.minecraft.world.level.material.Fluid p0) {
      return (net.neoforged.neoforge.client.model.generators.loaders.DynamicFluidContainerModelBuilder<T>)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.model.generators.loaders.DynamicFluidContainerModelBuilder.class, this, DynamicFluidContainerModelBuilder.class, "net/neoforged/neoforge/client/model/generators/loaders/DynamicFluidContainerModelBuilder", "fluid");
   }
   public net.neoforged.neoforge.client.model.generators.loaders.DynamicFluidContainerModelBuilder<T> flipGas(boolean p0) {
      return (net.neoforged.neoforge.client.model.generators.loaders.DynamicFluidContainerModelBuilder<T>)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.model.generators.loaders.DynamicFluidContainerModelBuilder.class, this, DynamicFluidContainerModelBuilder.class, "net/neoforged/neoforge/client/model/generators/loaders/DynamicFluidContainerModelBuilder", "flipGas");
   }
   public net.neoforged.neoforge.client.model.generators.loaders.DynamicFluidContainerModelBuilder<T> applyTint(boolean p0) {
      return (net.neoforged.neoforge.client.model.generators.loaders.DynamicFluidContainerModelBuilder<T>)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.model.generators.loaders.DynamicFluidContainerModelBuilder.class, this, DynamicFluidContainerModelBuilder.class, "net/neoforged/neoforge/client/model/generators/loaders/DynamicFluidContainerModelBuilder", "applyTint");
   }
   public net.neoforged.neoforge.client.model.generators.loaders.DynamicFluidContainerModelBuilder<T> coverIsMask(boolean p0) {
      return (net.neoforged.neoforge.client.model.generators.loaders.DynamicFluidContainerModelBuilder<T>)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.model.generators.loaders.DynamicFluidContainerModelBuilder.class, this, DynamicFluidContainerModelBuilder.class, "net/neoforged/neoforge/client/model/generators/loaders/DynamicFluidContainerModelBuilder", "coverIsMask");
   }
   public net.neoforged.neoforge.client.model.generators.loaders.DynamicFluidContainerModelBuilder<T> applyFluidLuminosity(boolean p0) {
      return (net.neoforged.neoforge.client.model.generators.loaders.DynamicFluidContainerModelBuilder<T>)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.model.generators.loaders.DynamicFluidContainerModelBuilder.class, this, DynamicFluidContainerModelBuilder.class, "net/neoforged/neoforge/client/model/generators/loaders/DynamicFluidContainerModelBuilder", "applyFluidLuminosity");
   }
   public com.google.gson.JsonObject toJson(com.google.gson.JsonObject p0) {
      return (com.google.gson.JsonObject)dev.neobridge.runtime.LateLink.stub(com.google.gson.JsonObject.class, this, DynamicFluidContainerModelBuilder.class, "net/neoforged/neoforge/client/model/generators/loaders/DynamicFluidContainerModelBuilder", "toJson");
   }
}
