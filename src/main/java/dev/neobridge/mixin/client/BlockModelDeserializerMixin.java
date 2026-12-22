package dev.neobridge.mixin.client;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.neobridge.client.GeometryLoaders;
import java.lang.reflect.Type;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.neoforged.neoforge.client.model.geometry.IGeometryLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** "loader" no JSON de um modelo: o carregador do mod le a sua geometria, e o resto do JSON fica como no vanilla. */
@Mixin(BlockModel.Deserializer.class)
abstract class BlockModelDeserializerMixin {
   @Inject(
      method = "deserialize(Lcom/google/gson/JsonElement;Ljava/lang/reflect/Type;Lcom/google/gson/JsonDeserializationContext;)Lnet/minecraft/client/renderer/block/model/BlockModel;",
      at = @At("RETURN")
   )
   private void neobridge$readGeometry(JsonElement json, Type type, JsonDeserializationContext context, CallbackInfoReturnable<BlockModel> cir) {
      if (json instanceof JsonObject object) {
         GeometryLoaders.Holder model = (GeometryLoaders.Holder)cir.getReturnValue();
         // a camada (cutout, translucent...) em qualquer modelo, com ou sem carregador: ver ModelRenderTypes
         if (object.has("render_type")) {
            model.neobridge$setRenderType(ResourceLocation.tryParse(GsonHelper.getAsString(object, "render_type")));
         }

         if (object.has("loader")) {
            ResourceLocation id = ResourceLocation.tryParse(GsonHelper.getAsString(object, "loader"));
            IGeometryLoader<?> loader = id == null ? null : GeometryLoaders.get(id);
            if (loader != null) {
               model.neobridge$setGeometry(loader.read(object, context));
            }
         }
      }
   }
}
