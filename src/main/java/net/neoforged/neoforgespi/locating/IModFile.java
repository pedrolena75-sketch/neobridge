package net.neoforged.neoforgespi.locating;

import java.nio.file.Path;
import java.util.List;
import net.neoforged.neoforgespi.language.IModFileInfo;
import net.neoforged.neoforgespi.language.IModInfo;
import net.neoforged.neoforgespi.language.ModFileScanData;

public interface IModFile {
   Path findResource(String... pathName);

   Path getFilePath();

   String getFileName();

   ModFileScanData getScanResult();

   List<IModInfo> getModInfos();

   IModFileInfo getModFileInfo();
}
