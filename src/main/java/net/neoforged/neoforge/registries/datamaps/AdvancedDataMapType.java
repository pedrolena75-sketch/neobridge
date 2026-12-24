package net.neoforged.neoforge.registries.datamaps;

public final class AdvancedDataMapType<R, T, VR extends net.neoforged.neoforge.registries.datamaps.DataMapValueRemover<R, T>> extends net.neoforged.neoforge.registries.datamaps.DataMapType<R, T> {
   private com.mojang.serialization.Codec<VR> remover;
   private net.neoforged.neoforge.registries.datamaps.DataMapValueMerger<R, T> merger;
   private AdvancedDataMapType(net.minecraft.resources.ResourceKey<net.minecraft.core.Registry<R>> p0, net.minecraft.resources.ResourceLocation p1, com.mojang.serialization.Codec<T> p2, com.mojang.serialization.Codec<T> p3, boolean p4, com.mojang.serialization.Codec<VR> p5, net.neoforged.neoforge.registries.datamaps.DataMapValueMerger<R, T> p6) {
      super((net.minecraft.resources.ResourceKey<net.minecraft.core.Registry<R>>)null, (net.minecraft.resources.ResourceLocation)null, (com.mojang.serialization.Codec<T>)null, (com.mojang.serialization.Codec<T>)null, false);
      this.remover = p5;
      this.merger = p6;
   }
   public com.mojang.serialization.Codec<VR> remover() {
      return (com.mojang.serialization.Codec<VR>)dev.neobridge.runtime.LateLink.stub(com.mojang.serialization.Codec.class, this, AdvancedDataMapType.class, "net/neoforged/neoforge/registries/datamaps/AdvancedDataMapType", "remover");
   }
   public net.neoforged.neoforge.registries.datamaps.DataMapValueMerger<R, T> merger() {
      return (net.neoforged.neoforge.registries.datamaps.DataMapValueMerger<R, T>)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.registries.datamaps.DataMapValueMerger.class, this, AdvancedDataMapType.class, "net/neoforged/neoforge/registries/datamaps/AdvancedDataMapType", "merger");
   }
   public static <T, R> net.neoforged.neoforge.registries.datamaps.AdvancedDataMapType.Builder<T, R, net.neoforged.neoforge.registries.datamaps.DataMapValueRemover.Default<T, R>> builder(net.minecraft.resources.ResourceLocation p0, net.minecraft.resources.ResourceKey<net.minecraft.core.Registry<R>> p1, com.mojang.serialization.Codec<T> p2) {
      return (net.neoforged.neoforge.registries.datamaps.AdvancedDataMapType.Builder<T, R, net.neoforged.neoforge.registries.datamaps.DataMapValueRemover.Default<T, R>>)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.registries.datamaps.AdvancedDataMapType.Builder.class, null, AdvancedDataMapType.class, "net/neoforged/neoforge/registries/datamaps/AdvancedDataMapType", "builder");
   }

   public final static class Builder<T, R, VR extends net.neoforged.neoforge.registries.datamaps.DataMapValueRemover<R, T>> extends net.neoforged.neoforge.registries.datamaps.DataMapType.Builder<T, R> {
      private com.mojang.serialization.Codec<VR> remover;
      private net.neoforged.neoforge.registries.datamaps.DataMapValueMerger<R, T> merger;
      Builder(net.minecraft.resources.ResourceKey<net.minecraft.core.Registry<R>> p0, net.minecraft.resources.ResourceLocation p1, com.mojang.serialization.Codec<T> p2) {
         super((net.minecraft.resources.ResourceKey<net.minecraft.core.Registry<R>>)null, (net.minecraft.resources.ResourceLocation)null, (com.mojang.serialization.Codec<T>)null);
      }
      public <VR1 extends net.neoforged.neoforge.registries.datamaps.DataMapValueRemover<R, T>> net.neoforged.neoforge.registries.datamaps.AdvancedDataMapType.Builder<T, R, VR1> remover(com.mojang.serialization.Codec<VR1> p0) {
         return (net.neoforged.neoforge.registries.datamaps.AdvancedDataMapType.Builder<T, R, VR1>)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.registries.datamaps.AdvancedDataMapType.Builder.class, this, AdvancedDataMapType.Builder.class, "net/neoforged/neoforge/registries/datamaps/AdvancedDataMapType$Builder", "remover");
      }
      public net.neoforged.neoforge.registries.datamaps.AdvancedDataMapType.Builder<T, R, VR> merger(net.neoforged.neoforge.registries.datamaps.DataMapValueMerger<R, T> p0) {
         return (net.neoforged.neoforge.registries.datamaps.AdvancedDataMapType.Builder<T, R, VR>)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.registries.datamaps.AdvancedDataMapType.Builder.class, this, AdvancedDataMapType.Builder.class, "net/neoforged/neoforge/registries/datamaps/AdvancedDataMapType$Builder", "merger");
      }
      public net.neoforged.neoforge.registries.datamaps.AdvancedDataMapType.Builder<T, R, VR> synced(com.mojang.serialization.Codec<T> p0, boolean p1) {
         return (net.neoforged.neoforge.registries.datamaps.AdvancedDataMapType.Builder<T, R, VR>)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.registries.datamaps.AdvancedDataMapType.Builder.class, this, AdvancedDataMapType.Builder.class, "net/neoforged/neoforge/registries/datamaps/AdvancedDataMapType$Builder", "synced");
      }
      public net.neoforged.neoforge.registries.datamaps.AdvancedDataMapType<R, T, VR> build() {
         return (net.neoforged.neoforge.registries.datamaps.AdvancedDataMapType<R, T, VR>)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.registries.datamaps.AdvancedDataMapType.class, this, AdvancedDataMapType.Builder.class, "net/neoforged/neoforge/registries/datamaps/AdvancedDataMapType$Builder", "build");
      }
   }
}
