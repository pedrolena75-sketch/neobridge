/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.registries;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;

/**
 * Os registos do Forge, apontados aos registos do proprio jogo (e o que o NeoForge faz: os mods NeoForge usam
 * diretamente o BuiltInRegistries). So os que os mods usam mesmo; o que faltar fica sem emulacao, como as outras APIs.
 */
public final class ForgeRegistries {
   public static final IForgeRegistry<net.minecraft.world.level.block.Block> BLOCKS = of(BuiltInRegistries.BLOCK);
   public static final IForgeRegistry<net.minecraft.world.item.Item> ITEMS = of(BuiltInRegistries.ITEM);
   public static final IForgeRegistry<net.minecraft.world.level.material.Fluid> FLUIDS = of(BuiltInRegistries.FLUID);
   public static final IForgeRegistry<net.minecraft.world.effect.MobEffect> MOB_EFFECTS = of(BuiltInRegistries.MOB_EFFECT);
   public static final IForgeRegistry<net.minecraft.sounds.SoundEvent> SOUND_EVENTS = of(BuiltInRegistries.SOUND_EVENT);
   public static final IForgeRegistry<net.minecraft.world.item.alchemy.Potion> POTIONS = of(BuiltInRegistries.POTION);
   public static final IForgeRegistry<net.minecraft.world.entity.EntityType<?>> ENTITY_TYPES = of(BuiltInRegistries.ENTITY_TYPE);
   public static final IForgeRegistry<net.minecraft.world.level.block.entity.BlockEntityType<?>> BLOCK_ENTITY_TYPES = of(BuiltInRegistries.BLOCK_ENTITY_TYPE);
   public static final IForgeRegistry<net.minecraft.core.particles.ParticleType<?>> PARTICLE_TYPES = of(BuiltInRegistries.PARTICLE_TYPE);
   public static final IForgeRegistry<net.minecraft.world.inventory.MenuType<?>> MENU_TYPES = of(BuiltInRegistries.MENU);
   public static final IForgeRegistry<net.minecraft.world.item.crafting.RecipeType<?>> RECIPE_TYPES = of(BuiltInRegistries.RECIPE_TYPE);
   public static final IForgeRegistry<net.minecraft.world.item.crafting.RecipeSerializer<?>> RECIPE_SERIALIZERS = of(BuiltInRegistries.RECIPE_SERIALIZER);
   public static final IForgeRegistry<net.minecraft.world.entity.ai.attributes.Attribute> ATTRIBUTES = of(BuiltInRegistries.ATTRIBUTE);
   public static final IForgeRegistry<net.minecraft.stats.StatType<?>> STAT_TYPES = of(BuiltInRegistries.STAT_TYPE);
   public static final IForgeRegistry<net.minecraft.world.entity.npc.VillagerProfession> VILLAGER_PROFESSIONS = of(BuiltInRegistries.VILLAGER_PROFESSION);
   public static final IForgeRegistry<net.minecraft.world.entity.ai.memory.MemoryModuleType<?>> MEMORY_MODULE_TYPES = of(BuiltInRegistries.MEMORY_MODULE_TYPE);
   public static final IForgeRegistry<net.minecraft.world.entity.ai.sensing.SensorType<?>> SENSOR_TYPES = of(BuiltInRegistries.SENSOR_TYPE);
   public static final IForgeRegistry<net.minecraft.world.entity.schedule.Activity> ACTIVITIES = of(BuiltInRegistries.ACTIVITY);
   public static final IForgeRegistry<net.minecraft.core.component.DataComponentType<?>> DATA_COMPONENT_TYPES = of(BuiltInRegistries.DATA_COMPONENT_TYPE);
   public static final IForgeRegistry<net.minecraft.world.item.CreativeModeTab> CREATIVE_MODE_TABS = of(BuiltInRegistries.CREATIVE_MODE_TAB);
   public static final IForgeRegistry<net.minecraft.world.level.levelgen.structure.StructureType<?>> STRUCTURE_TYPES = of(BuiltInRegistries.STRUCTURE_TYPE);
   public static final IForgeRegistry<net.minecraft.world.level.levelgen.feature.Feature<?>> FEATURES = of(BuiltInRegistries.FEATURE);
   public static final IForgeRegistry<net.minecraft.world.level.levelgen.placement.PlacementModifierType<?>> PLACEMENT_MODIFIER_TYPES =
      of(BuiltInRegistries.PLACEMENT_MODIFIER_TYPE);

