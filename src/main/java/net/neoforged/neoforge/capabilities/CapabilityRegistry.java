package net.neoforged.neoforge.capabilities;

public class CapabilityRegistry<C> {
   private java.util.concurrent.ConcurrentMap<net.minecraft.resources.ResourceLocation, net.neoforged.neoforge.capabilities.CapabilityRegistry.StoredCap<C>> caps;
   private net.neoforged.neoforge.capabilities.CapabilityRegistry.CapabilityConstructor<C> constructor;
   public CapabilityRegistry(net.neoforged.neoforge.capabilities.CapabilityRegistry.CapabilityConstructor<C> p0) {
      this.caps = null;
      this.constructor = p0;
   }
   public C create(net.minecraft.resources.ResourceLocation p0, java.lang.Class<?> p1, java.lang.Class<?> p2) {
      return null;
   }
   public java.util.List<C> getAll() {
      return null;
   }

   public interface CapabilityConstructor<C> {
      public abstract C create(net.minecraft.resources.ResourceLocation p0, java.lang.Class<?> p1, java.lang.Class<?> p2);
   }

   final static class StoredCap<C> {
      private C cap;
      private java.lang.Class<?> typeClass;
      private java.lang.Class<?> contextClass;
      private StoredCap(C p0, java.lang.Class<?> p1, java.lang.Class<?> p2) {
         this.cap = p0;
         this.typeClass = p1;
         this.contextClass = p2;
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
      public C cap() {
         return null;
      }
      public java.lang.Class<?> typeClass() {
         return null;
      }
      public java.lang.Class<?> contextClass() {
         return null;
      }
   }
}
