/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml.event.config;

import net.neoforged.bus.api.Event;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.IModBusEvent;

public abstract class ModConfigEvent extends Event implements IModBusEvent, net.neoforged.fml.config.IConfigEvent {
   private final ModConfig config;

   protected ModConfigEvent(ModConfig config) {
      this.config = config;
   }

   public ModConfig getConfig() {
      return this.config;
   }

   public static class Loading extends ModConfigEvent {
      public Loading(ModConfig config) {
         super(config);
      }
   }

   public static class Reloading extends ModConfigEvent {
      public Reloading(ModConfig config) {
         super(config);
      }
   }

   public static class Unloading extends ModConfigEvent {
      public Unloading(ModConfig config) {
         super(config);
      }
   }
}
