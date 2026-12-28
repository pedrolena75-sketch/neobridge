package net.neoforged.neoforge.event;

public class ModMismatchEvent extends net.neoforged.bus.api.Event implements net.neoforged.fml.event.IModBusEvent {
   private net.minecraft.world.level.storage.LevelStorageSource.LevelDirectory levelDirectory;
   private java.util.HashMap<java.lang.String, net.neoforged.neoforge.event.ModMismatchEvent.MismatchedVersionInfo> versionDifferences;
   private java.util.HashMap<java.lang.String, net.neoforged.fml.ModContainer> resolved;
   public ModMismatchEvent(net.minecraft.world.level.storage.LevelStorageSource.LevelDirectory p0, java.util.Map<java.lang.String, org.apache.maven.artifact.versioning.ArtifactVersion> p1, java.util.Map<java.lang.String, org.apache.maven.artifact.versioning.ArtifactVersion> p2) {
      this.levelDirectory = p0;
      this.versionDifferences = new java.util.HashMap<>();
      this.resolved = new java.util.HashMap<>();
   }
   public net.minecraft.world.level.storage.LevelStorageSource.LevelDirectory getLevelDirectory() {
      return this.levelDirectory;
   }
   public org.apache.maven.artifact.versioning.ArtifactVersion getPreviousVersion(java.lang.String p0) {
      return (org.apache.maven.artifact.versioning.ArtifactVersion)dev.neobridge.runtime.LateLink.stub(org.apache.maven.artifact.versioning.ArtifactVersion.class, this, ModMismatchEvent.class, "net/neoforged/neoforge/event/ModMismatchEvent", "getPreviousVersion");
   }
   public org.apache.maven.artifact.versioning.ArtifactVersion getCurrentVersion(java.lang.String p0) {
      return (org.apache.maven.artifact.versioning.ArtifactVersion)dev.neobridge.runtime.LateLink.stub(org.apache.maven.artifact.versioning.ArtifactVersion.class, this, ModMismatchEvent.class, "net/neoforged/neoforge/event/ModMismatchEvent", "getCurrentVersion");
   }
   public void markResolved(java.lang.String p0) {
   }
   public boolean wasResolved(java.lang.String p0) {
      return false;
   }
   public java.util.Optional<net.neoforged.neoforge.event.ModMismatchEvent.MismatchedVersionInfo> getVersionDifference(java.lang.String p0) {
      return (java.util.Optional<net.neoforged.neoforge.event.ModMismatchEvent.MismatchedVersionInfo>)dev.neobridge.runtime.LateLink.stub(java.util.Optional.class, this, ModMismatchEvent.class, "net/neoforged/neoforge/event/ModMismatchEvent", "getVersionDifference");
   }
   public java.util.Optional<net.neoforged.fml.ModContainer> getResolver(java.lang.String p0) {
      return (java.util.Optional<net.neoforged.fml.ModContainer>)dev.neobridge.runtime.LateLink.stub(java.util.Optional.class, this, ModMismatchEvent.class, "net/neoforged/neoforge/event/ModMismatchEvent", "getResolver");
   }
   public boolean anyUnresolved() {
      return false;
   }
   public java.util.stream.Stream<net.neoforged.neoforge.event.ModMismatchEvent.MismatchResolutionResult> getUnresolved() {
      return (java.util.stream.Stream<net.neoforged.neoforge.event.ModMismatchEvent.MismatchResolutionResult>)dev.neobridge.runtime.LateLink.stub(java.util.stream.Stream.class, this, ModMismatchEvent.class, "net/neoforged/neoforge/event/ModMismatchEvent", "getUnresolved");
   }
   public boolean anyResolved() {
      return false;
   }
   public java.util.stream.Stream<net.neoforged.neoforge.event.ModMismatchEvent.MismatchResolutionResult> getResolved() {
      return (java.util.stream.Stream<net.neoforged.neoforge.event.ModMismatchEvent.MismatchResolutionResult>)dev.neobridge.runtime.LateLink.stub(java.util.stream.Stream.class, this, ModMismatchEvent.class, "net/neoforged/neoforge/event/ModMismatchEvent", "getResolved");
   }

   public final static class MismatchResolutionResult {
      private java.lang.String modid;
      private net.neoforged.neoforge.event.ModMismatchEvent.MismatchedVersionInfo versionDifference;
      private net.neoforged.fml.ModContainer resolver;
      public MismatchResolutionResult(java.lang.String p0, net.neoforged.neoforge.event.ModMismatchEvent.MismatchedVersionInfo p1, net.neoforged.fml.ModContainer p2) {
         this.modid = p0;
         this.versionDifference = p1;
         this.resolver = p2;
      }
      public boolean wasSelfResolved() {
         return false;
      }
      public final java.lang.String toString() {
         return "MismatchResolutionResult[modid=" + this.modid + ", versionDifference=" + this.versionDifference + ", resolver=" + this.resolver + "]";
      }
      public final int hashCode() {
         return java.util.Objects.hash(this.modid, this.versionDifference, this.resolver);
      }
      public final boolean equals(java.lang.Object p0) {
         return p0 instanceof MismatchResolutionResult other && java.util.Objects.equals(this.modid, other.modid) && java.util.Objects.equals(this.versionDifference, other.versionDifference) && java.util.Objects.equals(this.resolver, other.resolver);
      }
      public java.lang.String modid() {
         return this.modid;
      }
      public net.neoforged.neoforge.event.ModMismatchEvent.MismatchedVersionInfo versionDifference() {
         return this.versionDifference;
      }
      public net.neoforged.fml.ModContainer resolver() {
         return this.resolver;
      }
   }

   public final static class MismatchedVersionInfo {
      private org.apache.maven.artifact.versioning.ArtifactVersion oldVersion;
      private org.apache.maven.artifact.versioning.ArtifactVersion newVersion;
      public MismatchedVersionInfo(org.apache.maven.artifact.versioning.ArtifactVersion p0, org.apache.maven.artifact.versioning.ArtifactVersion p1) {
         this.oldVersion = p0;
         this.newVersion = p1;
      }
      public boolean isMissing() {
         return false;
      }
      public boolean wasUpgrade() {
         return false;
      }
      public final java.lang.String toString() {
         return "MismatchedVersionInfo[oldVersion=" + this.oldVersion + ", newVersion=" + this.newVersion + "]";
      }
      public final int hashCode() {
         return java.util.Objects.hash(this.oldVersion, this.newVersion);
      }
      public final boolean equals(java.lang.Object p0) {
         return p0 instanceof MismatchedVersionInfo other && java.util.Objects.equals(this.oldVersion, other.oldVersion) && java.util.Objects.equals(this.newVersion, other.newVersion);
      }
      public org.apache.maven.artifact.versioning.ArtifactVersion oldVersion() {
         return this.oldVersion;
      }
      public org.apache.maven.artifact.versioning.ArtifactVersion newVersion() {
         return this.newVersion;
      }
   }
}
