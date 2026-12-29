/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.internal;

public abstract class CommonModLoader {
   private static boolean registriesLoaded;
   public CommonModLoader() {
   }
   public static boolean areRegistriesLoaded() {
      return false;
   }
   protected static void begin(java.lang.Runnable p0, boolean p1) {
   }
   protected static void load(java.util.concurrent.Executor p0, java.util.concurrent.Executor p1) {
   }
   protected static void finish(java.util.concurrent.Executor p0, java.util.concurrent.Executor p1) {
   }
}
