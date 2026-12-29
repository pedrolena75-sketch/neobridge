/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml.i18n;

import org.apache.maven.artifact.versioning.ArtifactVersion;

/** Ponte: o FML tem aqui a traducao de intervalos Maven para texto legivel. */
public final class MavenVersionTranslator {
   private MavenVersionTranslator() {}

   public static String artifactVersionToString(ArtifactVersion version) {
      return version == null ? "" : version.toString();
   }
}
