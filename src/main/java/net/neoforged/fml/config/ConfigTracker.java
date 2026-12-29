/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml.config;

import java.nio.file.Path;

/**
 * Ponte: o ConfigTracker do FML. As configuracoes dos mods no NeoBridge passam pelo caminho do Fabric; estes
 * metodos existem para a API do NeoForge compilar e sao sem efeito ate alguem os ligar.
 */
public class ConfigTracker {
   public static final ConfigTracker INSTANCE = new ConfigTracker();

   protected ConfigTracker() {}

   public void loadConfigs(ModConfig.Type type, Path configBasePath) {}

   public void loadConfigs(ModConfig.Type type, Path configBasePath, Path configOverrideBasePath) {}

   public void unloadConfigs(ModConfig.Type type) {}

   public void loadDefaultServerConfigs() {}

   public void acceptSyncedConfig(ModConfig modConfig, byte[] contents) {}
}
