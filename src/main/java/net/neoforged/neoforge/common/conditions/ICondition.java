package net.neoforged.neoforge.common.conditions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public interface ICondition {
   Codec<ICondition> CODEC = Codec.lazyInitialized(
      () -> NeoForgeRegistries.CONDITION_SERIALIZERS.byNameCodec().dispatch("type", ICondition::codec, codec -> codec)
   );
   Codec<List<ICondition>> LIST_CODEC = CODEC.listOf();

   static <V, T> Optional<T> getConditionally(Codec<T> codec, DynamicOps<V> ops, V element) {
      return getWithConditionalCodec(ConditionalOps.createConditionalCodec(codec), ops, element);
   }

   static <V, T> Optional<T> getWithConditionalCodec(Codec<Optional<T>> codec, DynamicOps<V> ops, V elements) {
      return codec.parse(ops, elements).getOrThrow();
   }

   static <V, T> Optional<WithConditions<T>> getWithWithConditionsCodec(Codec<Optional<WithConditions<T>>> codec, DynamicOps<V> ops, V elements) {
      return codec.parse(ops, elements).getOrThrow();
   }

   static boolean conditionsMatched(DynamicOps<?> ops, Dynamic<?> conditions) {
      return true;
   }

   boolean test(ICondition.IContext context);

   /** A assinatura do Forge 1.21.1. O ForgeJars da a uma condicao de um mod Forge o metodo de cima, que chama este. */
   default boolean test(ICondition.IContext context, DynamicOps<?> ops) {
      return this.test(context);
   }

   MapCodec<? extends ICondition> codec();

   interface IContext {
      ICondition.IContext EMPTY = new ICondition.IContext() {
         @Override
         public <T> Map<ResourceLocation, Collection<Holder<T>>> getAllTags(ResourceKey<? extends Registry<T>> registry) {
            return Map.of();
         }
      };
      /** Ainda nao ha tags: quem perguntar por elas fica a saber (ver ConditionalJson). */
      ICondition.IContext TAGS_INVALID = new ICondition.IContext() {
         @Override
         public <T> Map<ResourceLocation, Collection<Holder<T>>> getAllTags(ResourceKey<? extends Registry<T>> registry) {
            throw new UnsupportedOperationException("As tags ainda nao foram carregadas");
         }
      };

      default <T> boolean isTagLoaded(TagKey<T> key) {
         return !this.getTag(key).isEmpty();
      }

      default <T> Collection<Holder<T>> getTag(TagKey<T> key) {
         return this.getAllTags(key.registry()).getOrDefault(key.location(), List.of());
      }

      <T> Map<ResourceLocation, Collection<Holder<T>>> getAllTags(ResourceKey<? extends Registry<T>> registry);
   }
}
