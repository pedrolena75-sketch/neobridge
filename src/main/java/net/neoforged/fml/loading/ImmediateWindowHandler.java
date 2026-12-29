/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml.loading;

/** Ponte: a janela que o FML abre antes do jogo. No NeoBridge quem abre a janela e o Fabric. */
public final class ImmediateWindowHandler {
   private ImmediateWindowHandler() {}

   public static void updateProgress(String message) {}

   public static void acceptGameLayer(Object layer) {}
}
