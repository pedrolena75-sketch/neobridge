package net.neoforged.neoforge.client.event;

import net.minecraft.client.renderer.texture.TextureAtlas;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

/** O TextureAtlasStitchedEvent do Forge. */
public class TextureStitchEvent extends Event implements IModBusEvent {
   private final TextureAtlas atlas;

   public TextureStitchEvent(TextureAtlas atlas) {
      this.atlas = atlas;
   }

   public TextureAtlas getAtlas() {
      return this.atlas;
   }

   public static class Post extends TextureStitchEvent {
      public Post(TextureAtlas atlas) {
         super(atlas);
      }
   }
}
