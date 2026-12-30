/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.common;

import java.util.Map;
import net.minecraft.locale.Language;
import net.minecraft.util.StringUtil;

public class ForgeI18n {
   public static String getPattern(String key) {
      return Language.getInstance().getOrDefault(key);
   }

   public static void loadLanguageData(Map<String, String> data) {
   }

   public static String parseMessage(String key, Object... args) {
      return parseFormat(getPattern(key), args);
   }

   /** Os textos do Forge usam {0} e, com um conversor, {0,modinfo,name}; os da vanilla usam %s. */
   public static String parseFormat(String format, Object... args) {
      return net.neoforged.fml.i18n.FMLTranslations.parseFormat(format, args);
   }

   public static String stripSpecialChars(String message) {
      return stripControlCodes(message);
   }

   public static String stripControlCodes(String text) {
      return StringUtil.stripColor(text);
   }
}
