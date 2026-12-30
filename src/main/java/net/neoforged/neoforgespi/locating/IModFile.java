/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforgespi.locating;

import java.nio.file.Path;
import java.util.List;
import net.neoforged.neoforgespi.language.IModFileInfo;
import net.neoforged.neoforgespi.language.IModInfo;
import net.neoforged.neoforgespi.language.ModFileScanData;

public interface IModFile {
    /** Quem encontrou e leu o ficheiro. */
    default ModFileDiscoveryAttributes getDiscoveryAttributes() {
        return ModFileDiscoveryAttributes.DEFAULT;
    }

   Path findResource(String... pathName);

   Path getFilePath();

   String getFileName();

   ModFileScanData getScanResult();

   List<IModInfo> getModInfos();

   IModFileInfo getModFileInfo();

   default cpw.mods.jarhandling.SecureJar getSecureJar() {
      return new cpw.mods.jarhandling.SecureJar() {
         @Override
         public Path getPrimaryPath() {
            return IModFile.this.getFilePath();
         }

         @Override
         public Path getRootPath() {
            return IModFile.this.findResource("");
         }

         @Override
         public String name() {
            return IModFile.this.getModFileInfo().moduleName();
         }
      };
   }

   default Type getType() {
      return Type.MOD;
   }

   enum Type {
      MOD,
      LIBRARY,
      GAMELIBRARY
   }
}
