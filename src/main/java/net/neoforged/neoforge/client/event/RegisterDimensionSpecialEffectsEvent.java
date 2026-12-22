package net.neoforged.neoforge.client.event;

import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

public class RegisterDimensionSpecialEffectsEvent extends Event implements IModBusEvent {
   public void register(ResourceLocation dimensionType, DimensionSpecialEffects effects) {
      DimensionSpecialEffects.EFFECTS.put(dimensionType, effects);
   }
}
