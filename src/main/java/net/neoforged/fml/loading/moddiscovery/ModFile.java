package net.neoforged.fml.loading.moddiscovery;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.List;
import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.language.IModFileInfo;
import net.neoforged.neoforgespi.language.IModInfo;
import net.neoforged.neoforgespi.language.ModFileScanData;
import net.neoforged.neoforgespi.locating.IModFile;

/** O ficheiro de um mod: os mods leem daqui recursos do proprio jar. */
public class ModFile implements IModFile {
   private final ModFileInfo info;

   ModFile(ModFileInfo info) {
      this.info = info;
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
      String id = this.info.moduleName();
      return ModList.get().getAllScanData().stream().filter(d -> d.getIModInfoData().stream().anyMatch(m -> m.getModId().equals(id))).findFirst().orElse(null);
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
