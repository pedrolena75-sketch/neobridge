package net.neoforged.neoforge.common.util;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.google.gson.JsonSyntaxException;
import com.google.gson.internal.$Gson$Types;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.util.GsonHelper;

/** Adaptadores do Gson para as listas e mapas imutaveis do Guava, e NBT dentro de JSON. */
public class JsonUtils {
   public JsonUtils() {
   }

   private static Type element(Type type, int index, Class<?> container, Type... before) {
      Type[] arguments = java.util.Arrays.copyOf(before, before.length + 1);
      arguments[before.length] = ((ParameterizedType)type).getActualTypeArguments()[index];
      return $Gson$Types.newParameterizedTypeWithOwner(null, container, arguments);
   }

   /** Texto em formato SNBT, ou um objeto JSON que se le como SNBT; null se a chave nao existir. */
   public static CompoundTag readNBT(JsonObject json, String key) {
      if (!json.has(key)) {
         return null;
      }
      JsonElement value = json.get(key);
      try {
         return TagParser.parseTag(value.isJsonObject() ? value.toString() : GsonHelper.convertToString(value, key));
      } catch (CommandSyntaxException e) {
         throw new JsonSyntaxException("NBT invalido em '" + key + "': " + e.getMessage(), e);
      }
   }

   public enum ImmutableListTypeAdapter implements JsonDeserializer<ImmutableList<?>>, JsonSerializer<ImmutableList<?>> {
      INSTANCE;

      @Override
      public ImmutableList<?> deserialize(JsonElement json, Type type, JsonDeserializationContext context) {
         List<?> list = context.deserialize(json, element(type, 0, List.class));
         return ImmutableList.copyOf(list);
      }

      @Override
      public JsonElement serialize(ImmutableList<?> list, Type type, JsonSerializationContext context) {
         return context.serialize(list, element(type, 0, List.class));
      }
   }

   public enum ImmutableMapTypeAdapter implements JsonDeserializer<ImmutableMap<String, ?>>, JsonSerializer<ImmutableMap<String, ?>> {
      INSTANCE;

      @Override
      public ImmutableMap<String, ?> deserialize(JsonElement json, Type type, JsonDeserializationContext context) {
         Map<String, ?> map = context.deserialize(json, element(type, 1, Map.class, String.class));
         return ImmutableMap.copyOf(map);
      }

      @Override
      public JsonElement serialize(ImmutableMap<String, ?> map, Type type, JsonSerializationContext context) {
         return context.serialize(map, element(type, 1, Map.class, String.class));
      }
   }
}
