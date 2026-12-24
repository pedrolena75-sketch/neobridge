package net.neoforged.neoforge.common;

public class LenientUnboundedMapCodec<K, V> implements com.mojang.serialization.codecs.BaseMapCodec<K, V>, com.mojang.serialization.Codec<java.util.Map<K, V>> {
   private static final org.slf4j.Logger LOGGER = null;
   private com.mojang.serialization.Codec<K> keyCodec;
   private com.mojang.serialization.Codec<V> elementCodec;
   public LenientUnboundedMapCodec(com.mojang.serialization.Codec<K> p0, com.mojang.serialization.Codec<V> p1) {
      this.keyCodec = p0;
      this.elementCodec = p1;
   }
   public com.mojang.serialization.Codec<K> keyCodec() {
      return (com.mojang.serialization.Codec<K>)dev.neobridge.runtime.LateLink.stub(com.mojang.serialization.Codec.class, this, LenientUnboundedMapCodec.class, "net/neoforged/neoforge/common/LenientUnboundedMapCodec", "keyCodec");
   }
   public com.mojang.serialization.Codec<V> elementCodec() {
      return (com.mojang.serialization.Codec<V>)dev.neobridge.runtime.LateLink.stub(com.mojang.serialization.Codec.class, this, LenientUnboundedMapCodec.class, "net/neoforged/neoforge/common/LenientUnboundedMapCodec", "elementCodec");
   }
   public <T> com.mojang.serialization.DataResult<java.util.Map<K, V>> decode(com.mojang.serialization.DynamicOps<T> p0, com.mojang.serialization.MapLike<T> p1) {
      return (com.mojang.serialization.DataResult<java.util.Map<K, V>>)dev.neobridge.runtime.LateLink.stub(com.mojang.serialization.DataResult.class, this, LenientUnboundedMapCodec.class, "net/neoforged/neoforge/common/LenientUnboundedMapCodec", "decode");
   }
   public <T> com.mojang.serialization.DataResult<com.mojang.datafixers.util.Pair<java.util.Map<K, V>, T>> decode(com.mojang.serialization.DynamicOps<T> p0, T p1) {
      return (com.mojang.serialization.DataResult<com.mojang.datafixers.util.Pair<java.util.Map<K, V>, T>>)dev.neobridge.runtime.LateLink.stub(com.mojang.serialization.DataResult.class, this, LenientUnboundedMapCodec.class, "net/neoforged/neoforge/common/LenientUnboundedMapCodec", "decode");
   }
   public <T> com.mojang.serialization.DataResult<T> encode(java.util.Map<K, V> p0, com.mojang.serialization.DynamicOps<T> p1, T p2) {
      return (com.mojang.serialization.DataResult<T>)dev.neobridge.runtime.LateLink.stub(com.mojang.serialization.DataResult.class, this, LenientUnboundedMapCodec.class, "net/neoforged/neoforge/common/LenientUnboundedMapCodec", "encode");
   }
   public boolean equals(java.lang.Object p0) {
      return false;
   }
   public int hashCode() {
      return 0;
   }
   public java.lang.String toString() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, LenientUnboundedMapCodec.class, "net/neoforged/neoforge/common/LenientUnboundedMapCodec", "toString");
   }
}
