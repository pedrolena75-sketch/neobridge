package net.neoforged.fml.loading;

import net.neoforged.api.distmarker.Dist;

public final class FMLLoader {
   private FMLLoader() {
   }

   public static Dist getDist() {
      return FMLEnvironment.dist;
   }

   public static LoadingModList getLoadingModList() {
      return LoadingModList.get();
   }

   public static java.nio.file.Path getGamePath() {
      return net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir();
   }

   /** Quem pergunta e um mod Forge (ForgeVersion.getVersion): a versao do Forge cuja API se segue aqui. */
   public static String getVersion() {
      return "52.1.20";
   }

   public static boolean isProduction() {
      return FMLEnvironment.production;
   }
}
