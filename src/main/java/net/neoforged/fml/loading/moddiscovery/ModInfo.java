/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml.loading.moddiscovery;

import org.apache.maven.artifact.versioning.InvalidVersionSpecificationException;
import org.apache.maven.artifact.versioning.VersionRange;
import java.util.Locale;
import net.neoforged.neoforgespi.language.IConfigurable;
import java.util.List;
import java.nio.file.Files;
import java.net.URI;
import java.net.MalformedURLException;
import java.io.IOException;
import dev.neobridge.loader.Toml;
import dev.neobridge.NeoBridge;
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
   private Map<String, Object> toml;
   private List<ModVersion> dependencies;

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
      return this.description.isEmpty() ? this.getConfig().<String>getConfigElement("description").orElse("") : this.description;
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
      return new Table(this.toml()).<Map<String, Object>>getConfigElement("modproperties", this.modId).orElse(Map.of());
   }

   @Override
   public IConfigurable getConfig() {
      return new Table(
         Toml.tables(this.toml(), "mods").stream().filter(mod -> this.modId.equals(mod.get("modId"))).findFirst().orElse(Map.of())
      );
   }

   @Override
   public synchronized List<? extends IModInfo.ModVersion> getDependencies() {
      if (this.dependencies == null) {
         this.dependencies = new Table(this.toml()).getConfigList("dependencies", this.modId).stream().map(dep -> new ModVersion(this, dep)).toList();
      }

      return this.dependencies;
   }

   private java.nio.file.Path neobridge$tomlPath() {
      java.nio.file.Path neoforge = this.getOwningFile().getFile().findResource("META-INF/neoforge.mods.toml");
      return Files.exists(neoforge) ? neoforge : this.getOwningFile().getFile().findResource("META-INF/mods.toml");
   }

   private static VersionRange range(String spec) {
      try {
         return VersionRange.createFromVersionSpec(spec);
      } catch (InvalidVersionSpecificationException e) {
         return UNBOUNDED;
      }
   }

   IConfigurable neobridge$file() {
      return new Table(this.toml());
   }

   /** Lido do jar so quando alguem pergunta. */
   private synchronized Map<String, Object> toml() {
      if (this.toml == null) {
         this.toml = Map.of();
         if (this.getOwningFile() != null) {
            try {
               this.toml = Toml.parse(Files.readString(this.neobridge$tomlPath()));
            } catch (IOException e) {
               NeoBridge.LOG.warn("Nao consegui ler o neoforge.mods.toml de {}", this.modId, e);
            }
         }
      }

      return this.toml;
   }

   @Override
   public Optional<URL> getUpdateURL() {
      return this.getConfig().<String>getConfigElement("updateJSONURL").map(net.neoforged.fml.loading.StringUtils::toURL);
   }

   @Override
   public Optional<URL> getModURL() {
      return this.getConfig().<String>getConfigElement("modUrl").map(url -> {
         try {
            return URI.create(url).toURL();
         } catch (IllegalArgumentException | MalformedURLException e) {
            return null;
         }
      });
   }

   @Override
   public Optional<String> getLogoFile() {
      return this.getConfig().<String>getConfigElement("logoFile").or(() -> new Table(this.toml()).getConfigElement("logoFile"));
   }

   @Override
   public boolean getLogoBlur() {
      return this.getConfig().<Boolean>getConfigElement("logoBlur").or(() -> new Table(this.toml()).getConfigElement("logoBlur")).orElse(true);
   }

   @Override
   public String toString() {
      return "ModInfo[" + this.modId + " " + this.version + "]";
   }

   private record Table(Map<String, Object> values) implements IConfigurable {
      @Override
      @SuppressWarnings("unchecked")
      public <T> Optional<T> getConfigElement(String... key) {
         return Optional.ofNullable((T)Toml.get(this.values, List.of(key)));
      }

      @Override
      @SuppressWarnings("unchecked")
      public List<? extends IConfigurable> getConfigList(String... key) {
         return Toml.get(this.values, List.of(key)) instanceof List<?> list
            ? list.stream().filter(Map.class::isInstance).map(item -> new Table((Map<String, Object>)item)).toList()
            : List.of();
      }
   }

    private static class ModVersion implements net.neoforged.neoforgespi.language.IModInfo.ModVersion {
        private IModInfo owner;
        private final String modId;
        private final VersionRange versionRange;
        private final DependencyType type;
        private final Optional<String> reason;
        private final Ordering ordering;
        private final DependencySide side;
        private Optional<URL> referralUrl;

        public ModVersion(final IModInfo owner, final IConfigurable config) {
            this.owner = owner;
            this.modId = config.<String>getConfigElement("modId")
                    .orElseThrow(() -> new IllegalStateException("Missing required field modid in dependency of " + owner.getModId()));
            // o "mandatory" e o dos mods Forge
            this.type = config.<String>getConfigElement("type").map(str -> str.toUpperCase(Locale.ROOT)).map(DependencyType::valueOf)
                    .orElse(config.<Boolean>getConfigElement("mandatory").orElse(true) ? DependencyType.REQUIRED : DependencyType.OPTIONAL);
            this.reason = config.<String>getConfigElement("reason");
            this.versionRange = config.<String>getConfigElement("versionRange")
                    .map(ModInfo::range)
                    .orElse(UNBOUNDED);
            this.ordering = config.<String>getConfigElement("ordering")
                    .map(Ordering::valueOf)
                    .orElse(Ordering.NONE);
            this.side = config.<String>getConfigElement("side")
                    .map(DependencySide::valueOf)
                    .orElse(DependencySide.BOTH);
            this.referralUrl = config.<String>getConfigElement("referralUrl")
                    .map(net.neoforged.fml.loading.StringUtils::toURL);
        }

        @Override
        public String getModId() {
            return modId;
        }

        @Override
        public VersionRange getVersionRange() {
            return versionRange;
        }

        @Override
        public DependencyType getType() {
            return type;
        }

        @Override
        public Optional<String> getReason() {
            return reason;
        }

        @Override
        public Ordering getOrdering() {
            return ordering;
        }

        @Override
        public DependencySide getSide() {
            return side;
        }

        @Override
        public void setOwner(final IModInfo owner) {
            this.owner = owner;
        }

        @Override
        public IModInfo getOwner() {
            return owner;
        }

        @Override
        public Optional<URL> getReferralURL() {
            return referralUrl;
        }
    }
}
