/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.bus.api;

import java.lang.reflect.Type;

public class GenericEvent<T> extends Event implements IGenericEvent<T> {
   private Class<T> type;

   public GenericEvent() {
   }

   protected GenericEvent(Class<T> type) {
      this.type = type;
   }

   @Override
   public Type getGenericType() {
      return this.type;
   }
}
