/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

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

   public static LoadingModList getLoadingModList() {
      return LoadingModList.get();
   }

   public static java.nio.file.Path getGamePath() {
      return FMLPaths.GAMEDIR.get();
   }

   public static VersionInfo versionInfo() {
      return new VersionInfo(
         net.neoforged.neoforge.internal.versions.neoforge.NeoForgeVersion.getVersion(), "6.0.18", net.minecraft.SharedConstants.getCurrentVersion().getName(), "20241203.161809"
      );
   }

   /** ForgeVersion.getVersion(): a API do Forge que a ponte imita. */
   public static String getVersion() {
      return "54.1.22";
   }

   public static String getSpec() {
      return "54.1";
   }

   public static String getGroup() {
      return "net.minecraftforge";
   }

   public static String getTarget() {
      return "";
   }

   public static net.neoforged.fml.VersionChecker.Status getStatus() {
      return net.neoforged.fml.VersionChecker.Status.UP_TO_DATE;
   }
}