   public static final IForgeRegistry<net.minecraft.commands.synchronization.ArgumentTypeInfo<?, ?>> COMMAND_ARGUMENT_TYPES = of(BuiltInRegistries.COMMAND_ARGUMENT_TYPE);
   public static final IForgeRegistry<net.minecraft.world.entity.ai.village.poi.PoiType> POI_TYPES = of(BuiltInRegistries.POINT_OF_INTEREST_TYPE);
   public static final IForgeRegistry<net.minecraft.world.entity.schedule.Schedule> SCHEDULES = of(BuiltInRegistries.SCHEDULE);
   public static final IForgeRegistry<net.minecraft.world.level.levelgen.carver.WorldCarver<?>> WORLD_CARVERS = of(BuiltInRegistries.CARVER);
   public static final IForgeRegistry<net.minecraft.world.level.chunk.status.ChunkStatus> CHUNK_STATUS = of(BuiltInRegistries.CHUNK_STATUS);
   public static final IForgeRegistry<net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProviderType<?>> BLOCK_STATE_PROVIDER_TYPES = of(BuiltInRegistries.BLOCKSTATE_PROVIDER_TYPE);
   public static final IForgeRegistry<net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType<?>> FOLIAGE_PLACER_TYPES = of(BuiltInRegistries.FOLIAGE_PLACER_TYPE);
   public static final IForgeRegistry<net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType<?>> TREE_DECORATOR_TYPES = of(BuiltInRegistries.TREE_DECORATOR_TYPE);
   // os registos do proprio Forge: a referencia guarda-se antes de existirem
   public static final ForgeRegistryHolder<net.minecraft.network.syncher.EntityDataSerializer<?>> ENTITY_DATA_SERIALIZERS = new ForgeRegistryHolder<>(Keys.ENTITY_DATA_SERIALIZERS);
   public static final ForgeRegistryHolder<com.mojang.serialization.MapCodec<? extends net.neoforged.neoforge.common.loot.IGlobalLootModifier>> GLOBAL_LOOT_MODIFIER_SERIALIZERS = new ForgeRegistryHolder<>(Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS);
   public static final ForgeRegistryHolder<com.mojang.serialization.MapCodec<? extends net.neoforged.neoforge.common.world.BiomeModifier>> BIOME_MODIFIER_SERIALIZERS = new ForgeRegistryHolder<>(Keys.BIOME_MODIFIER_SERIALIZERS);
   public static final ForgeRegistryHolder<com.mojang.serialization.MapCodec<? extends net.neoforged.neoforge.common.world.StructureModifier>> STRUCTURE_MODIFIER_SERIALIZERS = new ForgeRegistryHolder<>(Keys.STRUCTURE_MODIFIER_SERIALIZERS);
   public static final ForgeRegistryHolder<net.neoforged.neoforge.fluids.FluidType> FLUID_TYPES = new ForgeRegistryHolder<>(Keys.FLUID_TYPES);
   public static final ForgeRegistryHolder<net.neoforged.neoforge.registries.holdersets.HolderSetType> HOLDER_SET_TYPES = new ForgeRegistryHolder<>(Keys.HOLDER_SET_TYPES);
   public static final ForgeRegistryHolder<com.mojang.serialization.MapCodec<? extends net.neoforged.neoforge.common.conditions.ICondition>> CONDITION_SERIALIZERS = new ForgeRegistryHolder<>(Keys.CONDITION_SERIALIZERS);

   private ForgeRegistries() {
   }

   private static <T> IForgeRegistry<T> of(Registry<T> registry) {
      return () -> registry;
   }

