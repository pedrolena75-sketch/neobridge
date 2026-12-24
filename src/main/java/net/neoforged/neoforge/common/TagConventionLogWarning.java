package net.neoforged.neoforge.common;

public final class TagConventionLogWarning {
   private static final org.apache.logging.log4j.Logger LOGGER = null;
   private static final java.util.Map<net.minecraft.tags.TagKey<?>, java.lang.String> LEGACY_FORGE_TAGS = null;
   private TagConventionLogWarning() {
   }
   static void init() {
   }
   private static void setupLegacyTagWarning(net.neoforged.bus.api.IEventBus p0) {
   }
   private static <T> java.util.AbstractMap.SimpleEntry<net.minecraft.tags.TagKey<T>, java.lang.String> createForgeMapEntry(net.minecraft.resources.ResourceKey<net.minecraft.core.Registry<T>> p0, java.lang.String p1, java.lang.String p2) {
      return null;
   }
   private static <T, R> java.util.AbstractMap.SimpleEntry<net.minecraft.tags.TagKey<T>, java.lang.String> createForgeMapEntry(net.minecraft.resources.ResourceKey<net.minecraft.core.Registry<T>> p0, java.lang.String p1, net.minecraft.tags.TagKey<R> p2) {
      return null;
   }
   private static <T, R> java.util.AbstractMap.SimpleEntry<net.minecraft.tags.TagKey<T>, java.lang.String> createMapEntry(net.minecraft.resources.ResourceKey<net.minecraft.core.Registry<T>> p0, java.lang.String p1, java.lang.String p2, net.minecraft.tags.TagKey<R> p3) {
      return null;
   }
   private static <T, R> java.util.AbstractMap.SimpleEntry<net.minecraft.tags.TagKey<T>, java.lang.String> createMapEntry(net.minecraft.resources.ResourceKey<net.minecraft.core.Registry<T>> p0, java.lang.String p1, java.lang.String p2, net.minecraft.tags.TagKey<R>... p3) {
      return null;
   }
   private static <T> net.minecraft.tags.TagKey<T> createTagKey(net.minecraft.resources.ResourceKey<net.minecraft.core.Registry<T>> p0, java.lang.String p1, java.lang.String p2) {
      return null;
   }

   public enum LogWarningMode {
      SILENCED, DEV_SHORT, DEV_VERBOSE, PROD_SHORT, PROD_VERBOSE;
      private LogWarningMode() {
      }
   }
}
