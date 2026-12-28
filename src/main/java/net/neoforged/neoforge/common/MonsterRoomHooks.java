package net.neoforged.neoforge.common;

public class MonsterRoomHooks {
   private static java.util.List<net.neoforged.neoforge.common.MonsterRoomHooks.MobEntry> monsterRoomMobs;
   public MonsterRoomHooks() {
   }
   public static void onDataMapsUpdated(net.neoforged.neoforge.registries.datamaps.DataMapsUpdatedEvent p0) {
   }
   public static net.minecraft.world.entity.EntityType<?> getRandomMonsterRoomMob(net.minecraft.util.RandomSource p0) {
      return (net.minecraft.world.entity.EntityType<?>)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.entity.EntityType.class, null, MonsterRoomHooks.class, "net/neoforged/neoforge/common/MonsterRoomHooks", "getRandomMonsterRoomMob");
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
         return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, MonsterRoomHooks.MobEntry.class, "net/neoforged/neoforge/common/MonsterRoomHooks$MobEntry", "toString");
      }
      public final int hashCode() {
         return java.util.Objects.hash(this.type, this.weight);
      }
      public final boolean equals(java.lang.Object p0) {
         return p0 instanceof MobEntry other && java.util.Objects.equals(this.type, other.type) && java.util.Objects.equals(this.weight, other.weight);
      }
      public net.minecraft.world.entity.EntityType<?> type() {
         return (net.minecraft.world.entity.EntityType<?>)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.entity.EntityType.class, this, MonsterRoomHooks.MobEntry.class, "net/neoforged/neoforge/common/MonsterRoomHooks$MobEntry", "type");
      }
      public net.minecraft.util.random.Weight weight() {
         return (net.minecraft.util.random.Weight)dev.neobridge.runtime.LateLink.stub(net.minecraft.util.random.Weight.class, this, MonsterRoomHooks.MobEntry.class, "net/neoforged/neoforge/common/MonsterRoomHooks$MobEntry", "weight");
      }
   }
}
