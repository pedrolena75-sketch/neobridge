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
      return null;
   }
   public org.apache.maven.artifact.versioning.ArtifactVersion getCurrentVersion(java.lang.String p0) {
      return null;
   }
   public void markResolved(java.lang.String p0) {
   }
   public boolean wasResolved(java.lang.String p0) {
      return false;
   }
   public java.util.Optional<net.neoforged.neoforge.event.ModMismatchEvent.MismatchedVersionInfo> getVersionDifference(java.lang.String p0) {
      return null;
   }
   public java.util.Optional<net.neoforged.fml.ModContainer> getResolver(java.lang.String p0) {
      return null;
   }
   public boolean anyUnresolved() {
      return false;
   }
   public java.util.stream.Stream<net.neoforged.neoforge.event.ModMismatchEvent.MismatchResolutionResult> getUnresolved() {
      return null;
   }
   public boolean anyResolved() {
      return false;
   }
   public java.util.stream.Stream<net.neoforged.neoforge.event.ModMismatchEvent.MismatchResolutionResult> getResolved() {
      return null;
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
         return null;
      }
      public final int hashCode() {
         return 0;
      }
      public final boolean equals(java.lang.Object p0) {
         return false;
      }
      public java.lang.String modid() {
         return null;
      }
      public net.neoforged.neoforge.event.ModMismatchEvent.MismatchedVersionInfo versionDifference() {
         return null;
      }
      public net.neoforged.fml.ModContainer resolver() {
         return null;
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
         return null;
      }
      public final int hashCode() {
         return 0;
      }
      public final boolean equals(java.lang.Object p0) {
         return false;
      }
      public org.apache.maven.artifact.versioning.ArtifactVersion oldVersion() {
         return null;
      }
      public org.apache.maven.artifact.versioning.ArtifactVersion newVersion() {
         return null;
      }
   }
}
