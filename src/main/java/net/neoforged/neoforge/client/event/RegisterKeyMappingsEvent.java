package net.neoforged.neoforge.client.event;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

public class RegisterKeyMappingsEvent extends Event implements IModBusEvent {
   private final Options options;

   public RegisterKeyMappingsEvent(Options options) {
      this.options = options;
   }

   public void register(KeyMapping key) {
      KeyBindingHelper.registerKeyBinding(key);
   }
}
