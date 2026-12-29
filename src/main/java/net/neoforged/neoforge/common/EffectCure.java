/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.common;

import com.mojang.serialization.Codec;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class EffectCure {
   private static final Map<String, EffectCure> CURES = new ConcurrentHashMap<>();
   public static final Codec<EffectCure> CODEC = Codec.STRING.xmap(EffectCure::get, EffectCure::name);
   private final String name;

   private EffectCure(String name) {
      this.name = name;
   }

   public static EffectCure get(String name) {
      return CURES.computeIfAbsent(name, EffectCure::new);
   }

   public String name() {
      return this.name;
   }

   @Override
   public String toString() {
      return "EffectCure[" + this.name + "]";
   }
}
