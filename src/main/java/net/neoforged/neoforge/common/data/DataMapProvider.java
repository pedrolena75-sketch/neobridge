package net.neoforged.neoforge.common.data;

import java.util.concurrent.CompletableFuture;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.registries.datamaps.DataMapType;

public abstract class DataMapProvider implements DataProvider {
   protected final CompletableFuture<HolderLookup.Provider> lookupProvider;

   protected DataMapProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider) {
      this.lookupProvider = lookupProvider;
   }

   protected abstract void gather();

   public <T, R> DataMapProvider.Builder<T, R> builder(DataMapType<R, T> type) {
      return new DataMapProvider.Builder<>(type);
   }

   @Override
   public CompletableFuture<?> run(CachedOutput cache) {
      throw ExistingFileHelper.unsupported();
   }

   @Override
   public String getName() {
      return "Data Maps";
   }

   public static class Builder<T, R> {
      private final DataMapType<R, T> type;

      public Builder(DataMapType<R, T> type) {
         this.type = type;
      }

      public DataMapProvider.Builder<T, R> add(ResourceKey<R> key, T value, boolean replace, ICondition... conditions) {
         return this;
      }

      public DataMapProvider.Builder<T, R> add(ResourceLocation id, T value, boolean replace, ICondition... conditions) {
         return this;
      }

      public DataMapProvider.Builder<T, R> add(Holder<R> object, T value, boolean replace, ICondition... conditions) {
         return this;
      }

      public DataMapProvider.Builder<T, R> add(TagKey<R> tag, T value, boolean replace, ICondition... conditions) {
         return this;
      }

      public DataMapProvider.Builder<T, R> replace(boolean replace) {
         return this;
      }
   }
}
