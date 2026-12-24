package net.neoforged.neoforge.client.model;

public class ExtendedBlockModelDeserializer extends net.minecraft.client.renderer.block.model.BlockModel.Deserializer {
   public static final com.google.gson.Gson INSTANCE = null;
   public ExtendedBlockModelDeserializer() {
   }
   public net.minecraft.client.renderer.block.model.BlockModel deserialize(com.google.gson.JsonElement p0, java.lang.reflect.Type p1, com.google.gson.JsonDeserializationContext p2) {
      return (net.minecraft.client.renderer.block.model.BlockModel)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.renderer.block.model.BlockModel.class, this, ExtendedBlockModelDeserializer.class, "net/neoforged/neoforge/client/model/ExtendedBlockModelDeserializer", "deserialize");
   }
   public static net.neoforged.neoforge.client.model.geometry.IUnbakedGeometry<?> deserializeGeometry(com.google.gson.JsonDeserializationContext p0, com.google.gson.JsonObject p1) {
      return (net.neoforged.neoforge.client.model.geometry.IUnbakedGeometry<?>)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.model.geometry.IUnbakedGeometry.class, null, ExtendedBlockModelDeserializer.class, "net/neoforged/neoforge/client/model/ExtendedBlockModelDeserializer", "deserializeGeometry");
   }
}
