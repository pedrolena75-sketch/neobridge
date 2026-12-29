/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.bus.api;

public enum EventPriority {
   HIGHEST,
   HIGH,
   NORMAL,
   LOW,
   LOWEST,
   /** So o Forge a tem: corre depois de todas as outras, para quem so quer ver como o evento ficou. */
   MONITOR;
}
