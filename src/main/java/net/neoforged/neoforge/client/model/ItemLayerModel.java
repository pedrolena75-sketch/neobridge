package net.neoforged.neoforge.client.model;

public class ItemLayerModel implements net.neoforged.neoforge.client.model.geometry.IUnbakedGeometry<net.neoforged.neoforge.client.model.ItemLayerModel> {
   private com.google.common.collect.ImmutableList<net.minecraft.client.resources.model.Material> textures;
   private it.unimi.dsi.fastutil.ints.Int2ObjectMap<net.neoforged.neoforge.client.model.ExtraFaceData> layerData;
   private it.unimi.dsi.fastutil.ints.Int2ObjectMap<net.minecraft.resources.ResourceLocation> renderTypeNames;
   private ItemLayerModel(com.google.common.collect.ImmutableList<net.minecraft.client.resources.model.Material> p0, it.unimi.dsi.fastutil.ints.Int2ObjectMap<net.neoforged.neoforge.client.model.ExtraFaceData> p1, it.unimi.dsi.fastutil.ints.Int2ObjectMap<net.minecraft.resources.ResourceLocation> p2) {
      this.layerData = p1;
      this.renderTypeNames = p2;
   }
   public net.minecraft.client.resources.model.BakedModel bake(net.neoforged.neoforge.client.model.geometry.IGeometryBakingContext p0, net.minecraft.client.resources.model.ModelBaker p1, java.util.function.Function<net.minecraft.client.resources.model.Material, net.minecraft.client.renderer.texture.TextureAtlasSprite> p2, net.minecraft.client.resources.model.ModelState p3, net.minecraft.client.renderer.block.model.ItemOverrides p4) {
      return (net.minecraft.client.resources.model.BakedModel)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.resources.model.BakedModel.class, this, ItemLayerModel.class, "net/neoforged/neoforge/client/model/ItemLayerModel", "bake");
   }

   public final static class Loader implements net.neoforged.neoforge.client.model.geometry.IGeometryLoader<net.neoforged.neoforge.client.model.ItemLayerModel> {
      public static final net.neoforged.neoforge.client.model.ItemLayerModel.Loader INSTANCE = null;
      public Loader() {
      }
      public net.neoforged.neoforge.client.model.ItemLayerModel read(com.google.gson.JsonObject p0, com.google.gson.JsonDeserializationContext p1) {
         return (net.neoforged.neoforge.client.model.ItemLayerModel)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.model.ItemLayerModel.class, this, ItemLayerModel.Loader.class, "net/neoforged/neoforge/client/model/ItemLayerModel$Loader", "read");
      }
      protected void readLayerData(com.google.gson.JsonObject p0, java.lang.String p1, it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<net.minecraft.resources.ResourceLocation> p2, it.unimi.dsi.fastutil.ints.Int2ObjectMap<net.neoforged.neoforge.client.model.ExtraFaceData> p3, boolean p4) {
      }
   }
}
