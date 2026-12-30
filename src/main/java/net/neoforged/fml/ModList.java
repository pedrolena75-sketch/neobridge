package net.neoforged.fml;

import dev.neobridge.NeoBridge;
import dev.neobridge.loader.AnnotationScanner;
import dev.neobridge.loader.LoadedJar;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiConsumer;
import net.neoforged.neoforgespi.language.IModInfo;
import net.neoforged.neoforgespi.language.ModFileScanData;

public final class ModList {
   private static final ModList INSTANCE = new ModList();
   private final Map<String, ModContainer> containers = new LinkedHashMap<>();
   private List<ModFileScanData> scanData;
   private List<net.neoforged.fml.loading.moddiscovery.ModFileInfo> modFiles;

   private ModList() {
   }

   public static ModList get() {
      return INSTANCE;
   }

   public void neobridge$add(ModContainer container) {
      this.containers.put(container.getModId(), container);
   }

   public boolean isLoaded(String modId) {
      // um mod que o NeoBridge desativou (falhou ao arrancar) nao conta: as compatibilidades dos outros mods
      // (receitas com condicao mod_loaded, integracoes) desligam-se em vez de partir
      return this.containers.containsKey(modId) && !dev.neobridge.NeoModManager.isDisabled(modId) || "minecraft".equals(modId) || "neoforge".equals(modId);
   }

   public Optional<? extends ModContainer> getModContainerById(String modId) {
      return Optional.ofNullable(this.containers.get(modId));
   }

   public Collection<ModContainer> neobridge$containers() {
      return Collections.unmodifiableCollection(this.containers.values());
   }

   public List<IModInfo> getMods() {
      return this.containers.values().stream().map(ModContainer::getModInfo).toList();
   }

   public List<ModContainer> getSortedMods() {
      return List.copyOf(this.containers.values());
   }

   public void forEachModContainer(BiConsumer<String, ModContainer> action) {
      this.containers.forEach(action);
   }

   /** Os quatro que se seguem sao do Forge. */
   public List<ModContainer> getLoadedMods() {
      return this.getSortedMods();
   }

   public Optional<? extends ModContainer> getModContainerByObject(Object mod) {
      return this.containers.values().stream().filter(c -> c.matches(mod)).findFirst();
   }

   public <T> Optional<T> getModObjectById(String modId) {
      return this.getModContainerById(modId).map(c -> (T)c.getMod());
   }

   public <T> java.util.stream.Stream<T> applyForEachModContainer(java.util.function.Function<ModContainer, T> function) {
      return this.containers.values().stream().map(function);
   }

   public int size() {
      return this.containers.size();
   }

   public synchronized List<net.neoforged.fml.loading.moddiscovery.ModFileInfo> neobridge$modFiles() {
      if (this.modFiles == null) {
         this.modFiles = NeoBridge.jars().stream().filter(j -> !j.scanned().mods().isEmpty()).map(net.neoforged.fml.loading.moddiscovery.ModFileInfo::new).toList();
      }

      return this.modFiles;
   }

   public List<net.neoforged.neoforgespi.language.IModFileInfo> getModFiles() {
      return List.copyOf(this.neobridge$modFiles());
   }

   public net.neoforged.neoforgespi.language.IModFileInfo getModFileById(String modId) {
      for (net.neoforged.fml.loading.moddiscovery.ModFileInfo file : this.neobridge$modFiles()) {
         if (file.neobridge$jar().scanned().mods().stream().anyMatch(m -> m.modId().equals(modId))) {
            return file;
         }
      }

      return null;
   }

   public synchronized List<ModFileScanData> getAllScanData() {
      if (this.scanData == null) {
         List<ModFileScanData> out = new ArrayList<>();

         for (LoadedJar jar : NeoBridge.jars()) {
            if (!jar.scanned().mods().isEmpty()) {
               List<IModInfo> infos = jar.scanned()
                  .mods()
                  .stream()
                  .map(m -> this.containers.get(m.modId()))
                  .filter(Objects::nonNull)
                  .map(ModContainer::getModInfo)
                  .toList();
               out.add(AnnotationScanner.scan(jar, infos));
            }
         }

         this.scanData = List.copyOf(out);
      }

      return this.scanData;
   }
}
