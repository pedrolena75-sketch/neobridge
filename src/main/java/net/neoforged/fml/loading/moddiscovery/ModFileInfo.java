/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml.loading.moddiscovery;

import dev.neobridge.loader.LoadedJar;
import java.util.List;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.language.IModFileInfo;
import net.neoforged.neoforgespi.language.IModInfo;

/** Um jar NeoForge carregado pelo NeoBridge visto pela API de ficheiros de mod do FML. */
public class ModFileInfo implements IModFileInfo, net.neoforged.neoforgespi.language.IConfigurable {
   private final LoadedJar jar;
   private final ModFile file;

   public ModFileInfo(LoadedJar jar) {
      this.jar = jar;
      this.file = new ModFile(this);
   }

   @Override
   public List<IModInfo> getMods() {
      return this.jar
         .scanned()
         .mods()
         .stream()
         // as flags dos mods leem-se antes de haver contentores (FeatureFlagLoader)
         .map(m -> ModList.get().getModContainerById(m.modId()).map(ModContainer::getModInfo)
            .orElseGet(() -> new ModInfo(m.modId(), m.displayName(), m.description(), m.version())))
         .toList();
   }

   @Override
   public ModFile getFile() {
      return this.file;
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
   public net.neoforged.neoforgespi.language.IConfigurable getConfig() {
      return ((ModInfo)this.getMods().get(0)).neobridge$file();
   }

   @Override
   public String getLicense() {
      return this.getConfig().<String>getConfigElement("license").orElse("");
   }

   @Override
   public <T> java.util.Optional<T> getConfigElement(String... key) {
      return this.getConfig().getConfigElement(key);
   }

   @Override
   public List<? extends net.neoforged.neoforgespi.language.IConfigurable> getConfigList(String... key) {
      return this.getConfig().getConfigList(key);
   }

   public java.net.URL getIssueURL() {
      return this.<String>getConfigElement("issueTrackerURL").map(net.neoforged.fml.loading.StringUtils::toURL).orElse(null);
   }

   public LoadedJar neobridge$jar() {
      return this.jar;
   }
}
