package net.neoforged.neoforge.common.util;

public class JsonUtils {
   public JsonUtils() {
   }
   private static <E> com.google.common.reflect.TypeToken<java.util.List<E>> listOf(java.lang.reflect.Type p0) {
      return null;
   }
   public static net.minecraft.nbt.CompoundTag readNBT(com.google.gson.JsonObject p0, java.lang.String p1) {
      return null;
   }
   private static <E> com.google.common.reflect.TypeToken<java.util.Map<java.lang.String, E>> mapOf(java.lang.reflect.Type p0) {
      return null;
   }

   public enum ImmutableListTypeAdapter implements com.google.gson.JsonDeserializer<com.google.common.collect.ImmutableList<?>>, com.google.gson.JsonSerializer<com.google.common.collect.ImmutableList<?>> {
      INSTANCE;
      private ImmutableListTypeAdapter() {
      }
      public com.google.common.collect.ImmutableList<?> deserialize(com.google.gson.JsonElement p0, java.lang.reflect.Type p1, com.google.gson.JsonDeserializationContext p2) {
         return null;
      }
      public com.google.gson.JsonElement serialize(com.google.common.collect.ImmutableList<?> p0, java.lang.reflect.Type p1, com.google.gson.JsonSerializationContext p2) {
         return null;
      }
   }

   public enum ImmutableMapTypeAdapter implements com.google.gson.JsonDeserializer<com.google.common.collect.ImmutableMap<java.lang.String, ?>>, com.google.gson.JsonSerializer<com.google.common.collect.ImmutableMap<java.lang.String, ?>> {
      INSTANCE;
      private ImmutableMapTypeAdapter() {
      }
      public com.google.common.collect.ImmutableMap<java.lang.String, ?> deserialize(com.google.gson.JsonElement p0, java.lang.reflect.Type p1, com.google.gson.JsonDeserializationContext p2) {
         return null;
      }
      public com.google.gson.JsonElement serialize(com.google.common.collect.ImmutableMap<java.lang.String, ?> p0, java.lang.reflect.Type p1, com.google.gson.JsonSerializationContext p2) {
         return null;
      }
   }
}
