/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.registries;

public class RegistrySnapshot {
   private static final java.util.Comparator<net.minecraft.resources.ResourceLocation> SORTER = null;
   public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, net.neoforged.neoforge.registries.RegistrySnapshot> STREAM_CODEC = null;
   private it.unimi.dsi.fastutil.ints.Int2ObjectSortedMap<net.minecraft.resources.ResourceLocation> ids;
   private it.unimi.dsi.fastutil.ints.Int2ObjectSortedMap<net.minecraft.resources.ResourceLocation> idsView;
   private java.util.Map<net.minecraft.resources.ResourceLocation, net.minecraft.resources.ResourceLocation> aliases;
   private java.util.Map<net.minecraft.resources.ResourceLocation, net.minecraft.resources.ResourceLocation> aliasesView;
   private net.minecraft.core.Registry<?> fullBackup;
   private byte[] binary;
   private RegistrySnapshot() {
      this.ids = null;
      this.idsView = null;
      this.aliases = null;
      this.aliasesView = null;
      this.fullBackup = null;
   }
   public it.unimi.dsi.fastutil.ints.Int2ObjectSortedMap<net.minecraft.resources.ResourceLocation> getIds() {
      return this.ids;
   }
   public java.util.Map<net.minecraft.resources.ResourceLocation, net.minecraft.resources.ResourceLocation> getAliases() {
      return this.aliases;
   }
   public <T> net.minecraft.core.Registry<T> getFullBackup() {
      return (net.minecraft.core.Registry<T>)dev.neobridge.runtime.LateLink.stub(net.minecraft.core.Registry.class, this, RegistrySnapshot.class, "net/neoforged/neoforge/registries/RegistrySnapshot", "getFullBackup");
   }
}
