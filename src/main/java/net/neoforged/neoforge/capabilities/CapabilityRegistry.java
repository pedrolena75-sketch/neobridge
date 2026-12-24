package net.neoforged.neoforge.capabilities;

public class CapabilityRegistry<C> {
   private java.util.concurrent.ConcurrentMap<net.minecraft.resources.ResourceLocation, net.neoforged.neoforge.capabilities.CapabilityRegistry.StoredCap<C>> caps;
   private net.neoforged.neoforge.capabilities.CapabilityRegistry.CapabilityConstructor<C> constructor;
   public CapabilityRegistry(net.neoforged.neoforge.capabilities.CapabilityRegistry.CapabilityConstructor<C> p0) {
      this.caps = null;
      this.constructor = p0;
   }
   public C create(net.minecraft.resources.ResourceLocation p0, java.lang.Class<?> p1, java.lang.Class<?> p2) {
      return (C)dev.neobridge.runtime.LateLink.stub(Object.class, this, CapabilityRegistry.class, "net/neoforged/neoforge/capabilities/CapabilityRegistry", "create");
   }
   public java.util.List<C> getAll() {
      return (java.util.List<C>)dev.neobridge.runtime.LateLink.stub(java.util.List.class, this, CapabilityRegistry.class, "net/neoforged/neoforge/capabilities/CapabilityRegistry", "getAll");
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
         return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, CapabilityRegistry.StoredCap.class, "net/neoforged/neoforge/capabilities/CapabilityRegistry$StoredCap", "toString");
      }
      public final int hashCode() {
         return 0;
      }
      public final boolean equals(java.lang.Object p0) {
         return false;
      }
      public C cap() {
         return (C)dev.neobridge.runtime.LateLink.stub(Object.class, this, CapabilityRegistry.StoredCap.class, "net/neoforged/neoforge/capabilities/CapabilityRegistry$StoredCap", "cap");
      }
      public java.lang.Class<?> typeClass() {
         return (java.lang.Class<?>)dev.neobridge.runtime.LateLink.stub(java.lang.Class.class, this, CapabilityRegistry.StoredCap.class, "net/neoforged/neoforge/capabilities/CapabilityRegistry$StoredCap", "typeClass");
      }
      public java.lang.Class<?> contextClass() {
         return (java.lang.Class<?>)dev.neobridge.runtime.LateLink.stub(java.lang.Class.class, this, CapabilityRegistry.StoredCap.class, "net/neoforged/neoforge/capabilities/CapabilityRegistry$StoredCap", "contextClass");
      }
   }
}
