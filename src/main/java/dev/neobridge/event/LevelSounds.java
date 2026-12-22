package dev.neobridge.event;

import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.PlayLevelSoundEvent;
import org.jetbrains.annotations.Nullable;

/**
 * O PlayLevelSoundEvent nos playSeededSound do ServerLevel e do ClientLevel, como o NeoForge. So se cria o evento quando
 * algum mod o ouve: os sons tocam muitas vezes por segundo.
 */
public final class LevelSounds {
   private LevelSounds() {
   }

   /** @return null se nenhum mod ouve o evento (o som segue igual) */
   @Nullable
   public static PlayLevelSoundEvent atPosition(
      Level level, double x, double y, double z, Holder<SoundEvent> sound, SoundSource source, float volume, float pitch
   ) {
      if (!((BridgeEventBus)NeoForge.EVENT_BUS).hasListeners(PlayLevelSoundEvent.AtPosition.class)) {
         return null;
      }

      return EventHooks.onPlaySoundAtPosition(level, x, y, z, sound, source, volume, pitch);
   }

   /** @return null se nenhum mod ouve o evento (o som segue igual) */
   @Nullable
   public static PlayLevelSoundEvent atEntity(Entity entity, Holder<SoundEvent> sound, SoundSource source, float volume, float pitch) {
      if (!((BridgeEventBus)NeoForge.EVENT_BUS).hasListeners(PlayLevelSoundEvent.AtEntity.class)) {
         return null;
      }

      return EventHooks.onPlaySoundAtEntity(entity, sound, source, volume, pitch);
   }

   /** Como o NeoForge: cancelado ou sem som, o som nao toca. */
   public static boolean blocked(PlayLevelSoundEvent event) {
      return event.isCanceled() || event.getSound() == null;
   }
}
