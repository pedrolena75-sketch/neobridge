/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.network.simple.handler;

import net.neoforged.neoforge.event.network.CustomPayloadEvent;

public interface SimplePacket<C> {
   boolean handle(C listener, CustomPayloadEvent.Context context);
}
