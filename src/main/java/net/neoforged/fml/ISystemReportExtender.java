/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml;

import java.util.function.Supplier;

/** Ponte: o FML junta linhas proprias ao relatorio de sistema dos crash reports. */
public interface ISystemReportExtender extends Supplier<String> {
   String getLabel();

   default boolean isActive() {
      return true;
   }
}
