/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml;

import dev.neobridge.NeoBridge;
import dev.neobridge.loader.AnnotationScanner;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;
import net.neoforged.neoforgespi.language.IModInfo;
import net.neoforged.neoforgespi.language.ModFileScanData;

public final class ModList {
   private static final ModList INSTANCE = new ModList();
   private final Map<String, ModContainer> containers = new LinkedHashMap<>();
   private List<ModFileScanData> scanData;
   private List<net.neoforged.fml.loading.moddiscovery.ModFileInfo> modFiles;

   /** O jogo e o NeoForge acham-se pelo id (e daqui que sai o nome por baixo dos itens), mas nao entram nas listas:
    * nao tem jar, e o owo pede o de todos os que la estao. */
   private final Map<String, ModContainer> system = new LinkedHashMap<>();

   private ModList() {
      this.system.put("minecraft", new ModContainer("minecraft", "Minecraft", net.minecraft.SharedConstants.VERSION_STRING, "Minecraft", null));
      this.system.put("neoforge", new ModContainer("neoforge", "NeoForge", net.neoforged.neoforge.internal.versions.neoforge.NeoForgeVersion.getVersion(), "NeoForge", null));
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
      return this.containers.containsKey(modId) && !dev.neobridge.NeoModManager.isDisabled(modId) || this.system.containsKey(modId);
   }

   public Optional<? extends ModContainer> getModContainerById(String modId) {
      return Optional.ofNullable(this.containers.getOrDefault(modId, this.system.get(modId)));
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

   public void forEachModInOrder(java.util.function.Consumer<ModContainer> action) {
      this.containers.values().forEach(action);
   }

   public <T> java.util.stream.Stream<T> applyForEachModFileAlphabetical(java.util.function.Function<net.neoforged.neoforgespi.locating.IModFile, T> function) {
      return this.neobridge$modFiles().stream()
         .sorted(java.util.Comparator.comparing(net.neoforged.fml.loading.moddiscovery.ModFileInfo::moduleName)).map(file -> function.apply(file.getFile()));
   }

   public void forEachModContainer(BiConsumer<String, ModContainer> action) {
      this.containers.values().forEach(container -> action.accept(container.getModId(), container));
   }

   public <T> java.util.stream.Stream<T> applyForEachModContainer(java.util.function.Function<ModContainer, T> function) {
      return this.containers.values().stream().map(function);
   }

   public <T> java.util.stream.Stream<T> applyForEachModFile(java.util.function.Function<net.neoforged.neoforgespi.locating.IModFile, T> function) {
      return this.neobridge$modFiles().stream().map(file -> function.apply(file.getFile()));
   }

   public int size() {
      return this.containers.values().size();
   }

   public synchronized List<net.neoforged.fml.loading.moddiscovery.ModFileInfo> neobridge$modFiles() {
      if (this.modFiles == null) {
         this.modFiles = NeoBridge.jars().stream().filter(j -> !j.scanned().mods().isEmpty()).map(net.neoforged.fml.loading.moddiscovery.ModFileInfo::new).toList();
      }

      return this.modFiles;
   }

   public void forEachModFile(java.util.function.Consumer<net.neoforged.neoforgespi.locating.IModFile> action) {
      this.neobridge$modFiles().forEach(file -> action.accept(file.getFile()));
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

         for (net.neoforged.fml.loading.moddiscovery.ModFileInfo file : this.neobridge$modFiles()) {
            out.add(AnnotationScanner.scan(file.neobridge$jar(), List.of(file)));
         }

         this.scanData = List.copyOf(out);
      }

      return this.scanData;
   }
}
