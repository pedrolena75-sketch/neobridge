/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.network.codec;

import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import com.mojang.datafixers.util.Function7;
import io.netty.buffer.ByteBuf;
import java.util.function.Function;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.ChunkPos;

public final class NeoForgeStreamCodecs {
   public static final StreamCodec<FriendlyByteBuf, byte[]> UNBOUNDED_BYTE_ARRAY = new StreamCodec<>() {
      public byte[] decode(FriendlyByteBuf buf) {
         return buf.readByteArray();
      }

      public void encode(FriendlyByteBuf buf, byte[] data) {
         buf.writeByteArray(data);
      }
   };
   public static final StreamCodec<FriendlyByteBuf, ChunkPos> CHUNK_POS = new StreamCodec<>() {
      public ChunkPos decode(FriendlyByteBuf buf) {
         return buf.readChunkPos();
      }

      public void encode(FriendlyByteBuf buf, ChunkPos pos) {
         buf.writeChunkPos(pos);
      }
   };

   private NeoForgeStreamCodecs() {
   }

   /** Resolve o codec so na primeira utilizacao (codecs que dependem uns dos outros). */
   public static <B, V> StreamCodec<B, V> lazy(java.util.function.Supplier<StreamCodec<B, V>> streamCodecSupplier) {
      java.util.function.Supplier<StreamCodec<B, V>> delegate = com.google.common.base.Suppliers.memoize(streamCodecSupplier::get);
      return new StreamCodec<>() {
         @Override
         public void encode(B buf, V value) {
            delegate.get().encode(buf, value);
         }

         @Override
         public V decode(B buf) {
            return delegate.get().decode(buf);
         }
      };
   }

   public static <B extends FriendlyByteBuf, V extends Enum<V>> StreamCodec<B, V> enumCodec(Class<V> enumClass) {
      return new StreamCodec<>() {
         public V decode(B buf) {
            return buf.readEnum(enumClass);
         }

         public void encode(B buf, V value) {
            buf.writeEnum(value);
         }
      };
   }

   public static StreamCodec<FriendlyByteBuf, String> lenientUtf8(int maxLength) {
      return new StreamCodec<>() {
         public String decode(FriendlyByteBuf buf) {
            return buf.readUtf(maxLength);
         }

         public void encode(FriendlyByteBuf buf, String value) {
            buf.writeUtf(value, maxLength);
         }
      };
   }

   public static <B extends ByteBuf, C, T1, T2, T3, T4, T5, T6, T7> StreamCodec<B, C> composite(
      StreamCodec<? super B, T1> codec1,
      Function<C, T1> getter1,
      StreamCodec<? super B, T2> codec2,
      Function<C, T2> getter2,
      StreamCodec<? super B, T3> codec3,
      Function<C, T3> getter3,
      StreamCodec<? super B, T4> codec4,
      Function<C, T4> getter4,
      StreamCodec<? super B, T5> codec5,
      Function<C, T5> getter5,
      StreamCodec<? super B, T6> codec6,
      Function<C, T6> getter6,
      StreamCodec<? super B, T7> codec7,
      Function<C, T7> getter7,
      Function7<T1, T2, T3, T4, T5, T6, T7, C> factory
   ) {
      return new StreamCodec<>() {
         public C decode(B buf) {
            return factory.apply(codec1.decode(buf), codec2.decode(buf), codec3.decode(buf), codec4.decode(buf), codec5.decode(buf), codec6.decode(buf), codec7.decode(buf));
         }

         public void encode(B buf, C value) {
            codec1.encode(buf, getter1.apply(value));
            codec2.encode(buf, getter2.apply(value));
            codec3.encode(buf, getter3.apply(value));
            codec4.encode(buf, getter4.apply(value));
            codec5.encode(buf, getter5.apply(value));
            codec6.encode(buf, getter6.apply(value));
            codec7.encode(buf, getter7.apply(value));
         }
      };
   }

    /**
     * Creates a stream codec to encode and decode a {@link ResourceKey} that identifies a registry.
     */
    public static <B extends FriendlyByteBuf> StreamCodec<B, ResourceKey<? extends Registry<?>>> registryKey() {
        return new StreamCodec<>() {
            @Override
            public ResourceKey<? extends Registry<?>> decode(B buf) {
                return ResourceKey.createRegistryKey(buf.readResourceLocation());
            }

            @Override
            public void encode(B buf, ResourceKey<? extends Registry<?>> value) {
                buf.writeResourceLocation(value.location());
            }
        };
    }

    /**
     * Similar to {@link StreamCodec#unit(Object)}, but without checks for the value to be encoded.
     */
    public static <B, V> StreamCodec<B, V> uncheckedUnit(final V defaultValue) {
        return new StreamCodec<>() {
            @Override
            public V decode(B buf) {
                return defaultValue;
            }

            @Override
            public void encode(B buf, V value) {}
        };
    }

   // no NeoBridge os dois lados falam sempre o formato do NeoForge
   public static <V> StreamCodec<RegistryFriendlyByteBuf, V> connectionAware(
      StreamCodec<? super RegistryFriendlyByteBuf, V> neoForgeCodec, StreamCodec<? super RegistryFriendlyByteBuf, V> otherCodec
   ) {
      return neoForgeCodec.<RegistryFriendlyByteBuf>cast();
   }
}
