package net.neoforged.neoforge.common;

import dev.neobridge.event.BridgeEventBus;
import net.neoforged.bus.api.IEventBus;

public final class NeoForge {
   public static final IEventBus EVENT_BUS = new BridgeEventBus("NeoForge.EVENT_BUS");

   private NeoForge() {
   }
}
