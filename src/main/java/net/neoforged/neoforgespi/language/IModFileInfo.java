/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforgespi.language;

import java.util.List;
import java.util.Map;
import net.neoforged.neoforgespi.locating.IModFile;

public interface IModFileInfo {
   List<IModInfo> getMods();

   IModFile getFile();

   String moduleName();

   String versionString();

   default Map<String, Object> getFileProperties() {
      return Map.of();
   }

   record LanguageSpec(String languageName, org.apache.maven.artifact.versioning.VersionRange acceptedVersions) {
   }

   default List<LanguageSpec> requiredLanguageLoaders() {
      return List.of(new LanguageSpec("javafml", IModInfo.UNBOUNDED));
   }

   default List<String> usesServices() {
      return List.of();
   }

   default boolean showAsDataPack() {
      return false;
   }

   IConfigurable getConfig();

   default String getLicense() {
      return "";
   }

   default boolean showAsResourcePack() {
      return false;
   }
}
