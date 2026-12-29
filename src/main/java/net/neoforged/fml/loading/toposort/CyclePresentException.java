/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml.loading.toposort;

import java.util.Set;

/** Ponte: o FML lanca isto quando o grafo tem ciclo. Ver TopologicalSort. */
public class CyclePresentException extends RuntimeException {
   private final Set<Set<?>> cycles;

   public CyclePresentException(Set<Set<?>> cycles) {
      super("Ha ciclo(s) no grafo: " + cycles);
      this.cycles = cycles;
   }

   public Set<Set<?>> getCycles() {
      return this.cycles;
   }
}
