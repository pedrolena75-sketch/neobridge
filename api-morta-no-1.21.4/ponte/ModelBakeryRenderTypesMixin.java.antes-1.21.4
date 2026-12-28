package dev.neobridge.mixin.client;

import dev.neobridge.client.ModelRenderTypes;
import java.util.Map;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Com os modelos carregados e os pais resolvidos: a camada que os modelos dos blocos NeoForge pedem (ModelRenderTypes). */
@Mixin(ModelBakery.class)
abstract class ModelBakeryRenderTypesMixin {
   @Shadow
   @Final
   private Map<ModelResourceLocation, UnbakedModel> topLevelModels;
   @Shadow
   @Final
   private Map<ResourceLocation, UnbakedModel> unbakedCache;

   @Inject(method = "<init>", at = @At("TAIL"))
   private void neobridge$collectRenderTypes(CallbackInfo ci) {
      ModelRenderTypes.collect(this.topLevelModels, this.unbakedCache);
      dev.neobridge.compat.client.ModelExt.bakery((ModelBakery)(Object)this, this.topLevelModels);
   }
}
