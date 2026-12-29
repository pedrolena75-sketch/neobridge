package dev.neobridge.compat;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.mojang.serialization.JsonOps;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;

/** Traducoes que sao um componente e nao so texto (o NeoForge le-as; o vanilla deitava fora o ficheiro inteiro). */
public interface RichLanguage {
   /** Onde ficam os componentes do idioma que se esta a ler. */
   ThreadLocal<Map<String, Component>> LOADING = ThreadLocal.withInitial(HashMap::new);

   void neobridge$components(Map<String, Component> components);

   Component getComponent(String key);

   static String read(JsonElement json, String key) {
      Component component = ComponentSerialization.CODEC
         .parse(JsonOps.INSTANCE, json)
         .getOrThrow(msg -> new JsonParseException("Error parsing translation for " + key + ": " + msg));
      LOADING.get().put(key, component);
      return component.getString();
   }
}
