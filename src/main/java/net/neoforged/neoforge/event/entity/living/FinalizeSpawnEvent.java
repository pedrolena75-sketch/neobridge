/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.event.entity.living;

import com.mojang.datafixers.util.Either;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.MinecartSpawner;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.entity.TrialSpawnerBlockEntity;
import net.neoforged.neoforge.event.EventHooks;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import net.neoforged.bus.api.ICancellableEvent;

public class FinalizeSpawnEvent extends MobSpawnEvent implements ICancellableEvent {
   private final EntitySpawnReason spawnType;
   private final Either<BlockEntity, Entity> spawner;
   private DifficultyInstance difficulty;
   private SpawnGroupData spawnData;
   private boolean cancelled;

   public DifficultyInstance getDifficulty() {
      return this.difficulty;
   }

   public void setDifficulty(DifficultyInstance difficulty) {
      this.difficulty = difficulty;
   }

   public EntitySpawnReason getSpawnType() {
      return this.spawnType;
   }

   public SpawnGroupData getSpawnData() {
      return this.spawnData;
   }

   public void setSpawnData(SpawnGroupData spawnData) {
      this.spawnData = spawnData;
   }

   /** O bloco ou o carrinho do gerador, se veio de um. */
   @Nullable
   public Either<BlockEntity, Entity> getSpawner() {
      return this.spawner;
   }

   public void setSpawnCancelled(boolean cancel) {
      this.cancelled = cancel;
   }

   public boolean isSpawnCancelled() {
      return this.cancelled;
   }

    /**
     * @apiNote Fire via {@link EventHooks#onFinalizeSpawn} / {@link EventHooks#onFinalizeSpawnSpawner}.
     */
    @ApiStatus.Internal
    public FinalizeSpawnEvent(Mob entity, ServerLevelAccessor level, double x, double y, double z, DifficultyInstance difficulty, EntitySpawnReason spawnType, @Nullable SpawnGroupData spawnData, @Nullable Either<BlockEntity, Entity> spawner) {
        super(entity, level, x, y, z);
        this.difficulty = difficulty;
        this.spawnType = spawnType;
        this.spawnData = spawnData;
        this.spawner = spawner;
    }

    // ---- as formas do Forge ----

    public FinalizeSpawnEvent(Mob entity, ServerLevelAccessor level, double x, double y, double z, DifficultyInstance difficulty, EntitySpawnReason spawnType, @Nullable SpawnGroupData spawnData, @Nullable net.minecraft.world.level.BaseSpawner spawner) {
        this(entity, level, x, y, z, difficulty, spawnType, spawnData, spawner == null ? null : ((net.neoforged.neoforge.common.extensions.IOwnedSpawner)spawner).getOwner());
    }

    @Nullable
    public net.minecraft.world.level.BaseSpawner neobridge$getSpawner() {
        return this.spawner == null ? null : this.spawner.map(
            block -> block instanceof net.minecraft.world.level.block.entity.SpawnerBlockEntity spawner ? spawner.getSpawner() : null,
            entity -> entity instanceof net.minecraft.world.entity.vehicle.MinecartSpawner cart ? cart.getSpawner() : null
        );
    }
}
