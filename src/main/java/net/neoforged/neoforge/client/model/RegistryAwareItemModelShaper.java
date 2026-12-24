package net.neoforged.neoforge.client.model;

public class RegistryAwareItemModelShaper extends net.minecraft.client.renderer.ItemModelShaper {
   private java.util.Map<net.minecraft.world.item.Item, net.minecraft.client.resources.model.ModelResourceLocation> locations;
   private java.util.Map<net.minecraft.world.item.Item, net.minecraft.client.resources.model.BakedModel> models;
   public RegistryAwareItemModelShaper(net.minecraft.client.resources.model.ModelManager p0) {
      super((net.minecraft.client.resources.model.ModelManager)null);
      this.locations = null;
      this.models = null;
   }
   public net.minecraft.client.resources.model.BakedModel getItemModel(net.minecraft.world.item.Item p0) {
      return null;
   }
   public void register(net.minecraft.world.item.Item p0, net.minecraft.client.resources.model.ModelResourceLocation p1) {
   }
   public void rebuildCache() {
   }
   public net.minecraft.client.resources.model.ModelResourceLocation getLocation(net.minecraft.world.item.ItemStack p0) {
      return null;
   }
}
