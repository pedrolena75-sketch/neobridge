/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.network;

public final class ConfigSync {
   private ConfigSync() {
   }
   public static java.util.List<net.neoforged.neoforge.network.payload.ConfigFilePayload> syncConfigs() {
      return (java.util.List<net.neoforged.neoforge.network.payload.ConfigFilePayload>)dev.neobridge.runtime.LateLink.stub(java.util.List.class, null, ConfigSync.class, "net/neoforged/neoforge/network/ConfigSync", "syncConfigs");
   }
   public static void receiveSyncedConfig(byte[] p0, java.lang.String p1) {
   }
}
