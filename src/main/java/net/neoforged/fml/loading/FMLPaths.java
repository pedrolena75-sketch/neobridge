/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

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

      Path path = switch (this) {
         case GAMEDIR -> fabric.getGameDir();
         case MODSDIR -> fabric.getGameDir().resolve("neoforge-mods");
         case CONFIGDIR -> fabric.getConfigDir();
         case FMLCONFIG -> fabric.getConfigDir().resolve("fml.toml");
      };
      // como no FML: sempre absolutos (o Fabric pode dar um relativo e outro nao, e entre eles nao ha relativize)
      return path.toAbsolutePath().normalize();
   }

   public Path relative() {
      return GAMEDIR.get().relativize(this.get());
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
