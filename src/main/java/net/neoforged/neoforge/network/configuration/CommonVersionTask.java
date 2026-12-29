/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.network.configuration;

public final class CommonVersionTask implements net.neoforged.neoforge.network.configuration.ICustomConfigurationTask {
   public static final net.minecraft.server.network.ConfigurationTask.Type TYPE = null;
   public CommonVersionTask() {
   }
   public net.minecraft.server.network.ConfigurationTask.Type type() {
      return (net.minecraft.server.network.ConfigurationTask.Type)dev.neobridge.runtime.LateLink.stub(net.minecraft.server.network.ConfigurationTask.Type.class, this, CommonVersionTask.class, "net/neoforged/neoforge/network/configuration/CommonVersionTask", "type");
   }
   public void run(java.util.function.Consumer<net.minecraft.network.protocol.common.custom.CustomPacketPayload> p0) {
   }
   public final java.lang.String toString() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, CommonVersionTask.class, "net/neoforged/neoforge/network/configuration/CommonVersionTask", "toString");
   }
   public final int hashCode() {
      return 0;
   }
   public final boolean equals(java.lang.Object p0) {
      return false;
   }
}
