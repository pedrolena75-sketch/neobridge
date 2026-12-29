/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common;

import dev.neobridge.event.BridgeEventBus;
import net.neoforged.bus.api.IEventBus;

public final class NeoForge {
   public static final IEventBus EVENT_BUS = new BridgeEventBus("NeoForge.EVENT_BUS");

   private NeoForge() {
   }

   // ---- MinecraftForge.registerConfigScreen: o ecra de opcoes do mod que esta a ser construido ----

   public static void registerConfigScreen(java.util.function.Function<net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.screens.Screen> factory) {
      registerConfigScreen((minecraft, parent) -> factory.apply(parent));
   }

   public static void registerConfigScreen(
      java.util.function.BiFunction<net.minecraft.client.Minecraft, net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.screens.Screen> factory
   ) {
      net.neoforged.fml.ModLoadingContext.get()
         .registerExtensionPoint(
            net.neoforged.neoforge.client.ConfigScreenHandler.ConfigScreenFactory.class,
            () -> new net.neoforged.neoforge.client.ConfigScreenHandler.ConfigScreenFactory(factory)
         );
   }
}
