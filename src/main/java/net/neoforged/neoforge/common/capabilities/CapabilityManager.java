/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.common.capabilities;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Onde os mods Forge vao buscar as suas Capability. Uma por interface. */
public class CapabilityManager {
   public static final CapabilityManager INSTANCE = new CapabilityManager();
   private static final Map<Class<?>, Capability<?>> BY_TYPE = new ConcurrentHashMap<>();

   private CapabilityManager() {
   }

   @SuppressWarnings("unchecked")
   public static <T> Capability<T> get(CapabilityToken<T> token) {
      return (Capability<T>)of(token.type());
   }

   @SuppressWarnings("unchecked")
   public static <T> Capability<T> of(Class<T> type) {
      return (Capability<T>)BY_TYPE.computeIfAbsent(type, Capability::new);
   }

   @SuppressWarnings("unchecked")
   static Capability<?> of(Class<?> type, boolean ignored) {
      return BY_TYPE.computeIfAbsent(type, Capability::new);
   }
}
