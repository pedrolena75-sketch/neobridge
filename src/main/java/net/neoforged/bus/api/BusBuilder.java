/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.bus.api;

/** Um bus so do mod (HammerLib). */
public interface BusBuilder {
   static BusBuilder builder() {
      return new dev.neobridge.event.BridgeBusBuilder();
   }

   BusBuilder setExceptionHandler(IEventExceptionHandler handler);

   BusBuilder startShutdown();

   BusBuilder checkTypesOnDispatch();

   default BusBuilder markerType(Class<?> markerInterface) {
      if (!markerInterface.isInterface()) {
         throw new IllegalArgumentException("Cannot specify a class marker type");
      }

      return this.classChecker(eventType -> {
         if (!markerInterface.isAssignableFrom(eventType)) {
            throw new IllegalArgumentException("This bus only accepts subclasses of " + markerInterface + ", which " + eventType + " is not.");
         }
      });
   }

   BusBuilder classChecker(IEventClassChecker checker);

   BusBuilder allowPerPhasePost();

   IEventBus build();
}
