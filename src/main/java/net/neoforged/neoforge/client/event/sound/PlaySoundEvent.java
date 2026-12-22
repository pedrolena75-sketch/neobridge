package net.neoforged.neoforge.client.event.sound;

import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;

public class PlaySoundEvent extends SoundEvent {
   private final String name;
   private final SoundInstance original;
   private SoundInstance sound;

   public PlaySoundEvent(SoundEngine manager, SoundInstance sound) {
      super(manager);
      this.original = sound;
      this.name = sound.getLocation().getPath();
      this.sound = sound;
   }

   public String getName() {
      return this.name;
   }

   public SoundInstance getOriginalSound() {
      return this.original;
   }

   public SoundInstance getSound() {
      return this.sound;
   }

   public void setSound(SoundInstance newSound) {
      this.sound = newSound;
   }
}
