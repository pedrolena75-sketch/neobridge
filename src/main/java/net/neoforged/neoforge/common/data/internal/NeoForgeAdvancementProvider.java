/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common.data.internal;

public class NeoForgeAdvancementProvider extends net.neoforged.neoforge.common.data.AdvancementProvider {
   public NeoForgeAdvancementProvider(net.minecraft.data.PackOutput p0, java.util.concurrent.CompletableFuture<net.minecraft.core.HolderLookup.Provider> p1, net.neoforged.neoforge.common.data.ExistingFileHelper p2) {
      super((net.minecraft.data.PackOutput)null, (java.util.concurrent.CompletableFuture<net.minecraft.core.HolderLookup.Provider>)null, (net.neoforged.neoforge.common.data.ExistingFileHelper)null, (java.util.List<net.neoforged.neoforge.common.data.AdvancementProvider.AdvancementGenerator>)null);
   }
   private static java.util.List<net.neoforged.neoforge.common.data.AdvancementProvider.AdvancementGenerator> getVanillaAdvancementProviders(net.minecraft.data.PackOutput p0, java.util.concurrent.CompletableFuture<net.minecraft.core.HolderLookup.Provider> p1) {
      return (java.util.List<net.neoforged.neoforge.common.data.AdvancementProvider.AdvancementGenerator>)dev.neobridge.runtime.LateLink.stub(java.util.List.class, null, NeoForgeAdvancementProvider.class, "net/neoforged/neoforge/common/data/internal/NeoForgeAdvancementProvider", "getVanillaAdvancementProviders");
   }
   private static java.util.function.BiFunction<net.minecraft.advancements.Criterion<?>, net.minecraft.core.HolderLookup.Provider, net.minecraft.advancements.Criterion<?>> replaceMatchToolCriteria(net.neoforged.neoforge.common.ItemAbility p0, net.minecraft.world.level.ItemLike... p1) {
      return (java.util.function.BiFunction<net.minecraft.advancements.Criterion<?>, net.minecraft.core.HolderLookup.Provider, net.minecraft.advancements.Criterion<?>>)dev.neobridge.runtime.LateLink.stub(java.util.function.BiFunction.class, null, NeoForgeAdvancementProvider.class, "net/neoforged/neoforge/common/data/internal/NeoForgeAdvancementProvider", "replaceMatchToolCriteria");
   }
   private static java.util.function.BiFunction<net.minecraft.advancements.Criterion<?>, net.minecraft.core.HolderLookup.Provider, net.minecraft.advancements.Criterion<?>> replaceInteractCriteria(net.minecraft.advancements.critereon.ItemPredicate p0, net.minecraft.world.level.ItemLike... p1) {
      return (java.util.function.BiFunction<net.minecraft.advancements.Criterion<?>, net.minecraft.core.HolderLookup.Provider, net.minecraft.advancements.Criterion<?>>)dev.neobridge.runtime.LateLink.stub(java.util.function.BiFunction.class, null, NeoForgeAdvancementProvider.class, "net/neoforged/neoforge/common/data/internal/NeoForgeAdvancementProvider", "replaceInteractCriteria");
   }
   private static boolean predicateMatches(net.minecraft.advancements.critereon.ItemPredicate p0, net.minecraft.world.level.ItemLike... p1) {
      return false;
   }
   private static java.util.function.BiFunction<net.minecraft.advancements.Criterion<?>, net.minecraft.core.HolderLookup.Provider, net.minecraft.advancements.Criterion<?>> replaceWearingPredicate(net.minecraft.advancements.critereon.EntitySubPredicate p0, java.util.function.Predicate<net.minecraft.advancements.critereon.EntityEquipmentPredicate> p1) {
      return (java.util.function.BiFunction<net.minecraft.advancements.Criterion<?>, net.minecraft.core.HolderLookup.Provider, net.minecraft.advancements.Criterion<?>>)dev.neobridge.runtime.LateLink.stub(java.util.function.BiFunction.class, null, NeoForgeAdvancementProvider.class, "net/neoforged/neoforge/common/data/internal/NeoForgeAdvancementProvider", "replaceWearingPredicate");
   }
   private static java.util.function.BiFunction<net.minecraft.advancements.Criterion<?>, net.minecraft.core.HolderLookup.Provider, net.minecraft.advancements.Criterion<?>> replacePlayerPredicate(java.util.function.UnaryOperator<net.minecraft.world.level.storage.loot.predicates.LootItemCondition> p0, java.util.function.Predicate<net.minecraft.world.level.storage.loot.predicates.LootItemCondition> p1) {
      return (java.util.function.BiFunction<net.minecraft.advancements.Criterion<?>, net.minecraft.core.HolderLookup.Provider, net.minecraft.advancements.Criterion<?>>)dev.neobridge.runtime.LateLink.stub(java.util.function.BiFunction.class, null, NeoForgeAdvancementProvider.class, "net/neoforged/neoforge/common/data/internal/NeoForgeAdvancementProvider", "replacePlayerPredicate");
   }
   private static <T extends net.minecraft.advancements.critereon.SimpleCriterionTrigger.SimpleInstance> net.minecraft.advancements.Criterion<T> replacePlayerPredicate(net.minecraft.advancements.Criterion<T> p0, net.minecraft.advancements.critereon.ContextAwarePredicate p1, net.minecraft.core.HolderLookup.Provider p2) {
      return (net.minecraft.advancements.Criterion<T>)dev.neobridge.runtime.LateLink.stub(net.minecraft.advancements.Criterion.class, null, NeoForgeAdvancementProvider.class, "net/neoforged/neoforge/common/data/internal/NeoForgeAdvancementProvider", "replacePlayerPredicate");
   }
   private static net.minecraft.advancements.critereon.ContextAwarePredicate replaceConditions(net.minecraft.advancements.critereon.ContextAwarePredicate p0, java.util.function.UnaryOperator<net.minecraft.world.level.storage.loot.predicates.LootItemCondition> p1, java.util.function.Predicate<net.minecraft.world.level.storage.loot.predicates.LootItemCondition> p2) {
      return (net.minecraft.advancements.critereon.ContextAwarePredicate)dev.neobridge.runtime.LateLink.stub(net.minecraft.advancements.critereon.ContextAwarePredicate.class, null, NeoForgeAdvancementProvider.class, "net/neoforged/neoforge/common/data/internal/NeoForgeAdvancementProvider", "replaceConditions");
   }
   private static <T, C> T getPrivateValue(java.lang.Class<C> p0, C p1, java.lang.String p2) {
      return (T)dev.neobridge.runtime.LateLink.stub(Object.class, null, NeoForgeAdvancementProvider.class, "net/neoforged/neoforge/common/data/internal/NeoForgeAdvancementProvider", "getPrivateValue");
   }

