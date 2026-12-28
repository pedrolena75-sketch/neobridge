package net.neoforged.fml.loading.moddiscovery;

import dev.neobridge.loader.LoadedJar;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.language.IModFileInfo;
import net.neoforged.neoforgespi.language.IModInfo;
import net.neoforged.neoforgespi.language.ModFileScanData;
import net.neoforged.neoforgespi.locating.IModFile;

/** Um jar NeoForge carregado pelo NeoBridge visto pela API de ficheiros de mod do FML. */
public class ModFileInfo implements IModFileInfo, IModFile {
   private final LoadedJar jar;

   public ModFileInfo(LoadedJar jar) {
      this.jar = jar;
   }

   @Override
   public List<IModInfo> getMods() {
      return this.jar
         .scanned()
         .mods()
         .stream()
         .map(m -> ModList.get().getModContainerById(m.modId()).orElse(null))
         .filter(Objects::nonNull)
         .map(c -> ((ModContainer)c).getModInfo())
         .toList();
   }

   @Override
   public ModFile getFile() {
      return new ModFile(this);
   }

   @Override
   public String moduleName() {
      return this.jar.scanned().mods().isEmpty() ? "" : this.jar.scanned().mods().get(0).modId();
   }

   @Override
   public String versionString() {
      return this.jar.scanned().mods().isEmpty() ? "0.0.0" : this.jar.scanned().mods().get(0).version();
   }

   @Override
   public Path findResource(String... pathName) {
      try {
         return this.jar.root().resolve(String.join("/", pathName));
      } catch (IOException e) {
         throw new UncheckedIOException(e);
      }
   }

   @Override
   public Path getFilePath() {
      return this.jar.scanned().source();
   }

   @Override
   public String getFileName() {
      return this.jar.scanned().source().getFileName().toString();
   }

   @Override
   public ModFileScanData getScanResult() {
      String id = this.moduleName();
      return ModList.get().getAllScanData().stream().filter(d -> d.getIModInfoData().stream().anyMatch(m -> m.getModId().equals(id))).findFirst().orElse(null);
   }

   @Override
   public List<IModInfo> getModInfos() {
      return this.getMods();
   }

   @Override
   public IModFileInfo getModFileInfo() {
      return this;
   }

   public LoadedJar neobridge$jar() {
      return this.jar;
   }
}
