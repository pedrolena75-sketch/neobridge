package dev.neobridge.loader;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Set;

final class ScanCache {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

   private ScanCache() {
   }

   static ScanCache.Cached read(Path file, Path source) {
      try {
         Object scanned;
         try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            ScanCache.Entry e = (ScanCache.Entry)GSON.fromJson(reader, ScanCache.Entry.class);
            if (e != null && e.mods() != null && !e.mods().isEmpty()) {
               ScannedJar scannedx = new ScannedJar(
                  source, e.mods(), e.modClasses(), e.subscribers(), e.mixinConfigs(), e.hasAccessTransformer(), e.hasJarInJar(), e.hasResources()
               );
               return new ScanCache.Cached(scannedx, e.missingApis());
            }

            scanned = null;
         }

         return (ScanCache.Cached)scanned;
      } catch (Exception var8) {
         return null;
      }
   }

   static void write(Path file, ScannedJar jar, Set<String> missing) throws IOException {
      ScanCache.Entry e = new ScanCache.Entry(
         jar.mods(), jar.modClasses(), jar.subscribers(), jar.mixinConfigs(), jar.hasAccessTransformer(), jar.hasJarInJar(), jar.hasResources(), missing
      );
      Path tmp = file.resolveSibling(file.getFileName() + ".tmp");

      try (Writer writer = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
         GSON.toJson(e, writer);
      }

      Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
   }

   record Cached(ScannedJar scanned, Set<String> missingApis) {
   }

   private record Entry(
      List<ScannedJar.ModInfo> mods,
      List<ScannedJar.ModClass> modClasses,
      List<ScannedJar.Subscriber> subscribers,
      List<String> mixinConfigs,
      boolean hasAccessTransformer,
      boolean hasJarInJar,
      boolean hasResources,
      Set<String> missingApis
   ) {
   }
}
