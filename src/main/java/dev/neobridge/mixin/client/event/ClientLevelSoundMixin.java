package dev.neobridge.mixin.client.event;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.neobridge.event.LevelSounds;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.PlayLevelSoundEvent;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

/** PlayLevelSoundEvent nos sons que o cliente toca (os do servidor chegam por aqui tambem, como no NeoForge). */
@Mixin(ClientLevel.class)
public abstract class ClientLevelSoundMixin {
   @WrapMethod(
      method = "playSeededSound(Lnet/minecraft/world/entity/player/Player;DDDLnet/minecraft/core/Holder;Lnet/minecraft/sounds/SoundSource;FFJ)V"
   )
   private void neobridge$soundAtPosition(
      @Nullable Player player,
      double x,
      double y,
      double z,
      Holder<SoundEvent> sound,
      SoundSource source,
      float volume,
      float pitch,
      long seed,
      Operation<Void> original
   ) {
      PlayLevelSoundEvent event = LevelSounds.atPosition((Level)(Object)this, x, y, z, sound, source, volume, pitch);
      if (event == null) {
         original.call(player, x, y, z, sound, source, volume, pitch, seed);
      } else if (!LevelSounds.blocked(event)) {
         original.call(player, x, y, z, event.getSound(), event.getSource(), event.getNewVolume(), event.getNewPitch(), seed);
      }
   }

   @WrapMethod(
      method = "playSeededSound(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/core/Holder;Lnet/minecraft/sounds/SoundSource;FFJ)V"
   )
   private void neobridge$soundAtEntity(
      @Nullable Player player, Entity entity, Holder<SoundEvent> sound, SoundSource source, float volume, float pitch, long seed, Operation<Void> original
   ) {
      PlayLevelSoundEvent event = LevelSounds.atEntity(entity, sound, source, volume, pitch);
      if (event == null) {
         original.call(player, entity, sound, source, volume, pitch, seed);
      } else if (!LevelSounds.blocked(event)) {
         original.call(player, entity, event.getSound(), event.getSource(), event.getNewVolume(), event.getNewPitch(), seed);
      }
   }
}
