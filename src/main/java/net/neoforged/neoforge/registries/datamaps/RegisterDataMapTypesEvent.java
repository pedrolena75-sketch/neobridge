/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.registries.datamaps;

import dev.neobridge.registry.DataMapLoader;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

public class RegisterDataMapTypesEvent extends Event implements IModBusEvent {
   public <T, R> void register(DataMapType<R, T> type) {
      DataMapLoader.register(type);
   }
}
