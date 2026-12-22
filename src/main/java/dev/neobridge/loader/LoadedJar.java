package dev.neobridge.loader;

import java.io.IOException;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.util.Set;

public final class LoadedJar {
   private final ScannedJar scanned;
   private final Path runtimeJar;
   private final Set<String> missingApis;
   private FileSystem fileSystem;

   public LoadedJar(ScannedJar scanned, Path runtimeJar, Set<String> missingApis) {
      this.scanned = scanned;
      this.runtimeJar = runtimeJar;
      this.missingApis = missingApis;
   }

   public ScannedJar scanned() {
      return this.scanned;
   }

   public Path runtimeJar() {
      return this.runtimeJar;
   }

   public Set<String> missingApis() {
      return this.missingApis;
   }

   public synchronized Path root() throws IOException {
      if (this.fileSystem == null) {
         this.fileSystem = FileSystems.newFileSystem(this.runtimeJar);
      }

      return this.fileSystem.getPath("/");
   }
}
