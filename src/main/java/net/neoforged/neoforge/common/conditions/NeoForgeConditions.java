/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common.conditions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.neoforged.fml.ModList;

/** As condicoes padrao do NeoForge (neoforge:mod_loaded, neoforge:not, ...). */
public final class NeoForgeConditions {
   private NeoForgeConditions() {
   }

   public static boolean modLoaded(String modId) {
      return ModList.get().isLoaded(modId) || FabricLoader.getInstance().isModLoaded(modId);
   }

   public record AndCondition(List<ICondition> children) implements ICondition {
      public static final MapCodec<AndCondition> CODEC = ICondition.LIST_CODEC.fieldOf("values").xmap(AndCondition::new, AndCondition::children);

      @Override
      public boolean test(ICondition.IContext context) {
         return this.children.stream().allMatch(c -> c.test(context));
      }

      @Override
      public MapCodec<? extends ICondition> codec() {
         return CODEC;
      }
   }

   public record OrCondition(List<ICondition> values) implements ICondition {
      public static final MapCodec<OrCondition> CODEC = ICondition.LIST_CODEC.fieldOf("values").xmap(OrCondition::new, OrCondition::values);

      @Override
      public boolean test(ICondition.IContext context) {
         return this.values.stream().anyMatch(c -> c.test(context));
      }

      @Override
      public MapCodec<? extends ICondition> codec() {
         return CODEC;
      }
   }

   public record ItemExistsCondition(ResourceLocation item) implements ICondition {
      public static final MapCodec<ItemExistsCondition> CODEC = ResourceLocation.CODEC.fieldOf("item").xmap(ItemExistsCondition::new, ItemExistsCondition::item);

      public ItemExistsCondition(String namespace, String path) {
         this(ResourceLocation.fromNamespaceAndPath(namespace, path));
      }

      @Override
      public boolean test(ICondition.IContext context) {
         return BuiltInRegistries.ITEM.containsKey(this.item);
      }

      @Override
      public MapCodec<? extends ICondition> codec() {
         return CODEC;
      }
   }

   public static final class TrueCondition implements ICondition {
      public static final TrueCondition INSTANCE = new TrueCondition();
      public static final MapCodec<TrueCondition> CODEC = MapCodec.unit(INSTANCE);

      @Override
      public boolean test(ICondition.IContext context) {
         return true;
      }

      @Override
      public MapCodec<? extends ICondition> codec() {
         return CODEC;
      }
   }

   public static final class FalseCondition implements ICondition {
      public static final FalseCondition INSTANCE = new FalseCondition();
      public static final MapCodec<FalseCondition> CODEC = MapCodec.unit(INSTANCE);

      @Override
      public boolean test(ICondition.IContext context) {
         return false;
      }

      @Override
      public MapCodec<? extends ICondition> codec() {
         return CODEC;
      }
   }

   public static void register() {
      reg("and", AndCondition.CODEC);
      reg("or", OrCondition.CODEC);
      reg("not", NotCondition.CODEC);
      reg("true", TrueCondition.CODEC);
      reg("false", FalseCondition.CODEC);
      reg("mod_loaded", ModLoadedCondition.CODEC);
      reg("item_exists", ItemExistsCondition.CODEC);
      reg("tag_empty", TagEmptyCondition.CODEC);
      reg("always", AlwaysCondition.CODEC);
      reg("never", NeverCondition.CODEC);
      reg("registered", RegisteredCondition.CODEC);
      reg("feature_flags_enabled", FeatureFlagsEnabledCondition.CODEC);
   }

   private static void reg(String name, MapCodec<? extends ICondition> codec) {
      ResourceLocation id = ResourceLocation.fromNamespaceAndPath("neoforge", name);
      if (!net.neoforged.neoforge.registries.NeoForgeRegistries.CONDITION_SERIALIZERS.containsKey(id)) {
         net.minecraft.core.Registry.register(net.neoforged.neoforge.registries.NeoForgeRegistries.CONDITION_SERIALIZERS, id, codec);
      }
   }

}
