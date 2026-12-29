package dev.neobridge.mixin.event;

import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Unique;
import net.minecraft.nbt.CompoundTag;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.neobridge.event.BridgeEventBus;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import org.spongepowered.asm.mixin.Mixin;

/**
 * O FinalizeSpawnEvent existia mas nunca disparava: e por aqui que os mods mudam o que um bicho traz vestido, a
 * dificuldade com que nasce, ou recusam o nascimento. Fica no Mob, por onde passam todas as subclasses que chamam
 * super.finalizeSpawn (que sao quase todas); uma que nao chame o super continua sem anunciar nada.
 *
 * Atalho: o "spawn cancelado" e feito deitando fora o proprio bicho, porque quem o esta a criar nao passa por aqui;
 * o resultado para o jogador e o mesmo, mas quem criou o bicho nao fica a saber que ele desapareceu.
 */
@Mixin(Mob.class)
public abstract class FinalizeSpawnMixin {
   @Unique
   private EntitySpawnReason neobridge$spawnType;

   /** Null se nao se souber. */
   public final EntitySpawnReason getSpawnType() {
      return this.neobridge$spawnType;
   }

   @Inject(method = "finalizeSpawn", at = @At("RETURN"))
   private void neobridge$spawnType(
      ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, SpawnGroupData data, CallbackInfoReturnable<SpawnGroupData> cir
   ) {
      this.neobridge$spawnType = reason;
   }

   @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
   private void neobridge$saveSpawnType(CompoundTag tag, CallbackInfo ci) {
      if (this.neobridge$spawnType != null) {
         tag.putString("neoforge:spawn_type", this.neobridge$spawnType.name());
      }
   }

   @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
   private void neobridge$loadSpawnType(CompoundTag tag, CallbackInfo ci) {
      for (EntitySpawnReason reason : EntitySpawnReason.values()) {
         if (reason.name().equals(tag.getString("neoforge:spawn_type"))) {
            this.neobridge$spawnType = reason;
         }
      }
   }

   @WrapMethod(method = "finalizeSpawn")
   private SpawnGroupData neobridge$finalizeSpawn(
      ServerLevelAccessor level,
      DifficultyInstance difficulty,
      EntitySpawnReason spawnType,
      SpawnGroupData spawnData,
      Operation<SpawnGroupData> original
   ) {
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (!bus.hasListeners(FinalizeSpawnEvent.class)) {
         return original.call(level, difficulty, spawnType, spawnData);
      }

      Mob mob = (Mob)(Object)this;
      FinalizeSpawnEvent event = bus.post(
         new FinalizeSpawnEvent(mob, level, mob.getX(), mob.getY(), mob.getZ(), difficulty, spawnType, spawnData, dev.neobridge.ext.SpawnerOwner.current())
      );
      if (event.isSpawnCancelled()) {
         mob.discard();
         return event.getSpawnData();
      }

      return event.isCanceled() ? event.getSpawnData() : original.call(level, event.getDifficulty(), event.getSpawnType(), event.getSpawnData());
   }
}
