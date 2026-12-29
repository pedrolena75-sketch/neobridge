/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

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
      return (java.util.AbstractMap.SimpleEntry<net.minecraft.tags.TagKey<T>, java.lang.String>)dev.neobridge.runtime.LateLink.stub(java.util.AbstractMap.SimpleEntry.class, null, TagConventionLogWarning.class, "net/neoforged/neoforge/common/TagConventionLogWarning", "createForgeMapEntry");
   }
   private static <T, R> java.util.AbstractMap.SimpleEntry<net.minecraft.tags.TagKey<T>, java.lang.String> createForgeMapEntry(net.minecraft.resources.ResourceKey<net.minecraft.core.Registry<T>> p0, java.lang.String p1, net.minecraft.tags.TagKey<R> p2) {
      return (java.util.AbstractMap.SimpleEntry<net.minecraft.tags.TagKey<T>, java.lang.String>)dev.neobridge.runtime.LateLink.stub(java.util.AbstractMap.SimpleEntry.class, null, TagConventionLogWarning.class, "net/neoforged/neoforge/common/TagConventionLogWarning", "createForgeMapEntry");
   }
   private static <T, R> java.util.AbstractMap.SimpleEntry<net.minecraft.tags.TagKey<T>, java.lang.String> createMapEntry(net.minecraft.resources.ResourceKey<net.minecraft.core.Registry<T>> p0, java.lang.String p1, java.lang.String p2, net.minecraft.tags.TagKey<R> p3) {
      return (java.util.AbstractMap.SimpleEntry<net.minecraft.tags.TagKey<T>, java.lang.String>)dev.neobridge.runtime.LateLink.stub(java.util.AbstractMap.SimpleEntry.class, null, TagConventionLogWarning.class, "net/neoforged/neoforge/common/TagConventionLogWarning", "createMapEntry");
   }
   private static <T, R> java.util.AbstractMap.SimpleEntry<net.minecraft.tags.TagKey<T>, java.lang.String> createMapEntry(net.minecraft.resources.ResourceKey<net.minecraft.core.Registry<T>> p0, java.lang.String p1, java.lang.String p2, net.minecraft.tags.TagKey<R>... p3) {
      return (java.util.AbstractMap.SimpleEntry<net.minecraft.tags.TagKey<T>, java.lang.String>)dev.neobridge.runtime.LateLink.stub(java.util.AbstractMap.SimpleEntry.class, null, TagConventionLogWarning.class, "net/neoforged/neoforge/common/TagConventionLogWarning", "createMapEntry");
   }
   private static <T> net.minecraft.tags.TagKey<T> createTagKey(net.minecraft.resources.ResourceKey<net.minecraft.core.Registry<T>> p0, java.lang.String p1, java.lang.String p2) {
      return (net.minecraft.tags.TagKey<T>)dev.neobridge.runtime.LateLink.stub(net.minecraft.tags.TagKey.class, null, TagConventionLogWarning.class, "net/neoforged/neoforge/common/TagConventionLogWarning", "createTagKey");
   }

   public enum LogWarningMode {
      SILENCED, DEV_SHORT, DEV_VERBOSE, PROD_SHORT, PROD_VERBOSE;
      private LogWarningMode() {
      }
   }
}
