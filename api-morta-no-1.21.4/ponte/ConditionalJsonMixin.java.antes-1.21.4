package dev.neobridge.mixin;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.neoforged.neoforge.common.conditions.ConditionalOps;
import net.neoforged.neoforge.common.conditions.ICondition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Remove JSONs de datapack cujo "neoforge:conditions" e falso (receitas, loot, advancements...). */
@Mixin(SimpleJsonResourceReloadListener.class)
public abstract class ConditionalJsonMixin {
   @Inject(method = "scanDirectory", at = @At("RETURN"))
   private static void neobridge$applyConditions(ResourceManager manager, String directory, Gson gson, Map<ResourceLocation, JsonElement> output, CallbackInfo ci) {
      output.entrySet().removeIf(entry -> {
         if (!entry.getValue().isJsonObject() || !entry.getValue().getAsJsonObject().has(ConditionalOps.DEFAULT_CONDITIONS_KEY)) {
            return false;
         }

         try {
            for (ICondition condition : ICondition.LIST_CODEC.parse(JsonOps.INSTANCE, entry.getValue().getAsJsonObject().get(ConditionalOps.DEFAULT_CONDITIONS_KEY)).getOrThrow()) {
               if (!condition.test(ICondition.IContext.EMPTY)) {
                  return true;
               }
            }
         } catch (RuntimeException e) {
            dev.neobridge.NeoBridge.LOG.debug("Condicoes invalidas em {}", entry.getKey(), e);
         }

         return false;
      });

      if (directory.equals("recipe") || directory.equals("recipes")) {
         int translated = dev.neobridge.compat.NeoIngredientJson.rewrite(output);
         if (translated > 0) {
            dev.neobridge.NeoBridge.LOG.info("{} ingrediente(s) NeoForge em receitas traduzidos para o formato do Fabric", translated);
         }
      }
   }
}