   /** As chaves dos registos (ForgeRegistries.Keys.BLOCKS e companhia). */
   public static final class Keys {
      public static final ResourceKey<Registry<net.minecraft.world.level.block.Block>> BLOCKS = Registries.BLOCK;
      public static final ResourceKey<Registry<net.minecraft.world.item.Item>> ITEMS = Registries.ITEM;
      public static final ResourceKey<Registry<net.minecraft.world.level.material.Fluid>> FLUIDS = Registries.FLUID;
      public static final ResourceKey<Registry<net.minecraft.world.entity.EntityType<?>>> ENTITY_TYPES = Registries.ENTITY_TYPE;
      public static final ResourceKey<Registry<net.minecraft.world.level.block.entity.BlockEntityType<?>>> BLOCK_ENTITY_TYPES = Registries.BLOCK_ENTITY_TYPE;
      public static final ResourceKey<Registry<net.minecraft.world.effect.MobEffect>> MOB_EFFECTS = Registries.MOB_EFFECT;
      public static final ResourceKey<Registry<net.minecraft.sounds.SoundEvent>> SOUND_EVENTS = Registries.SOUND_EVENT;
      public static final ResourceKey<Registry<net.minecraft.world.inventory.MenuType<?>>> MENU_TYPES = Registries.MENU;
      public static final ResourceKey<Registry<net.minecraft.world.level.levelgen.structure.StructureType<?>>> STRUCTURE_TYPES = Registries.STRUCTURE_TYPE;
      public static final ResourceKey<Registry<net.minecraft.world.level.levelgen.feature.Feature<?>>> FEATURES = Registries.FEATURE;
      // faltavam estas: uma chave em falta e um NoSuchFieldError a ler a classe, ou seja o mod morre logo no arranque
      public static final ResourceKey<Registry<net.minecraft.world.item.alchemy.Potion>> POTIONS = Registries.POTION;
      public static final ResourceKey<Registry<net.minecraft.core.particles.ParticleType<?>>> PARTICLE_TYPES = Registries.PARTICLE_TYPE;
      public static final ResourceKey<Registry<net.minecraft.world.item.crafting.RecipeType<?>>> RECIPE_TYPES = Registries.RECIPE_TYPE;
      public static final ResourceKey<Registry<net.minecraft.world.item.crafting.RecipeSerializer<?>>> RECIPE_SERIALIZERS = Registries.RECIPE_SERIALIZER;
      public static final ResourceKey<Registry<net.minecraft.world.entity.ai.attributes.Attribute>> ATTRIBUTES = Registries.ATTRIBUTE;
      public static final ResourceKey<Registry<net.minecraft.world.item.enchantment.Enchantment>> ENCHANTMENTS = Registries.ENCHANTMENT;
      public static final ResourceKey<Registry<net.minecraft.stats.StatType<?>>> STAT_TYPES = Registries.STAT_TYPE;
      public static final ResourceKey<Registry<net.minecraft.world.entity.npc.VillagerProfession>> VILLAGER_PROFESSIONS = Registries.VILLAGER_PROFESSION;
      public static final ResourceKey<Registry<net.minecraft.world.entity.npc.VillagerType>> VILLAGER_TYPES = Registries.VILLAGER_TYPE;
      public static final ResourceKey<Registry<net.minecraft.world.entity.ai.memory.MemoryModuleType<?>>> MEMORY_MODULE_TYPES = Registries.MEMORY_MODULE_TYPE;
      public static final ResourceKey<Registry<net.minecraft.world.entity.ai.sensing.SensorType<?>>> SENSOR_TYPES = Registries.SENSOR_TYPE;
      public static final ResourceKey<Registry<net.minecraft.world.entity.schedule.Activity>> ACTIVITIES = Registries.ACTIVITY;
      public static final ResourceKey<Registry<net.minecraft.core.component.DataComponentType<?>>> DATA_COMPONENT_TYPES = Registries.DATA_COMPONENT_TYPE;
      public static final ResourceKey<Registry<net.minecraft.world.item.CreativeModeTab>> CREATIVE_MODE_TABS = Registries.CREATIVE_MODE_TAB;
      public static final ResourceKey<Registry<net.minecraft.world.level.levelgen.placement.PlacementModifierType<?>>> PLACEMENT_MODIFIER_TYPES =
         Registries.PLACEMENT_MODIFIER_TYPE;
      public static final ResourceKey<Registry<net.minecraft.world.level.gameevent.GameEvent>> GAME_EVENTS = Registries.GAME_EVENT;
      public static final ResourceKey<Registry<net.minecraft.world.entity.decoration.PaintingVariant>> PAINTING_VARIANTS = Registries.PAINTING_VARIANT;
      public static final ResourceKey<Registry<net.minecraft.world.entity.ai.village.poi.PoiType>> POI_TYPES = Registries.POINT_OF_INTEREST_TYPE;
      public static final ResourceKey<Registry<net.minecraft.world.level.biome.Biome>> BIOMES = Registries.BIOME;

