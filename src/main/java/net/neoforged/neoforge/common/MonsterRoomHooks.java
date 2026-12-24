package net.neoforged.neoforge.common;

public class MonsterRoomHooks {
   private static java.util.List<net.neoforged.neoforge.common.MonsterRoomHooks.MobEntry> monsterRoomMobs;
   public MonsterRoomHooks() {
   }
   public static void onDataMapsUpdated(net.neoforged.neoforge.registries.datamaps.DataMapsUpdatedEvent p0) {
   }
   public static net.minecraft.world.entity.EntityType<?> getRandomMonsterRoomMob(net.minecraft.util.RandomSource p0) {
      return null;
   }

   public final static class MobEntry implements net.minecraft.util.random.WeightedEntry {
      private net.minecraft.world.entity.EntityType<?> type;
      private net.minecraft.util.random.Weight weight;
      public MobEntry(net.minecraft.world.entity.EntityType<?> p0, net.minecraft.util.random.Weight p1) {
         this.type = p0;
         this.weight = p1;
      }
      public net.minecraft.util.random.Weight getWeight() {
         return this.weight;
      }
      public final java.lang.String toString() {
         return null;
      }
      public final int hashCode() {
         return 0;
      }
      public final boolean equals(java.lang.Object p0) {
         return false;
      }
      public net.minecraft.world.entity.EntityType<?> type() {
         return null;
      }
      public net.minecraft.util.random.Weight weight() {
         return null;
      }
   }
}
