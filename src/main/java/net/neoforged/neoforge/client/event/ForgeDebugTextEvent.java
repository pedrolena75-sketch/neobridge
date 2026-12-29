/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.event;

import com.mojang.blaze3d.platform.Window;
import java.util.List;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;

/** O CustomizeGuiOverlayEvent.DebugText do Forge: um evento por cada lado do F3, em vez de um so com os dois. */
public class ForgeDebugTextEvent extends CustomizeGuiOverlayEvent {
   private final List<String> text;
   private final Side side;

   public ForgeDebugTextEvent(Window window, GuiGraphics guiGraphics, DeltaTracker partialTick, List<String> text, Side side) {
      super(window, guiGraphics, partialTick);
      this.text = text;
      this.side = side;
   }

   public List<String> getText() {
      return this.text;
   }

   public Side getSide() {
      return this.side;
   }

   public enum Side {
      Left,
      Right
   }
}
