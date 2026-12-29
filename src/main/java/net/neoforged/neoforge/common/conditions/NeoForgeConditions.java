/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common.conditions;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.flag.FeatureFlag;
import net.minecraft.world.flag.FeatureFlagSet;
import org.apache.commons.lang3.ArrayUtils;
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

    public static ICondition and(ICondition... values) {
        return new AndCondition(List.of(values));
    }

    public static ICondition never() {
        return NeverCondition.INSTANCE;
    }

    public static ICondition always() {
        return AlwaysCondition.INSTANCE;
    }

    public static ICondition not(ICondition value) {
        return new NotCondition(value);
    }

    public static ICondition or(ICondition... values) {
        return new OrCondition(List.of(values));
    }

    public static <TRegistry> ICondition registered(ResourceKey<TRegistry> registryKey) {
        return new RegisteredCondition<>(registryKey);
    }

    public static <TRegistry> ICondition registered(ResourceKey<? extends Registry<TRegistry>> registryType, ResourceLocation registryName) {
        return registered(ResourceKey.create(registryType, registryName));
    }

    public static ICondition registered(ResourceLocation registryTypeName, ResourceLocation registryName) {
        return registered(ResourceKey.createRegistryKey(registryTypeName), registryName);
    }

    public static ICondition itemRegistered(ResourceLocation itemName) {
        return registered(Registries.ITEM, itemName);
    }

    public static ICondition itemRegistered(String namespace, String path) {
        return itemRegistered(ResourceLocation.fromNamespaceAndPath(namespace, path));
    }

    public static ICondition itemRegistered(String itemName) {
        return itemRegistered(ResourceLocation.parse(itemName));
    }

    public static <TRegistry> ICondition tagEmpty(TagKey<TRegistry> tag) {
        return new TagEmptyCondition<>(tag);
    }

    public static <TRegistry> ICondition tagEmpty(ResourceKey<? extends Registry<TRegistry>> tagType, ResourceLocation tagName) {
        return tagEmpty(TagKey.create(tagType, tagName));
    }

    public static ICondition itemTagEmpty(ResourceLocation tagName) {
        return tagEmpty(Registries.ITEM, tagName);
    }

    public static ICondition itemTagEmpty(String namespace, String tagPath) {
        return itemTagEmpty(ResourceLocation.fromNamespaceAndPath(namespace, tagPath));
    }

    public static ICondition itemTagEmpty(String tagName) {
        return itemTagEmpty(ResourceLocation.parse(tagName));
    }

    public static ICondition featureFlagsEnabled(FeatureFlagSet requiredFeatures) {
        return new FeatureFlagsEnabledCondition(requiredFeatures);
    }

    public static ICondition featureFlagsEnabled(FeatureFlag... requiredFlags) {
        if (requiredFlags.length == 0) {
            throw new IllegalArgumentException("FeatureFlagsEnabledCondition requires at least one feature flag.");
        }
        if (requiredFlags.length == 1) {
            return new FeatureFlagsEnabledCondition(FeatureFlagSet.of(requiredFlags[0]));
        } else {
            return new FeatureFlagsEnabledCondition(FeatureFlagSet.of(requiredFlags[0], ArrayUtils.remove(requiredFlags, 0)));
        }
    }
}
