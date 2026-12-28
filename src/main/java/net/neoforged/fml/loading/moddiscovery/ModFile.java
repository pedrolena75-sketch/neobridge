package net.neoforged.fml.loading.moddiscovery;

import java.nio.file.Path;
import java.util.List;
import net.neoforged.neoforgespi.language.IModFileInfo;
import net.neoforged.neoforgespi.language.IModInfo;
import net.neoforged.neoforgespi.language.ModFileScanData;
import net.neoforged.neoforgespi.locating.IModFile;
import net.neoforged.neoforgespi.locating.ModFileDiscoveryAttributes;

/** O jar de um mod. Shortcut: o NeoBridge nao guarda de que jar saiu um mod embutido, por isso o parent e sempre null. */
public class ModFile implements IModFile {
   private final ModFileInfo info;

   ModFile(ModFileInfo info) {
      this.info = info;
   }

   public ModFileDiscoveryAttributes getDiscoveryAttributes() {
      return ModFileDiscoveryAttributes.DEFAULT;
   }

   @Override
   public Path findResource(String... pathName) {
      return this.info.findResource(pathName);
   }

   @Override
   public Path getFilePath() {
      return this.info.getFilePath();
   }

   @Override
   public String getFileName() {
      return this.info.getFileName();
   }

   @Override
   public ModFileScanData getScanResult() {
      return this.info.getScanResult();
   }

   @Override
   public List<IModInfo> getModInfos() {
      return this.info.getModInfos();
   }

   @Override
   public IModFileInfo getModFileInfo() {
      return this.info;
   }
}
