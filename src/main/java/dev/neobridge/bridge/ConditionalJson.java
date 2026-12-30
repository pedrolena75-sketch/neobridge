package dev.neobridge.bridge;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import dev.neobridge.NeoBridge;
import java.util.Map;
import net.neoforged.neoforge.common.conditions.ConditionalOps;
import net.neoforged.neoforge.common.conditions.ICondition;

/**
 * Tira os JSONs de datapack cujo "neoforge:conditions" e falso. Quando os ficheiros sao lidos as tags ainda estao a ser
 * carregadas ao lado: os que perguntam por uma tag levam uma marca e sao decididos no fim, quando ja se sabe.
 */
public final class ConditionalJson {
   private static final String LATER = "neobridge:conditions_later";

   private ConditionalJson() {
   }

   public static void read(Map<?, JsonElement> files) {
      files.replaceAll((id, json) -> json instanceof JsonObject o ? chosen(id, o) : json);
      files.entrySet().removeIf(entry -> entry.getValue() instanceof JsonObject json
         && json.has(ConditionalOps.DEFAULT_CONDITIONS_KEY)
         && !passes(entry.getKey(), json, ICondition.IContext.TAGS_INVALID));
   }

   /** O Forge deixa por varias receitas (ou avancos) num ficheiro: vale a primeira cuja condicao se cumpre. */
   private static JsonObject chosen(Object id, JsonObject json) {
      boolean recipes = json.has("recipes") && json.has("type") && json.get("type").getAsString().equals("neoforge:conditional");
      JsonElement all = recipes ? json.get("recipes") : json.has("criteria") ? null : json.get("advancements");
      if (!(all instanceof com.google.gson.JsonArray options)) {
         return json;
      }

      JsonElement shared = json.get(ConditionalOps.DEFAULT_CONDITIONS_KEY);
      for (JsonElement option : options) {
         if (option instanceof JsonObject o) {
            JsonObject body = recipes && o.get("recipe") instanceof JsonObject r ? r.deepCopy() : o.deepCopy();
            com.google.gson.JsonArray conditions = new com.google.gson.JsonArray();
            if (shared instanceof com.google.gson.JsonArray s) {
               conditions.addAll(s);
            }

            JsonElement own = o.get("forge:condition");
            body.remove("forge:condition");
            if (own != null) {
               conditions.add(own);
            }

            if (conditions.isEmpty()) {
               return body;
            }

            body.add(ConditionalOps.DEFAULT_CONDITIONS_KEY, conditions);
            if (passes(id, body, ICondition.IContext.TAGS_INVALID)) {
               return body;
            }
         }
      }

      return json; // nenhuma serve: a condicao do ficheiro, ou o tipo por conhecer, deixa-o de fora
   }

   public static void apply(Object prepared) {
      if (prepared instanceof Map<?, ?> files) {
         files.entrySet().removeIf(entry -> entry.getValue() instanceof JsonObject json
            && json.remove(LATER) != null
            && !passes(entry.getKey(), json, GameEventBridge.conditionContext()));
      }
   }

   private static boolean passes(Object id, JsonObject json, ICondition.IContext context) {
      try {
         for (ICondition condition : ICondition.LIST_CODEC.parse(JsonOps.INSTANCE, json.get(ConditionalOps.DEFAULT_CONDITIONS_KEY)).getOrThrow()) {
            if (!condition.test(context)) {
               return false;
            }
         }
      } catch (UnsupportedOperationException e) {
         json.addProperty(LATER, true);
      } catch (RuntimeException e) {
         NeoBridge.LOG.debug("Condicoes invalidas em {}", id, e);
      }

      return true;
   }
}
