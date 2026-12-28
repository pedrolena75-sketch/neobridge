package net.neoforged.neoforge.capabilities;

public class CapabilityRegistry<C> {
   private java.util.concurrent.ConcurrentMap<net.minecraft.resources.ResourceLocation, net.neoforged.neoforge.capabilities.CapabilityRegistry.StoredCap<C>> caps;
   private net.neoforged.neoforge.capabilities.CapabilityRegistry.CapabilityConstructor<C> constructor;
   public CapabilityRegistry(net.neoforged.neoforge.capabilities.CapabilityRegistry.CapabilityConstructor<C> p0) {
      this.caps = new java.util.concurrent.ConcurrentHashMap<>();
      this.constructor = p0;
   }
   public C create(net.minecraft.resources.ResourceLocation p0, java.lang.Class<?> p1, java.lang.Class<?> p2) {
      StoredCap<C> cap = this.caps.computeIfAbsent(p0, id -> new StoredCap<>(this.constructor.create(id, p1, p2), p1, p2));
      if (cap.typeClass() != p1 || cap.contextClass() != p2) {
         throw new IllegalStateException("A capability " + p0 + " ja existe com outros tipos: " + cap);
      }
      return cap.cap();
   }
   public java.util.List<C> getAll() {
      return this.caps.values().stream().map(net.neoforged.neoforge.capabilities.CapabilityRegistry.StoredCap::cap).toList();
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
         return "StoredCap[cap=" + this.cap + ", typeClass=" + this.typeClass + ", contextClass=" + this.contextClass + "]";
      }
      public final int hashCode() {
         return java.util.Objects.hash(this.cap, this.typeClass, this.contextClass);
      }
      public final boolean equals(java.lang.Object p0) {
         return p0 instanceof StoredCap<?> other && java.util.Objects.equals(this.cap, other.cap) && java.util.Objects.equals(this.typeClass, other.typeClass) && java.util.Objects.equals(this.contextClass, other.contextClass);
      }
      public C cap() {
         return this.cap;
      }
      public java.lang.Class<?> typeClass() {
         return this.typeClass;
      }
      public java.lang.Class<?> contextClass() {
         return this.contextClass;
      }
   }
}
