/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml.config;

import java.util.List;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;

public final class ModConfigs {
   private ModConfigs() {
   }

   public static List<ModConfig> getModConfigs(String modId) {
      return ModList.get().getModContainerById(modId).map(c -> ((ModContainer)c).neobridge$configs()).orElse(List.of());
   }

   public static List<String> getConfigFileNames(String modId, ModConfig.Type type) {
      return getModConfigs(modId).stream().filter(c -> c.getType() == type).map(ModConfig::getFileName).toList();
   }

   private static java.util.stream.Stream<ModConfig> all() {
      return java.util.stream.Stream.concat(ModList.get().getSortedMods().stream(), ModList.get().getModContainerById("neoforge").stream()).flatMap(mod -> ((ModContainer)mod).neobridge$configs().stream());
   }

   public static java.util.Set<ModConfig> getConfigSet(ModConfig.Type type) {
      return all().filter(c -> c.getType() == type).collect(java.util.stream.Collectors.toCollection(java.util.LinkedHashSet::new));
   }

   public static java.util.Map<String, ModConfig> getFileMap() {
      return all().collect(java.util.stream.Collectors.toMap(ModConfig::getFileName, c -> c, (a, b) -> a, java.util.LinkedHashMap::new));
   }
}
