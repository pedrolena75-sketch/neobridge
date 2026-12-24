package net.neoforged.neoforge.event;

public class ModMismatchEvent extends net.neoforged.bus.api.Event implements net.neoforged.fml.event.IModBusEvent {
   private net.minecraft.world.level.storage.LevelStorageSource.LevelDirectory levelDirectory;
   private java.util.HashMap<java.lang.String, net.neoforged.neoforge.event.ModMismatchEvent.MismatchedVersionInfo> versionDifferences;
   private java.util.HashMap<java.lang.String, net.neoforged.fml.ModContainer> resolved;
   public ModMismatchEvent(net.minecraft.world.level.storage.LevelStorageSource.LevelDirectory p0, java.util.Map<java.lang.String, org.apache.maven.artifact.versioning.ArtifactVersion> p1, java.util.Map<java.lang.String, org.apache.maven.artifact.versioning.ArtifactVersion> p2) {
      this.levelDirectory = p0;
      this.versionDifferences = null;
      this.resolved = null;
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
         return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, ModMismatchEvent.MismatchResolutionResult.class, "net/neoforged/neoforge/event/ModMismatchEvent$MismatchResolutionResult", "toString");
      }
      public final int hashCode() {
         return 0;
      }
      public final boolean equals(java.lang.Object p0) {
         return false;
      }
      public java.lang.String modid() {
         return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, ModMismatchEvent.MismatchResolutionResult.class, "net/neoforged/neoforge/event/ModMismatchEvent$MismatchResolutionResult", "modid");
      }
      public net.neoforged.neoforge.event.ModMismatchEvent.MismatchedVersionInfo versionDifference() {
         return (net.neoforged.neoforge.event.ModMismatchEvent.MismatchedVersionInfo)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.event.ModMismatchEvent.MismatchedVersionInfo.class, this, ModMismatchEvent.MismatchResolutionResult.class, "net/neoforged/neoforge/event/ModMismatchEvent$MismatchResolutionResult", "versionDifference");
      }
      public net.neoforged.fml.ModContainer resolver() {
         return (net.neoforged.fml.ModContainer)dev.neobridge.runtime.LateLink.stub(net.neoforged.fml.ModContainer.class, this, ModMismatchEvent.MismatchResolutionResult.class, "net/neoforged/neoforge/event/ModMismatchEvent$MismatchResolutionResult", "resolver");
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
         return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, ModMismatchEvent.MismatchedVersionInfo.class, "net/neoforged/neoforge/event/ModMismatchEvent$MismatchedVersionInfo", "toString");
      }
      public final int hashCode() {
         return 0;
      }
      public final boolean equals(java.lang.Object p0) {
         return false;
      }
      public org.apache.maven.artifact.versioning.ArtifactVersion oldVersion() {
         return (org.apache.maven.artifact.versioning.ArtifactVersion)dev.neobridge.runtime.LateLink.stub(org.apache.maven.artifact.versioning.ArtifactVersion.class, this, ModMismatchEvent.MismatchedVersionInfo.class, "net/neoforged/neoforge/event/ModMismatchEvent$MismatchedVersionInfo", "oldVersion");
      }
      public org.apache.maven.artifact.versioning.ArtifactVersion newVersion() {
         return (org.apache.maven.artifact.versioning.ArtifactVersion)dev.neobridge.runtime.LateLink.stub(org.apache.maven.artifact.versioning.ArtifactVersion.class, this, ModMismatchEvent.MismatchedVersionInfo.class, "net/neoforged/neoforge/event/ModMismatchEvent$MismatchedVersionInfo", "newVersion");
      }
   }
}
