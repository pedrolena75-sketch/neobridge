/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.event.entity.living;

import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.ServerLevelAccessor;
import net.neoforged.bus.api.ICancellableEvent;

public class FinalizeSpawnEvent extends MobSpawnEvent implements ICancellableEvent {
   private final EntitySpawnReason spawnType;
   private final Object spawner;
   private DifficultyInstance difficulty;
   private SpawnGroupData spawnData;
   private boolean cancelled;

   public FinalizeSpawnEvent(
      Mob entity, ServerLevelAccessor level, double x, double y, double z, DifficultyInstance difficulty, EntitySpawnReason spawnType, SpawnGroupData spawnData, Object spawner
   ) {
      super(entity, level, x, y, z);
      this.difficulty = difficulty;
      this.spawnType = spawnType;
      this.spawnData = spawnData;
      this.spawner = spawner;
   }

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

   public BaseSpawner getSpawner() {
      return this.spawner instanceof BaseSpawner s ? s : null;
   }

   public void setSpawnCancelled(boolean cancel) {
      this.cancelled = cancel;
   }

   public boolean isSpawnCancelled() {
      return this.cancelled;
   }
}
