/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.fml.config;

import java.util.function.Function;
import net.neoforged.bus.api.Event;
import org.jetbrains.annotations.Nullable;

public interface IConfigEvent {
   IConfigEvent.ConfigConfig CONFIGCONFIG = new ConfigConfig(net.neoforged.fml.event.config.ModConfigEvent.Loading::new, net.neoforged.fml.event.config.ModConfigEvent.Reloading::new, net.neoforged.fml.event.config.ModConfigEvent.Unloading::new);

   static IConfigEvent reloading(ModConfig modConfig) {
      return CONFIGCONFIG.reloading().apply(modConfig);
   }

   static IConfigEvent loading(ModConfig modConfig) {
      return CONFIGCONFIG.loading().apply(modConfig);
   }

   @Nullable
   static IConfigEvent unloading(ModConfig modConfig) {
      return CONFIGCONFIG.unloading() == null ? null : CONFIGCONFIG.unloading().apply(modConfig);
   }

   ModConfig getConfig();

   default <T extends Event & IConfigEvent> T self() {
      return (T)this;
   }

   public static record ConfigConfig(
      Function<ModConfig, IConfigEvent> loading, Function<ModConfig, IConfigEvent> reloading, @Nullable Function<ModConfig, IConfigEvent> unloading
   ) {
   }
}
