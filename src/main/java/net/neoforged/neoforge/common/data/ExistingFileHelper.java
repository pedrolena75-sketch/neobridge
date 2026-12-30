/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.common.data;

import java.io.File;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;

/**
 * Datagen do NeoForge: o NeoBridge so precisa que estas classes existam (mods como Create referenciam-nas ao
 * arrancar); a geracao de dados em si nao e executada no jogo.
 */
public class ExistingFileHelper {
   public ExistingFileHelper(Collection<Path> existingPacks, Set<String> existingMods, boolean enable, String assetIndex, File assetsDir) {
   }

   public boolean exists(ResourceLocation loc, PackType packType) {
      return true;
   }

   public boolean exists(ResourceLocation loc, PackType packType, String pathSuffix, String pathPrefix) {
      return true;
   }

   public void trackGenerated(ResourceLocation loc, PackType packType, String pathSuffix, String pathPrefix) {
   }

   public net.minecraft.server.packs.resources.Resource getResource(ResourceLocation loc, PackType packType, String pathSuffix, String pathPrefix) {
      throw unsupported();
   }

   public net.minecraft.server.packs.resources.Resource getResource(ResourceLocation loc, PackType packType) {
      throw unsupported();
   }

   public boolean isEnabled() {
      return false;
   }

   public static RuntimeException unsupported() {
      return new UnsupportedOperationException("A geracao de dados (datagen) do NeoForge nao e executada pelo NeoBridge");
   }
}
