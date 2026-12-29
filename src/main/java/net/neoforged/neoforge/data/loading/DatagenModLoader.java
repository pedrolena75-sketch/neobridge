/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.data.loading;

// A geracao de dados nunca corre dentro do jogo com o NeoBridge.
public final class DatagenModLoader {
   private DatagenModLoader() {
   }

   public static boolean isRunningDataGen() {
      return false;
   }
}
