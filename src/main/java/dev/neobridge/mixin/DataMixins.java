package dev.neobridge.mixin;

import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import dev.neobridge.compat.VanillaStatics;
import dev.neobridge.ext.RemovedTag;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.resources.HolderSetCodec;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagEntry;
import net.minecraft.tags.TagLoader;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.holdersets.ICustomHolderSet;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** O que os datapacks do NeoForge podem dizer a mais do que os do jogo. */
public final class DataMixins {
   private DataMixins() {
   }

   /**
    * O Forge traz as etiquetas forge:..., com o que nas c: tem quase o mesmo nome (forge:string, c:strings). Com mods Forge
    * instalados, cada etiqueta c: passa a existir tambem com esses nomes, junta ao que os mods la puserem.
    */
   @Mixin(TagLoader.class)
   public abstract static class ForgeTags {
      @Inject(method = "build(Ljava/util/Map;)Ljava/util/Map;", at = @At("HEAD"))
      private void neobridge$forgeNames(java.util.Map<ResourceLocation, List<TagLoader.EntryWithSource>> tags, CallbackInfoReturnable<java.util.Map<?, ?>> cir) {
         if (!dev.neobridge.loader.ForgeNames.used) {
            return;
         }

         for (ResourceLocation id : List.copyOf(tags.keySet())) {
            if (id.getNamespace().equals("c")) {
               String path = id.getPath();
               int cut = path.indexOf('/');
               String first = cut < 0 ? path : path.substring(0, cut);
               TagLoader.EntryWithSource entry = new TagLoader.EntryWithSource(TagEntry.optionalTag(id), "neobridge");
               tags.computeIfAbsent(ResourceLocation.fromNamespaceAndPath("forge", path), k -> new ArrayList<>()).add(entry);
               if (first.endsWith("s") && !first.endsWith("ss")) {
                  String one = first.substring(0, first.length() - 1) + path.substring(first.length());
                  tags.computeIfAbsent(ResourceLocation.fromNamespaceAndPath("forge", one), k -> new ArrayList<>()).add(entry);
               }
            }
         }
      }
   }

   @Mixin(TagEntry.class)
   public abstract static class TagRemoval implements RemovedTag {
      @Shadow
      @Final
      private ResourceLocation id;
      @Shadow
      @Final
      private boolean tag;
      @Unique
      private boolean neobridge$removes;

      @Override
      public boolean neobridge$removes() {
         return this.neobridge$removes;
      }

      @Override
      public TagEntry neobridge$asRemoval() {
         TagEntry entry = this.tag ? TagEntry.optionalTag(this.id) : TagEntry.optionalElement(this.id);
         ((TagRemoval)(Object)entry).neobridge$removes = true;
         return entry;
      }
   }

   /** O "remove" dos ficheiros de etiquetas, que o jogo ignora. */
   @Mixin(TagLoader.class)
   public abstract static class TagRemovals<T> {
      @ModifyExpressionValue(method = "load", at = @At(value = "INVOKE", target = "Lcom/google/gson/JsonParser;parseReader(Ljava/io/Reader;)Lcom/google/gson/JsonElement;", remap = false))
      private JsonElement neobridge$json(JsonElement json, @Share("json") LocalRef<JsonElement> file) {
         if (RemovedTag.FABRIC_REMOVES && json instanceof JsonObject object && object.get("remove") instanceof JsonArray remove) {
            JsonArray all = object.get("fabric:remove") instanceof JsonArray fabric ? fabric : new JsonArray();
            all.addAll(remove);
            object.add("fabric:remove", all);
         } else {
            file.set(json);
         }

         return json;
      }

      @ModifyExpressionValue(method = "load", at = @At(value = "INVOKE", target = "Lnet/minecraft/tags/TagFile;entries()Ljava/util/List;"))
      private List<TagEntry> neobridge$withRemovals(List<TagEntry> entries, @Share("json") LocalRef<JsonElement> file) {
         JsonElement remove = file.get() instanceof JsonObject json ? json.get("remove") : null;
         file.set(null);
         if (remove == null) {
            return entries;
         }

         List<TagEntry> all = new ArrayList<>(entries);
         TagEntry.CODEC.listOf().parse(JsonOps.INSTANCE, remove).getOrThrow().forEach(entry -> all.add(((RemovedTag)entry).neobridge$asRemoval()));
         return all;
      }

