/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml.loading.moddiscovery;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.List;
import dev.neobridge.loader.NeoBridgeLoader;
import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.language.IModFileInfo;
import net.neoforged.neoforgespi.language.IModInfo;
import net.neoforged.neoforgespi.language.ModFileScanData;
import net.neoforged.neoforgespi.locating.IModFile;
import net.neoforged.neoforgespi.locating.ModFileDiscoveryAttributes;

/** O ficheiro de um mod: os mods leem daqui recursos do proprio jar. */
public class ModFile implements IModFile {
   private final ModFileInfo info;

   ModFile(ModFileInfo info) {
      this.info = info;
   }

   public ModFileDiscoveryAttributes getDiscoveryAttributes() {
      Path parent = NeoBridgeLoader.parentOf(this.getFilePath());
      return parent == null
         ? ModFileDiscoveryAttributes.DEFAULT
         : new ModFileDiscoveryAttributes(
            ModList.get().getModFiles().stream().map(IModFileInfo::getFile).filter(f -> f.getFilePath().equals(parent)).findFirst().orElse(null)
         );
   }

   @Override
   public Path findResource(String... pathName) {
      try {
         return this.info.neobridge$jar().root().resolve(String.join("/", pathName));
      } catch (IOException e) {
         throw new UncheckedIOException(e);
      }
   }

   @Override
   public Path getFilePath() {
      return this.info.neobridge$jar().scanned().source();
   }

   @Override
   public String getFileName() {
      return this.info.neobridge$jar().scanned().source().getFileName().toString();
   }

   @Override
   public ModFileScanData getScanResult() {
      return ModList.get().getAllScanData().stream().filter(d -> d.getIModInfoData().contains(this.info)).findFirst().orElse(null);
   }

   @Override
   public List<IModInfo> getModInfos() {
      return this.info.getMods();
   }

   @Override
   public IModFileInfo getModFileInfo() {
      return this.info;
   }
}
