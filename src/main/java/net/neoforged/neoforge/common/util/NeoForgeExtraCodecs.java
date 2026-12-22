package net.neoforged.neoforge.common.util;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Stream;

public final class NeoForgeExtraCodecs {
   private NeoForgeExtraCodecs() {
   }

   public static <T> MapCodec<T> optionalFieldAlwaysWrite(Codec<T> codec, String name, T defaultValue) {
      return codec.optionalFieldOf(name).xmap(o -> o.orElse(defaultValue), Optional::of);
   }

   public static <T> Codec<T> withAlternative(Codec<T> codec, Codec<T> alternative) {
      return Codec.withAlternative(codec, alternative);
   }

   public static <T> MapCodec<T> withAlternative(MapCodec<T> codec, MapCodec<T> alternative) {
      return Codec.mapEither(codec, alternative).xmap(e -> e.map(Function.identity(), Function.identity()), Either::left);
   }

   public static <T> Codec<Set<T>> setOf(Codec<T> codec) {
      return codec.listOf().xmap(Set::copyOf, java.util.List::copyOf);
   }

   public static <A, E, B> MapCodec<Either<E, B>> dispatchMapOrElse(
      Codec<A> typeCodec, Function<? super E, ? extends A> type, Function<? super A, ? extends MapCodec<? extends E>> codec, MapCodec<B> fallbackCodec
   ) {
      MapCodec<E> dispatchCodec = typeCodec.dispatchMap(type, codec);
      return new MapCodec<>() {
         @Override
         public <T> Stream<T> keys(DynamicOps<T> ops) {
            return Stream.<T>concat(dispatchCodec.keys(ops), fallbackCodec.keys(ops)).distinct();
         }

         @Override
         public <T> DataResult<Either<E, B>> decode(DynamicOps<T> ops, MapLike<T> input) {
            return input.get("type") != null ? dispatchCodec.decode(ops, input).map(Either::left) : fallbackCodec.decode(ops, input).map(Either::right);
         }

         @Override
         public <T> RecordBuilder<T> encode(Either<E, B> input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
            return input.map(dispatched -> dispatchCodec.encode(dispatched, ops, prefix), fallback -> fallbackCodec.encode(fallback, ops, prefix));
         }
      };
   }

   public static <F, S> MapCodec<Either<F, S>> xor(MapCodec<F> first, MapCodec<S> second) {
      return new MapCodec<>() {
         @Override
         public <T> Stream<T> keys(DynamicOps<T> ops) {
            return Stream.<T>concat(first.keys(ops), second.keys(ops)).distinct();
         }

         @Override
         public <T> DataResult<Either<F, S>> decode(DynamicOps<T> ops, MapLike<T> input) {
            DataResult<Either<F, S>> firstResult = first.decode(ops, input).map(Either::left);
            DataResult<Either<F, S>> secondResult = second.decode(ops, input).map(Either::right);
            Optional<Either<F, S>> firstValue = firstResult.result();
            Optional<Either<F, S>> secondValue = secondResult.result();
            if (firstValue.isPresent() && secondValue.isPresent()) {
               return DataResult.error(() -> "Both alternatives read successfully, cannot pick the correct one", firstValue.get());
            } else if (firstValue.isPresent()) {
               return firstResult;
            }

            return secondValue.isPresent() ? secondResult : firstResult.apply2((x, y) -> y, secondResult);
         }

         @Override
         public <T> RecordBuilder<T> encode(Either<F, S> input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
            return input.map(x -> first.encode(x, ops, prefix), x -> second.encode(x, ops, prefix));
         }
      };
   }

   public static <T> MapCodec<T> aliasedFieldOf(Codec<T> codec, String... names) {
      MapCodec<T> result = codec.fieldOf(names[0]);
      for (int i = 1; i < names.length; i++) {
         result = withAlternative(result, codec.fieldOf(names[i]));
      }

      return result;
   }
}
