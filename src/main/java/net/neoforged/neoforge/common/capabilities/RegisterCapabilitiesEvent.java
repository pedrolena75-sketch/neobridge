/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.common.capabilities;

import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

/** O evento do Forge. Aqui nao e preciso registar nada, mas os mods chamam-no na mesma. */
public class RegisterCapabilitiesEvent extends Event implements IModBusEvent {
   public void register(Class<?> type) {
      CapabilityManager.of(type, true);
   }
}
