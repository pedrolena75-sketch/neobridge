/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.fml;

/** As fases de arranque do Forge. So servem para os mods Forge pedirem a fila de cada uma. */
public enum ModLoadingStage {
   ERROR,
   VALIDATE,
   CONSTRUCT,
   COMMON_SETUP,
   SIDED_SETUP,
   ENQUEUE_IMC,
   PROCESS_IMC,
   COMPLETE,
   DONE;

   private final DeferredWorkQueue queue = new DeferredWorkQueue(this);

   public DeferredWorkQueue getDeferredWorkQueue() {
      return this.queue;
   }

   public ModLoadingStage currentState(Throwable error) {
      return error == null ? this : ERROR;
   }
}
