package net.neoforged.neoforge.registries.datamaps.builtin;

public final class MonsterRoomMob {
   private net.minecraft.util.random.Weight weight;
   public static final com.mojang.serialization.Codec<net.neoforged.neoforge.registries.datamaps.builtin.MonsterRoomMob> WEIGHT_CODEC = com.mojang.serialization.Codec.INT.xmap(net.minecraft.util.random.Weight::of, net.minecraft.util.random.Weight::asInt)
      .xmap(net.neoforged.neoforge.registries.datamaps.builtin.MonsterRoomMob::new, net.neoforged.neoforge.registries.datamaps.builtin.MonsterRoomMob::weight);
   public static final com.mojang.serialization.Codec<net.neoforged.neoforge.registries.datamaps.builtin.MonsterRoomMob> CODEC = com.mojang.serialization.Codec.withAlternative(
      com.mojang.serialization.codecs.RecordCodecBuilder.create(
         i -> i.group(com.mojang.serialization.Codec.INT.xmap(net.minecraft.util.random.Weight::of, net.minecraft.util.random.Weight::asInt).fieldOf("weight").forGetter(net.neoforged.neoforge.registries.datamaps.builtin.MonsterRoomMob::weight)).apply(i, net.neoforged.neoforge.registries.datamaps.builtin.MonsterRoomMob::new)
      ),
      WEIGHT_CODEC
   );
   public MonsterRoomMob(net.minecraft.util.random.Weight p0) {
      this.weight = p0;
   }
   public final java.lang.String toString() {
      return "MonsterRoomMob[weight=" + this.weight + "]";
   }
   public final int hashCode() {
      return java.util.Objects.hash(this.weight);
   }
   public final boolean equals(java.lang.Object p0) {
      return p0 instanceof MonsterRoomMob other && java.util.Objects.equals(this.weight, other.weight);
   }
   public net.minecraft.util.random.Weight weight() {
      return this.weight;
   }
}
