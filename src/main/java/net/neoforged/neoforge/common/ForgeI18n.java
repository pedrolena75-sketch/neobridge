package net.neoforged.neoforge.common;

import java.text.MessageFormat;
import java.util.Locale;
import net.minecraft.locale.Language;

/** Do Forge: textos traduzidos com {0}, {1}, ... nos espacos. */
public class ForgeI18n {
   public static String getPattern(String key) {
      return Language.getInstance().getOrDefault(key);
   }

   public static String parseMessage(String key, Object... args) {
      return parseFormat(getPattern(key), args);
   }

   public static String parseFormat(String format, Object... args) {
      try {
         return new MessageFormat(format, Locale.ROOT).format(args);
      } catch (IllegalArgumentException e) {
         return format;
      }
   }
}
