package net.neoforged.neoforge.common.data;

import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;

public abstract class GlobalLootModifierProvider implements DataProvider {
   private final String modid;

   public GlobalLootModifierProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries, String modid) {
      this.modid = modid;
   }

   protected abstract void start();

   protected <T extends IGlobalLootModifier> void add(String modifier, T instance) {
   }

   protected <T extends IGlobalLootModifier> void add(String modifier, T instance, net.neoforged.neoforge.common.conditions.ICondition... conditions) {
   }

   protected <T extends IGlobalLootModifier> void add(String modifier, T instance, java.util.List<net.neoforged.neoforge.common.conditions.ICondition> conditions) {
   }

   @Override
   public CompletableFuture<?> run(CachedOutput cache) {
      throw ExistingFileHelper.unsupported();
   }

   @Override
   public String getName() {
      return "Global Loot Modifiers : " + this.modid;
   }
}
