/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.server;

public class LanguageHook {
   private static final org.apache.logging.log4j.Logger LOGGER = null;
   private static java.util.Map<java.lang.String, java.lang.String> defaultLanguageTable;
   private static java.util.Map<java.lang.String, net.minecraft.network.chat.Component> defaultLanguageComponentTable;
   private static java.util.Map<java.lang.String, java.lang.String> modTable;
   private static java.util.Map<java.lang.String, net.minecraft.network.chat.Component> modComponentTable;
   public LanguageHook() {
   }
   public static void captureLanguageMap(java.util.Map<java.lang.String, java.lang.String> p0, java.util.Map<java.lang.String, net.minecraft.network.chat.Component> p1) {
   }
   private static void loadLanguage(java.lang.String p0, net.minecraft.server.MinecraftServer p1) {
   }
   public static void loadBuiltinLanguages() {
   }
   static void loadModLanguages(net.minecraft.server.MinecraftServer p0) {
   }
}
