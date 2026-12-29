/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.api.distmarker;

public enum Dist {
   CLIENT,
   DEDICATED_SERVER;

   public boolean isClient() {
      return this == CLIENT;
   }

   public boolean isDedicatedServer() {
      return this == DEDICATED_SERVER;
   }
}
