package net.neoforged.neoforge.client.event;

import java.util.function.Function;
import net.fabricmc.fabric.api.client.rendering.v1.TooltipComponentCallback;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

/** Traduzido para o TooltipComponentCallback do Fabric. */
public class RegisterClientTooltipComponentFactoriesEvent extends Event implements IModBusEvent {
   @SuppressWarnings("unchecked")
   public <T extends TooltipComponent> void register(Class<T> type, Function<? super T, ? extends ClientTooltipComponent> factory) {
      TooltipComponentCallback.EVENT.register(data -> type.isInstance(data) ? ((Function<T, ClientTooltipComponent>)factory).apply((T)data) : null);
   }
}
