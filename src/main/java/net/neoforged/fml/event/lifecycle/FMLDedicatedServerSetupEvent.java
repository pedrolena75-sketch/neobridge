/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml.event.lifecycle;

import net.neoforged.fml.ModContainer;

public class FMLDedicatedServerSetupEvent extends ParallelDispatchEvent {
   public FMLDedicatedServerSetupEvent(ModContainer container) {
      super(container);
   }
}
