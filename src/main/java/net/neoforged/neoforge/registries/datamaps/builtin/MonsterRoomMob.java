package net.neoforged.neoforge.registries.datamaps.builtin;

public final class MonsterRoomMob {
   private net.minecraft.util.random.Weight weight;
   public static final com.mojang.serialization.Codec<net.neoforged.neoforge.registries.datamaps.builtin.MonsterRoomMob> WEIGHT_CODEC = null;
   public static final com.mojang.serialization.Codec<net.neoforged.neoforge.registries.datamaps.builtin.MonsterRoomMob> CODEC = null;
   public MonsterRoomMob(net.minecraft.util.random.Weight p0) {
      this.weight = p0;
   }
   public final java.lang.String toString() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, MonsterRoomMob.class, "net/neoforged/neoforge/registries/datamaps/builtin/MonsterRoomMob", "toString");
   }
   public final int hashCode() {
      return 0;
   }
   public final boolean equals(java.lang.Object p0) {
      return false;
   }
   public net.minecraft.util.random.Weight weight() {
      return (net.minecraft.util.random.Weight)dev.neobridge.runtime.LateLink.stub(net.minecraft.util.random.Weight.class, this, MonsterRoomMob.class, "net/neoforged/neoforge/registries/datamaps/builtin/MonsterRoomMob", "weight");
   }
}
