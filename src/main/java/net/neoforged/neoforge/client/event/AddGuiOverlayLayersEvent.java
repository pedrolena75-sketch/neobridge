/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.event;

import net.neoforged.neoforge.client.gui.overlay.ForgeLayeredDraw;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus.Internal;

public final class AddGuiOverlayLayersEvent extends Event implements IModBusEvent {
   @NotNull
   private final ForgeLayeredDraw layeredDraw;

   @Internal
   public AddGuiOverlayLayersEvent(ForgeLayeredDraw layeredDraw) {
      this.layeredDraw = layeredDraw;
   }

   @NotNull
   public ForgeLayeredDraw getLayeredDraw() {
      return this.layeredDraw;
   }
}
