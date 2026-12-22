package dev.neobridge.bridge;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;

/** RegisterSpawnPlacementsEvent: escreve direto no mapa de SpawnPlacements (o mesmo que o NeoForge faz). */
public final class SpawnPlacementBridge {
   private SpawnPlacementBridge() {
   }

   @SuppressWarnings({"unchecked", "rawtypes"})
   public static <T extends Entity> void register(
      EntityType<T> type,
      SpawnPlacementType placement,
      Heightmap.Types heightmap,
      SpawnPlacements.SpawnPredicate<T> predicate,
      RegisterSpawnPlacementsEvent.Operation operation
   ) {
      SpawnPlacements.Data existing = SpawnPlacements.DATA_BY_TYPE.get(type);
      if (existing != null) {
         if (placement == null) {
            placement = existing.placement();
         }

         if (heightmap == null) {
            heightmap = existing.heightMap();
         }

         SpawnPlacements.SpawnPredicate<T> old = (SpawnPlacements.SpawnPredicate<T>)existing.predicate();
         SpawnPlacements.SpawnPredicate<T> added = predicate;
         predicate = switch (operation) {
            case OR -> (t, level, reason, pos, random) -> old.test(t, level, reason, pos, random) || added.test(t, level, reason, pos, random);
            case AND -> (t, level, reason, pos, random) -> old.test(t, level, reason, pos, random) && added.test(t, level, reason, pos, random);
            case REPLACE -> added;
         };
      }

      if (placement == null) {
         placement = SpawnPlacementTypes.ON_GROUND;
      }

      if (heightmap == null) {
         heightmap = Heightmap.Types.MOTION_BLOCKING_NO_LEAVES;
      }

      ((java.util.Map)SpawnPlacements.DATA_BY_TYPE).put(type, new SpawnPlacements.Data(heightmap, placement, predicate));
   }
}
