package net.neoforged.neoforge.internal.versions.neoforge;

import net.neoforged.fml.VersionChecker;

public class NeoForgeVersion {
   public static final String MOD_ID = "neoforge";
   /** A API que a ponte imita: os mods comparam com isto para saberem se o NeoForge lhes chega. */
   private static final String VERSION = "21.4.161";

   public static String getVersion() {
      return VERSION;
   }

   public static String getFmlVersion() {
      return "6.0.18";
   }

   public static VersionChecker.Status getStatus() {
      return VersionChecker.Status.UP_TO_DATE;
   }

   public static String getTarget() {
      return "";
   }
}
