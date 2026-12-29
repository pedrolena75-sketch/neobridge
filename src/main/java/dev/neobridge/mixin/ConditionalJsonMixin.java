package dev.neobridge.mixin;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import dev.neobridge.bridge.ConditionalJson;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Remove JSONs de datapack cujo "neoforge:conditions" e falso (receitas, loot, advancements...). */
@Mixin(SimpleJsonResourceReloadListener.class)
public abstract class ConditionalJsonMixin {
   @Inject(method = "scanDirectory", at = @At("RETURN"))
   private static void neobridge$applyConditions(ResourceManager manager, String directory, Gson gson, Map<ResourceLocation, JsonElement> output, CallbackInfo ci) {
      ConditionalJson.read(output);

      if (directory.equals("recipe") || directory.equals("recipes")) {
         int translated = dev.neobridge.compat.NeoIngredientJson.rewrite(output);
         if (translated > 0) {
            dev.neobridge.NeoBridge.LOG.info("{} ingrediente(s) NeoForge em receitas traduzidos para o formato do Fabric", translated);
         }
      }
   }
}
