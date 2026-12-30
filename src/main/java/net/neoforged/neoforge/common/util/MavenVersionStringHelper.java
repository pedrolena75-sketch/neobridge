package net.neoforged.neoforge.common.util;

import org.apache.maven.artifact.versioning.ArtifactVersion;
import org.apache.maven.artifact.versioning.VersionRange;

public class MavenVersionStringHelper {
   public static String artifactVersionToString(ArtifactVersion version) {
      return version.toString();
   }

   public static String versionRangeToString(VersionRange range) {
      return range.toString();
   }
}
