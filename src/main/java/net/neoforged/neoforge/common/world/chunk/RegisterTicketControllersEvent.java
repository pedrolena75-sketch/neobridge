package net.neoforged.neoforge.common.world.chunk;

import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

public class RegisterTicketControllersEvent extends Event implements IModBusEvent {
   public void register(TicketController controller) {
   }
}
