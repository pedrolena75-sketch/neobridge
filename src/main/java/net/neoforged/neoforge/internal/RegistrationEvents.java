/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.internal;

public class RegistrationEvents {
   private static boolean canModifyComponents;
   public RegistrationEvents() {
   }
   static void init() {
   }
   public static void modifyComponents() {
   }
   public static boolean canModifyComponents() {
      return false;
   }
}
