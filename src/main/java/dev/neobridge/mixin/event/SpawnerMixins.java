package dev.neobridge.mixin.event;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.mojang.datafixers.util.Either;
import dev.neobridge.ext.SpawnerOwner;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.vehicle.MinecartSpawner;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.entity.TrialSpawnerBlockEntity;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawner;
import net.neoforged.neoforge.common.extensions.IOwnedSpawner;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** O FinalizeSpawnEvent dos geradores: diz de que gerador vem e sai tambem quando o bicho ja traz dados proprios. */
public final class SpawnerMixins {
   private static final String FINALIZE =
      "Lnet/minecraft/world/entity/Mob;finalizeSpawn(Lnet/minecraft/world/level/ServerLevelAccessor;Lnet/minecraft/world/DifficultyInstance;Lnet/minecraft/world/entity/EntitySpawnReason;Lnet/minecraft/world/entity/SpawnGroupData;)Lnet/minecraft/world/entity/SpawnGroupData;";
   private static final String EQUIPMENT = "Lnet/minecraft/world/level/SpawnData;getEquipment()Ljava/util/Optional;";

   private SpawnerMixins() {
   }

   @Mixin(BaseSpawner.class)
   public abstract static class Base implements IOwnedSpawner, SpawnerOwner.Owned {
      @Unique
      private Either<BlockEntity, Entity> neobridge$owner;

      @Override
      public void neobridge$owner(Either<BlockEntity, Entity> owner) {
         this.neobridge$owner = owner;
      }

      @Override
      public Either<BlockEntity, Entity> getOwner() {
         return this.neobridge$owner;
      }

      @WrapOperation(method = "serverTick", at = @At(value = "INVOKE", target = FINALIZE))
      private SpawnGroupData neobridge$finalize(
         Mob mob, ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, SpawnGroupData data,
         Operation<SpawnGroupData> original, @Share("announced") LocalBooleanRef announced
      ) {
         announced.set(true);
         return SpawnerOwner.with(this.getOwner(), () -> original.call(mob, level, difficulty, reason, data));
      }

      @Inject(method = "serverTick", at = @At(value = "INVOKE", target = EQUIPMENT))
      private void neobridge$announce(ServerLevel level, net.minecraft.core.BlockPos pos, CallbackInfo ci, @Local Mob mob, @Share("announced") LocalBooleanRef announced) {
         if (!announced.get()) {
            SpawnerOwner.announce(mob, level, EntitySpawnReason.SPAWNER, this.getOwner());
         }

         announced.set(false); // o mesmo tick cria varios
      }
   }

   @Mixin(SpawnerBlockEntity.class)
   public abstract static class Block {
      @Shadow
      @Final
      private BaseSpawner spawner;

      @Inject(method = "<init>", at = @At("TAIL"))
      private void neobridge$own(CallbackInfo ci) {
         ((SpawnerOwner.Owned)this.spawner).neobridge$owner(Either.left((BlockEntity)(Object)this));
      }
   }

   @Mixin(MinecartSpawner.class)
   public abstract static class Cart {
      @Shadow
      @Final
      private BaseSpawner spawner;

      @Inject(method = "<init>", at = @At("TAIL"))
      private void neobridge$own(CallbackInfo ci) {
         ((SpawnerOwner.Owned)this.spawner).neobridge$owner(Either.right((Entity)(Object)this));
      }
   }

   @Mixin(TrialSpawner.class)
   public abstract static class Trial implements IOwnedSpawner {
      @Shadow
      @Final
      private TrialSpawner.StateAccessor stateAccessor;

      @Override
      public Either<BlockEntity, Entity> getOwner() {
         return this.stateAccessor instanceof TrialSpawnerBlockEntity block ? Either.left(block) : null;
      }

      @WrapOperation(method = "spawnMob", at = @At(value = "INVOKE", target = FINALIZE))
      private SpawnGroupData neobridge$finalize(
         Mob mob, ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, SpawnGroupData data,
         Operation<SpawnGroupData> original, @Share("announced") LocalBooleanRef announced
      ) {
         announced.set(true);
         return SpawnerOwner.with(this.getOwner(), () -> original.call(mob, level, difficulty, reason, data));
      }

      @Inject(method = "spawnMob", at = @At(value = "INVOKE", target = EQUIPMENT))
      private void neobridge$announce(
         ServerLevel level, net.minecraft.core.BlockPos pos, CallbackInfoReturnable<?> cir, @Local Mob mob, @Share("announced") LocalBooleanRef announced
      ) {
         if (!announced.get()) {
            SpawnerOwner.announce(mob, level, EntitySpawnReason.TRIAL_SPAWNER, this.getOwner());
         }
      }
   }
}
