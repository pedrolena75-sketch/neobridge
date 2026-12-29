/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.network.filters;

public class VanillaConnectionNetworkFilter extends net.neoforged.neoforge.network.filters.VanillaPacketFilter {
   private static final org.slf4j.Logger LOGGER = null;
   private net.neoforged.neoforge.network.connection.ConnectionType connectionType;
   public VanillaConnectionNetworkFilter(net.neoforged.neoforge.network.connection.ConnectionType p0) {
      super((java.util.Map<java.lang.Class<? extends net.minecraft.network.protocol.Packet<?>>, java.util.function.BiConsumer<net.minecraft.network.protocol.Packet<?>, java.util.List<? super net.minecraft.network.protocol.Packet<?>>>>)null);
      this.connectionType = p0;
   }
   public boolean isNecessary(net.minecraft.network.Connection p0) {
      return false;
   }
   private static net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket filterEntityProperties(net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket p0) {
      return (net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket.class, null, VanillaConnectionNetworkFilter.class, "net/neoforged/neoforge/network/filters/VanillaConnectionNetworkFilter", "filterEntityProperties");
   }
   private static net.minecraft.network.protocol.game.ClientboundCommandsPacket filterCommandList(net.minecraft.network.protocol.game.ClientboundCommandsPacket p0) {
      return (net.minecraft.network.protocol.game.ClientboundCommandsPacket)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.protocol.game.ClientboundCommandsPacket.class, null, VanillaConnectionNetworkFilter.class, "net/neoforged/neoforge/network/filters/VanillaConnectionNetworkFilter", "filterCommandList");
   }
   private static net.minecraft.network.protocol.common.ClientboundUpdateTagsPacket filterCustomTagTypes(net.minecraft.network.protocol.common.ClientboundUpdateTagsPacket p0) {
      return (net.minecraft.network.protocol.common.ClientboundUpdateTagsPacket)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.protocol.common.ClientboundUpdateTagsPacket.class, null, VanillaConnectionNetworkFilter.class, "net/neoforged/neoforge/network/filters/VanillaConnectionNetworkFilter", "filterCustomTagTypes");
   }
   private static boolean isVanillaRegistry(net.minecraft.resources.ResourceLocation p0) {
      return false;
   }
}
