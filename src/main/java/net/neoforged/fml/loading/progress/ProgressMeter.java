/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml.loading.progress;

/** Ponte: a barra de progresso do arranque do FML. No NeoBridge o arranque e do Fabric; isto nao desenha nada. */
public class ProgressMeter {
   private final String name;

   public ProgressMeter(String name) {
      this.name = name;
   }

   public String name() {
      return this.name;
   }

   public void setAbsolute(int value) {}

   public void setAbsolute(String label) {}

   public void label(String label) {}

   public void complete() {}
}
