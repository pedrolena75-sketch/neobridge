package net.neoforged.neoforge.network.simple.handler;

import net.neoforged.neoforge.event.network.CustomPayloadEvent;

public interface SimplePacket<C> {
   boolean handle(C listener, CustomPayloadEvent.Context context);
}
