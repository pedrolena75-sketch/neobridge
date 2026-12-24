package net.neoforged.neoforge.common.util;

public class JsonUtils {
   public JsonUtils() {
   }
   private static <E> com.google.common.reflect.TypeToken<java.util.List<E>> listOf(java.lang.reflect.Type p0) {
      return (com.google.common.reflect.TypeToken<java.util.List<E>>)dev.neobridge.runtime.LateLink.stub(com.google.common.reflect.TypeToken.class, null, JsonUtils.class, "net/neoforged/neoforge/common/util/JsonUtils", "listOf");
   }
   public static net.minecraft.nbt.CompoundTag readNBT(com.google.gson.JsonObject p0, java.lang.String p1) {
      return (net.minecraft.nbt.CompoundTag)dev.neobridge.runtime.LateLink.stub(net.minecraft.nbt.CompoundTag.class, null, JsonUtils.class, "net/neoforged/neoforge/common/util/JsonUtils", "readNBT");
   }
   private static <E> com.google.common.reflect.TypeToken<java.util.Map<java.lang.String, E>> mapOf(java.lang.reflect.Type p0) {
      return (com.google.common.reflect.TypeToken<java.util.Map<java.lang.String, E>>)dev.neobridge.runtime.LateLink.stub(com.google.common.reflect.TypeToken.class, null, JsonUtils.class, "net/neoforged/neoforge/common/util/JsonUtils", "mapOf");
   }

   public enum ImmutableListTypeAdapter implements com.google.gson.JsonDeserializer<com.google.common.collect.ImmutableList<?>>, com.google.gson.JsonSerializer<com.google.common.collect.ImmutableList<?>> {
      INSTANCE;
      private ImmutableListTypeAdapter() {
      }
      public com.google.common.collect.ImmutableList<?> deserialize(com.google.gson.JsonElement p0, java.lang.reflect.Type p1, com.google.gson.JsonDeserializationContext p2) {
         return (com.google.common.collect.ImmutableList<?>)dev.neobridge.runtime.LateLink.stub(com.google.common.collect.ImmutableList.class, this, JsonUtils.ImmutableListTypeAdapter.class, "net/neoforged/neoforge/common/util/JsonUtils$ImmutableListTypeAdapter", "deserialize");
      }
      public com.google.gson.JsonElement serialize(com.google.common.collect.ImmutableList<?> p0, java.lang.reflect.Type p1, com.google.gson.JsonSerializationContext p2) {
         return (com.google.gson.JsonElement)dev.neobridge.runtime.LateLink.stub(com.google.gson.JsonElement.class, this, JsonUtils.ImmutableListTypeAdapter.class, "net/neoforged/neoforge/common/util/JsonUtils$ImmutableListTypeAdapter", "serialize");
      }
   }

   public enum ImmutableMapTypeAdapter implements com.google.gson.JsonDeserializer<com.google.common.collect.ImmutableMap<java.lang.String, ?>>, com.google.gson.JsonSerializer<com.google.common.collect.ImmutableMap<java.lang.String, ?>> {
      INSTANCE;
      private ImmutableMapTypeAdapter() {
      }
      public com.google.common.collect.ImmutableMap<java.lang.String, ?> deserialize(com.google.gson.JsonElement p0, java.lang.reflect.Type p1, com.google.gson.JsonDeserializationContext p2) {
         return (com.google.common.collect.ImmutableMap<java.lang.String, ?>)dev.neobridge.runtime.LateLink.stub(com.google.common.collect.ImmutableMap.class, this, JsonUtils.ImmutableMapTypeAdapter.class, "net/neoforged/neoforge/common/util/JsonUtils$ImmutableMapTypeAdapter", "deserialize");
      }
      public com.google.gson.JsonElement serialize(com.google.common.collect.ImmutableMap<java.lang.String, ?> p0, java.lang.reflect.Type p1, com.google.gson.JsonSerializationContext p2) {
         return (com.google.gson.JsonElement)dev.neobridge.runtime.LateLink.stub(com.google.gson.JsonElement.class, this, JsonUtils.ImmutableMapTypeAdapter.class, "net/neoforged/neoforge/common/util/JsonUtils$ImmutableMapTypeAdapter", "serialize");
      }
   }
}
