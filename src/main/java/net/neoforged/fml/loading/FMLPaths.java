package net.neoforged.fml.loading;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public enum FMLPaths {
   GAMEDIR,
   MODSDIR,
   CONFIGDIR,
   FMLCONFIG;

   public Path get() {
      FabricLoader fabric = FabricLoader.getInstance();

      return switch (this) {
         case GAMEDIR -> fabric.getGameDir();
         case MODSDIR -> fabric.getGameDir().resolve("neoforge-mods");
         case CONFIGDIR -> fabric.getConfigDir();
         case FMLCONFIG -> fabric.getConfigDir().resolve("fml.toml");
      };
   }

   public Path relative() {
      return FabricLoader.getInstance().getGameDir().relativize(this.get());
   }

   public static Path getOrCreateGameRelativePath(Path path) {
      Path resolved = FabricLoader.getInstance().getGameDir().resolve(path);

      try {
         Files.createDirectories(resolved);
         return resolved;
      } catch (IOException var3) {
         throw new UncheckedIOException(var3);
      }
   }
}
