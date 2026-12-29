/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml.common.asm.enumextension;

/** Ponte: o que o FML sabe sobre as entradas que os mods acrescentaram a um enum. */
public record ExtensionInfo(boolean extended, int vanillaCount, int totalCount) {
   public static ExtensionInfo nonExtended(Class<?> enumClass) {
      int n = enumClass.getEnumConstants() == null ? 0 : enumClass.getEnumConstants().length;
      return new ExtensionInfo(false, n, n);
   }
}
