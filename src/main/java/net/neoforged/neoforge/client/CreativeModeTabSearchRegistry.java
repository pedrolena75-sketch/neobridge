/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.client;

public class CreativeModeTabSearchRegistry {
   private static final java.util.Map<net.minecraft.world.item.CreativeModeTab, net.minecraft.client.multiplayer.SessionSearchTrees.Key> NAME_SEARCH_KEYS = null;
   private static final java.util.Map<net.minecraft.world.item.CreativeModeTab, net.minecraft.client.multiplayer.SessionSearchTrees.Key> TAG_SEARCH_KEYS = null;
   private static final java.util.concurrent.CompletableFuture<net.minecraft.client.searchtree.SearchTree<net.minecraft.world.item.ItemStack>> DEFAULT_SEARCH = null;
   private static final java.util.Map<net.minecraft.client.multiplayer.SessionSearchTrees.Key, java.util.concurrent.CompletableFuture<net.minecraft.client.searchtree.SearchTree<net.minecraft.world.item.ItemStack>>> NAME_SEARCH_TREES = null;
   private static final java.util.Map<net.minecraft.client.multiplayer.SessionSearchTrees.Key, java.util.concurrent.CompletableFuture<net.minecraft.client.searchtree.SearchTree<net.minecraft.world.item.ItemStack>>> TAG_SEARCH_TREES = null;
   public CreativeModeTabSearchRegistry() {
   }
   public static java.util.Map<net.minecraft.world.item.CreativeModeTab, net.minecraft.client.multiplayer.SessionSearchTrees.Key> getNameSearchKeys() {
      return (java.util.Map<net.minecraft.world.item.CreativeModeTab, net.minecraft.client.multiplayer.SessionSearchTrees.Key>)dev.neobridge.runtime.LateLink.stub(java.util.Map.class, null, CreativeModeTabSearchRegistry.class, "net/neoforged/neoforge/client/CreativeModeTabSearchRegistry", "getNameSearchKeys");
   }
   public static java.util.Map<net.minecraft.world.item.CreativeModeTab, net.minecraft.client.multiplayer.SessionSearchTrees.Key> getTagSearchKeys() {
      return (java.util.Map<net.minecraft.world.item.CreativeModeTab, net.minecraft.client.multiplayer.SessionSearchTrees.Key>)dev.neobridge.runtime.LateLink.stub(java.util.Map.class, null, CreativeModeTabSearchRegistry.class, "net/neoforged/neoforge/client/CreativeModeTabSearchRegistry", "getTagSearchKeys");
   }
   public static net.minecraft.client.multiplayer.SessionSearchTrees.Key getNameSearchKey(net.minecraft.world.item.CreativeModeTab p0) {
      return (net.minecraft.client.multiplayer.SessionSearchTrees.Key)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.multiplayer.SessionSearchTrees.Key.class, null, CreativeModeTabSearchRegistry.class, "net/neoforged/neoforge/client/CreativeModeTabSearchRegistry", "getNameSearchKey");
   }
   public static net.minecraft.client.multiplayer.SessionSearchTrees.Key getTagSearchKey(net.minecraft.world.item.CreativeModeTab p0) {
      return (net.minecraft.client.multiplayer.SessionSearchTrees.Key)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.multiplayer.SessionSearchTrees.Key.class, null, CreativeModeTabSearchRegistry.class, "net/neoforged/neoforge/client/CreativeModeTabSearchRegistry", "getTagSearchKey");
   }
   public static java.util.concurrent.CompletableFuture<net.minecraft.client.searchtree.SearchTree<net.minecraft.world.item.ItemStack>> getNameSearchTree(net.minecraft.client.multiplayer.SessionSearchTrees.Key p0) {
      return (java.util.concurrent.CompletableFuture<net.minecraft.client.searchtree.SearchTree<net.minecraft.world.item.ItemStack>>)dev.neobridge.runtime.LateLink.stub(java.util.concurrent.CompletableFuture.class, null, CreativeModeTabSearchRegistry.class, "net/neoforged/neoforge/client/CreativeModeTabSearchRegistry", "getNameSearchTree");
   }
   public static void putNameSearchTree(net.minecraft.client.multiplayer.SessionSearchTrees.Key p0, java.util.concurrent.CompletableFuture<net.minecraft.client.searchtree.SearchTree<net.minecraft.world.item.ItemStack>> p1) {
   }
   public static java.util.concurrent.CompletableFuture<net.minecraft.client.searchtree.SearchTree<net.minecraft.world.item.ItemStack>> getTagSearchTree(net.minecraft.client.multiplayer.SessionSearchTrees.Key p0) {
      return (java.util.concurrent.CompletableFuture<net.minecraft.client.searchtree.SearchTree<net.minecraft.world.item.ItemStack>>)dev.neobridge.runtime.LateLink.stub(java.util.concurrent.CompletableFuture.class, null, CreativeModeTabSearchRegistry.class, "net/neoforged/neoforge/client/CreativeModeTabSearchRegistry", "getTagSearchTree");
   }
   public static void putTagSearchTree(net.minecraft.client.multiplayer.SessionSearchTrees.Key p0, java.util.concurrent.CompletableFuture<net.minecraft.client.searchtree.SearchTree<net.minecraft.world.item.ItemStack>> p1) {
   }
}
