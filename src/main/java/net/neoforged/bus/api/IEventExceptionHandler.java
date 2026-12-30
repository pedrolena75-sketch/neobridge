/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.bus.api;

@FunctionalInterface
public interface IEventExceptionHandler {
   void handleException(IEventBus bus, Event event, EventListener[] listeners, int index, Throwable throwable);
}
