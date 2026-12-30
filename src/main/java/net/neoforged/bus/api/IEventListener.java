/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.bus.api;

public interface IEventListener {
   void invoke(Event var1);

   default String listenerName() {
      return this.getClass().getName();
   }
}
