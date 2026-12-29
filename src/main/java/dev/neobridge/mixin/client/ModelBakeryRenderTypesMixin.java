package dev.neobridge.mixin.client;

import dev.neobridge.client.ModelRenderTypes;
import dev.neobridge.compat.client.ModelExt;
import java.util.Map;
import net.minecraft.client.renderer.block.model.UnbakedBlockStateModel;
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
   private Map<ModelResourceLocation, UnbakedBlockStateModel> unbakedBlockStateModels;
   @Shadow
   @Final
   Map<ResourceLocation, UnbakedModel> unbakedPlainModels;

   /** Campo que o NeoForge acrescenta, com o nome dele: ha mixins de mods que o leem (SecurityCraft) e ficam a usar este. */
   private Map<ResourceLocation, UnbakedModel> standaloneModels;

   @Inject(method = "<init>", at = @At("TAIL"))
   private void neobridge$collectRenderTypes(CallbackInfo ci) {
      this.standaloneModels = new java.util.HashMap<>();
      for (ResourceLocation id : dev.neobridge.client.ClientRenderBridge.additionalModels) {
         UnbakedModel model = this.unbakedPlainModels.get(id);
         if (model != null) {
            this.standaloneModels.put(id, model);
         }
      }

      ModelRenderTypes.collect(this.unbakedBlockStateModels, this.unbakedPlainModels);
      ModelExt.bakery((ModelBakery)(Object)this);
   }
}
