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
      return "ExtendedServerListData[type=" + this.type + ", isCompatible=" + this.isCompatible + ", numberOfMods=" + this.numberOfMods + ", extraReason=" + this.extraReason + ", truncated=" + this.truncated + "]";
   }
   public final int hashCode() {
      return java.util.Objects.hash(this.type, this.isCompatible, this.numberOfMods, this.extraReason, this.truncated);
   }
   public final boolean equals(java.lang.Object p0) {
      return p0 instanceof ExtendedServerListData other && java.util.Objects.equals(this.type, other.type) && java.util.Objects.equals(this.isCompatible, other.isCompatible) && java.util.Objects.equals(this.numberOfMods, other.numberOfMods) && java.util.Objects.equals(this.extraReason, other.extraReason) && java.util.Objects.equals(this.truncated, other.truncated);
   }
   public java.lang.String type() {
      return this.type;
   }
   public boolean isCompatible() {
      return this.isCompatible;
   }
   public int numberOfMods() {
      return this.numberOfMods;
   }
   public java.lang.String extraReason() {
      return this.extraReason;
   }
   public boolean truncated() {
      return this.truncated;
   }
}
