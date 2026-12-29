package dev.neobridge.mixin.client.event;

import dev.neobridge.client.ClientRenderBridge;
import net.fabricmc.fabric.impl.client.model.loading.BakedModelsHooks;
import com.llamalad7.mixinextras.sugar.Local;
import dev.neobridge.compat.client.ModelExt;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.Map;
import net.fabricmc.fabric.api.client.model.loading.v1.FabricBakedModelManager;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.SpecialBlockModelRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.AtlasSet;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.ModLoader;
import net.neoforged.neoforge.client.event.ModelEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ModelManager.class)
public abstract class ModelManagerMixin {
   @Shadow
   private BakedModel missingModel;

   /** No mesmo ponto do patch do NeoForge: modelos ja cozidos, antes de cada estado de bloco ficar ligado ao seu. */
   @Inject(
      method = "loadModels",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/resources/model/ModelManager;createBlockStateToModelDispatch(Ljava/util/Map;Lnet/minecraft/client/resources/model/BakedModel;)Ljava/util/Map;"
      )
   )
   private static void neobridge$modifyBakingResult(
      ProfilerFiller profiler,
      Map<ResourceLocation, AtlasSet.StitchResult> atlases,
      ModelBakery bakery,
      Object2IntMap<BlockState> modelGroups,
      EntityModelSet entityModels,
      SpecialBlockModelRenderer specialRenderer,
      CallbackInfoReturnable<ModelManager.ReloadState> cir,
      @Local ModelBakery.BakingResult result
   ) {
      Map<ResourceLocation, BakedModel> extra = ((BakedModelsHooks)(Object)result).fabric_getExtraModels();
      ClientRenderBridge.standaloneModels = extra == null ? Map.of() : extra;
      ModLoader.postEvent(new ModelEvent.ModifyBakingResult(result, material -> {
         AtlasSet.StitchResult atlas = atlases.get(material.atlasLocation());
         TextureAtlasSprite sprite = atlas.getSprite(material.texture());
         return sprite != null ? sprite : atlas.missing();
      }, bakery));
   }

   /** No fio principal, antes de os chunks se refazerem: as camadas que os modelos dos blocos NeoForge pedem. */
   @Inject(method = "apply", at = @At("HEAD"))
   private void neobridge$renderTypes(ModelManager.ReloadState state, ProfilerFiller profiler, CallbackInfo ci) {
      dev.neobridge.client.ModelRenderTypes.apply(state.bakedModels().blockStateModels());
   }

   @Inject(method = "apply", at = @At("TAIL"))
   private void neobridge$bakingCompleted(ModelManager.ReloadState state, ProfilerFiller profiler, CallbackInfo ci) {
      ModelManager self = (ModelManager)(Object)this;
      ModLoader.postEvent(new ModelEvent.BakingCompleted(self, state.bakedModels(), ModelExt.getModelBakery(self)));
   }

   /** Metodo que o NeoForge acrescenta: os modelos do RegisterAdditional, que aqui e a Fabric API que carrega. */
   public BakedModel getStandaloneModel(ResourceLocation location) {
      BakedModel model = ((FabricBakedModelManager)this).getModel(location);
      return model != null ? model : this.missingModel;
   }
}
