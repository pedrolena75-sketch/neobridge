/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforgespi.language;

import java.net.URL;
import java.util.Map;
import java.util.Optional;
import org.apache.maven.artifact.versioning.ArtifactVersion;
import org.apache.maven.artifact.versioning.InvalidVersionSpecificationException;
import org.apache.maven.artifact.versioning.VersionRange;

public interface IModInfo {
   VersionRange UNBOUNDED = unbounded();

   String getModId();

   default IModFileInfo getOwningFile() {
      return net.neoforged.fml.ModList.get().getModFileById(this.getModId());
   }

   String getDisplayName();

   String getDescription();

   ArtifactVersion getVersion();

   String getNamespace();

   Map<String, Object> getModProperties();

   Optional<URL> getUpdateURL();

   Optional<URL> getModURL();

   Optional<String> getLogoFile();

   boolean getLogoBlur();

   IConfigurable getConfig();

   private static VersionRange unbounded() {
      try {
         return VersionRange.createFromVersionSpec("");
      } catch (InvalidVersionSpecificationException var1) {
         throw new IllegalStateException(var1);
      }
   }
}
