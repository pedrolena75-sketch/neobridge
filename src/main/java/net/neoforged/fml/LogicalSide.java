/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml;

public enum LogicalSide {
   CLIENT,
   SERVER;

   public boolean isServer() {
      return this == SERVER;
   }

   public boolean isClient() {
      return this == CLIENT;
   }
}
