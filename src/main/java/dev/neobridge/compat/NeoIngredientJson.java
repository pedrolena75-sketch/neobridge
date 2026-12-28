package dev.neobridge.compat;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Receitas NeoForge escrevem ingredientes customizados com {@code "type"}; a API do Fabric le {@code "fabric:type"}.
 * Cada um ganha o {@code "fabric:type"} com o mesmo id, que o CustomIngredientBridge serve.
 */
public final class NeoIngredientJson {
   private static final String FABRIC_TYPE = "fabric:type";

   private NeoIngredientJson() {
   }

   /** Campo com nome alternativo (o NeoForge aceita "children" e "ingredients"). */
   public static <T> MapCodec<T> aliasedField(Codec<T> codec, String name, String alias) {
      return Codec.mapEither(codec.fieldOf(name), codec.fieldOf(alias)).xmap(e -> e.map(a -> a, b -> b), Either::left);
   }

   /** @return quantos ingredientes foram traduzidos */
   public static int rewrite(Map<ResourceLocation, JsonElement> recipes) {
      int[] count = {0};
      for (JsonElement json : recipes.values()) {
         walk(json, count);
      }

      return count[0];
   }

   private static void walk(JsonElement element, int[] count) {
      if (element instanceof JsonArray array) {
         array.forEach(e -> walk(e, count));
      } else if (element instanceof JsonObject object) {
         for (Map.Entry<String, JsonElement> e : object.entrySet()) {
            walk(e.getValue(), count);
         }

         if (object.get("type") instanceof com.google.gson.JsonPrimitive p && p.isString() && !object.has(FABRIC_TYPE)) {
            if (translate(object, p.getAsString())) {
               count[0]++;
            }
         }
      }
   }

   private static boolean translate(JsonObject object, String type) {
      switch (type) {
         case "neoforge:compound", "neoforge:intersection" -> {
            JsonElement children = object.has("children") ? object.get("children") : object.get("ingredients");
            if (children == null || isFluidList(children)) {
               return false; // ingrediente de fluido: o FluidIngredient trata
            }

            object.addProperty(FABRIC_TYPE, type);
            return true;
         }
         case "neoforge:components" -> {
            if (!object.has("items")) {
               return false; // {"fluids": ...}: ingrediente de fluido
            }

            object.addProperty(FABRIC_TYPE, type);
            return true;
         }
         default -> {
            ResourceLocation id = ResourceLocation.tryParse(type);
            if (id != null && NeoForgeRegistries.INGREDIENT_TYPES.containsKey(id)) {
               object.addProperty(FABRIC_TYPE, type);
               return true;
            }

            return false;
         }
      }
   }

   private static boolean isFluidList(JsonElement children) {
      if (children instanceof JsonArray array) {
         for (JsonElement child : array) {
            if (child instanceof JsonObject o && (o.has("fluid") || o.has("fluids"))) {
               return true;
            }
         }
      }

      return false;
   }
}
