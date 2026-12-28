package net.neoforged.neoforge.registries;

public class IdMappingEvent extends net.neoforged.bus.api.Event {
   private java.util.Map<net.minecraft.resources.ResourceLocation, com.google.common.collect.ImmutableList<net.neoforged.neoforge.registries.IdMappingEvent.ModRemapping>> remaps;
   private com.google.common.collect.ImmutableSet<net.minecraft.resources.ResourceLocation> keys;
   private boolean isFrozen;
   public IdMappingEvent(java.util.Map<net.minecraft.resources.ResourceLocation, java.util.Map<net.minecraft.resources.ResourceLocation, net.neoforged.neoforge.registries.IdMappingEvent.IdRemapping>> p0, boolean p1) {
      this.remaps = new java.util.HashMap<>();
      p0.forEach((registry, ids) -> this.remaps.put(registry, ids.entrySet().stream()
         .map(e -> new net.neoforged.neoforge.registries.IdMappingEvent.ModRemapping(registry, e.getKey(), e.getValue().currId(), e.getValue().newId()))
         .collect(com.google.common.collect.ImmutableList.toImmutableList())));
      this.keys = com.google.common.collect.ImmutableSet.copyOf(p0.keySet());
      this.isFrozen = p1;
   }
   public com.google.common.collect.ImmutableSet<net.minecraft.resources.ResourceLocation> getRegistries() {
      return this.keys;
   }
   public com.google.common.collect.ImmutableList<net.neoforged.neoforge.registries.IdMappingEvent.ModRemapping> getRemaps(net.minecraft.resources.ResourceLocation p0) {
      return this.remaps.getOrDefault(p0, com.google.common.collect.ImmutableList.of());
   }
   public boolean isFrozen() {
      return this.isFrozen;
   }

   public final static class IdRemapping {
      private int currId;
      private int newId;
      public IdRemapping(int p0, int p1) {
         this.currId = p0;
         this.newId = p1;
      }
      public final java.lang.String toString() {
         return "IdRemapping[currId=" + this.currId + ", newId=" + this.newId + "]";
      }
      public final int hashCode() {
         return java.util.Objects.hash(this.currId, this.newId);
      }
      public final boolean equals(java.lang.Object p0) {
         return p0 instanceof IdRemapping other && java.util.Objects.equals(this.currId, other.currId) && java.util.Objects.equals(this.newId, other.newId);
      }
      public int currId() {
         return this.currId;
      }
      public int newId() {
         return this.newId;
      }
   }

   public static class ModRemapping {
      public net.minecraft.resources.ResourceLocation registry;
      public net.minecraft.resources.ResourceLocation key;
      public int oldId;
      public int newId;
      private ModRemapping(net.minecraft.resources.ResourceLocation p0, net.minecraft.resources.ResourceLocation p1, int p2, int p3) {
         this.registry = p0;
         this.key = p1;
         this.oldId = p2;
         this.newId = p3;
      }
   }
}
