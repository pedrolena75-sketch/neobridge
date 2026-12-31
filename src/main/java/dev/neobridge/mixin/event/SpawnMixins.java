package dev.neobridge.mixin.event;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import dev.neobridge.event.BridgeEventBus;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.village.VillageSiege;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.PhantomSpawner;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.MobDespawnEvent;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;
import net.neoforged.neoforge.event.entity.player.PlayerSpawnPhantomsEvent;
import net.neoforged.neoforge.event.village.VillageSiegeEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Quem pode nascer, onde, e quem desaparece (Torchmaster e companhia). */
public final class SpawnMixins {
   private SpawnMixins() {
   }

   @Mixin(NaturalSpawner.class)
   public abstract static class Natural {
      @WrapOperation(
         method = {"isValidPositionForMob", "spawnMobsForChunkGeneration"},
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Mob;checkSpawnRules(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/world/entity/MobSpawnType;)Z"
         )
      )
      private static boolean neobridge$rules(
         Mob mob, LevelAccessor level, MobSpawnType type, Operation<Boolean> original, @Share("aceite") LocalBooleanRef accepted
      ) {
         accepted.set(false);
         BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
         if (bus.hasListeners(MobSpawnEvent.PositionCheck.class)) {
            MobSpawnEvent.PositionCheck.Result result = bus.post(new MobSpawnEvent.PositionCheck(mob, (ServerLevelAccessor)level, type, null)).getResult();
            if (result != MobSpawnEvent.PositionCheck.Result.DEFAULT) {
               accepted.set(result == MobSpawnEvent.PositionCheck.Result.SUCCEED);
               return accepted.get();
            }
         }

         return original.call(mob, level, type);
      }

