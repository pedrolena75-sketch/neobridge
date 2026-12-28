package net.neoforged.neoforge.registries.datamaps.builtin;

public final class VibrationFrequency {
   private int frequency;
   public static final com.mojang.serialization.Codec<net.neoforged.neoforge.registries.datamaps.builtin.VibrationFrequency> FREQUENCY_CODEC = com.mojang.serialization.Codec.intRange(1, 15)
      .xmap(net.neoforged.neoforge.registries.datamaps.builtin.VibrationFrequency::new, net.neoforged.neoforge.registries.datamaps.builtin.VibrationFrequency::frequency);
   public static final com.mojang.serialization.Codec<net.neoforged.neoforge.registries.datamaps.builtin.VibrationFrequency> CODEC = com.mojang.serialization.Codec.withAlternative(
      com.mojang.serialization.codecs.RecordCodecBuilder.create(
         i -> i.group(com.mojang.serialization.Codec.intRange(1, 15).fieldOf("frequency").forGetter(net.neoforged.neoforge.registries.datamaps.builtin.VibrationFrequency::frequency)).apply(i, net.neoforged.neoforge.registries.datamaps.builtin.VibrationFrequency::new)
      ),
      FREQUENCY_CODEC
   );
   public VibrationFrequency(int p0) {
      this.frequency = p0;
   }
   public final java.lang.String toString() {
      return "VibrationFrequency[frequency=" + this.frequency + "]";
   }
   public final int hashCode() {
      return java.util.Objects.hash(this.frequency);
   }
   public final boolean equals(java.lang.Object p0) {
      return p0 instanceof VibrationFrequency other && java.util.Objects.equals(this.frequency, other.frequency);
   }
   public int frequency() {
      return this.frequency;
   }
}
