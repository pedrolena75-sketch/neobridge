package net.neoforged.neoforge.registries;

public class IdMappingEvent extends net.neoforged.bus.api.Event {
   private java.util.Map<net.minecraft.resources.ResourceLocation, com.google.common.collect.ImmutableList<net.neoforged.neoforge.registries.IdMappingEvent.ModRemapping>> remaps;
   private com.google.common.collect.ImmutableSet<net.minecraft.resources.ResourceLocation> keys;
   private boolean isFrozen;
   public IdMappingEvent(java.util.Map<net.minecraft.resources.ResourceLocation, java.util.Map<net.minecraft.resources.ResourceLocation, net.neoforged.neoforge.registries.IdMappingEvent.IdRemapping>> p0, boolean p1) {
      this.remaps = null;
      this.keys = null;
      this.isFrozen = p1;
   }
   public com.google.common.collect.ImmutableSet<net.minecraft.resources.ResourceLocation> getRegistries() {
      return (com.google.common.collect.ImmutableSet<net.minecraft.resources.ResourceLocation>)dev.neobridge.runtime.LateLink.stub(com.google.common.collect.ImmutableSet.class, this, IdMappingEvent.class, "net/neoforged/neoforge/registries/IdMappingEvent", "getRegistries");
   }
   public com.google.common.collect.ImmutableList<net.neoforged.neoforge.registries.IdMappingEvent.ModRemapping> getRemaps(net.minecraft.resources.ResourceLocation p0) {
      return (com.google.common.collect.ImmutableList<net.neoforged.neoforge.registries.IdMappingEvent.ModRemapping>)dev.neobridge.runtime.LateLink.stub(com.google.common.collect.ImmutableList.class, this, IdMappingEvent.class, "net/neoforged/neoforge/registries/IdMappingEvent", "getRemaps");
   }
   public boolean isFrozen() {
      return false;
   }

   public final static class IdRemapping {
      private int currId;
      private int newId;
      public IdRemapping(int p0, int p1) {
         this.currId = p0;
         this.newId = p1;
      }
      public final java.lang.String toString() {
         return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, IdMappingEvent.IdRemapping.class, "net/neoforged/neoforge/registries/IdMappingEvent$IdRemapping", "toString");
      }
      public final int hashCode() {
         return 0;
      }
      public final boolean equals(java.lang.Object p0) {
         return false;
      }
      public int currId() {
         return 0;
      }
      public int newId() {
         return 0;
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
