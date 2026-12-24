package net.neoforged.neoforge.common.extensions;

public interface IFriendlyByteBufExtension {
   public default <T> void writeObjectCollection(java.util.Collection<T> p0, java.util.function.BiConsumer<T, net.minecraft.network.FriendlyByteBuf> p1) {
   }
   public default <T> T[] readArray(java.util.function.IntFunction<T[]> p0, net.minecraft.network.codec.StreamDecoder<? super net.minecraft.network.FriendlyByteBuf, T> p1) {
      return (T[])dev.neobridge.runtime.LateLink.stub(Object[].class, this, IFriendlyByteBufExtension.class, "net/neoforged/neoforge/common/extensions/IFriendlyByteBufExtension", "readArray");
   }
   public default <T> net.minecraft.network.FriendlyByteBuf writeArray(T[] p0, net.minecraft.network.codec.StreamEncoder<? super net.minecraft.network.FriendlyByteBuf, T> p1) {
      return (net.minecraft.network.FriendlyByteBuf)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.FriendlyByteBuf.class, this, IFriendlyByteBufExtension.class, "net/neoforged/neoforge/common/extensions/IFriendlyByteBufExtension", "writeArray");
   }
   public default net.minecraft.network.FriendlyByteBuf writeByte(byte p0) {
      return (net.minecraft.network.FriendlyByteBuf)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.FriendlyByteBuf.class, this, IFriendlyByteBufExtension.class, "net/neoforged/neoforge/common/extensions/IFriendlyByteBufExtension", "writeByte");
   }
   public default <K, V> java.util.Map<K, V> readMap(net.minecraft.network.codec.StreamDecoder<? super net.minecraft.network.FriendlyByteBuf, K> p0, java.util.function.BiFunction<net.minecraft.network.FriendlyByteBuf, K, V> p1) {
      return (java.util.Map<K, V>)dev.neobridge.runtime.LateLink.stub(java.util.Map.class, this, IFriendlyByteBufExtension.class, "net/neoforged/neoforge/common/extensions/IFriendlyByteBufExtension", "readMap");
   }
   public default <K, V> void writeMap(java.util.Map<K, V> p0, net.minecraft.network.codec.StreamEncoder<? super net.minecraft.network.FriendlyByteBuf, K> p1, org.apache.commons.lang3.function.TriConsumer<net.minecraft.network.FriendlyByteBuf, K, V> p2) {
   }
}
