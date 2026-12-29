/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.network.handlers;

public final class ClientPayloadHandler {
   private static final org.slf4j.Logger LOGGER = null;
   private static final java.util.Set<net.minecraft.resources.ResourceLocation> toSynchronize = null;
   private static final java.util.Map<net.minecraft.resources.ResourceLocation, net.neoforged.neoforge.registries.RegistrySnapshot> synchronizedRegistries = null;
   private ClientPayloadHandler() {
   }
   public static void handle(net.neoforged.neoforge.network.payload.FrozenRegistryPayload p0, net.neoforged.neoforge.network.handling.IPayloadContext p1) {
   }
   public static void handle(net.neoforged.neoforge.network.payload.FrozenRegistrySyncStartPayload p0, net.neoforged.neoforge.network.handling.IPayloadContext p1) {
   }
   public static void handle(net.neoforged.neoforge.network.payload.FrozenRegistrySyncCompletedPayload p0, net.neoforged.neoforge.network.handling.IPayloadContext p1) {
   }
   public static void handle(net.neoforged.neoforge.network.payload.ConfigFilePayload p0, net.neoforged.neoforge.network.handling.IPayloadContext p1) {
   }
   public static void handle(net.neoforged.neoforge.network.payload.AdvancedAddEntityPayload p0, net.neoforged.neoforge.network.handling.IPayloadContext p1) {
   }
   public static void handle(net.neoforged.neoforge.network.payload.AdvancedOpenScreenPayload p0, net.neoforged.neoforge.network.handling.IPayloadContext p1) {
   }
   private static <T extends net.minecraft.world.inventory.AbstractContainerMenu> void createMenuScreen(net.minecraft.network.chat.Component p0, net.minecraft.world.inventory.MenuType<T> p1, int p2, net.minecraft.network.RegistryFriendlyByteBuf p3) {
   }
   public static void handle(net.neoforged.neoforge.network.payload.AuxiliaryLightDataPayload p0, net.neoforged.neoforge.network.handling.IPayloadContext p1) {
   }
   public static void handle(net.neoforged.neoforge.network.payload.AdvancedContainerSetDataPayload p0, net.neoforged.neoforge.network.handling.IPayloadContext p1) {
   }
   public static void handle(net.neoforged.neoforge.network.payload.ClientboundCustomSetTimePayload p0, net.neoforged.neoforge.network.handling.IPayloadContext p1) {
   }
}
