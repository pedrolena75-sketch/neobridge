package net.neoforged.neoforge.client.event.sound;

import com.mojang.blaze3d.audio.Channel;
import net.minecraft.client.resources.sounds.SoundInstance;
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

   /** O ramo dos eventos que falam de um som ja a tocar: tem o canal de audio por tras dele, que e por onde um mod
    * lhe mexe no volume ou no tom depois de comecar. */
   public abstract static class SoundSourceEvent extends SoundEvent {
      private final SoundInstance sound;
      private final Channel channel;
      private final String name;

      protected SoundSourceEvent(SoundEngine engine, SoundInstance sound, Channel channel) {
         super(engine);
         this.sound = sound;
         this.channel = channel;
         this.name = sound.getLocation().getPath();
      }

      public SoundInstance getSound() {
         return this.sound;
      }

      public Channel getChannel() {
         return this.channel;
      }

      public String getName() {
         return this.name;
      }
   }
}
