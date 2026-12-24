package net.neoforged.neoforge.internal.versions.neoforge;

public class NeoForgeVersion {
   private static final org.apache.logging.log4j.Logger LOGGER = null;
   public static final java.lang.String MOD_ID = null;
   private static final java.lang.String version = null;
   private static final java.lang.String fmlVersion = null;
   public NeoForgeVersion() {
   }
   public static java.lang.String getFmlVersion() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, null, NeoForgeVersion.class, "net/neoforged/neoforge/internal/versions/neoforge/NeoForgeVersion", "getFmlVersion");
   }
   public static java.lang.String getVersion() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, null, NeoForgeVersion.class, "net/neoforged/neoforge/internal/versions/neoforge/NeoForgeVersion", "getVersion");
   }
   public static net.neoforged.fml.VersionChecker.Status getStatus() {
      return (net.neoforged.fml.VersionChecker.Status)dev.neobridge.runtime.LateLink.stub(net.neoforged.fml.VersionChecker.Status.class, null, NeoForgeVersion.class, "net/neoforged/neoforge/internal/versions/neoforge/NeoForgeVersion", "getStatus");
   }
   public static java.lang.String getTarget() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, null, NeoForgeVersion.class, "net/neoforged/neoforge/internal/versions/neoforge/NeoForgeVersion", "getTarget");
   }
}
