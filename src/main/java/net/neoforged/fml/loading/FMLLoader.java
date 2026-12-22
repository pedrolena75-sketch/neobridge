package net.neoforged.fml.loading;

import net.neoforged.api.distmarker.Dist;

public final class FMLLoader {
   private FMLLoader() {
   }

   public static Dist getDist() {
      return FMLEnvironment.dist;
   }

   public static boolean isProduction() {
      return FMLEnvironment.production;
   }
}
