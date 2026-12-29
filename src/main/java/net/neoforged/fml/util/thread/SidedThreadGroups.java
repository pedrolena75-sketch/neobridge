/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.fml.util.thread;

import net.neoforged.fml.LogicalSide;

// As threads do jogo no Fabric nao pertencem a estes grupos; use EffectiveSide.get() para saber o lado.
public final class SidedThreadGroups {
   public static final SidedThreadGroup CLIENT = new SidedThreadGroup(LogicalSide.CLIENT);
   public static final SidedThreadGroup SERVER = new SidedThreadGroup(LogicalSide.SERVER);

   private SidedThreadGroups() {
   }
}
