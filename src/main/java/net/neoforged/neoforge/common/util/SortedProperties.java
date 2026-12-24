package net.neoforged.neoforge.common.util;

public class SortedProperties extends java.util.Properties {
   private static final long serialVersionUID = 0L;
   public SortedProperties() {
   }
   public java.util.Set<java.util.Map.Entry<java.lang.Object, java.lang.Object>> entrySet() {
      return (java.util.Set<java.util.Map.Entry<java.lang.Object, java.lang.Object>>)dev.neobridge.runtime.LateLink.stub(java.util.Set.class, this, SortedProperties.class, "net/neoforged/neoforge/common/util/SortedProperties", "entrySet");
   }
   public java.util.Set<java.lang.Object> keySet() {
      return (java.util.Set<java.lang.Object>)dev.neobridge.runtime.LateLink.stub(java.util.Set.class, this, SortedProperties.class, "net/neoforged/neoforge/common/util/SortedProperties", "keySet");
   }
   public synchronized java.util.Enumeration<java.lang.Object> keys() {
      return (java.util.Enumeration<java.lang.Object>)dev.neobridge.runtime.LateLink.stub(java.util.Enumeration.class, this, SortedProperties.class, "net/neoforged/neoforge/common/util/SortedProperties", "keys");
   }
   public static void store(java.util.Properties p0, java.io.Writer p1, java.lang.String p2) {
   }
}
