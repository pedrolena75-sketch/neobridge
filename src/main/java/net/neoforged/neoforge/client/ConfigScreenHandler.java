/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client;

import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.fml.IExtensionPoint;
import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.language.IModInfo;

/** O ecra de opcoes de um mod Forge. O Mod Menu abre-o como abre os do NeoForge (ver ModMenuBridge). */
public class ConfigScreenHandler {
   public static Optional<BiFunction<Minecraft, Screen, Screen>> getScreenFactoryFor(IModInfo selectedMod) {
      return ModList.get()
         .getModContainerById(selectedMod.getModId())
         .flatMap(container -> container.getCustomExtension(ConfigScreenFactory.class))
         .map(ConfigScreenFactory::screenFunction);
   }

   public record ConfigScreenFactory(BiFunction<Minecraft, Screen, Screen> screenFunction) implements IExtensionPoint {
      public ConfigScreenFactory(Function<Screen, Screen> screenFunction) {
         this((minecraft, parent) -> screenFunction.apply(parent));
      }
   }
}
