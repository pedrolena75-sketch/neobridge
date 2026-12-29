/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml.event.lifecycle;

import net.neoforged.fml.ModContainer;

/** Logo a seguir ao construtor de cada mod. */
public class FMLConstructModEvent extends ParallelDispatchEvent {
   public FMLConstructModEvent(ModContainer container) {
      super(container);
   }
}
