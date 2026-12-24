package net.neoforged.neoforge.client;

public final class ExtendedServerListData {
   private java.lang.String type;
   private boolean isCompatible;
   private int numberOfMods;
   private java.lang.String extraReason;
   private boolean truncated;
   public ExtendedServerListData(java.lang.String p0, boolean p1, int p2, java.lang.String p3) {
      this.type = p0;
      this.isCompatible = p1;
      this.numberOfMods = p2;
      this.extraReason = p3;
      this.truncated = false;
   }
   public ExtendedServerListData(java.lang.String p0, boolean p1, int p2, java.lang.String p3, boolean p4) {
      this.type = p0;
      this.isCompatible = p1;
      this.numberOfMods = p2;
      this.extraReason = p3;
      this.truncated = p4;
   }
   public final java.lang.String toString() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, ExtendedServerListData.class, "net/neoforged/neoforge/client/ExtendedServerListData", "toString");
   }
   public final int hashCode() {
      return 0;
   }
   public final boolean equals(java.lang.Object p0) {
      return false;
   }
   public java.lang.String type() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, ExtendedServerListData.class, "net/neoforged/neoforge/client/ExtendedServerListData", "type");
   }
   public boolean isCompatible() {
      return false;
   }
   public int numberOfMods() {
      return 0;
   }
   public java.lang.String extraReason() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, ExtendedServerListData.class, "net/neoforged/neoforge/client/ExtendedServerListData", "extraReason");
   }
   public boolean truncated() {
      return false;
   }
}
