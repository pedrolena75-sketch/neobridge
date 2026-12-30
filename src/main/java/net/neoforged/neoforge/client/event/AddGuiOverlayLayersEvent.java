package net.neoforged.neoforge.client.event;

import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;
import net.neoforged.neoforge.client.gui.overlay.ForgeLayeredDraw;

/** O RegisterGuiLayersEvent do Forge 1.21.1. */
public final class AddGuiOverlayLayersEvent extends Event implements IModBusEvent {
   private final ForgeLayeredDraw layeredDraw;

   public AddGuiOverlayLayersEvent(ForgeLayeredDraw layeredDraw) {
      this.layeredDraw = layeredDraw;
   }

   public ForgeLayeredDraw getLayeredDraw() {
      return this.layeredDraw;
   }
}
