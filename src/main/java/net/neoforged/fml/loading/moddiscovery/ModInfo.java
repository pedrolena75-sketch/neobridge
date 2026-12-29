/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml.loading.moddiscovery;

import java.net.URL;
import java.util.Map;
import java.util.Optional;
import net.neoforged.neoforgespi.language.IModInfo;
import org.apache.maven.artifact.versioning.ArtifactVersion;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;

/**
 * Informacao de um mod NeoForge, como no FML. E esta a classe que LoadingModList.getMods() e ModContainer.getModInfo()
 * devolvem: ha mods que a usam diretamente (o AE2 faz {@code getMods().stream().map(ModInfo::getModId)}).
 */
public class ModInfo implements IModInfo {
   private final String modId;
   private final String displayName;
   private final String description;
   private final String version;

   public ModInfo(String modId, String displayName, String description, String version) {
      this.modId = modId;
      this.displayName = displayName;
      this.description = description;
      this.version = version;
   }

   @Override
   public String getModId() {
      return this.modId;
   }

   @Override
   public String getDisplayName() {
      return this.displayName;
   }

   @Override
   public String getDescription() {
      return this.description;
   }

   @Override
   public ArtifactVersion getVersion() {
      return new DefaultArtifactVersion(this.version);
   }

   @Override
   public String getNamespace() {
      return this.modId;
   }

   @Override
   public Map<String, Object> getModProperties() {
      return Map.of();
   }

   @Override
   public Optional<URL> getUpdateURL() {
      return Optional.empty();
   }

   @Override
   public Optional<URL> getModURL() {
      return Optional.empty();
   }

   @Override
   public Optional<String> getLogoFile() {
      return Optional.empty();
   }

   @Override
   public boolean getLogoBlur() {
      return true;
   }

   @Override
   public String toString() {
      return "ModInfo[" + this.modId + " " + this.version + "]";
   }
}
