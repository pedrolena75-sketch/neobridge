/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.network;

import dev.neobridge.NeoModManager;
import dev.neobridge.config.ConfigIO;
import java.nio.charset.StandardCharsets;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.neoforged.fml.ModList;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.config.ModConfigs;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.network.payload.ConfigFilePayload;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public final class ConfigSync {
    private ConfigSync() {}

    public static List<ConfigFilePayload> syncConfigs() {
        return ModList.get().getSortedMods().stream()
                .flatMap(mod -> ModConfigs.getModConfigs(mod.getModId()).stream())
                .filter(mc -> mc.getType() == ModConfig.Type.SERVER && mc.getSpec() instanceof ModConfigSpec)
                .map(mc -> new ConfigFilePayload(mc.getFileName(), ConfigIO.write((ModConfigSpec) mc.getSpec()).getBytes(StandardCharsets.UTF_8)))
                .toList();
    }

    public static void receiveSyncedConfig(final byte[] contents, final String fileName) {
        if (!Minecraft.getInstance().isLocalServer()) {
            NeoModManager.acceptSyncedConfig(fileName, contents);
        }
    }
}
