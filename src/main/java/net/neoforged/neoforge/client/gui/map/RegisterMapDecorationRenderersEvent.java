package net.neoforged.neoforge.client.gui.map;

import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

// Aceito e ignorado: o mapa vanilla do Fabric continua desenhando as decoracoes padrao.
public class RegisterMapDecorationRenderersEvent extends Event implements IModBusEvent {
   public void register(MapDecorationType type, IMapDecorationRenderer renderer) {
   }
}
