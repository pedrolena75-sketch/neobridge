package net.neoforged.neoforge.client.event;

import net.minecraft.client.renderer.texture.TextureAtlas;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

public class TextureAtlasStitchedEvent extends Event implements IModBusEvent {
   private final TextureAtlas atlas;

   public TextureAtlasStitchedEvent(TextureAtlas atlas) {
      this.atlas = atlas;
   }

   public TextureAtlas getAtlas() {
      return this.atlas;
   }
}
