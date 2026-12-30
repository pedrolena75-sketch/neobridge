/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml.i18n;

import java.util.Locale;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.locale.Language;
import net.neoforged.fml.ModLoadingIssue;

/** Ponte: as traducoes do FML, lidas da lingua do jogo (o Fabric carrega os ficheiros dos mods). */
public final class FMLTranslations {
   /** "%s", "%1$s", "{0}" e "{1,lower}". */
   private static final Pattern ARGUMENT = Pattern.compile("%(?:(\\d+)\\$)?s|\\{(\\d+)(?:,(\\w+)[^}]*)?}");

   private FMLTranslations() {}

   public static String getPattern(String key, Supplier<String> fallback) {
      return Language.getInstance().has(key) ? Language.getInstance().getOrDefault(key) : fallback.get();
   }

   public static String parseMessage(String key, Object... args) {
      return parseMessageWithFallback(key, () -> key, args);
   }

   public static String parseMessageWithFallback(String key, Supplier<String> fallback, Object... args) {
      return parseFormat(getPattern(key, fallback), args);
   }

   public static String parseEnglishMessage(String key, Object... args) {
      return parseMessage(key, args);
   }

   public static String parseFormat(String pattern, Object... args) {
      int[] next = {0};
      return ARGUMENT.matcher(pattern).replaceAll(m -> {
         int index = m.group(1) != null ? Integer.parseInt(m.group(1)) - 1 : m.group(2) != null ? Integer.parseInt(m.group(2)) : next[0]++;
         String text = index >= 0 && index < args.length ? String.valueOf(args[index]) : m.group();
         return Matcher.quoteReplacement("lower".equals(m.group(3)) ? text.toLowerCase(Locale.ROOT) : text);
      });
   }

   public static String translateIssue(ModLoadingIssue issue) {
      return parseMessage(issue.translationKey(), issue.translationArgs().toArray());
   }

   public static String translateIssueEnglish(ModLoadingIssue issue) {
      return translateIssue(issue);
   }

   public static String stripControlCodes(String text) {
      return text == null ? null : text.replaceAll("\u00a7[0-9a-fklmnor]", "");
   }
}
