package dev.neobridge.mixin.event;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.neobridge.event.BridgeEventBus;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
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
   @WrapMethod(method = "finalizeSpawn")
   private SpawnGroupData neobridge$finalizeSpawn(
      ServerLevelAccessor level,
      DifficultyInstance difficulty,
      MobSpawnType spawnType,
      SpawnGroupData spawnData,
      Operation<SpawnGroupData> original
   ) {
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      boolean forge = bus.hasListeners(net.neoforged.neoforge.event.entity.living.MobSpawnEvent.FinalizeSpawn.class);
      if (!forge && !bus.hasListeners(FinalizeSpawnEvent.class)) {
         return original.call(level, difficulty, spawnType, spawnData);
      }

      Mob mob = (Mob)(Object)this;
      FinalizeSpawnEvent event = bus.post(
         new FinalizeSpawnEvent(mob, level, mob.getX(), mob.getY(), mob.getZ(), difficulty, spawnType, spawnData, null)
      );
      if (forge && bus.post(new net.neoforged.neoforge.event.entity.living.MobSpawnEvent.FinalizeSpawn(event)).isCanceled()) {
         event.setCanceled(true);
      }

      if (event.isSpawnCancelled()) {
         mob.discard();
         return event.getSpawnData();
      }

      return event.isCanceled() ? event.getSpawnData() : original.call(level, event.getDifficulty(), spawnType, event.getSpawnData());
   }
}