   final static class NeoForgeAdvancementGenerator implements net.neoforged.neoforge.common.data.AdvancementProvider.AdvancementGenerator {
      private net.minecraft.data.advancements.AdvancementSubProvider vanillaProvider;
      private java.util.List<java.util.function.BiFunction<net.minecraft.advancements.Criterion<?>, net.minecraft.core.HolderLookup.Provider, net.minecraft.advancements.Criterion<?>>> criteriaReplacers;
      private NeoForgeAdvancementGenerator(net.minecraft.data.advancements.AdvancementSubProvider p0, java.util.List<java.util.function.BiFunction<net.minecraft.advancements.Criterion<?>, net.minecraft.core.HolderLookup.Provider, net.minecraft.advancements.Criterion<?>>> p1) {
         this.vanillaProvider = p0;
         this.criteriaReplacers = p1;
      }
      public void generate(net.minecraft.core.HolderLookup.Provider p0, java.util.function.Consumer<net.minecraft.advancements.AdvancementHolder> p1, net.neoforged.neoforge.common.data.ExistingFileHelper p2) {
      }
      private net.minecraft.advancements.Advancement.Builder findAndReplaceInHolder(net.minecraft.advancements.AdvancementHolder p0, net.minecraft.core.HolderLookup.Provider p1) {
         return (net.minecraft.advancements.Advancement.Builder)dev.neobridge.runtime.LateLink.stub(net.minecraft.advancements.Advancement.Builder.class, this, NeoForgeAdvancementProvider.NeoForgeAdvancementGenerator.class, "net/neoforged/neoforge/common/data/internal/NeoForgeAdvancementProvider$NeoForgeAdvancementGenerator", "findAndReplaceInHolder");
      }
      public final java.lang.String toString() {
         return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, NeoForgeAdvancementProvider.NeoForgeAdvancementGenerator.class, "net/neoforged/neoforge/common/data/internal/NeoForgeAdvancementProvider$NeoForgeAdvancementGenerator", "toString");
      }
      public final int hashCode() {
         return java.util.Objects.hash(this.vanillaProvider, this.criteriaReplacers);
      }
      public final boolean equals(java.lang.Object p0) {
         return p0 instanceof NeoForgeAdvancementGenerator other && java.util.Objects.equals(this.vanillaProvider, other.vanillaProvider) && java.util.Objects.equals(this.criteriaReplacers, other.criteriaReplacers);
      }
      public net.minecraft.data.advancements.AdvancementSubProvider vanillaProvider() {
         return (net.minecraft.data.advancements.AdvancementSubProvider)dev.neobridge.runtime.LateLink.stub(net.minecraft.data.advancements.AdvancementSubProvider.class, this, NeoForgeAdvancementProvider.NeoForgeAdvancementGenerator.class, "net/neoforged/neoforge/common/data/internal/NeoForgeAdvancementProvider$NeoForgeAdvancementGenerator", "vanillaProvider");
      }
      public java.util.List<java.util.function.BiFunction<net.minecraft.advancements.Criterion<?>, net.minecraft.core.HolderLookup.Provider, net.minecraft.advancements.Criterion<?>>> criteriaReplacers() {
         return (java.util.List<java.util.function.BiFunction<net.minecraft.advancements.Criterion<?>, net.minecraft.core.HolderLookup.Provider, net.minecraft.advancements.Criterion<?>>>)dev.neobridge.runtime.LateLink.stub(java.util.List.class, this, NeoForgeAdvancementProvider.NeoForgeAdvancementGenerator.class, "net/neoforged/neoforge/common/data/internal/NeoForgeAdvancementProvider$NeoForgeAdvancementGenerator", "criteriaReplacers");
      }
   }
}
