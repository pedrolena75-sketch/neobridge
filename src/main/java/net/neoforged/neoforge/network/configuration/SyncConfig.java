/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.network.configuration;

public final class SyncConfig implements net.neoforged.neoforge.network.configuration.ICustomConfigurationTask {
   private net.minecraft.network.protocol.configuration.ServerConfigurationPacketListener listener;
   private static final net.minecraft.resources.ResourceLocation ID = null;
   public static net.minecraft.server.network.ConfigurationTask.Type TYPE;
   public SyncConfig(net.minecraft.network.protocol.configuration.ServerConfigurationPacketListener p0) {
      this.listener = p0;
   }
   public void run(java.util.function.Consumer<net.minecraft.network.protocol.common.custom.CustomPacketPayload> p0) {
   }
   public net.minecraft.server.network.ConfigurationTask.Type type() {
      return (net.minecraft.server.network.ConfigurationTask.Type)dev.neobridge.runtime.LateLink.stub(net.minecraft.server.network.ConfigurationTask.Type.class, this, SyncConfig.class, "net/neoforged/neoforge/network/configuration/SyncConfig", "type");
   }
   public final java.lang.String toString() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, SyncConfig.class, "net/neoforged/neoforge/network/configuration/SyncConfig", "toString");
   }
   public final int hashCode() {
      return java.util.Objects.hash(this.listener);
   }
   public final boolean equals(java.lang.Object p0) {
      return p0 instanceof SyncConfig other && java.util.Objects.equals(this.listener, other.listener);
   }
   public net.minecraft.network.protocol.configuration.ServerConfigurationPacketListener listener() {
      return (net.minecraft.network.protocol.configuration.ServerConfigurationPacketListener)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.protocol.configuration.ServerConfigurationPacketListener.class, this, SyncConfig.class, "net/neoforged/neoforge/network/configuration/SyncConfig", "listener");
   }
}