      @WrapOperation(
         method = {"isValidPositionForMob", "spawnMobsForChunkGeneration"},
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;checkSpawnObstruction(Lnet/minecraft/world/level/LevelReader;)Z")
      )
      private static boolean neobridge$obstruction(
         Mob mob, LevelReader level, Operation<Boolean> original, @Share("aceite") LocalBooleanRef accepted
      ) {
         return accepted.get() || original.call(mob, level);
      }
   }

   /** Num spawner com regras proprias o vanilla nem chama checkSpawnRules: ai o evento sai no checkSpawnObstruction. */
   @Mixin(BaseSpawner.class)
   public abstract static class Spawner {
      @Unique
      private MobSpawnEvent.PositionCheck.Result neobridge$ask(Mob mob, ServerLevelAccessor level) {
         BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
         return bus.hasListeners(MobSpawnEvent.PositionCheck.class)
            ? bus.post(new MobSpawnEvent.PositionCheck(mob, level, MobSpawnType.SPAWNER, (BaseSpawner)(Object)this)).getResult()
            : MobSpawnEvent.PositionCheck.Result.DEFAULT;
      }

      @WrapOperation(
         method = "serverTick",
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Mob;checkSpawnRules(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/world/entity/MobSpawnType;)Z"
         )
      )
      private boolean neobridge$rules(
         Mob mob,
         LevelAccessor level,
         MobSpawnType type,
         Operation<Boolean> original,
         @Share("perguntado") LocalRef<MobSpawnEvent.PositionCheck.Result> asked
      ) {
         asked.set(this.neobridge$ask(mob, (ServerLevelAccessor)level));
         // sem switch: num enum ele cria a classe SpawnMixins$1, que o Mixin proibe carregar e parava o mundo
         return asked.get() == MobSpawnEvent.PositionCheck.Result.SUCCEED
            || asked.get() != MobSpawnEvent.PositionCheck.Result.FAIL && original.call(mob, level, type);
      }

      @WrapOperation(
         method = "serverTick",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;checkSpawnObstruction(Lnet/minecraft/world/level/LevelReader;)Z")
      )
      private boolean neobridge$obstruction(
         Mob mob, LevelReader level, Operation<Boolean> original, @Share("perguntado") LocalRef<MobSpawnEvent.PositionCheck.Result> asked
      ) {
         MobSpawnEvent.PositionCheck.Result result = asked.get() != null ? asked.get() : this.neobridge$ask(mob, (ServerLevelAccessor)level);
         asked.set(null);
         // sem switch: num enum ele cria a classe SpawnMixins$1, que o Mixin proibe carregar e parava o mundo
         return result == MobSpawnEvent.PositionCheck.Result.SUCCEED
            || result != MobSpawnEvent.PositionCheck.Result.FAIL && original.call(mob, level);
      }
   }

   @Mixin(PhantomSpawner.class)
   public abstract static class Phantoms {
      @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;isSpectator()Z"))
      private boolean neobridge$ask(
         ServerPlayer player,
         Operation<Boolean> original,
         @Local(argsOnly = true) ServerLevel level,
         @Share("evento") LocalRef<PlayerSpawnPhantomsEvent> event
      ) {
         event.set(null);
         BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
         if (original.call(player)) {
            return true;
         }

         if (!bus.hasListeners(PlayerSpawnPhantomsEvent.class)) {
            return false;
         }

         int difficulty = level.getCurrentDifficultyAt(player.blockPosition()).getDifficulty().getId();
         event.set(bus.post(new PlayerSpawnPhantomsEvent(player, 1 + level.random.nextInt(difficulty + 1))));
         return event.get().getResult() == PlayerSpawnPhantomsEvent.Result.DENY;
      }

      /** ALLOW salta a exigencia de ceu aberto: e o que o vanilla faz numa dimensao sem luz do ceu. */
      @WrapOperation(
         method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/dimension/DimensionType;hasSkyLight()Z", ordinal = 1)
      )
      private boolean neobridge$sky(DimensionType type, Operation<Boolean> original, @Share("evento") LocalRef<PlayerSpawnPhantomsEvent> event) {
         return original.call(type) && (event.get() == null || event.get().getResult() != PlayerSpawnPhantomsEvent.Result.ALLOW);
      }

      @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I", ordinal = 5))
      private int neobridge$count(
         RandomSource random, int bound, Operation<Integer> original, @Share("evento") LocalRef<PlayerSpawnPhantomsEvent> event
      ) {
         return event.get() == null ? original.call(random, bound) : event.get().getPhantomsToSpawn() - 1;
      }
   }

   @Mixin(VillageSiege.class)
   public abstract static class Siege {
      /** Cancelar acaba com o cerco desta noite: sem ponto de partida o vanilla da-o por terminado. */
      @WrapOperation(
         method = "tryToSetupSiege",
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/ai/village/VillageSiege;findRandomSpawnPos(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/Vec3;"
         )
      )
      private Vec3 neobridge$siege(
         VillageSiege self,
         ServerLevel level,
         BlockPos pos,
         Operation<Vec3> original,
         @Local Player player,
         @Share("cancelado") LocalBooleanRef canceled
      ) {
         Vec3 found = canceled.get() ? null : original.call(self, level, pos);
         BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
         if (found != null && bus.hasListeners(VillageSiegeEvent.class)) {
            canceled.set(bus.post(new VillageSiegeEvent(self, level, player, found)).isCanceled());
         }

         return canceled.get() ? null : found;
      }
   }

   @Mixin({Mob.class, WitherBoss.class})
   public abstract static class Despawn {
      @Inject(method = "checkDespawn", at = @At("HEAD"), cancellable = true)
      private void neobridge$despawn(CallbackInfo ci) {
         BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
         Mob self = (Mob)(Object)this;
         if (bus.hasListeners(MobDespawnEvent.class) && self.level() instanceof ServerLevel level) {
            MobDespawnEvent.Result result = bus.post(new MobDespawnEvent(self, level)).getResult();
            if (result == MobDespawnEvent.Result.ALLOW) {
               self.discard();
               ci.cancel();
            } else if (result == MobDespawnEvent.Result.DENY) {
               self.setNoActionTime(0);
               ci.cancel();
            }
         }
      }
   }
}
