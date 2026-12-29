/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.network;

import dev.neobridge.NeoModManager;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.config.ModConfigs;
import net.neoforged.neoforge.network.payload.ConfigFilePayload;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public final class ConfigSync {
    private ConfigSync() {}

    public static List<ConfigFilePayload> syncConfigs() {
        return ModConfigs.getConfigSet(ModConfig.Type.SERVER).stream()
                .filter(mc -> mc.getLoadedConfig() != null)
                .map(mc -> new ConfigFilePayload(mc.getFileName(), mc.neobridge$bytes()))
                .toList();
    }

    public static void receiveSyncedConfig(final byte[] contents, final String fileName) {
        if (!Minecraft.getInstance().isLocalServer()) {
            NeoModManager.acceptSyncedConfig(fileName, contents);
        }
    }
}
