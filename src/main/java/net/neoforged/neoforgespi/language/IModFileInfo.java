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

   default String getLicense() {
      return "";
   }

   default boolean showAsResourcePack() {
      return false;
   }
}
