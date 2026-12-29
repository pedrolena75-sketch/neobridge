package dev.neobridge.runtime;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/** Quanto demorou cada mundo nos ultimos 100 ticks, para o /neoforge tps e para os mods que o perguntam ao servidor. */
public final class TickTimes {
   private static final Map<ResourceKey<Level>, long[]> TIMES = new ConcurrentHashMap<>();

   private TickTimes() {
   }

   public static long[] of(ResourceKey<Level> dimension) {
      return TIMES.get(dimension);
   }

   public static void record(ResourceKey<Level> dimension, int tick, long nanos) {
      TIMES.computeIfAbsent(dimension, key -> new long[100])[tick % 100] = nanos;
   }

   public static void clear() {
      TIMES.clear();
   }
}
