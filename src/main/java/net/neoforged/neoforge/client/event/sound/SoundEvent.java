package net.neoforged.neoforge.client.event.sound;

import net.minecraft.client.sounds.SoundEngine;
import net.neoforged.bus.api.Event;

public abstract class SoundEvent extends Event {
   private final SoundEngine engine;

   protected SoundEvent(SoundEngine engine) {
      this.engine = engine;
   }

   public SoundEngine getEngine() {
      return this.engine;
   }
}
