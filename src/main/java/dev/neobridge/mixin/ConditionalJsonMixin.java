package dev.neobridge.mixin;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import dev.neobridge.NeoBridge;
import dev.neobridge.compat.NeoIngredientJson;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.neoforged.neoforge.common.conditions.ConditionalOps;
import net.neoforged.neoforge.common.conditions.ICondition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * JSONs de datapack cujo "neoforge:conditions" e falso ficam de fora (receitas, loot, advancements...), e os ingredientes
 * NeoForge das receitas passam para o formato do Fabric.
 *
 * <p>No 1.21.4 o jogo le e descodifica cada ficheiro de seguida, ja nao ha um mapa de JSON por filtrar no fim: trata-se
 * de cada um mesmo antes do parse.
 */
@Mixin(SimpleJsonResourceReloadListener.class)
public abstract class ConditionalJsonMixin {
   /** Marca o ficheiro posto de lado de proposito, para o jogo nao o dar no log como estragado. */
   @Unique
   private static final Supplier<String> NEOBRIDGE_SKIPPED = () -> "neoforge:conditions";
   @Unique
   private static final String NEOBRIDGE_SCAN =
      "scanDirectory(Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/resources/FileToIdConverter;Lcom/mojang/serialization/DynamicOps;Lcom/mojang/serialization/Codec;Ljava/util/Map;)V";

   @WrapOperation(
      method = NEOBRIDGE_SCAN,
      at = @At(
         value = "INVOKE",
         target = "Lcom/mojang/serialization/Codec;parse(Lcom/mojang/serialization/DynamicOps;Ljava/lang/Object;)Lcom/mojang/serialization/DataResult;",
         remap = false
      )
   )
   private static DataResult<?> neobridge$parse(
      Codec<?> codec, DynamicOps<?> ops, Object json, Operation<DataResult<?>> original, @Local(argsOnly = true) FileToIdConverter lister
   ) {
      if (json instanceof JsonObject object) {
         if (object.has(ConditionalOps.DEFAULT_CONDITIONS_KEY) && !neobridge$conditionsMet(object)) {
            return DataResult.error(NEOBRIDGE_SKIPPED);
         }

         if (lister.idToFile(ResourceLocation.withDefaultNamespace("x")).getPath().startsWith("recipe/")) {
            NeoIngredientJson.rewrite(Map.of(ResourceLocation.withDefaultNamespace("x"), (JsonElement)object));
         }
      }

      return original.call(codec, ops, json);
   }

   @WrapOperation(
      method = NEOBRIDGE_SCAN,
      at = @At(
         value = "INVOKE",
         target = "Lcom/mojang/serialization/DataResult;ifError(Ljava/util/function/Consumer;)Lcom/mojang/serialization/DataResult;",
         remap = false
      )
   )
   private static DataResult<?> neobridge$quietSkip(DataResult<?> result, Consumer<?> report, Operation<DataResult<?>> original) {
      return result.error().filter(e -> e.messageSupplier() == NEOBRIDGE_SKIPPED).isPresent() ? result : original.call(result, report);
   }

   @Unique
   private static boolean neobridge$conditionsMet(JsonObject json) {
      try {
         for (ICondition condition : ICondition.LIST_CODEC.parse(JsonOps.INSTANCE, json.get(ConditionalOps.DEFAULT_CONDITIONS_KEY)).getOrThrow()) {
            if (!condition.test(dev.neobridge.bridge.GameEventBridge.reloadConditions)) {
               return false;
            }
         }
      } catch (RuntimeException e) {
         NeoBridge.LOG.debug("Condicoes invalidas: {}", json.get(ConditionalOps.DEFAULT_CONDITIONS_KEY), e);
      }

      return true;
   }
}
