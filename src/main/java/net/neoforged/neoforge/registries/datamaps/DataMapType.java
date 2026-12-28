package net.neoforged.neoforge.registries.datamaps;

import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

public class DataMapType<R, T> {
   private final ResourceKey<Registry<R>> registryKey;
   private final ResourceLocation id;
   private final Codec<T> codec;
   private final Codec<T> networkCodec;
   private final boolean mandatorySync;

   protected DataMapType(ResourceKey<Registry<R>> registryKey, ResourceLocation id, Codec<T> codec, Codec<T> networkCodec, boolean mandatorySync) {
      this.registryKey = registryKey;
      this.id = id;
      this.codec = codec;
      this.networkCodec = networkCodec;
      this.mandatorySync = mandatorySync;
   }

   public static <T, R> DataMapType.Builder<T, R> builder(ResourceLocation id, ResourceKey<Registry<R>> registry, Codec<T> codec) {
      return new DataMapType.Builder<>(registry, id, codec);
   }

   public ResourceKey<Registry<R>> registryKey() {
      return this.registryKey;
   }

   public ResourceLocation id() {
      return this.id;
   }

   public Codec<T> codec() {
      return this.codec;
   }

   public Codec<T> networkCodec() {
      return this.networkCodec;
   }

   public boolean mandatorySync() {
      return this.mandatorySync;
   }

   @Override
   public String toString() {
      return "DataMapType[" + this.id + " em " + this.registryKey.location() + "]";
   }

   public static class Builder<T, R> {
      protected final ResourceKey<Registry<R>> registryKey;
      protected final ResourceLocation id;
      protected final Codec<T> codec;
      protected Codec<T> networkCodec;
      protected boolean mandatory;

      Builder(ResourceKey<Registry<R>> registryKey, ResourceLocation id, Codec<T> codec) {
         this.registryKey = registryKey;
         this.id = id;
         this.codec = codec;
      }

      public DataMapType.Builder<T, R> synced(Codec<T> networkCodec, boolean mandatory) {
         this.networkCodec = networkCodec;
         this.mandatory = mandatory;
         return this;
      }

      public DataMapType<R, T> build() {
         return new DataMapType<>(this.registryKey, this.id, this.codec, this.networkCodec, this.mandatory);
      }
   }
}
