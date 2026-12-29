/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml.i18n;

import java.util.IllegalFormatException;
import net.neoforged.fml.ModLoadingIssue;

/**
 * Ponte: as traducoes do FML. No NeoBridge as linguas passam pelo Fabric, por isso aqui nao ha tabela carregada:
 * devolve-se a chave com os argumentos aplicados, que e legivel e nunca mente sobre ter traduzido.
 */
public final class FMLTranslations {
   private FMLTranslations() {}

   public static String getPattern(String key) {
      return key;
   }

   public static String parseMessage(String key, Object... args) {
      return format(getPattern(key), args);
   }

   public static String translateIssue(ModLoadingIssue issue) {
      return format(issue.translationKey(), issue.translationArgs().toArray());
   }

   public static String translateIssueEnglish(ModLoadingIssue issue) {
      return translateIssue(issue);
   }

   public static String stripControlCodes(String text) {
      return text == null ? null : text.replaceAll("\u00a7[0-9a-fklmnor]", "");
   }

   private static String format(String pattern, Object... args) {
      if (args == null || args.length == 0) {
         return pattern;
      }
      try {
         return String.format(pattern.replace("%s", "%s"), args);
      } catch (IllegalFormatException e) {
         // a chave nao e um padrao de formatacao: mostra-a com os argumentos atras, em vez de rebentar
         StringBuilder sb = new StringBuilder(pattern);
         for (Object a : args) {
            sb.append(' ').append(a);
         }
         return sb.toString();
      }
   }
}
