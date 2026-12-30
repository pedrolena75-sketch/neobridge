/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforgespi.language;

import java.net.URL;
import net.neoforged.api.distmarker.Dist;
import java.util.List;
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

   List<? extends ModVersion> getDependencies();

   default List<? extends net.neoforged.neoforgespi.locating.ForgeFeature.Bound> getForgeFeatures() {
      return List.of();
   }

    enum Ordering {
        BEFORE, AFTER, NONE
    }

    enum DependencySide {
        CLIENT(Dist.CLIENT), SERVER(Dist.DEDICATED_SERVER), BOTH(Dist.values());

        private final Dist[] dist;

        DependencySide(final Dist... dist) {
            this.dist = dist;
        }

        public boolean isContained(Dist side) {
            return this == BOTH || dist[0] == side;
        }

        public boolean isCorrectSide() {
            return this == BOTH || net.neoforged.fml.loading.FMLEnvironment.dist.equals(this.dist[0]);
        }
    }

    enum DependencyType {
        REQUIRED, OPTIONAL,
        /**
         * Prevents the game from loading if the dependency is loaded.
         */
        INCOMPATIBLE,
        /**
         * Shows a warning if the dependency is loaded.
         */
        DISCOURAGED
    }

    interface ModVersion {
        String getModId();

        /** Do Forge. */
        default boolean isMandatory() {
            return this.getType() == DependencyType.REQUIRED;
        }

        VersionRange getVersionRange();

        DependencyType getType();

        /**
         * {@return the reason of this dependency}
         * Only displayed if the type is either {@link DependencyType#DISCOURAGED} or {@link DependencyType#INCOMPATIBLE}
         */
        Optional<String> getReason();

        Ordering getOrdering();

        DependencySide getSide();

        void setOwner(IModInfo owner);

        IModInfo getOwner();

        Optional<URL> getReferralURL();
    }
}
