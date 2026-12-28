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
 * Receitas NeoForge escrevem ingredientes customizados com {@code "neoforge:ingredient_type"} (ate ao 1.21.1 era
 * {@code "type"}); a API do Fabric le {@code "fabric:type"}.
 * Os tipos que o Fabric ja tem (compound, intersection, difference, components) passam para o formato Fabric; os
 * restantes (registados por mods) ganham {@code "fabric:type"}, que o CustomIngredientBridge serve.
 */
public final class NeoIngredientJson {
   private static final String FABRIC_TYPE = "fabric:type";
   private static final String NEO_TYPE = "neoforge:ingredient_type";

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

         if (object.get(NEO_TYPE) instanceof com.google.gson.JsonPrimitive p && p.isString() && !object.has(FABRIC_TYPE)) {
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

            object.remove(NEO_TYPE);
            object.remove("children");
            object.addProperty(FABRIC_TYPE, type.equals("neoforge:compound") ? "fabric:any" : "fabric:all");
            object.add("ingredients", children);
            return true;
         }
         case "neoforge:difference" -> {
            object.remove(NEO_TYPE);
            object.addProperty(FABRIC_TYPE, "fabric:difference");
            return true;
         }
         case "neoforge:components" -> {
            JsonElement items = object.get("items");
            if (items == null) {
               return false; // {"fluids": ...}: ingrediente de fluido
            }

            object.remove(NEO_TYPE);
            object.remove("items");
            object.remove("strict");
            object.addProperty(FABRIC_TYPE, "fabric:components");
            object.add("base", items); // no 1.21.4 o ingrediente vanilla escreve-se como o "items" deles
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
