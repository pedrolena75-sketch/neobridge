/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.bus.api;

public interface ICancellableEvent {
   default void setCanceled(boolean canceled) {
      ((Event)this).isCanceled = canceled;
   }

   default boolean isCanceled() {
      return ((Event)this).isCanceled;
   }
}
