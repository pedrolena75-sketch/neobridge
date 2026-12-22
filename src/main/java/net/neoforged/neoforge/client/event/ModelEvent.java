package net.neoforged.neoforge.client.event;

import java.util.Map;
import java.util.Set;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;
import net.neoforged.neoforge.client.model.geometry.IGeometryLoader;

public abstract class ModelEvent extends Event {
   protected ModelEvent() {
   }

   public static class ModifyBakingResult extends ModelEvent implements IModBusEvent {
      private final Map<ModelResourceLocation, BakedModel> models;
      private final ModelBakery modelBakery;

      public ModifyBakingResult(Map<ModelResourceLocation, BakedModel> models, ModelBakery modelBakery) {
         this.models = models;
         this.modelBakery = modelBakery;
      }

      public Map<ModelResourceLocation, BakedModel> getModels() {
         return this.models;
      }

      public ModelBakery getModelBakery() {
         return this.modelBakery;
      }
   }

   public static class BakingCompleted extends ModelEvent implements IModBusEvent {
      private final ModelManager modelManager;
      private final Map<ModelResourceLocation, BakedModel> models;
      private final ModelBakery modelBakery;

      public BakingCompleted(ModelManager modelManager, Map<ModelResourceLocation, BakedModel> models, ModelBakery modelBakery) {
         this.modelManager = modelManager;
         this.models = models;
         this.modelBakery = modelBakery;
      }

      public ModelManager getModelManager() {
         return this.modelManager;
      }

      public Map<ModelResourceLocation, BakedModel> getModels() {
         // os modelos "standalone" do NeoForge estao com a variante do Fabric (ver ModelManagerMixin)
         Map<ModelResourceLocation, BakedModel> models = this.models;
         return new java.util.AbstractMap<>() {
            @Override
            public Set<Map.Entry<ModelResourceLocation, BakedModel>> entrySet() {
               return models.entrySet();
            }

            @Override
            public BakedModel get(Object key) {
               return models.get(key instanceof ModelResourceLocation m ? dev.neobridge.compat.client.ModelExt.fabricVariant(m) : key);
            }
         };
      }

      public ModelBakery getModelBakery() {
         return this.modelBakery;
      }
   }

   /** Modelos extra: carregados pelo ModelLoadingPlugin do Fabric (ver dev.neobridge.client.ModelBridge). */
   public static class RegisterAdditional extends ModelEvent implements IModBusEvent {
      private final Set<ModelResourceLocation> models;

      public RegisterAdditional(Set<ModelResourceLocation> models) {
         this.models = models;
      }

      public void register(ModelResourceLocation model) {
         this.models.add(model);
      }
   }

   /** Carregadores de geometria ("loader" nos JSON dos modelos): ver dev.neobridge.client.GeometryLoaders. */
   public static class RegisterGeometryLoaders extends ModelEvent implements IModBusEvent {
      public void register(ResourceLocation key, IGeometryLoader<?> loader) {
         dev.neobridge.client.GeometryLoaders.register(key, loader);
      }
   }
}
