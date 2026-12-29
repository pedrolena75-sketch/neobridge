/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml.loading.moddiscovery;

import dev.neobridge.loader.LoadedJar;
import java.util.List;
import java.util.Objects;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.language.IModFileInfo;
import net.neoforged.neoforgespi.language.IModInfo;

/** Um jar NeoForge carregado pelo NeoBridge visto pela API de ficheiros de mod do FML. */
public class ModFileInfo implements IModFileInfo {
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
         .map(m -> ModList.get().getModContainerById(m.modId()).orElse(null))
         .filter(Objects::nonNull)
         .map(c -> ((ModContainer)c).getModInfo())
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

   public LoadedJar neobridge$jar() {
      return this.jar;
   }
}
