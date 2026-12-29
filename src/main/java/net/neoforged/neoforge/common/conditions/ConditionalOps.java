/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common.conditions;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import java.util.List;
import java.util.Optional;
import net.minecraft.resources.RegistryOps;
import net.minecraft.util.ExtraCodecs;

/**
 * Como no NeoForge: RegistryOps com o contexto das condicoes, mais os codecs que respeitam o campo
 * "neoforge:conditions" (elementos com condicao falsa viram Optional.empty()).
 */
public class ConditionalOps<T> extends RegistryOps<T> {
   public static final String DEFAULT_CONDITIONS_KEY = "neoforge:conditions";
   private final ICondition.IContext context;

   public ConditionalOps(RegistryOps<T> ops, ICondition.IContext context) {
      super(ops.delegate, ops.lookupProvider);
      this.context = context;
   }

   public ICondition.IContext context() {
      return this.context;
   }

   /** Contexto das condicoes do ops atual (vazio fora de um ConditionalOps). */
   public static MapCodec<ICondition.IContext> retrieveContext() {
      return ExtraCodecs.retrieveContext(ops -> DataResult.success(contextOf(ops)));
   }

   private static ICondition.IContext contextOf(DynamicOps<?> ops) {
      return ops instanceof ConditionalOps<?> c ? c.context : ICondition.IContext.EMPTY;
   }

   public static <T> Codec<Optional<T>> createConditionalCodec(Codec<T> ownerCodec) {
      return createConditionalCodec(ownerCodec, DEFAULT_CONDITIONS_KEY);
   }

   public static <T> Codec<Optional<T>> createConditionalCodec(Codec<T> ownerCodec, String conditionalsKey) {
      return createConditionalCodecWithConditions(ownerCodec, conditionalsKey).xmap(o -> o.map(WithConditions::carrier), o -> o.map(WithConditions::new));
   }

   public static <T> Codec<Optional<WithConditions<T>>> createConditionalCodecWithConditions(Codec<T> ownerCodec) {
      return createConditionalCodecWithConditions(ownerCodec, DEFAULT_CONDITIONS_KEY);
   }

   public static <T> Codec<Optional<WithConditions<T>>> createConditionalCodecWithConditions(Codec<T> ownerCodec, String conditionalsKey) {
      return Codec.of(new com.mojang.serialization.Encoder<Optional<WithConditions<T>>>() {
         @Override
         public <V> DataResult<V> encode(Optional<WithConditions<T>> input, DynamicOps<V> ops, V prefix) {
            if (input.isEmpty()) {
               return DataResult.success(ops.emptyMap());
            }

            WithConditions<T> value = input.get();
            DataResult<V> encoded = ownerCodec.encode(value.carrier(), ops, prefix);
            if (value.conditions().isEmpty()) {
               return encoded;
            }

            return encoded.flatMap(
               map -> ICondition.LIST_CODEC.encodeStart(ops, value.conditions()).flatMap(c -> ops.mergeToMap(map, ops.createString(conditionalsKey), c))
            );
         }
      }, new com.mojang.serialization.Decoder<Optional<WithConditions<T>>>() {
         @Override
         public <V> DataResult<Pair<Optional<WithConditions<T>>, V>> decode(DynamicOps<V> ops, V input) {
            DataResult<MapLike<V>> map = ops.getMap(input);
            List<ICondition> conditions = List.of();
            if (map.isSuccess()) {
               V raw = map.getOrThrow().get(conditionalsKey);
               if (raw != null) {
                  DataResult<List<ICondition>> parsed = ICondition.LIST_CODEC.parse(ops, raw);
                  if (parsed.isError()) {
                     return DataResult.success(Pair.of(Optional.empty(), input));
                  }

                  conditions = parsed.getOrThrow();
                  ICondition.IContext context = contextOf(ops);
                  for (ICondition c : conditions) {
                     if (!c.test(context)) {
                        return DataResult.success(Pair.of(Optional.empty(), input));
                     }
                  }
               }
            }

            List<ICondition> finalConditions = conditions;
            return ownerCodec.decode(ops, input).map(p -> p.mapFirst(v -> Optional.of(new WithConditions<>(finalConditions, v))));
         }
      });
   }
}
