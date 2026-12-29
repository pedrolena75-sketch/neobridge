/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common.data.internal;

public final class NeoForgeLootTableProvider extends net.minecraft.data.loot.LootTableProvider {
   private java.util.List<java.util.function.Function<net.minecraft.world.level.storage.loot.predicates.LootItemCondition, net.minecraft.world.level.storage.loot.predicates.LootItemCondition.Builder>> conditionReplacers;
   public NeoForgeLootTableProvider(net.minecraft.data.PackOutput p0, java.util.concurrent.CompletableFuture<net.minecraft.core.HolderLookup.Provider> p1) {
      super((net.minecraft.data.PackOutput)null, (java.util.Set<net.minecraft.resources.ResourceKey<net.minecraft.world.level.storage.loot.LootTable>>)null, (java.util.List<net.minecraft.data.loot.LootTableProvider.SubProviderEntry>)null, (java.util.concurrent.CompletableFuture<net.minecraft.core.HolderLookup.Provider>)null);
      this.conditionReplacers = null;
   }
   protected void validate(net.minecraft.core.WritableRegistry<net.minecraft.world.level.storage.loot.LootTable> p0, net.minecraft.world.level.storage.loot.ValidationContext p1, net.minecraft.util.ProblemReporter.Collector p2) {
   }
   public java.util.List<net.minecraft.data.loot.LootTableProvider.SubProviderEntry> getTables() {
      return (java.util.List<net.minecraft.data.loot.LootTableProvider.SubProviderEntry>)dev.neobridge.runtime.LateLink.stub(java.util.List.class, this, NeoForgeLootTableProvider.class, "net/neoforged/neoforge/common/data/internal/NeoForgeLootTableProvider", "getTables");
   }
   private net.minecraft.data.loot.LootTableSubProvider replaceAndFilterChangesOnly(net.minecraft.data.loot.LootTableSubProvider p0) {
      return (net.minecraft.data.loot.LootTableSubProvider)dev.neobridge.runtime.LateLink.stub(net.minecraft.data.loot.LootTableSubProvider.class, this, NeoForgeLootTableProvider.class, "net/neoforged/neoforge/common/data/internal/NeoForgeLootTableProvider", "replaceAndFilterChangesOnly");
   }
   private void replaceLootItemCondition(java.util.function.Function<net.minecraft.world.level.storage.loot.predicates.LootItemCondition, net.minecraft.world.level.storage.loot.predicates.LootItemCondition.Builder> p0) {
   }
   private net.minecraft.world.level.storage.loot.LootTable.Builder findAndReplaceInLootTableBuilder(net.minecraft.world.level.storage.loot.LootTable.Builder p0) {
      return (net.minecraft.world.level.storage.loot.LootTable.Builder)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.level.storage.loot.LootTable.Builder.class, this, NeoForgeLootTableProvider.class, "net/neoforged/neoforge/common/data/internal/NeoForgeLootTableProvider", "findAndReplaceInLootTableBuilder");
   }
   private boolean findAndReplaceInLootPool(net.minecraft.world.level.storage.loot.LootPool p0, net.minecraft.world.level.storage.loot.LootTable.Builder p1) {
      return false;
   }
   private boolean findAndReplaceInParentedLootEntry(net.minecraft.world.level.storage.loot.entries.CompositeEntryBase p0, java.util.function.Consumer<net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder<?>> p1) {
      return false;
   }
   private boolean findAndReplaceInLootEntry(net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer p0, java.util.function.Consumer<net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder<?>> p1) {
      return false;
   }
   private boolean findAndReplaceInComposite(net.minecraft.world.level.storage.loot.predicates.CompositeLootItemCondition p0, java.util.function.Consumer<net.minecraft.world.level.storage.loot.predicates.LootItemCondition.Builder> p1) {
      return false;
   }
   private boolean checkMatchTool(net.minecraft.world.level.storage.loot.predicates.MatchTool p0, net.minecraft.world.item.Item p1) {
      return false;
   }
   private boolean replaceCondition(net.minecraft.world.level.storage.loot.predicates.LootItemCondition p0, java.util.function.Consumer<net.minecraft.world.level.storage.loot.predicates.LootItemCondition.Builder> p1) {
      return false;
   }
   private <T, C> T getPrivateValue(java.lang.Class<C> p0, C p1, java.lang.String p2) {
      return (T)dev.neobridge.runtime.LateLink.stub(Object.class, this, NeoForgeLootTableProvider.class, "net/neoforged/neoforge/common/data/internal/NeoForgeLootTableProvider", "getPrivateValue");
   }
}