      public static final ResourceKey<Registry<net.minecraft.commands.synchronization.ArgumentTypeInfo<?, ?>>> COMMAND_ARGUMENT_TYPES = Registries.COMMAND_ARGUMENT_TYPE;
      public static final ResourceKey<Registry<net.minecraft.world.entity.schedule.Schedule>> SCHEDULES = Registries.SCHEDULE;
      public static final ResourceKey<Registry<net.minecraft.world.level.levelgen.carver.WorldCarver<?>>> WORLD_CARVERS = Registries.CARVER;
      public static final ResourceKey<Registry<net.minecraft.world.level.chunk.status.ChunkStatus>> CHUNK_STATUS = Registries.CHUNK_STATUS;
      public static final ResourceKey<Registry<net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProviderType<?>>> BLOCK_STATE_PROVIDER_TYPES = Registries.BLOCK_STATE_PROVIDER_TYPE;
      public static final ResourceKey<Registry<net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType<?>>> FOLIAGE_PLACER_TYPES = Registries.FOLIAGE_PLACER_TYPE;
      public static final ResourceKey<Registry<net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType<?>>> TREE_DECORATOR_TYPES = Registries.TREE_DECORATOR_TYPE;
      public static final ResourceKey<Registry<net.minecraft.network.syncher.EntityDataSerializer<?>>> ENTITY_DATA_SERIALIZERS = net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.ENTITY_DATA_SERIALIZERS;
      public static final ResourceKey<Registry<com.mojang.serialization.MapCodec<? extends net.neoforged.neoforge.common.loot.IGlobalLootModifier>>> GLOBAL_LOOT_MODIFIER_SERIALIZERS = net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS;
      public static final ResourceKey<Registry<com.mojang.serialization.MapCodec<? extends net.neoforged.neoforge.common.world.BiomeModifier>>> BIOME_MODIFIER_SERIALIZERS = net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS;
      public static final ResourceKey<Registry<com.mojang.serialization.MapCodec<? extends net.neoforged.neoforge.common.world.StructureModifier>>> STRUCTURE_MODIFIER_SERIALIZERS = net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.STRUCTURE_MODIFIER_SERIALIZERS;
      public static final ResourceKey<Registry<net.neoforged.neoforge.fluids.FluidType>> FLUID_TYPES = net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.FLUID_TYPES;
      public static final ResourceKey<Registry<net.neoforged.neoforge.registries.holdersets.HolderSetType>> HOLDER_SET_TYPES = net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.HOLDER_SET_TYPES;
      public static final ResourceKey<Registry<com.mojang.serialization.MapCodec<? extends net.neoforged.neoforge.common.conditions.ICondition>>> CONDITION_SERIALIZERS = net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.CONDITION_CODECS;
      public static final ResourceKey<Registry<net.neoforged.neoforge.common.world.BiomeModifier>> BIOME_MODIFIERS = net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.BIOME_MODIFIERS;
      public static final ResourceKey<Registry<net.neoforged.neoforge.common.world.StructureModifier>> STRUCTURE_MODIFIERS = net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.STRUCTURE_MODIFIERS;

      private Keys() {
      }
   }
}
