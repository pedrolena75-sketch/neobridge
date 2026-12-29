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
      files.entrySet().removeIf(entry -> entry.getValue() instanceof JsonObject json
         && json.has(ConditionalOps.DEFAULT_CONDITIONS_KEY)
         && !passes(entry.getKey(), json, ICondition.IContext.TAGS_INVALID));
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
