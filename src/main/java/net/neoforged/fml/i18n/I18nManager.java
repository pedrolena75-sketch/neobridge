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
