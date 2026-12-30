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

   String getDisplayName();

   String getDescription();

   ArtifactVersion getVersion();

   String getNamespace();

   Map<String, Object> getModProperties();

   Optional<URL> getUpdateURL();

   Optional<URL> getModURL();

   Optional<String> getLogoFile();

   boolean getLogoBlur();

   default IModFileInfo getOwningFile() {
      return net.neoforged.fml.ModList.get().getModFileById(this.getModId());
   }

   /** As dependencias ja foram vistas ao carregar (ver NeoModManager); aqui nao se listam. */
   default java.util.List<? extends ModVersion> getDependencies() {
      return java.util.List.of();
   }

   interface ModVersion {
      String getModId();

      VersionRange getVersionRange();

      boolean isMandatory();
   }

   private static VersionRange unbounded() {
      try {
         return VersionRange.createFromVersionSpec("");
      } catch (InvalidVersionSpecificationException var1) {
         throw new IllegalStateException(var1);
      }
   }
}
