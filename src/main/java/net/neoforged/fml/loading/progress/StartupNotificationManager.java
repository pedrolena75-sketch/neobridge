/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml.loading.progress;

/** Ponte: ver ProgressMeter. */
public final class StartupNotificationManager {
   private StartupNotificationManager() {}

   public static ProgressMeter prependProgressBar(String label, int size) {
      return new ProgressMeter(label);
   }

   public static ProgressMeter addProgressBar(String label, int size) {
      return new ProgressMeter(label);
   }
}
