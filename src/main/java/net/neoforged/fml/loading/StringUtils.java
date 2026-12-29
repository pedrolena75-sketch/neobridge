/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml.loading;

import java.util.Locale;

/** Ponte: o StringUtils do FML. Locale.ROOT de proposito, para a ordenacao nao mudar com a lingua do sistema. */
public final class StringUtils {
   private StringUtils() {}

   public static String toLowerCase(String value) {
      return value == null ? null : value.toLowerCase(Locale.ROOT);
   }

   public static String toUpperCase(String value) {
      return value == null ? null : value.toUpperCase(Locale.ROOT);
   }
}
