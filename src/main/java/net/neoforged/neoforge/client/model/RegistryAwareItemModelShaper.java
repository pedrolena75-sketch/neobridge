package net.neoforged.neoforge.client.model;

public class RegistryAwareItemModelShaper extends net.minecraft.client.renderer.ItemModelShaper {
   private java.util.Map<net.minecraft.world.item.Item, net.minecraft.client.resources.model.ModelResourceLocation> locations;
   private java.util.Map<net.minecraft.world.item.Item, net.minecraft.client.resources.model.BakedModel> models;
   public RegistryAwareItemModelShaper(net.minecraft.client.resources.model.ModelManager p0) {
      super(p0);
      this.locations = new java.util.IdentityHashMap<>();
      this.models = new java.util.IdentityHashMap<>();
   }
   public net.minecraft.client.resources.model.BakedModel getItemModel(net.minecraft.world.item.Item p0) {
      return this.models.get(p0);
   }
   public void register(net.minecraft.world.item.Item p0, net.minecraft.client.resources.model.ModelResourceLocation p1) {
      this.locations.put(p0, p1);
   }
   public void rebuildCache() {
      this.models.clear();
      this.locations.forEach((item, location) -> this.models.put(item, this.getModelManager().getModel(location)));
   }
   public net.minecraft.client.resources.model.ModelResourceLocation getLocation(net.minecraft.world.item.ItemStack p0) {
      return this.locations.getOrDefault(p0.getItem(), net.minecraft.client.resources.model.ModelBakery.MISSING_MODEL_VARIANT);
   }
}