      // o jogo junta num ImmutableSet.Builder, de onde nao se tira nada: so as etiquetas com "remove" usam outro conjunto
      @Inject(method = "build(Lnet/minecraft/tags/TagEntry$Lookup;Ljava/util/List;)Lcom/mojang/datafixers/util/Either;", at = @At("HEAD"))
      private void neobridge$start(
         TagEntry.Lookup<T> lookup, List<TagLoader.EntryWithSource> entries, CallbackInfoReturnable<Either<Collection<TagLoader.EntryWithSource>, Collection<T>>> cir,
         @Share("set") LocalRef<LinkedHashSet<T>> set
      ) {
         if (entries.stream().anyMatch(e -> ((RemovedTag)e.entry()).neobridge$removes())) {
            set.set(new LinkedHashSet<>());
         }
      }

      @WrapOperation(
         method = "build(Lnet/minecraft/tags/TagEntry$Lookup;Ljava/util/List;)Lcom/mojang/datafixers/util/Either;",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/tags/TagEntry;build(Lnet/minecraft/tags/TagEntry$Lookup;Ljava/util/function/Consumer;)Z")
      )
      private boolean neobridge$remove(TagEntry entry, TagEntry.Lookup<T> lookup, Consumer<T> add, Operation<Boolean> original, @Share("set") LocalRef<LinkedHashSet<T>> set) {
         LinkedHashSet<T> own = set.get();
         return original.call(entry, lookup, own == null ? add : ((RemovedTag)entry).neobridge$removes() ? (Consumer<T>)own::remove : (Consumer<T>)own::add);
      }

      @ModifyExpressionValue(
         method = "build(Lnet/minecraft/tags/TagEntry$Lookup;Ljava/util/List;)Lcom/mojang/datafixers/util/Either;",
         at = @At(value = "INVOKE", target = "Lcom/google/common/collect/ImmutableSet$Builder;build()Lcom/google/common/collect/ImmutableSet;", remap = false)
      )
      private ImmutableSet<T> neobridge$finish(ImmutableSet<T> built, @Share("set") LocalRef<LinkedHashSet<T>> set) {
         return set.get() == null ? built : ImmutableSet.copyOf(set.get());
      }
   }

   /** {"type": "neoforge:any|and|or|not"} nos datapacks, onde o jogo so aceita uma etiqueta ou uma lista. */
   @Mixin(HolderSetCodec.class)
   public abstract static class CustomSets<E> {
      @Shadow
      @Final
      private ResourceKey<? extends Registry<E>> registryKey;
      @Unique
      private Codec<ICustomHolderSet<E>> neobridge$custom;

      @Inject(method = "<init>", at = @At("TAIL"))
      private void neobridge$make(ResourceKey<? extends Registry<E>> key, Codec<Holder<E>> element, boolean onlyList, CallbackInfo ci) {
         this.neobridge$custom = Codec.lazyInitialized(() -> NeoForgeRegistries.HOLDER_SET_TYPES.byNameCodec().dispatch(ICustomHolderSet::type, type -> type.makeCodec(key, element, onlyList)));
      }

      @Inject(method = "decode", at = @At("HEAD"), cancellable = true)
      private <T> void neobridge$read(DynamicOps<T> ops, T value, CallbackInfoReturnable<DataResult<Pair<HolderSet<E>, T>>> cir) {
         // so os tipos nossos: um elemento escrito por extenso (uma "configured_feature") tambem tem um "type"
         if (ops instanceof RegistryOps<T> registry
            && registry.getter(this.registryKey).isPresent()
            && ops.get(value, "type").flatMap(ops::getStringValue).result().map(ResourceLocation::tryParse).filter(NeoForgeRegistries.HOLDER_SET_TYPES::containsKey).isPresent()) {
            cir.setReturnValue(this.neobridge$custom.decode(ops, value).map(p -> p.mapFirst(custom -> custom)));
         }
      }

      @Inject(method = "encode(Lnet/minecraft/core/HolderSet;Lcom/mojang/serialization/DynamicOps;Ljava/lang/Object;)Lcom/mojang/serialization/DataResult;", at = @At("HEAD"), cancellable = true)
      private <T> void neobridge$write(HolderSet<E> set, DynamicOps<T> ops, T prefix, CallbackInfoReturnable<DataResult<T>> cir) {
         if (set instanceof ICustomHolderSet<E> custom && ops instanceof RegistryOps<T> registry) {
            registry.owner(this.registryKey).filter(set::canSerializeIn).ifPresent(owner -> cir.setReturnValue(this.neobridge$custom.encode(custom, ops, prefix)));
         }
      }
   }

   /** Receitas sem forma maiores do que 3x3, para as mesas grandes dos mods (ver ShapedRecipeSizeMixin). */
   @Mixin(targets = "net.minecraft.world.item.crafting.ShapelessRecipe$Serializer")
   public abstract static class BigShapeless {
      @ModifyConstant(method = "method_53760", constant = @Constant(intValue = 9), require = 0)
      private static int neobridge$size(int original) {
         return Math.max(original, VanillaStatics.craftingSize() * VanillaStatics.craftingSize());
      }
   }
}
