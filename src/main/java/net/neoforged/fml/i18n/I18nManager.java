/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml.i18n;

import java.util.Map;

/** Ponte: no NeoBridge quem carrega linguas e o Fabric. Ver FMLTranslations. */
public final class I18nManager {
   private I18nManager() {}

   public static Map<String, String> loadTranslations(String langName) {
      return Map.of();
   }

   public static void injectTranslations(Map<String, String> translations) {}
}
