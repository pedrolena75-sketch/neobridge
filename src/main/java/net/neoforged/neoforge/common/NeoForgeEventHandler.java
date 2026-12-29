/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common;

public class NeoForgeEventHandler {
   private static net.neoforged.neoforge.common.loot.LootModifierManager INSTANCE;
   private static net.neoforged.neoforge.registries.DataMapLoader DATA_MAPS;
   public NeoForgeEventHandler() {
   }
   public void onEntityJoinWorld(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent p0) {
   }
   public void onDimensionUnload(net.neoforged.neoforge.event.level.LevelEvent.Unload p0) {
   }
   public void preServerTick(net.neoforged.neoforge.event.tick.ServerTickEvent.Pre p0) {
   }
   public void postServerTick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post p0) {
   }
   public void onChunkUnload(net.neoforged.neoforge.event.level.ChunkEvent.Unload p0) {
   }
   public void playerLogin(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent p0) {
   }
   public void tagsUpdated(net.neoforged.neoforge.event.TagsUpdatedEvent p0) {
   }
   public void onDpSync(net.neoforged.neoforge.event.OnDatapackSyncEvent p0) {
   }
   private <T> void handleSync(net.minecraft.server.level.ServerPlayer p0, net.minecraft.core.Registry<T> p1, java.util.Collection<net.minecraft.resources.ResourceLocation> p2) {
   }
   public void onCommandsRegister(net.neoforged.neoforge.event.RegisterCommandsEvent p0) {
   }
   public void onResourceReload(net.neoforged.neoforge.event.AddReloadListenerEvent p0) {
   }
   static net.neoforged.neoforge.common.loot.LootModifierManager getLootModifierManager() {
      return (net.neoforged.neoforge.common.loot.LootModifierManager)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.loot.LootModifierManager.class, null, NeoForgeEventHandler.class, "net/neoforged/neoforge/common/NeoForgeEventHandler", "getLootModifierManager");
   }
   public void resourceReloadListeners(net.neoforged.neoforge.event.AddReloadListenerEvent p0) {
   }
   public void builtinMobSpawnBlocker(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent p0) {
   }
}
