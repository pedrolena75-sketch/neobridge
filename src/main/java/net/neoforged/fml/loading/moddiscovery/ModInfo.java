/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml.loading.moddiscovery;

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
      return new Table(this.toml()).<Map<String, Object>>getConfigElement("modproperties", this.modId).orElse(Map.of());
   }

   @Override
   public IConfigurable getConfig() {
      return new Table(
         Toml.tables(this.toml(), "mods").stream().filter(mod -> this.modId.equals(mod.get("modId"))).findFirst().orElse(Map.of())
      );
   }

   /** Lido do jar so quando alguem pergunta. */
   private synchronized Map<String, Object> toml() {
      if (this.toml == null) {
         this.toml = Map.of();
         if (this.getOwningFile() != null) {
            try {
               this.toml = Toml.parse(Files.readString(this.getOwningFile().getFile().findResource("META-INF/neoforge.mods.toml")));
            } catch (IOException e) {
               NeoBridge.LOG.warn("Nao consegui ler o neoforge.mods.toml de {}", this.modId, e);
            }
         }
      }

      return this.toml;
   }

   @Override
   public Optional<URL> getUpdateURL() {
      return Optional.empty();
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
}
