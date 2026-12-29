/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.network.registration;

public class ChannelAttributes {
   public static final io.netty.util.AttributeKey<net.neoforged.neoforge.network.registration.NetworkPayloadSetup> PAYLOAD_SETUP = null;
   public static final io.netty.util.AttributeKey<java.util.Set<net.minecraft.resources.ResourceLocation>> ADHOC_CHANNELS = null;
   public static final io.netty.util.AttributeKey<java.util.Map<net.minecraft.network.ConnectionProtocol, java.util.Set<net.minecraft.resources.ResourceLocation>>> COMMON_CHANNELS = null;
   public static final io.netty.util.AttributeKey<net.neoforged.neoforge.network.connection.ConnectionType> CONNECTION_TYPE = null;
   public ChannelAttributes() {
   }
   public static net.neoforged.neoforge.network.registration.NetworkPayloadSetup getPayloadSetup(net.minecraft.network.Connection p0) {
      return (net.neoforged.neoforge.network.registration.NetworkPayloadSetup)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.network.registration.NetworkPayloadSetup.class, null, ChannelAttributes.class, "net/neoforged/neoforge/network/registration/ChannelAttributes", "getPayloadSetup");
   }
   public static void setPayloadSetup(net.minecraft.network.Connection p0, net.neoforged.neoforge.network.registration.NetworkPayloadSetup p1) {
   }
   public static net.neoforged.neoforge.network.connection.ConnectionType getConnectionType(net.minecraft.network.Connection p0) {
      return (net.neoforged.neoforge.network.connection.ConnectionType)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.network.connection.ConnectionType.class, null, ChannelAttributes.class, "net/neoforged/neoforge/network/registration/ChannelAttributes", "getConnectionType");
   }
   public static void setConnectionType(net.minecraft.network.Connection p0, net.neoforged.neoforge.network.connection.ConnectionType p1) {
   }
   public static java.util.Set<net.minecraft.resources.ResourceLocation> getOrCreateAdHocChannels(net.minecraft.network.Connection p0) {
      return (java.util.Set<net.minecraft.resources.ResourceLocation>)dev.neobridge.runtime.LateLink.stub(java.util.Set.class, null, ChannelAttributes.class, "net/neoforged/neoforge/network/registration/ChannelAttributes", "getOrCreateAdHocChannels");
   }
   public static java.util.Set<net.minecraft.resources.ResourceLocation> getOrCreateCommonChannels(net.minecraft.network.Connection p0, net.minecraft.network.ConnectionProtocol p1) {
      return (java.util.Set<net.minecraft.resources.ResourceLocation>)dev.neobridge.runtime.LateLink.stub(java.util.Set.class, null, ChannelAttributes.class, "net/neoforged/neoforge/network/registration/ChannelAttributes", "getOrCreateCommonChannels");
   }
}
