package dev.neobridge.mixin.client.event;

import java.util.Map;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.fml.ModLoader;
import net.neoforged.neoforge.client.event.ModelEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelManager.class)
public abstract class ModelManagerMixin {
   @Shadow
   private Map<ModelResourceLocation, BakedModel> bakedRegistry;

   @Inject(method = "apply", at = @At("HEAD"))
   private void neobridge$modifyBakingResult(ModelManager.ReloadState state, ProfilerFiller profiler, CallbackInfo ci) {
      // no fio principal, antes de os chunks se refazerem: as camadas que os modelos dos blocos NeoForge pedem
      Map<ModelResourceLocation, BakedModel> models = state.modelBakery().getBakedTopLevelModels();
      dev.neobridge.client.ModelRenderTypes.apply(models);
      // os modelos avulsos do NeoForge ("standalone") sao carregados pelo Fabric com a variante "fabric_resource": nos
      // eventos os mods procuram-nos pelo nome deles (o Pipez ficava com null)
      for (ModelResourceLocation location : java.util.List.copyOf(models.keySet())) {
         if ("fabric_resource".equals(location.variant())) {
            models.putIfAbsent(new ModelResourceLocation(location.id(), "standalone"), models.get(location));
         }
      }

      // os mods procuram as classes do NeoForge (o Mekanism da luz a cada vista do SeparateTransformsModel.Baked da
      // Meka-Tool): durante o evento veem o modelo sem o wrapper que um mod Fabric (ex.: Continuity) lhe pos
      Map<ModelResourceLocation, BakedModel> wrappers = neobridge$unwrap(models);
      try {
         ModLoader.postEvent(new ModelEvent.ModifyBakingResult(models, state.modelBakery()));
      } finally {
         wrappers.forEach((location, wrapper) -> {
            if (models.get(location) == net.fabricmc.fabric.api.renderer.v1.model.WrapperBakedModel.unwrap(wrapper)) {
               models.put(location, wrapper);
            }
         });
      }
   }

   private static Map<ModelResourceLocation, BakedModel> neobridge$unwrap(Map<ModelResourceLocation, BakedModel> models) {
      Map<ModelResourceLocation, BakedModel> wrappers = new java.util.HashMap<>();
      for (Map.Entry<ModelResourceLocation, BakedModel> entry : models.entrySet()) {
         if (entry.getValue() instanceof net.fabricmc.fabric.api.renderer.v1.model.WrapperBakedModel) {
            BakedModel inner = net.fabricmc.fabric.api.renderer.v1.model.WrapperBakedModel.unwrap(entry.getValue());
            if (inner instanceof net.neoforged.neoforge.client.model.SeparateTransformsModel.Baked) {
               wrappers.put(entry.getKey(), entry.getValue());
            }
         }
      }

      wrappers.forEach((location, wrapper) -> models.put(location, net.fabricmc.fabric.api.renderer.v1.model.WrapperBakedModel.unwrap(wrapper)));
      return wrappers;
   }

   @Inject(method = "apply", at = @At("TAIL"))
   private void neobridge$bakingCompleted(ModelManager.ReloadState state, ProfilerFiller profiler, CallbackInfo ci) {
      ModLoader.postEvent(new ModelEvent.BakingCompleted((ModelManager)(Object)this, java.util.Collections.unmodifiableMap(this.bakedRegistry), state.modelBakery()));
   }

   /** Modelos "standalone" do NeoForge sao carregados pelo Fabric com a variante "fabric_resource". */
   @ModifyVariable(method = "getModel", at = @At("HEAD"), argsOnly = true)
   private ModelResourceLocation neobridge$standalone(ModelResourceLocation location) {
      return "standalone".equals(location.variant()) && !this.bakedRegistry.containsKey(location) ? new ModelResourceLocation(location.id(), "fabric_resource") : location;
   }
}
