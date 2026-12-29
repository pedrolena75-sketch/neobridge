package dev.neobridge.ext;

import java.util.concurrent.CompletableFuture;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;

/** O metodo que o NeoForge junta ao SoundInstance: um som do mod pode trazer o seu proprio audio. */
public interface SoundStreams {
   ClassValue<Boolean> OVERRIDES = new ClassValue<>() {
      @Override
      protected Boolean computeValue(Class<?> type) {
         try {
            return type.getMethod("getStream", SoundBufferLibrary.class, Sound.class, boolean.class).getDeclaringClass() != SoundStreams.class;
         } catch (NoSuchMethodException e) {
            return false;
         }
      }
   };

   /** Se a classe deste som tem mesmo um getStream dela (senao vale o do jogo e o da Fabric API). */
   static boolean overrides(Object sound) {
      return OVERRIDES.get(sound.getClass());
   }

   default CompletableFuture<AudioStream> getStream(SoundBufferLibrary buffers, Sound sound, boolean looping) {
      return buffers.getStream(sound.getPath(), looping);
   }
}
