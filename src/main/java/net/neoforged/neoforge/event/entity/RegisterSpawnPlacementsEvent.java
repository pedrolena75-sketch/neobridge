/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.event.entity;

import java.util.Map;
import org.jetbrains.annotations.ApiStatus;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

public class RegisterSpawnPlacementsEvent extends Event implements IModBusEvent {
   public <T extends Entity> void register(
      EntityType<T> entityType,
      SpawnPlacementType placementType,
      Heightmap.Types heightmap,
      SpawnPlacements.SpawnPredicate<T> predicate,
      RegisterSpawnPlacementsEvent.Operation operation
   ) {
      dev.neobridge.bridge.SpawnPlacementBridge.register(entityType, placementType, heightmap, predicate, operation);
   }

   public <T extends Entity> void register(EntityType<T> entityType, SpawnPlacements.SpawnPredicate<T> predicate, RegisterSpawnPlacementsEvent.Operation operation) {
      dev.neobridge.bridge.SpawnPlacementBridge.register(entityType, null, null, predicate, operation);
   }

   public enum Operation {
      OR,
      AND,
      REPLACE;
   }

    /**
     * Register an optional spawn placement {@code predicate} for a given {@code entityType}
     */
    public <T extends Entity> void register(EntityType<T> entityType, SpawnPlacements.SpawnPredicate<T> predicate) {
        register(entityType, null, null, predicate, Operation.OR);
    }
}
