package net.neoforged.neoforge.registries;

public interface IRegistryExtension<T> {
   public abstract boolean doesSync();
   public abstract int getMaxId();
   public abstract void addCallback(net.neoforged.neoforge.registries.callback.RegistryCallback<T> p0);
   public default <C extends net.neoforged.neoforge.registries.callback.RegistryCallback<T>> void addCallback(java.lang.Class<C> p0, C p1) {
   }
   public abstract void addAlias(net.minecraft.resources.ResourceLocation p0, net.minecraft.resources.ResourceLocation p1);
   public abstract net.minecraft.resources.ResourceLocation resolve(net.minecraft.resources.ResourceLocation p0);
   public abstract net.minecraft.resources.ResourceKey<T> resolve(net.minecraft.resources.ResourceKey<T> p0);
   public abstract int getId(net.minecraft.resources.ResourceKey<T> p0);
   public abstract int getId(net.minecraft.resources.ResourceLocation p0);
   public abstract boolean containsValue(T p0);
   public abstract <A> A getData(net.neoforged.neoforge.registries.datamaps.DataMapType<T, A> p0, net.minecraft.resources.ResourceKey<T> p1);
   public abstract <A> java.util.Map<net.minecraft.resources.ResourceKey<T>, A> getDataMap(net.neoforged.neoforge.registries.datamaps.DataMapType<T, A> p0);
}
