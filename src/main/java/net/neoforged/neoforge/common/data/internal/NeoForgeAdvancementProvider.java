package net.neoforged.neoforge.common.data.internal;

public class NeoForgeAdvancementProvider extends net.neoforged.neoforge.common.data.AdvancementProvider {
   public NeoForgeAdvancementProvider(net.minecraft.data.PackOutput p0, java.util.concurrent.CompletableFuture<net.minecraft.core.HolderLookup.Provider> p1, net.neoforged.neoforge.common.data.ExistingFileHelper p2) {
      super((net.minecraft.data.PackOutput)null, (java.util.concurrent.CompletableFuture<net.minecraft.core.HolderLookup.Provider>)null, (net.neoforged.neoforge.common.data.ExistingFileHelper)null, (java.util.List<net.neoforged.neoforge.common.data.AdvancementProvider.AdvancementGenerator>)null);
   }
   private static java.util.List<net.neoforged.neoforge.common.data.AdvancementProvider.AdvancementGenerator> getVanillaAdvancementProviders(net.minecraft.data.PackOutput p0, java.util.concurrent.CompletableFuture<net.minecraft.core.HolderLookup.Provider> p1) {
      return null;
   }
   private static java.util.function.BiFunction<net.minecraft.advancements.Criterion<?>, net.minecraft.core.HolderLookup.Provider, net.minecraft.advancements.Criterion<?>> replaceMatchToolCriteria(net.neoforged.neoforge.common.ItemAbility p0, net.minecraft.world.level.ItemLike... p1) {
      return null;
   }
   private static java.util.function.BiFunction<net.minecraft.advancements.Criterion<?>, net.minecraft.core.HolderLookup.Provider, net.minecraft.advancements.Criterion<?>> replaceInteractCriteria(net.minecraft.advancements.critereon.ItemPredicate p0, net.minecraft.world.level.ItemLike... p1) {
      return null;
   }
   private static boolean predicateMatches(net.minecraft.advancements.critereon.ItemPredicate p0, net.minecraft.world.level.ItemLike... p1) {
      return false;
   }
   private static java.util.function.BiFunction<net.minecraft.advancements.Criterion<?>, net.minecraft.core.HolderLookup.Provider, net.minecraft.advancements.Criterion<?>> replaceWearingPredicate(net.minecraft.advancements.critereon.EntitySubPredicate p0, java.util.function.Predicate<net.minecraft.advancements.critereon.EntityEquipmentPredicate> p1) {
      return null;
   }
   private static java.util.function.BiFunction<net.minecraft.advancements.Criterion<?>, net.minecraft.core.HolderLookup.Provider, net.minecraft.advancements.Criterion<?>> replacePlayerPredicate(java.util.function.UnaryOperator<net.minecraft.world.level.storage.loot.predicates.LootItemCondition> p0, java.util.function.Predicate<net.minecraft.world.level.storage.loot.predicates.LootItemCondition> p1) {
      return null;
   }
   private static <T extends net.minecraft.advancements.critereon.SimpleCriterionTrigger.SimpleInstance> net.minecraft.advancements.Criterion<T> replacePlayerPredicate(net.minecraft.advancements.Criterion<T> p0, net.minecraft.advancements.critereon.ContextAwarePredicate p1, net.minecraft.core.HolderLookup.Provider p2) {
      return null;
   }
   private static net.minecraft.advancements.critereon.ContextAwarePredicate replaceConditions(net.minecraft.advancements.critereon.ContextAwarePredicate p0, java.util.function.UnaryOperator<net.minecraft.world.level.storage.loot.predicates.LootItemCondition> p1, java.util.function.Predicate<net.minecraft.world.level.storage.loot.predicates.LootItemCondition> p2) {
      return null;
   }
   private static <T, C> T getPrivateValue(java.lang.Class<C> p0, C p1, java.lang.String p2) {
      return null;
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
         return null;
      }
      public final java.lang.String toString() {
         return null;
      }
      public final int hashCode() {
         return 0;
      }
      public final boolean equals(java.lang.Object p0) {
         return false;
      }
      public net.minecraft.data.advancements.AdvancementSubProvider vanillaProvider() {
         return null;
      }
      public java.util.List<java.util.function.BiFunction<net.minecraft.advancements.Criterion<?>, net.minecraft.core.HolderLookup.Provider, net.minecraft.advancements.Criterion<?>>> criteriaReplacers() {
         return null;
      }
   }
}
