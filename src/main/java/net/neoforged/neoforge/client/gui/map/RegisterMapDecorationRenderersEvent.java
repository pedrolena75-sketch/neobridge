package net.neoforged.neoforge.client.gui.map;

import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

public class RegisterMapDecorationRenderersEvent extends Event implements IModBusEvent {
   public void register(MapDecorationType type, IMapDecorationRenderer renderer) {
      MapDecorationRendererManager.RENDERERS.putIfAbsent(type, renderer);
   }
}
