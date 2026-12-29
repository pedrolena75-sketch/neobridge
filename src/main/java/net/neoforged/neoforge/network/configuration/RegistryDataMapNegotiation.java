/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.network.configuration;

public final class RegistryDataMapNegotiation implements net.neoforged.neoforge.network.configuration.ICustomConfigurationTask {
   private net.minecraft.network.protocol.configuration.ServerConfigurationPacketListener listener;
   public static final net.minecraft.resources.ResourceLocation ID = null;
   public static final net.minecraft.server.network.ConfigurationTask.Type TYPE = null;
   public RegistryDataMapNegotiation(net.minecraft.network.protocol.configuration.ServerConfigurationPacketListener p0) {
      this.listener = p0;
   }
   public net.minecraft.server.network.ConfigurationTask.Type type() {
      return (net.minecraft.server.network.ConfigurationTask.Type)dev.neobridge.runtime.LateLink.stub(net.minecraft.server.network.ConfigurationTask.Type.class, this, RegistryDataMapNegotiation.class, "net/neoforged/neoforge/network/configuration/RegistryDataMapNegotiation", "type");
   }
   public void run(java.util.function.Consumer<net.minecraft.network.protocol.common.custom.CustomPacketPayload> p0) {
   }
   public final java.lang.String toString() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, RegistryDataMapNegotiation.class, "net/neoforged/neoforge/network/configuration/RegistryDataMapNegotiation", "toString");
   }
   public final int hashCode() {
      return java.util.Objects.hash(this.listener);
   }
   public final boolean equals(java.lang.Object p0) {
      return p0 instanceof RegistryDataMapNegotiation other && java.util.Objects.equals(this.listener, other.listener);
   }
   public net.minecraft.network.protocol.configuration.ServerConfigurationPacketListener listener() {
      return (net.minecraft.network.protocol.configuration.ServerConfigurationPacketListener)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.protocol.configuration.ServerConfigurationPacketListener.class, this, RegistryDataMapNegotiation.class, "net/neoforged/neoforge/network/configuration/RegistryDataMapNegotiation", "listener");
   }
}
