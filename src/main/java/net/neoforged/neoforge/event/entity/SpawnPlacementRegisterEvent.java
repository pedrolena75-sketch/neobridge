package net.neoforged.neoforge.event.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

/** O RegisterSpawnPlacementsEvent do Forge. */
public class SpawnPlacementRegisterEvent extends Event implements IModBusEvent {
   private final RegisterSpawnPlacementsEvent target = new RegisterSpawnPlacementsEvent();

   public <T extends Entity> void register(EntityType<T> entityType, SpawnPlacements.SpawnPredicate<T> predicate) {
      this.register(entityType, predicate, Operation.OR);
   }

   public <T extends Entity> void register(EntityType<T> entityType, SpawnPlacements.SpawnPredicate<T> predicate, Operation operation) {
      this.target.register(entityType, predicate, RegisterSpawnPlacementsEvent.Operation.valueOf(operation.name()));
   }

   public <T extends Entity> void register(
      EntityType<T> entityType, SpawnPlacementType placementType, Heightmap.Types heightmap, SpawnPlacements.SpawnPredicate<T> predicate, Operation operation
   ) {
      this.target.register(entityType, placementType, heightmap, predicate, RegisterSpawnPlacementsEvent.Operation.valueOf(operation.name()));
   }

   public enum Operation {
      AND,
      OR,
      REPLACE
   }
}
