package net.neoforged.neoforge.client.event;

import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;
import net.neoforged.neoforge.client.IItemDecorator;
import net.neoforged.neoforge.client.ItemDecoratorHandler;

public class RegisterItemDecorationsEvent extends Event implements IModBusEvent {
   public void register(ItemLike itemLike, IItemDecorator decorator) {
      ItemDecoratorHandler.neobridge$register(itemLike.asItem(), decorator);
   }
}
