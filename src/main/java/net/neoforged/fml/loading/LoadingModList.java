package net.neoforged.fml.loading;

import java.util.List;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.moddiscovery.ModFileInfo;
import net.neoforged.neoforgespi.language.IModInfo;

public final class LoadingModList {
   private static final LoadingModList INSTANCE = new LoadingModList();

   private LoadingModList() {
   }

   public static LoadingModList get() {
      return INSTANCE;
   }

   public List<IModInfo> getMods() {
      return ModList.get().getMods();
   }

   public List<ModFileInfo> getModFiles() {
      return ModList.get().neobridge$modFiles();
   }

   public ModFileInfo getModFileById(String modId) {
      return (ModFileInfo)ModList.get().getModFileById(modId);
   }

   public boolean hasErrors() {
      return false;
   }
}
