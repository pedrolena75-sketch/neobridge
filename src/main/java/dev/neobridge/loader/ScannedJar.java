package dev.neobridge.loader;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;

public record ScannedJar(
   Path source,
   List<ScannedJar.ModInfo> mods,
   List<ScannedJar.ModClass> modClasses,
   List<ScannedJar.Subscriber> subscribers,
   List<String> mixinConfigs,
   boolean hasAccessTransformer,
   boolean hasJarInJar,
   boolean hasResources
) {
   public record ModClass(String className, String modId, Set<String> dists) {
   }

   public record ModInfo(String modId, String version, String displayName, String description) {
   }

   public record Subscriber(String className, String modId, String bus, Set<String> dists) {
   }
}
