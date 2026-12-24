package net.neoforged.neoforge.client.model.obj;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.neoforged.neoforge.client.model.geometry.IGeometryLoader;

/** O carregador "neoforge:obj". O Mekanism tambem o chama diretamente, para os modelos que desenha ele proprio. */
public class ObjLoader implements IGeometryLoader<ObjModel> {
   public static final ObjLoader INSTANCE = new ObjLoader();

   @Override
   public ObjModel read(JsonObject json, JsonDeserializationContext context) {
      if (!json.has("model")) {
         throw new JsonParseException("O carregador neoforge:obj precisa de \"model\" com o caminho do .obj");
      }

      return this.loadModel(
         new ObjModel.ModelSettings(
            ResourceLocation.parse(GsonHelper.getAsString(json, "model")),
            GsonHelper.getAsBoolean(json, "automatic_culling", true),
            GsonHelper.getAsBoolean(json, "shade_quads", true),
            GsonHelper.getAsBoolean(json, "flip_v", false),
            GsonHelper.getAsBoolean(json, "emissive_ambient", true),
            GsonHelper.getAsString(json, "mtl_override", null)
         )
      );
   }

   public ObjModel loadModel(ObjModel.ModelSettings settings) {
      return ObjModel.read(settings);
   }
}
