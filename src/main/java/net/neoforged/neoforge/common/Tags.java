/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.material.Fluid;

public final class Tags {
   private Tags() {
   }

   public static String getTagTranslationKey(TagKey<?> tagKey) {
      StringBuilder sb = new StringBuilder("tag.");
      ResourceLocation registry = tagKey.registry().location();
      if (!registry.getNamespace().equals("minecraft")) {
         sb.append(registry.getNamespace()).append('.');
      }

      sb.append(registry.getPath().replace('/', '.'))
         .append('.')
         .append(tagKey.location().getNamespace())
         .append('.')
         .append(tagKey.location().getPath().replace('/', '.'));
      return sb.toString();
   }

   private static <T> TagKey<T> key(ResourceKey<? extends Registry<T>> registry, String namespace, String path) {
      return TagKey.create(registry, ResourceLocation.fromNamespaceAndPath(namespace, path));
   }

   public static final class Biomes {
      public static final TagKey<Biome> IS_DARK_FOREST = Tags.key(Registries.BIOME, "c", "is_dark_forest");
      public static final TagKey<Biome> NO_DEFAULT_MONSTERS = Tags.key(Registries.BIOME, "c", "no_default_monsters");
      public static final TagKey<Biome> HIDDEN_FROM_LOCATOR_SELECTION = Tags.key(Registries.BIOME, "c", "hidden_from_locator_selection");
      public static final TagKey<Biome> IS_VOID = Tags.key(Registries.BIOME, "c", "is_void");
      public static final TagKey<Biome> IS_HOT = Tags.key(Registries.BIOME, "c", "is_hot");
      public static final TagKey<Biome> IS_HOT_OVERWORLD = Tags.key(Registries.BIOME, "c", "is_hot/overworld");
      public static final TagKey<Biome> IS_HOT_NETHER = Tags.key(Registries.BIOME, "c", "is_hot/nether");
      public static final TagKey<Biome> IS_HOT_END = Tags.key(Registries.BIOME, "c", "is_hot/end");
      public static final TagKey<Biome> IS_TEMPERATE = Tags.key(Registries.BIOME, "c", "is_temperate");
      public static final TagKey<Biome> IS_TEMPERATE_OVERWORLD = Tags.key(Registries.BIOME, "c", "is_temperate/overworld");
      public static final TagKey<Biome> IS_TEMPERATE_NETHER = Tags.key(Registries.BIOME, "c", "is_temperate/nether");
      public static final TagKey<Biome> IS_TEMPERATE_END = Tags.key(Registries.BIOME, "c", "is_temperate/end");
      public static final TagKey<Biome> IS_COLD = Tags.key(Registries.BIOME, "c", "is_cold");
      public static final TagKey<Biome> IS_COLD_OVERWORLD = Tags.key(Registries.BIOME, "c", "is_cold/overworld");
      public static final TagKey<Biome> IS_COLD_NETHER = Tags.key(Registries.BIOME, "c", "is_cold/nether");
      public static final TagKey<Biome> IS_COLD_END = Tags.key(Registries.BIOME, "c", "is_cold/end");
      public static final TagKey<Biome> IS_SPARSE_VEGETATION = Tags.key(Registries.BIOME, "c", "is_sparse_vegetation");
      public static final TagKey<Biome> IS_SPARSE_VEGETATION_OVERWORLD = Tags.key(Registries.BIOME, "c", "is_sparse_vegetation/overworld");
      public static final TagKey<Biome> IS_SPARSE_VEGETATION_NETHER = Tags.key(Registries.BIOME, "c", "is_sparse_vegetation/nether");
      public static final TagKey<Biome> IS_SPARSE_VEGETATION_END = Tags.key(Registries.BIOME, "c", "is_sparse_vegetation/end");
      public static final TagKey<Biome> IS_DENSE_VEGETATION = Tags.key(Registries.BIOME, "c", "is_dense_vegetation");
      public static final TagKey<Biome> IS_DENSE_VEGETATION_OVERWORLD = Tags.key(Registries.BIOME, "c", "is_dense_vegetation/overworld");
      public static final TagKey<Biome> IS_DENSE_VEGETATION_NETHER = Tags.key(Registries.BIOME, "c", "is_dense_vegetation/nether");
      public static final TagKey<Biome> IS_DENSE_VEGETATION_END = Tags.key(Registries.BIOME, "c", "is_dense_vegetation/end");
      public static final TagKey<Biome> IS_WET = Tags.key(Registries.BIOME, "c", "is_wet");
      public static final TagKey<Biome> IS_WET_OVERWORLD = Tags.key(Registries.BIOME, "c", "is_wet/overworld");
      public static final TagKey<Biome> IS_WET_NETHER = Tags.key(Registries.BIOME, "c", "is_wet/nether");
      public static final TagKey<Biome> IS_WET_END = Tags.key(Registries.BIOME, "c", "is_wet/end");
      public static final TagKey<Biome> IS_DRY = Tags.key(Registries.BIOME, "c", "is_dry");
      public static final TagKey<Biome> IS_DRY_OVERWORLD = Tags.key(Registries.BIOME, "c", "is_dry/overworld");
      public static final TagKey<Biome> IS_DRY_NETHER = Tags.key(Registries.BIOME, "c", "is_dry/nether");
      public static final TagKey<Biome> IS_DRY_END = Tags.key(Registries.BIOME, "c", "is_dry/end");
      public static final TagKey<Biome> IS_OVERWORLD = Tags.key(Registries.BIOME, "c", "is_overworld");
      public static final TagKey<Biome> IS_CONIFEROUS_TREE = Tags.key(Registries.BIOME, "c", "is_tree/coniferous");
      public static final TagKey<Biome> IS_SAVANNA_TREE = Tags.key(Registries.BIOME, "c", "is_tree/savanna");
      public static final TagKey<Biome> IS_JUNGLE_TREE = Tags.key(Registries.BIOME, "c", "is_tree/jungle");
      public static final TagKey<Biome> IS_DECIDUOUS_TREE = Tags.key(Registries.BIOME, "c", "is_tree/deciduous");
      public static final TagKey<Biome> IS_MOUNTAIN = Tags.key(Registries.BIOME, "c", "is_mountain");
      public static final TagKey<Biome> IS_MOUNTAIN_PEAK = Tags.key(Registries.BIOME, "c", "is_mountain/peak");
      public static final TagKey<Biome> IS_MOUNTAIN_SLOPE = Tags.key(Registries.BIOME, "c", "is_mountain/slope");
      public static final TagKey<Biome> IS_PLAINS = Tags.key(Registries.BIOME, "c", "is_plains");
      public static final TagKey<Biome> IS_SNOWY_PLAINS = Tags.key(Registries.BIOME, "c", "is_snowy_plains");
      public static final TagKey<Biome> IS_FOREST = Tags.key(Registries.BIOME, "c", "is_forest");
      public static final TagKey<Biome> IS_BIRCH_FOREST = Tags.key(Registries.BIOME, "c", "is_birch_forest");
      public static final TagKey<Biome> IS_FLOWER_FOREST = Tags.key(Registries.BIOME, "c", "is_flower_forest");
      public static final TagKey<Biome> IS_TAIGA = Tags.key(Registries.BIOME, "c", "is_taiga");
      public static final TagKey<Biome> IS_OLD_GROWTH = Tags.key(Registries.BIOME, "c", "is_old_growth");
      public static final TagKey<Biome> IS_HILL = Tags.key(Registries.BIOME, "c", "is_hill");
      public static final TagKey<Biome> IS_WINDSWEPT = Tags.key(Registries.BIOME, "c", "is_windswept");
      public static final TagKey<Biome> IS_JUNGLE = Tags.key(Registries.BIOME, "c", "is_jungle");
      public static final TagKey<Biome> IS_SAVANNA = Tags.key(Registries.BIOME, "c", "is_savanna");
      public static final TagKey<Biome> IS_SWAMP = Tags.key(Registries.BIOME, "c", "is_swamp");
      public static final TagKey<Biome> IS_DESERT = Tags.key(Registries.BIOME, "c", "is_desert");
      public static final TagKey<Biome> IS_BADLANDS = Tags.key(Registries.BIOME, "c", "is_badlands");
      public static final TagKey<Biome> IS_BEACH = Tags.key(Registries.BIOME, "c", "is_beach");
      public static final TagKey<Biome> IS_STONY_SHORES = Tags.key(Registries.BIOME, "c", "is_stony_shores");
      public static final TagKey<Biome> IS_MUSHROOM = Tags.key(Registries.BIOME, "c", "is_mushroom");
      public static final TagKey<Biome> IS_RIVER = Tags.key(Registries.BIOME, "c", "is_river");
      public static final TagKey<Biome> IS_OCEAN = Tags.key(Registries.BIOME, "c", "is_ocean");
      public static final TagKey<Biome> IS_DEEP_OCEAN = Tags.key(Registries.BIOME, "c", "is_deep_ocean");
      public static final TagKey<Biome> IS_SHALLOW_OCEAN = Tags.key(Registries.BIOME, "c", "is_shallow_ocean");
      public static final TagKey<Biome> IS_UNDERGROUND = Tags.key(Registries.BIOME, "c", "is_underground");
      public static final TagKey<Biome> IS_CAVE = Tags.key(Registries.BIOME, "c", "is_cave");
      public static final TagKey<Biome> IS_LUSH = Tags.key(Registries.BIOME, "c", "is_lush");
      public static final TagKey<Biome> IS_MAGICAL = Tags.key(Registries.BIOME, "c", "is_magical");
      public static final TagKey<Biome> IS_RARE = Tags.key(Registries.BIOME, "c", "is_rare");
      public static final TagKey<Biome> IS_PLATEAU = Tags.key(Registries.BIOME, "c", "is_plateau");
      public static final TagKey<Biome> IS_SPOOKY = Tags.key(Registries.BIOME, "c", "is_spooky");
      public static final TagKey<Biome> IS_WASTELAND = Tags.key(Registries.BIOME, "c", "is_wasteland");
      public static final TagKey<Biome> IS_DEAD = Tags.key(Registries.BIOME, "c", "is_dead");
      public static final TagKey<Biome> IS_FLORAL = Tags.key(Registries.BIOME, "c", "is_floral");
      public static final TagKey<Biome> IS_SANDY = Tags.key(Registries.BIOME, "c", "is_sandy");
      public static final TagKey<Biome> IS_SNOWY = Tags.key(Registries.BIOME, "c", "is_snowy");
      public static final TagKey<Biome> IS_ICY = Tags.key(Registries.BIOME, "c", "is_icy");
      public static final TagKey<Biome> IS_AQUATIC = Tags.key(Registries.BIOME, "c", "is_aquatic");
      public static final TagKey<Biome> IS_AQUATIC_ICY = Tags.key(Registries.BIOME, "c", "is_aquatic_icy");
      public static final TagKey<Biome> IS_NETHER = Tags.key(Registries.BIOME, "c", "is_nether");
      public static final TagKey<Biome> IS_NETHER_FOREST = Tags.key(Registries.BIOME, "c", "is_nether_forest");
      public static final TagKey<Biome> IS_END = Tags.key(Registries.BIOME, "c", "is_end");
      public static final TagKey<Biome> IS_OUTER_END_ISLAND = Tags.key(Registries.BIOME, "c", "is_outer_end_island");
      @Deprecated
      public static final TagKey<Biome> IS_MODIFIED = Tags.key(Registries.BIOME, "c", "is_modified");

      private Biomes() {
      }

      // ---- as que so o Forge tem ----
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.biome.Biome> IS_SPARSE_NETHER = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BIOME, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "is_sparse/nether"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.biome.Biome> IS_SPARSE_END = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BIOME, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "is_sparse/end"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.biome.Biome> IS_DENSE_NETHER = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BIOME, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "is_dense/nether"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.biome.Biome> IS_DENSE_END = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BIOME, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "is_dense/end"));
   }

   public static final class Blocks {
      public static final TagKey<Block> FLOWERS_SMALL = Tags.key(Registries.BLOCK, "c", "flowers/small");
      public static final TagKey<Block> FLOWERS_TALL = Tags.key(Registries.BLOCK, "c", "flowers/tall");
      public static final TagKey<Block> FLOWERS = Tags.key(Registries.BLOCK, "c", "flowers");
      public static final TagKey<Block> STORAGE_BLOCKS_RESIN = Tags.key(Registries.BLOCK, "c", "storage_blocks/resin");
      public static final TagKey<Block> ENDERMAN_PLACE_ON_BLACKLIST = Tags.key(Registries.BLOCK, "neoforge", "enderman_place_on_blacklist");
      public static final TagKey<Block> NEEDS_WOOD_TOOL = Tags.key(Registries.BLOCK, "neoforge", "needs_wood_tool");
      public static final TagKey<Block> NEEDS_GOLD_TOOL = Tags.key(Registries.BLOCK, "neoforge", "needs_gold_tool");
      public static final TagKey<Block> NEEDS_NETHERITE_TOOL = Tags.key(Registries.BLOCK, "neoforge", "needs_netherite_tool");
      public static final TagKey<Block> BARRELS = Tags.key(Registries.BLOCK, "c", "barrels");
      public static final TagKey<Block> BARRELS_WOODEN = Tags.key(Registries.BLOCK, "c", "barrels/wooden");
      public static final TagKey<Block> BOOKSHELVES = Tags.key(Registries.BLOCK, "c", "bookshelves");
      public static final TagKey<Block> BUDDING_BLOCKS = Tags.key(Registries.BLOCK, "c", "budding_blocks");
      public static final TagKey<Block> BUDS = Tags.key(Registries.BLOCK, "c", "buds");
      public static final TagKey<Block> CHAINS = Tags.key(Registries.BLOCK, "c", "chains");
      public static final TagKey<Block> CHESTS = Tags.key(Registries.BLOCK, "c", "chests");
      public static final TagKey<Block> CHESTS_ENDER = Tags.key(Registries.BLOCK, "c", "chests/ender");
      public static final TagKey<Block> CHESTS_TRAPPED = Tags.key(Registries.BLOCK, "c", "chests/trapped");
      public static final TagKey<Block> CHESTS_WOODEN = Tags.key(Registries.BLOCK, "c", "chests/wooden");
      public static final TagKey<Block> CLUSTERS = Tags.key(Registries.BLOCK, "c", "clusters");
      public static final TagKey<Block> COBBLESTONES = Tags.key(Registries.BLOCK, "c", "cobblestones");
      public static final TagKey<Block> COBBLESTONES_NORMAL = Tags.key(Registries.BLOCK, "c", "cobblestones/normal");
      public static final TagKey<Block> COBBLESTONES_INFESTED = Tags.key(Registries.BLOCK, "c", "cobblestones/infested");
      public static final TagKey<Block> COBBLESTONES_MOSSY = Tags.key(Registries.BLOCK, "c", "cobblestones/mossy");
      public static final TagKey<Block> COBBLESTONES_DEEPSLATE = Tags.key(Registries.BLOCK, "c", "cobblestones/deepslate");
      public static final TagKey<Block> CONCRETES = Tags.key(Registries.BLOCK, "c", "concretes");
      public static final TagKey<Block> DYED = Tags.key(Registries.BLOCK, "c", "dyed");
      public static final TagKey<Block> DYED_BLACK = Tags.key(Registries.BLOCK, "c", "dyed/black");
      public static final TagKey<Block> DYED_BLUE = Tags.key(Registries.BLOCK, "c", "dyed/blue");
      public static final TagKey<Block> DYED_BROWN = Tags.key(Registries.BLOCK, "c", "dyed/brown");
      public static final TagKey<Block> DYED_CYAN = Tags.key(Registries.BLOCK, "c", "dyed/cyan");
      public static final TagKey<Block> DYED_GRAY = Tags.key(Registries.BLOCK, "c", "dyed/gray");
      public static final TagKey<Block> DYED_GREEN = Tags.key(Registries.BLOCK, "c", "dyed/green");
      public static final TagKey<Block> DYED_LIGHT_BLUE = Tags.key(Registries.BLOCK, "c", "dyed/light_blue");
      public static final TagKey<Block> DYED_LIGHT_GRAY = Tags.key(Registries.BLOCK, "c", "dyed/light_gray");
      public static final TagKey<Block> DYED_LIME = Tags.key(Registries.BLOCK, "c", "dyed/lime");
      public static final TagKey<Block> DYED_MAGENTA = Tags.key(Registries.BLOCK, "c", "dyed/magenta");
      public static final TagKey<Block> DYED_ORANGE = Tags.key(Registries.BLOCK, "c", "dyed/orange");
      public static final TagKey<Block> DYED_PINK = Tags.key(Registries.BLOCK, "c", "dyed/pink");
      public static final TagKey<Block> DYED_PURPLE = Tags.key(Registries.BLOCK, "c", "dyed/purple");
      public static final TagKey<Block> DYED_RED = Tags.key(Registries.BLOCK, "c", "dyed/red");
      public static final TagKey<Block> DYED_WHITE = Tags.key(Registries.BLOCK, "c", "dyed/white");
      public static final TagKey<Block> DYED_YELLOW = Tags.key(Registries.BLOCK, "c", "dyed/yellow");
      public static final TagKey<Block> END_STONES = Tags.key(Registries.BLOCK, "c", "end_stones");
      public static final TagKey<Block> FENCE_GATES = Tags.key(Registries.BLOCK, "c", "fence_gates");
      public static final TagKey<Block> FENCE_GATES_WOODEN = Tags.key(Registries.BLOCK, "c", "fence_gates/wooden");
      public static final TagKey<Block> FENCES = Tags.key(Registries.BLOCK, "c", "fences");
      public static final TagKey<Block> FENCES_NETHER_BRICK = Tags.key(Registries.BLOCK, "c", "fences/nether_brick");
      public static final TagKey<Block> FENCES_WOODEN = Tags.key(Registries.BLOCK, "c", "fences/wooden");
      public static final TagKey<Block> GLASS_BLOCKS = Tags.key(Registries.BLOCK, "c", "glass_blocks");
      public static final TagKey<Block> GLASS_BLOCKS_COLORLESS = Tags.key(Registries.BLOCK, "c", "glass_blocks/colorless");
      public static final TagKey<Block> GLASS_BLOCKS_CHEAP = Tags.key(Registries.BLOCK, "c", "glass_blocks/cheap");
      public static final TagKey<Block> GLASS_BLOCKS_TINTED = Tags.key(Registries.BLOCK, "c", "glass_blocks/tinted");
      public static final TagKey<Block> GLASS_PANES = Tags.key(Registries.BLOCK, "c", "glass_panes");
      public static final TagKey<Block> GLASS_PANES_COLORLESS = Tags.key(Registries.BLOCK, "c", "glass_panes/colorless");
      public static final TagKey<Block> GLAZED_TERRACOTTAS = Tags.key(Registries.BLOCK, "c", "glazed_terracottas");
      public static final TagKey<Block> GRAVELS = Tags.key(Registries.BLOCK, "c", "gravels");
      public static final TagKey<Block> HIDDEN_FROM_RECIPE_VIEWERS = Tags.key(Registries.BLOCK, "c", "hidden_from_recipe_viewers");
      public static final TagKey<Block> NETHERRACKS = Tags.key(Registries.BLOCK, "c", "netherracks");
      public static final TagKey<Block> OBSIDIANS = Tags.key(Registries.BLOCK, "c", "obsidians");
      public static final TagKey<Block> OBSIDIANS_NORMAL = Tags.key(Registries.BLOCK, "c", "obsidians/normal");
      public static final TagKey<Block> OBSIDIANS_CRYING = Tags.key(Registries.BLOCK, "c", "obsidians/crying");
      public static final TagKey<Block> ORE_BEARING_GROUND_DEEPSLATE = Tags.key(Registries.BLOCK, "c", "ore_bearing_ground/deepslate");
      public static final TagKey<Block> ORE_BEARING_GROUND_NETHERRACK = Tags.key(Registries.BLOCK, "c", "ore_bearing_ground/netherrack");
      public static final TagKey<Block> ORE_BEARING_GROUND_STONE = Tags.key(Registries.BLOCK, "c", "ore_bearing_ground/stone");
      public static final TagKey<Block> ORE_RATES_DENSE = Tags.key(Registries.BLOCK, "c", "ore_rates/dense");
      public static final TagKey<Block> ORE_RATES_SINGULAR = Tags.key(Registries.BLOCK, "c", "ore_rates/singular");
      public static final TagKey<Block> ORE_RATES_SPARSE = Tags.key(Registries.BLOCK, "c", "ore_rates/sparse");
      public static final TagKey<Block> ORES = Tags.key(Registries.BLOCK, "c", "ores");
      public static final TagKey<Block> ORES_COAL = Tags.key(Registries.BLOCK, "c", "ores/coal");
      public static final TagKey<Block> ORES_COPPER = Tags.key(Registries.BLOCK, "c", "ores/copper");
      public static final TagKey<Block> ORES_DIAMOND = Tags.key(Registries.BLOCK, "c", "ores/diamond");
      public static final TagKey<Block> ORES_EMERALD = Tags.key(Registries.BLOCK, "c", "ores/emerald");
      public static final TagKey<Block> ORES_GOLD = Tags.key(Registries.BLOCK, "c", "ores/gold");
      public static final TagKey<Block> ORES_IRON = Tags.key(Registries.BLOCK, "c", "ores/iron");
      public static final TagKey<Block> ORES_LAPIS = Tags.key(Registries.BLOCK, "c", "ores/lapis");
      public static final TagKey<Block> ORES_NETHERITE_SCRAP = Tags.key(Registries.BLOCK, "c", "ores/netherite_scrap");
      public static final TagKey<Block> ORES_QUARTZ = Tags.key(Registries.BLOCK, "c", "ores/quartz");
      public static final TagKey<Block> ORES_REDSTONE = Tags.key(Registries.BLOCK, "c", "ores/redstone");
      public static final TagKey<Block> ORES_IN_GROUND_DEEPSLATE = Tags.key(Registries.BLOCK, "c", "ores_in_ground/deepslate");
      public static final TagKey<Block> ORES_IN_GROUND_NETHERRACK = Tags.key(Registries.BLOCK, "c", "ores_in_ground/netherrack");
      public static final TagKey<Block> ORES_IN_GROUND_STONE = Tags.key(Registries.BLOCK, "c", "ores_in_ground/stone");
      public static final TagKey<Block> PUMPKINS = Tags.key(Registries.BLOCK, "c", "pumpkins");
      public static final TagKey<Block> PUMPKINS_NORMAL = Tags.key(Registries.BLOCK, "c", "pumpkins/normal");
      public static final TagKey<Block> PUMPKINS_CARVED = Tags.key(Registries.BLOCK, "c", "pumpkins/carved");
      public static final TagKey<Block> PUMPKINS_JACK_O_LANTERNS = Tags.key(Registries.BLOCK, "c", "pumpkins/jack_o_lanterns");
      public static final TagKey<Block> PLAYER_WORKSTATIONS_CRAFTING_TABLES = Tags.key(Registries.BLOCK, "c", "player_workstations/crafting_tables");
      public static final TagKey<Block> PLAYER_WORKSTATIONS_FURNACES = Tags.key(Registries.BLOCK, "c", "player_workstations/furnaces");
      public static final TagKey<Block> RELOCATION_NOT_SUPPORTED = Tags.key(Registries.BLOCK, "c", "relocation_not_supported");
      public static final TagKey<Block> ROPES = Tags.key(Registries.BLOCK, "c", "ropes");
      public static final TagKey<Block> SANDS = Tags.key(Registries.BLOCK, "c", "sands");
      public static final TagKey<Block> SANDS_COLORLESS = Tags.key(Registries.BLOCK, "c", "sands/colorless");
      public static final TagKey<Block> SANDS_RED = Tags.key(Registries.BLOCK, "c", "sands/red");
      public static final TagKey<Block> SANDSTONE_BLOCKS = Tags.key(Registries.BLOCK, "c", "sandstone/blocks");
      public static final TagKey<Block> SANDSTONE_SLABS = Tags.key(Registries.BLOCK, "c", "sandstone/slabs");
      public static final TagKey<Block> SANDSTONE_STAIRS = Tags.key(Registries.BLOCK, "c", "sandstone/stairs");
      public static final TagKey<Block> SANDSTONE_RED_BLOCKS = Tags.key(Registries.BLOCK, "c", "sandstone/red_blocks");
      public static final TagKey<Block> SANDSTONE_RED_SLABS = Tags.key(Registries.BLOCK, "c", "sandstone/red_slabs");
      public static final TagKey<Block> SANDSTONE_RED_STAIRS = Tags.key(Registries.BLOCK, "c", "sandstone/red_stairs");
      public static final TagKey<Block> SANDSTONE_UNCOLORED_BLOCKS = Tags.key(Registries.BLOCK, "c", "sandstone/uncolored_blocks");
      public static final TagKey<Block> SANDSTONE_UNCOLORED_SLABS = Tags.key(Registries.BLOCK, "c", "sandstone/uncolored_slabs");
      public static final TagKey<Block> SANDSTONE_UNCOLORED_STAIRS = Tags.key(Registries.BLOCK, "c", "sandstone/uncolored_stairs");
      public static final TagKey<Block> SKULLS = Tags.key(Registries.BLOCK, "c", "skulls");
      public static final TagKey<Block> STONES = Tags.key(Registries.BLOCK, "c", "stones");
      public static final TagKey<Block> STORAGE_BLOCKS = Tags.key(Registries.BLOCK, "c", "storage_blocks");
      public static final TagKey<Block> STORAGE_BLOCKS_BONE_MEAL = Tags.key(Registries.BLOCK, "c", "storage_blocks/bone_meal");
      public static final TagKey<Block> STORAGE_BLOCKS_COAL = Tags.key(Registries.BLOCK, "c", "storage_blocks/coal");
      public static final TagKey<Block> STORAGE_BLOCKS_COPPER = Tags.key(Registries.BLOCK, "c", "storage_blocks/copper");
      public static final TagKey<Block> STORAGE_BLOCKS_DIAMOND = Tags.key(Registries.BLOCK, "c", "storage_blocks/diamond");
      public static final TagKey<Block> STORAGE_BLOCKS_DRIED_KELP = Tags.key(Registries.BLOCK, "c", "storage_blocks/dried_kelp");
      public static final TagKey<Block> STORAGE_BLOCKS_EMERALD = Tags.key(Registries.BLOCK, "c", "storage_blocks/emerald");
      public static final TagKey<Block> STORAGE_BLOCKS_GOLD = Tags.key(Registries.BLOCK, "c", "storage_blocks/gold");
      public static final TagKey<Block> STORAGE_BLOCKS_IRON = Tags.key(Registries.BLOCK, "c", "storage_blocks/iron");
      public static final TagKey<Block> STORAGE_BLOCKS_LAPIS = Tags.key(Registries.BLOCK, "c", "storage_blocks/lapis");
      public static final TagKey<Block> STORAGE_BLOCKS_NETHERITE = Tags.key(Registries.BLOCK, "c", "storage_blocks/netherite");
      public static final TagKey<Block> STORAGE_BLOCKS_RAW_COPPER = Tags.key(Registries.BLOCK, "c", "storage_blocks/raw_copper");
      public static final TagKey<Block> STORAGE_BLOCKS_RAW_GOLD = Tags.key(Registries.BLOCK, "c", "storage_blocks/raw_gold");
      public static final TagKey<Block> STORAGE_BLOCKS_RAW_IRON = Tags.key(Registries.BLOCK, "c", "storage_blocks/raw_iron");
      public static final TagKey<Block> STORAGE_BLOCKS_REDSTONE = Tags.key(Registries.BLOCK, "c", "storage_blocks/redstone");
      public static final TagKey<Block> STORAGE_BLOCKS_SLIME = Tags.key(Registries.BLOCK, "c", "storage_blocks/slime");
      public static final TagKey<Block> STORAGE_BLOCKS_WHEAT = Tags.key(Registries.BLOCK, "c", "storage_blocks/wheat");
      public static final TagKey<Block> STRIPPED_LOGS = Tags.key(Registries.BLOCK, "c", "stripped_logs");
      public static final TagKey<Block> STRIPPED_WOODS = Tags.key(Registries.BLOCK, "c", "stripped_woods");
      public static final TagKey<Block> VILLAGER_JOB_SITES = Tags.key(Registries.BLOCK, "c", "villager_job_sites");
      public static final TagKey<Block> VILLAGER_FARMLANDS = Tags.key(Registries.BLOCK, "neoforge", "villager_farmlands");

      private Blocks() {
      }

      // ---- as que so o Forge tem ----
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> STORAGE_BLOCKS_AMETHYST = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "storage_blocks/amethyst"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> STORAGE_BLOCKS_QUARTZ = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "storage_blocks/quartz"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> CHORUS_ADDITIONALLY_GROWS_ON = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "chorus_additionally_grows_on"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> COBBLESTONE_NORMAL = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "cobblestone/normal"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> COBBLESTONE_INFESTED = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "cobblestone/infested"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> COBBLESTONE_MOSSY = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "cobblestone/mossy"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> COBBLESTONE_DEEPSLATE = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "cobblestone/deepslate"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> GRAVEL = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "gravel"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> NETHERRACK = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "netherrack"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> SAND = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "sand"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> SAND_COLORLESS = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "sand/colorless"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> SAND_RED = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "sand/red"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> GLASS = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> GLASS_BLACK = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass/black"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> GLASS_BLUE = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass/blue"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> GLASS_BROWN = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass/brown"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> GLASS_COLORLESS = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass/colorless"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> GLASS_CYAN = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass/cyan"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> GLASS_GRAY = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass/gray"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> GLASS_GREEN = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass/green"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> GLASS_LIGHT_BLUE = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass/light_blue"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> GLASS_LIGHT_GRAY = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass/light_gray"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> GLASS_LIME = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass/lime"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> GLASS_MAGENTA = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass/magenta"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> GLASS_ORANGE = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass/orange"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> GLASS_PINK = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass/pink"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> GLASS_PURPLE = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass/purple"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> GLASS_RED = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass/red"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> GLASS_WHITE = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass/white"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> GLASS_YELLOW = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass/yellow"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> STAINED_GLASS = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "stained_glass"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> GLASS_PANES_BLACK = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass_panes/black"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> GLASS_PANES_BLUE = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass_panes/blue"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> GLASS_PANES_BROWN = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass_panes/brown"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> GLASS_PANES_CYAN = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass_panes/cyan"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> GLASS_PANES_GRAY = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass_panes/gray"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> GLASS_PANES_GREEN = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass_panes/green"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> GLASS_PANES_LIGHT_BLUE = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass_panes/light_blue"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> GLASS_PANES_LIGHT_GRAY = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass_panes/light_gray"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> GLASS_PANES_LIME = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass_panes/lime"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> GLASS_PANES_MAGENTA = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass_panes/magenta"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> GLASS_PANES_ORANGE = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass_panes/orange"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> GLASS_PANES_PINK = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass_panes/pink"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> GLASS_PANES_PURPLE = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass_panes/purple"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> GLASS_PANES_RED = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass_panes/red"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> GLASS_PANES_WHITE = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass_panes/white"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> GLASS_PANES_YELLOW = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass_panes/yellow"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> STAINED_GLASS_PANES = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "stained_glass_panes"));
   }

   public static final class DamageTypes {
      public static final TagKey<DamageType> IS_MAGIC = Tags.key(Registries.DAMAGE_TYPE, "neoforge", "is_magic");
      public static final TagKey<DamageType> IS_POISON = Tags.key(Registries.DAMAGE_TYPE, "neoforge", "is_poison");
      public static final TagKey<DamageType> IS_WITHER = Tags.key(Registries.DAMAGE_TYPE, "neoforge", "is_wither");
      public static final TagKey<DamageType> IS_ENVIRONMENT = Tags.key(Registries.DAMAGE_TYPE, "neoforge", "is_environment");
      public static final TagKey<DamageType> IS_PHYSICAL = Tags.key(Registries.DAMAGE_TYPE, "neoforge", "is_physical");
      public static final TagKey<DamageType> IS_TECHNICAL = Tags.key(Registries.DAMAGE_TYPE, "neoforge", "is_technical");
      public static final TagKey<DamageType> NO_FLINCH = Tags.key(Registries.DAMAGE_TYPE, "neoforge", "no_flinch");

      private DamageTypes() {
      }
   }

   public static final class Enchantments {
      public static final TagKey<Enchantment> INCREASE_BLOCK_DROPS = Tags.key(Registries.ENCHANTMENT, "c", "increase_block_drops");
      public static final TagKey<Enchantment> INCREASE_ENTITY_DROPS = Tags.key(Registries.ENCHANTMENT, "c", "increase_entity_drops");
      public static final TagKey<Enchantment> WEAPON_DAMAGE_ENHANCEMENTS = Tags.key(Registries.ENCHANTMENT, "c", "weapon_damage_enhancements");
      public static final TagKey<Enchantment> ENTITY_SPEED_ENHANCEMENTS = Tags.key(Registries.ENCHANTMENT, "c", "entity_speed_enhancements");
      public static final TagKey<Enchantment> ENTITY_AUXILIARY_MOVEMENT_ENHANCEMENTS = Tags.key(
         Registries.ENCHANTMENT, "c", "entity_auxiliary_movement_enhancements"
      );
      public static final TagKey<Enchantment> ENTITY_DEFENSE_ENHANCEMENTS = Tags.key(Registries.ENCHANTMENT, "c", "entity_defense_enhancements");

      private Enchantments() {
      }
   }

   public static final class EntityTypes {
      public static final TagKey<EntityType<?>> BOSSES = Tags.key(Registries.ENTITY_TYPE, "c", "bosses");
      public static final TagKey<EntityType<?>> MINECARTS = Tags.key(Registries.ENTITY_TYPE, "c", "minecarts");
      public static final TagKey<EntityType<?>> BOATS = Tags.key(Registries.ENTITY_TYPE, "c", "boats");
      public static final TagKey<EntityType<?>> CAPTURING_NOT_SUPPORTED = Tags.key(Registries.ENTITY_TYPE, "c", "capturing_not_supported");
      public static final TagKey<EntityType<?>> TELEPORTING_NOT_SUPPORTED = Tags.key(Registries.ENTITY_TYPE, "c", "teleporting_not_supported");

      private EntityTypes() {
      }
   }

   public static final class Fluids {
      public static final TagKey<Fluid> WATER = Tags.key(Registries.FLUID, "c", "water");
      public static final TagKey<Fluid> LAVA = Tags.key(Registries.FLUID, "c", "lava");
      public static final TagKey<Fluid> MILK = Tags.key(Registries.FLUID, "c", "milk");
      public static final TagKey<Fluid> GASEOUS = Tags.key(Registries.FLUID, "c", "gaseous");
      public static final TagKey<Fluid> HONEY = Tags.key(Registries.FLUID, "c", "honey");
      public static final TagKey<Fluid> EXPERIENCE = Tags.key(Registries.FLUID, "c", "experience");
      public static final TagKey<Fluid> POTION = Tags.key(Registries.FLUID, "c", "potion");
      public static final TagKey<Fluid> SUSPICIOUS_STEW = Tags.key(Registries.FLUID, "c", "suspicious_stew");
      public static final TagKey<Fluid> MUSHROOM_STEW = Tags.key(Registries.FLUID, "c", "mushroom_stew");
      public static final TagKey<Fluid> RABBIT_STEW = Tags.key(Registries.FLUID, "c", "rabbit_stew");
      public static final TagKey<Fluid> BEETROOT_SOUP = Tags.key(Registries.FLUID, "c", "beetroot_soup");
      public static final TagKey<Fluid> HIDDEN_FROM_RECIPE_VIEWERS = Tags.key(Registries.FLUID, "c", "hidden_from_recipe_viewers");

      private Fluids() {
      }
   }

   public static final class Items {
      public static final TagKey<Item> PIGLIN_USABLE_CROSSBOWS = Tags.key(Registries.ITEM, "neoforge", "piglin_usable_crossbows");
      public static final TagKey<Item> PILLAGER_USABLE_CROSSBOWS = Tags.key(Registries.ITEM, "neoforge", "pillager_usable_crossbows");
      public static final TagKey<Item> SKELETON_USABLE_BOWS = Tags.key(Registries.ITEM, "neoforge", "skeleton_usable_bows");
      public static final TagKey<Item> BRICKS_RESIN = Tags.key(Registries.ITEM, "c", "bricks/resin");
      public static final TagKey<Item> CLUMPS = Tags.key(Registries.ITEM, "c", "clumps");
      public static final TagKey<Item> CLUMPS_RESIN = Tags.key(Registries.ITEM, "c", "clumps/resin");
      public static final TagKey<Item> FLOWERS_SMALL = Tags.key(Registries.ITEM, "c", "flowers/small");
      public static final TagKey<Item> FLOWERS_TALL = Tags.key(Registries.ITEM, "c", "flowers/tall");
      public static final TagKey<Item> FLOWERS = Tags.key(Registries.ITEM, "c", "flowers");
      public static final TagKey<Item> POTIONS_BOTTLE = Tags.key(Registries.ITEM, "c", "potions/bottle");
      public static final TagKey<Item> SEEDS_PITCHER_PLANT = Tags.key(Registries.ITEM, "c", "seeds/pitcher_plant");
      public static final TagKey<Item> STORAGE_BLOCKS_RESIN = Tags.key(Registries.ITEM, "c", "storage_blocks/resin");
      public static final TagKey<Item> ENCHANTING_FUELS = Tags.key(Registries.ITEM, "neoforge", "enchanting_fuels");
      public static final TagKey<Item> BARRELS = Tags.key(Registries.ITEM, "c", "barrels");
      public static final TagKey<Item> BARRELS_WOODEN = Tags.key(Registries.ITEM, "c", "barrels/wooden");
      public static final TagKey<Item> BONES = Tags.key(Registries.ITEM, "c", "bones");
      public static final TagKey<Item> BOOKSHELVES = Tags.key(Registries.ITEM, "c", "bookshelves");
      public static final TagKey<Item> BRICKS = Tags.key(Registries.ITEM, "c", "bricks");
      public static final TagKey<Item> BRICKS_NORMAL = Tags.key(Registries.ITEM, "c", "bricks/normal");
      public static final TagKey<Item> BRICKS_NETHER = Tags.key(Registries.ITEM, "c", "bricks/nether");
      public static final TagKey<Item> BUCKETS = Tags.key(Registries.ITEM, "c", "buckets");
      public static final TagKey<Item> BUCKETS_EMPTY = Tags.key(Registries.ITEM, "c", "buckets/empty");
      public static final TagKey<Item> BUCKETS_WATER = Tags.key(Registries.ITEM, "c", "buckets/water");
      public static final TagKey<Item> BUCKETS_LAVA = Tags.key(Registries.ITEM, "c", "buckets/lava");
      public static final TagKey<Item> BUCKETS_MILK = Tags.key(Registries.ITEM, "c", "buckets/milk");
      public static final TagKey<Item> BUCKETS_POWDER_SNOW = Tags.key(Registries.ITEM, "c", "buckets/powder_snow");
      public static final TagKey<Item> BUCKETS_ENTITY_WATER = Tags.key(Registries.ITEM, "c", "buckets/entity_water");
      public static final TagKey<Item> BUDDING_BLOCKS = Tags.key(Registries.ITEM, "c", "budding_blocks");
      public static final TagKey<Item> BUDS = Tags.key(Registries.ITEM, "c", "buds");
      public static final TagKey<Item> CHAINS = Tags.key(Registries.ITEM, "c", "chains");
      public static final TagKey<Item> CHESTS = Tags.key(Registries.ITEM, "c", "chests");
      public static final TagKey<Item> CHESTS_ENDER = Tags.key(Registries.ITEM, "c", "chests/ender");
      public static final TagKey<Item> CHESTS_TRAPPED = Tags.key(Registries.ITEM, "c", "chests/trapped");
      public static final TagKey<Item> CHESTS_WOODEN = Tags.key(Registries.ITEM, "c", "chests/wooden");
      public static final TagKey<Item> COBBLESTONES = Tags.key(Registries.ITEM, "c", "cobblestones");
      public static final TagKey<Item> COBBLESTONES_NORMAL = Tags.key(Registries.ITEM, "c", "cobblestones/normal");
      public static final TagKey<Item> COBBLESTONES_INFESTED = Tags.key(Registries.ITEM, "c", "cobblestones/infested");
      public static final TagKey<Item> COBBLESTONES_MOSSY = Tags.key(Registries.ITEM, "c", "cobblestones/mossy");
      public static final TagKey<Item> COBBLESTONES_DEEPSLATE = Tags.key(Registries.ITEM, "c", "cobblestones/deepslate");
      public static final TagKey<Item> CONCRETES = Tags.key(Registries.ITEM, "c", "concretes");
      public static final TagKey<Item> CONCRETE_POWDERS = Tags.key(Registries.ITEM, "c", "concrete_powders");
      public static final TagKey<Item> CLUSTERS = Tags.key(Registries.ITEM, "c", "clusters");
      public static final TagKey<Item> CROPS = Tags.key(Registries.ITEM, "c", "crops");
      public static final TagKey<Item> CROPS_BEETROOT = Tags.key(Registries.ITEM, "c", "crops/beetroot");
      public static final TagKey<Item> CROPS_CACTUS = Tags.key(Registries.ITEM, "c", "crops/cactus");
      public static final TagKey<Item> CROPS_CARROT = Tags.key(Registries.ITEM, "c", "crops/carrot");
      public static final TagKey<Item> CROPS_COCOA_BEAN = Tags.key(Registries.ITEM, "c", "crops/cocoa_bean");
      public static final TagKey<Item> CROPS_MELON = Tags.key(Registries.ITEM, "c", "crops/melon");
      public static final TagKey<Item> CROPS_NETHER_WART = Tags.key(Registries.ITEM, "c", "crops/nether_wart");
      public static final TagKey<Item> CROPS_POTATO = Tags.key(Registries.ITEM, "c", "crops/potato");
      public static final TagKey<Item> CROPS_PUMPKIN = Tags.key(Registries.ITEM, "c", "crops/pumpkin");
      public static final TagKey<Item> CROPS_SUGAR_CANE = Tags.key(Registries.ITEM, "c", "crops/sugar_cane");
      public static final TagKey<Item> CROPS_WHEAT = Tags.key(Registries.ITEM, "c", "crops/wheat");
      public static final TagKey<Item> DRINKS = Tags.key(Registries.ITEM, "c", "drinks");
      public static final TagKey<Item> DRINKS_WATER = Tags.key(Registries.ITEM, "c", "drinks/water");
      public static final TagKey<Item> DRINKS_WATERY = Tags.key(Registries.ITEM, "c", "drinks/watery");
      public static final TagKey<Item> DRINKS_MILK = Tags.key(Registries.ITEM, "c", "drinks/milk");
      public static final TagKey<Item> DRINKS_HONEY = Tags.key(Registries.ITEM, "c", "drinks/honey");
      public static final TagKey<Item> DRINKS_MAGIC = Tags.key(Registries.ITEM, "c", "drinks/magic");
      public static final TagKey<Item> DRINKS_OMINOUS = Tags.key(Registries.ITEM, "c", "drinks/ominous");
      public static final TagKey<Item> DRINKS_JUICE = Tags.key(Registries.ITEM, "c", "drinks/juice");
      public static final TagKey<Item> DRINK_CONTAINING_BOTTLE = Tags.key(Registries.ITEM, "c", "drink_containing/bottle");
      public static final TagKey<Item> DRINK_CONTAINING_BUCKET = Tags.key(Registries.ITEM, "c", "drink_containing/bucket");
      public static final TagKey<Item> DUSTS = Tags.key(Registries.ITEM, "c", "dusts");
      public static final TagKey<Item> DUSTS_REDSTONE = Tags.key(Registries.ITEM, "c", "dusts/redstone");
      public static final TagKey<Item> DUSTS_GLOWSTONE = Tags.key(Registries.ITEM, "c", "dusts/glowstone");
      public static final TagKey<Item> DYED = Tags.key(Registries.ITEM, "c", "dyed");
      public static final TagKey<Item> DYED_BLACK = Tags.key(Registries.ITEM, "c", "dyed/black");
      public static final TagKey<Item> DYED_BLUE = Tags.key(Registries.ITEM, "c", "dyed/blue");
      public static final TagKey<Item> DYED_BROWN = Tags.key(Registries.ITEM, "c", "dyed/brown");
      public static final TagKey<Item> DYED_CYAN = Tags.key(Registries.ITEM, "c", "dyed/cyan");
      public static final TagKey<Item> DYED_GRAY = Tags.key(Registries.ITEM, "c", "dyed/gray");
      public static final TagKey<Item> DYED_GREEN = Tags.key(Registries.ITEM, "c", "dyed/green");
      public static final TagKey<Item> DYED_LIGHT_BLUE = Tags.key(Registries.ITEM, "c", "dyed/light_blue");
      public static final TagKey<Item> DYED_LIGHT_GRAY = Tags.key(Registries.ITEM, "c", "dyed/light_gray");
      public static final TagKey<Item> DYED_LIME = Tags.key(Registries.ITEM, "c", "dyed/lime");
      public static final TagKey<Item> DYED_MAGENTA = Tags.key(Registries.ITEM, "c", "dyed/magenta");
      public static final TagKey<Item> DYED_ORANGE = Tags.key(Registries.ITEM, "c", "dyed/orange");
      public static final TagKey<Item> DYED_PINK = Tags.key(Registries.ITEM, "c", "dyed/pink");
      public static final TagKey<Item> DYED_PURPLE = Tags.key(Registries.ITEM, "c", "dyed/purple");
      public static final TagKey<Item> DYED_RED = Tags.key(Registries.ITEM, "c", "dyed/red");
      public static final TagKey<Item> DYED_WHITE = Tags.key(Registries.ITEM, "c", "dyed/white");
      public static final TagKey<Item> DYED_YELLOW = Tags.key(Registries.ITEM, "c", "dyed/yellow");
      public static final TagKey<Item> DYES = Tags.key(Registries.ITEM, "c", "dyes");
      public static final TagKey<Item> DYES_BLACK = Tags.key(Registries.ITEM, "c", "dyes/black");
      public static final TagKey<Item> DYES_RED = Tags.key(Registries.ITEM, "c", "dyes/red");
      public static final TagKey<Item> DYES_GREEN = Tags.key(Registries.ITEM, "c", "dyes/green");
      public static final TagKey<Item> DYES_BROWN = Tags.key(Registries.ITEM, "c", "dyes/brown");
      public static final TagKey<Item> DYES_BLUE = Tags.key(Registries.ITEM, "c", "dyes/blue");
      public static final TagKey<Item> DYES_PURPLE = Tags.key(Registries.ITEM, "c", "dyes/purple");
      public static final TagKey<Item> DYES_CYAN = Tags.key(Registries.ITEM, "c", "dyes/cyan");
      public static final TagKey<Item> DYES_LIGHT_GRAY = Tags.key(Registries.ITEM, "c", "dyes/light_gray");
      public static final TagKey<Item> DYES_GRAY = Tags.key(Registries.ITEM, "c", "dyes/gray");
      public static final TagKey<Item> DYES_PINK = Tags.key(Registries.ITEM, "c", "dyes/pink");
      public static final TagKey<Item> DYES_LIME = Tags.key(Registries.ITEM, "c", "dyes/lime");
      public static final TagKey<Item> DYES_YELLOW = Tags.key(Registries.ITEM, "c", "dyes/yellow");
      public static final TagKey<Item> DYES_LIGHT_BLUE = Tags.key(Registries.ITEM, "c", "dyes/light_blue");
      public static final TagKey<Item> DYES_MAGENTA = Tags.key(Registries.ITEM, "c", "dyes/magenta");
      public static final TagKey<Item> DYES_ORANGE = Tags.key(Registries.ITEM, "c", "dyes/orange");
      public static final TagKey<Item> DYES_WHITE = Tags.key(Registries.ITEM, "c", "dyes/white");
      public static final TagKey<Item> EGGS = Tags.key(Registries.ITEM, "c", "eggs");
      public static final TagKey<Item> END_STONES = Tags.key(Registries.ITEM, "c", "end_stones");
      public static final TagKey<Item> ENDER_PEARLS = Tags.key(Registries.ITEM, "c", "ender_pearls");
      public static final TagKey<Item> FEATHERS = Tags.key(Registries.ITEM, "c", "feathers");
      public static final TagKey<Item> FENCE_GATES = Tags.key(Registries.ITEM, "c", "fence_gates");
      public static final TagKey<Item> FENCE_GATES_WOODEN = Tags.key(Registries.ITEM, "c", "fence_gates/wooden");
      public static final TagKey<Item> FENCES = Tags.key(Registries.ITEM, "c", "fences");
      public static final TagKey<Item> FENCES_NETHER_BRICK = Tags.key(Registries.ITEM, "c", "fences/nether_brick");
      public static final TagKey<Item> FENCES_WOODEN = Tags.key(Registries.ITEM, "c", "fences/wooden");
      public static final TagKey<Item> FERTILIZERS = Tags.key(Registries.ITEM, "c", "fertilizers");
      public static final TagKey<Item> FOODS = Tags.key(Registries.ITEM, "c", "foods");
      public static final TagKey<Item> FOODS_FRUIT = Tags.key(Registries.ITEM, "c", "foods/fruit");
      public static final TagKey<Item> FOODS_VEGETABLE = Tags.key(Registries.ITEM, "c", "foods/vegetable");
      public static final TagKey<Item> FOODS_BERRY = Tags.key(Registries.ITEM, "c", "foods/berry");
      public static final TagKey<Item> FOODS_BREAD = Tags.key(Registries.ITEM, "c", "foods/bread");
      public static final TagKey<Item> FOODS_COOKIE = Tags.key(Registries.ITEM, "c", "foods/cookie");
      public static final TagKey<Item> FOODS_DOUGH = Tags.key(Registries.ITEM, "c", "foods/dough");
      public static final TagKey<Item> FOODS_RAW_MEAT = Tags.key(Registries.ITEM, "c", "foods/raw_meat");
      public static final TagKey<Item> FOODS_COOKED_MEAT = Tags.key(Registries.ITEM, "c", "foods/cooked_meat");
      public static final TagKey<Item> FOODS_RAW_FISH = Tags.key(Registries.ITEM, "c", "foods/raw_fish");
      public static final TagKey<Item> FOODS_COOKED_FISH = Tags.key(Registries.ITEM, "c", "foods/cooked_fish");
      public static final TagKey<Item> FOODS_SOUP = Tags.key(Registries.ITEM, "c", "foods/soup");
      public static final TagKey<Item> FOODS_CANDY = Tags.key(Registries.ITEM, "c", "foods/candy");
      public static final TagKey<Item> FOODS_PIE = Tags.key(Registries.ITEM, "c", "foods/pie");
      public static final TagKey<Item> FOODS_GOLDEN = Tags.key(Registries.ITEM, "c", "foods/golden");
      public static final TagKey<Item> FOODS_EDIBLE_WHEN_PLACED = Tags.key(Registries.ITEM, "c", "foods/edible_when_placed");
      public static final TagKey<Item> FOODS_FOOD_POISONING = Tags.key(Registries.ITEM, "c", "foods/food_poisoning");
      public static final TagKey<Item> ANIMAL_FOODS = Tags.key(Registries.ITEM, "c", "animal_foods");
      public static final TagKey<Item> GEMS = Tags.key(Registries.ITEM, "c", "gems");
      public static final TagKey<Item> GEMS_DIAMOND = Tags.key(Registries.ITEM, "c", "gems/diamond");
      public static final TagKey<Item> GEMS_EMERALD = Tags.key(Registries.ITEM, "c", "gems/emerald");
      public static final TagKey<Item> GEMS_AMETHYST = Tags.key(Registries.ITEM, "c", "gems/amethyst");
      public static final TagKey<Item> GEMS_LAPIS = Tags.key(Registries.ITEM, "c", "gems/lapis");
      public static final TagKey<Item> GEMS_PRISMARINE = Tags.key(Registries.ITEM, "c", "gems/prismarine");
      public static final TagKey<Item> GEMS_QUARTZ = Tags.key(Registries.ITEM, "c", "gems/quartz");
      public static final TagKey<Item> GLASS_BLOCKS = Tags.key(Registries.ITEM, "c", "glass_blocks");
      public static final TagKey<Item> GLASS_BLOCKS_COLORLESS = Tags.key(Registries.ITEM, "c", "glass_blocks/colorless");
      public static final TagKey<Item> GLASS_BLOCKS_CHEAP = Tags.key(Registries.ITEM, "c", "glass_blocks/cheap");
      public static final TagKey<Item> GLASS_BLOCKS_TINTED = Tags.key(Registries.ITEM, "c", "glass_blocks/tinted");
      public static final TagKey<Item> GLASS_PANES = Tags.key(Registries.ITEM, "c", "glass_panes");
      public static final TagKey<Item> GLASS_PANES_COLORLESS = Tags.key(Registries.ITEM, "c", "glass_panes/colorless");
      public static final TagKey<Item> GLAZED_TERRACOTTAS = Tags.key(Registries.ITEM, "c", "glazed_terracottas");
      public static final TagKey<Item> GRAVELS = Tags.key(Registries.ITEM, "c", "gravels");
      public static final TagKey<Item> GUNPOWDERS = Tags.key(Registries.ITEM, "c", "gunpowders");
      public static final TagKey<Item> HIDDEN_FROM_RECIPE_VIEWERS = Tags.key(Registries.ITEM, "c", "hidden_from_recipe_viewers");
      public static final TagKey<Item> INGOTS = Tags.key(Registries.ITEM, "c", "ingots");
      public static final TagKey<Item> INGOTS_COPPER = Tags.key(Registries.ITEM, "c", "ingots/copper");
      public static final TagKey<Item> INGOTS_GOLD = Tags.key(Registries.ITEM, "c", "ingots/gold");
      public static final TagKey<Item> INGOTS_IRON = Tags.key(Registries.ITEM, "c", "ingots/iron");
      public static final TagKey<Item> INGOTS_NETHERITE = Tags.key(Registries.ITEM, "c", "ingots/netherite");
      public static final TagKey<Item> LEATHERS = Tags.key(Registries.ITEM, "c", "leathers");
      public static final TagKey<Item> MUSHROOMS = Tags.key(Registries.ITEM, "c", "mushrooms");
      public static final TagKey<Item> MUSIC_DISCS = Tags.key(Registries.ITEM, "c", "music_discs");
      public static final TagKey<Item> LOOM_PATTERNS = Tags.key(Registries.ITEM, "c", "loom_patterns");
      public static final TagKey<Item> NETHER_STARS = Tags.key(Registries.ITEM, "c", "nether_stars");
      public static final TagKey<Item> NETHERRACKS = Tags.key(Registries.ITEM, "c", "netherracks");
      public static final TagKey<Item> NUGGETS = Tags.key(Registries.ITEM, "c", "nuggets");
      public static final TagKey<Item> NUGGETS_GOLD = Tags.key(Registries.ITEM, "c", "nuggets/gold");
      public static final TagKey<Item> NUGGETS_IRON = Tags.key(Registries.ITEM, "c", "nuggets/iron");
      public static final TagKey<Item> OBSIDIANS = Tags.key(Registries.ITEM, "c", "obsidians");
      public static final TagKey<Item> OBSIDIANS_NORMAL = Tags.key(Registries.ITEM, "c", "obsidians/normal");
      public static final TagKey<Item> OBSIDIANS_CRYING = Tags.key(Registries.ITEM, "c", "obsidians/crying");
      public static final TagKey<Item> ORE_BEARING_GROUND_DEEPSLATE = Tags.key(Registries.ITEM, "c", "ore_bearing_ground/deepslate");
      public static final TagKey<Item> ORE_BEARING_GROUND_NETHERRACK = Tags.key(Registries.ITEM, "c", "ore_bearing_ground/netherrack");
      public static final TagKey<Item> ORE_BEARING_GROUND_STONE = Tags.key(Registries.ITEM, "c", "ore_bearing_ground/stone");
      public static final TagKey<Item> ORE_RATES_DENSE = Tags.key(Registries.ITEM, "c", "ore_rates/dense");
      public static final TagKey<Item> ORE_RATES_SINGULAR = Tags.key(Registries.ITEM, "c", "ore_rates/singular");
      public static final TagKey<Item> ORE_RATES_SPARSE = Tags.key(Registries.ITEM, "c", "ore_rates/sparse");
      public static final TagKey<Item> ORES = Tags.key(Registries.ITEM, "c", "ores");
      public static final TagKey<Item> ORES_COAL = Tags.key(Registries.ITEM, "c", "ores/coal");
      public static final TagKey<Item> ORES_COPPER = Tags.key(Registries.ITEM, "c", "ores/copper");
      public static final TagKey<Item> ORES_DIAMOND = Tags.key(Registries.ITEM, "c", "ores/diamond");
      public static final TagKey<Item> ORES_EMERALD = Tags.key(Registries.ITEM, "c", "ores/emerald");
      public static final TagKey<Item> ORES_GOLD = Tags.key(Registries.ITEM, "c", "ores/gold");
      public static final TagKey<Item> ORES_IRON = Tags.key(Registries.ITEM, "c", "ores/iron");
      public static final TagKey<Item> ORES_LAPIS = Tags.key(Registries.ITEM, "c", "ores/lapis");
      public static final TagKey<Item> ORES_NETHERITE_SCRAP = Tags.key(Registries.ITEM, "c", "ores/netherite_scrap");
      public static final TagKey<Item> ORES_QUARTZ = Tags.key(Registries.ITEM, "c", "ores/quartz");
      public static final TagKey<Item> ORES_REDSTONE = Tags.key(Registries.ITEM, "c", "ores/redstone");
      public static final TagKey<Item> ORES_IN_GROUND_DEEPSLATE = Tags.key(Registries.ITEM, "c", "ores_in_ground/deepslate");
      public static final TagKey<Item> ORES_IN_GROUND_NETHERRACK = Tags.key(Registries.ITEM, "c", "ores_in_ground/netherrack");
      public static final TagKey<Item> ORES_IN_GROUND_STONE = Tags.key(Registries.ITEM, "c", "ores_in_ground/stone");
      public static final TagKey<Item> PLAYER_WORKSTATIONS_CRAFTING_TABLES = Tags.key(Registries.ITEM, "c", "player_workstations/crafting_tables");
      public static final TagKey<Item> PLAYER_WORKSTATIONS_FURNACES = Tags.key(Registries.ITEM, "c", "player_workstations/furnaces");
      public static final TagKey<Item> POTIONS = Tags.key(Registries.ITEM, "c", "potions");
      public static final TagKey<Item> POTION_BOTTLE = Tags.key(Registries.ITEM, "c", "potions/bottle");
      public static final TagKey<Item> PUMPKINS = Tags.key(Registries.ITEM, "c", "pumpkins");
      public static final TagKey<Item> PUMPKINS_NORMAL = Tags.key(Registries.ITEM, "c", "pumpkins/normal");
      public static final TagKey<Item> PUMPKINS_CARVED = Tags.key(Registries.ITEM, "c", "pumpkins/carved");
      public static final TagKey<Item> PUMPKINS_JACK_O_LANTERNS = Tags.key(Registries.ITEM, "c", "pumpkins/jack_o_lanterns");
      public static final TagKey<Item> RAW_MATERIALS = Tags.key(Registries.ITEM, "c", "raw_materials");
      public static final TagKey<Item> RAW_MATERIALS_COPPER = Tags.key(Registries.ITEM, "c", "raw_materials/copper");
      public static final TagKey<Item> RAW_MATERIALS_GOLD = Tags.key(Registries.ITEM, "c", "raw_materials/gold");
      public static final TagKey<Item> RAW_MATERIALS_IRON = Tags.key(Registries.ITEM, "c", "raw_materials/iron");
      public static final TagKey<Item> RODS = Tags.key(Registries.ITEM, "c", "rods");
      public static final TagKey<Item> RODS_BLAZE = Tags.key(Registries.ITEM, "c", "rods/blaze");
      public static final TagKey<Item> RODS_BREEZE = Tags.key(Registries.ITEM, "c", "rods/breeze");
      public static final TagKey<Item> RODS_WOODEN = Tags.key(Registries.ITEM, "c", "rods/wooden");
      public static final TagKey<Item> ROPES = Tags.key(Registries.ITEM, "c", "ropes");
      public static final TagKey<Item> SANDS = Tags.key(Registries.ITEM, "c", "sands");
      public static final TagKey<Item> SANDS_COLORLESS = Tags.key(Registries.ITEM, "c", "sands/colorless");
      public static final TagKey<Item> SANDS_RED = Tags.key(Registries.ITEM, "c", "sands/red");
      public static final TagKey<Item> SANDSTONE_BLOCKS = Tags.key(Registries.ITEM, "c", "sandstone/blocks");
      public static final TagKey<Item> SANDSTONE_SLABS = Tags.key(Registries.ITEM, "c", "sandstone/slabs");
      public static final TagKey<Item> SANDSTONE_STAIRS = Tags.key(Registries.ITEM, "c", "sandstone/stairs");
      public static final TagKey<Item> SANDSTONE_RED_BLOCKS = Tags.key(Registries.ITEM, "c", "sandstone/red_blocks");
      public static final TagKey<Item> SANDSTONE_RED_SLABS = Tags.key(Registries.ITEM, "c", "sandstone/red_slabs");
      public static final TagKey<Item> SANDSTONE_RED_STAIRS = Tags.key(Registries.ITEM, "c", "sandstone/red_stairs");
      public static final TagKey<Item> SANDSTONE_UNCOLORED_BLOCKS = Tags.key(Registries.ITEM, "c", "sandstone/uncolored_blocks");
      public static final TagKey<Item> SANDSTONE_UNCOLORED_SLABS = Tags.key(Registries.ITEM, "c", "sandstone/uncolored_slabs");
      public static final TagKey<Item> SANDSTONE_UNCOLORED_STAIRS = Tags.key(Registries.ITEM, "c", "sandstone/uncolored_stairs");
      public static final TagKey<Item> SEEDS = Tags.key(Registries.ITEM, "c", "seeds");
      public static final TagKey<Item> SEEDS_BEETROOT = Tags.key(Registries.ITEM, "c", "seeds/beetroot");
      public static final TagKey<Item> SEEDS_MELON = Tags.key(Registries.ITEM, "c", "seeds/melon");
      public static final TagKey<Item> SEEDS_PUMPKIN = Tags.key(Registries.ITEM, "c", "seeds/pumpkin");
      public static final TagKey<Item> SEEDS_TORCHFLOWER = Tags.key(Registries.ITEM, "c", "seeds/torchflower");
      public static final TagKey<Item> SEEDS_WHEAT = Tags.key(Registries.ITEM, "c", "seeds/wheat");
      public static final TagKey<Item> SHULKER_BOXES = Tags.key(Registries.ITEM, "c", "shulker_boxes");
      public static final TagKey<Item> SLIME_BALLS = Tags.key(Registries.ITEM, "c", "slime_balls");
      @Deprecated
      public static final TagKey<Item> SLIMEBALLS = Tags.key(Registries.ITEM, "c", "slimeballs");
      public static final TagKey<Item> STONES = Tags.key(Registries.ITEM, "c", "stones");
      public static final TagKey<Item> STORAGE_BLOCKS = Tags.key(Registries.ITEM, "c", "storage_blocks");
      public static final TagKey<Item> STORAGE_BLOCKS_BONE_MEAL = Tags.key(Registries.ITEM, "c", "storage_blocks/bone_meal");
      public static final TagKey<Item> STORAGE_BLOCKS_COAL = Tags.key(Registries.ITEM, "c", "storage_blocks/coal");
      public static final TagKey<Item> STORAGE_BLOCKS_COPPER = Tags.key(Registries.ITEM, "c", "storage_blocks/copper");
      public static final TagKey<Item> STORAGE_BLOCKS_DIAMOND = Tags.key(Registries.ITEM, "c", "storage_blocks/diamond");
      public static final TagKey<Item> STORAGE_BLOCKS_DRIED_KELP = Tags.key(Registries.ITEM, "c", "storage_blocks/dried_kelp");
      public static final TagKey<Item> STORAGE_BLOCKS_EMERALD = Tags.key(Registries.ITEM, "c", "storage_blocks/emerald");
      public static final TagKey<Item> STORAGE_BLOCKS_GOLD = Tags.key(Registries.ITEM, "c", "storage_blocks/gold");
      public static final TagKey<Item> STORAGE_BLOCKS_IRON = Tags.key(Registries.ITEM, "c", "storage_blocks/iron");
      public static final TagKey<Item> STORAGE_BLOCKS_LAPIS = Tags.key(Registries.ITEM, "c", "storage_blocks/lapis");
      public static final TagKey<Item> STORAGE_BLOCKS_NETHERITE = Tags.key(Registries.ITEM, "c", "storage_blocks/netherite");
      public static final TagKey<Item> STORAGE_BLOCKS_RAW_COPPER = Tags.key(Registries.ITEM, "c", "storage_blocks/raw_copper");
      public static final TagKey<Item> STORAGE_BLOCKS_RAW_GOLD = Tags.key(Registries.ITEM, "c", "storage_blocks/raw_gold");
      public static final TagKey<Item> STORAGE_BLOCKS_RAW_IRON = Tags.key(Registries.ITEM, "c", "storage_blocks/raw_iron");
      public static final TagKey<Item> STORAGE_BLOCKS_REDSTONE = Tags.key(Registries.ITEM, "c", "storage_blocks/redstone");
      public static final TagKey<Item> STORAGE_BLOCKS_SLIME = Tags.key(Registries.ITEM, "c", "storage_blocks/slime");
      public static final TagKey<Item> STORAGE_BLOCKS_WHEAT = Tags.key(Registries.ITEM, "c", "storage_blocks/wheat");
      public static final TagKey<Item> STRINGS = Tags.key(Registries.ITEM, "c", "strings");
      public static final TagKey<Item> STRIPPED_LOGS = Tags.key(Registries.ITEM, "c", "stripped_logs");
      public static final TagKey<Item> STRIPPED_WOODS = Tags.key(Registries.ITEM, "c", "stripped_woods");
      public static final TagKey<Item> VILLAGER_JOB_SITES = Tags.key(Registries.ITEM, "c", "villager_job_sites");
      public static final TagKey<Item> TOOLS = Tags.key(Registries.ITEM, "c", "tools");
      public static final TagKey<Item> TOOLS_SHIELD = Tags.key(Registries.ITEM, "c", "tools/shield");
      public static final TagKey<Item> TOOLS_BOW = Tags.key(Registries.ITEM, "c", "tools/bow");
      public static final TagKey<Item> TOOLS_CROSSBOW = Tags.key(Registries.ITEM, "c", "tools/crossbow");
      public static final TagKey<Item> TOOLS_FISHING_ROD = Tags.key(Registries.ITEM, "c", "tools/fishing_rod");
      public static final TagKey<Item> TOOLS_SPEAR = Tags.key(Registries.ITEM, "c", "tools/spear");
      public static final TagKey<Item> TOOLS_SHEAR = Tags.key(Registries.ITEM, "c", "tools/shear");
      public static final TagKey<Item> TOOLS_BRUSH = Tags.key(Registries.ITEM, "c", "tools/brush");
      public static final TagKey<Item> TOOLS_IGNITER = Tags.key(Registries.ITEM, "c", "tools/igniter");
      public static final TagKey<Item> TOOLS_MACE = Tags.key(Registries.ITEM, "c", "tools/mace");
      public static final TagKey<Item> TOOLS_WRENCH = Tags.key(Registries.ITEM, "c", "tools/wrench");
      public static final TagKey<Item> MELEE_WEAPON_TOOLS = Tags.key(Registries.ITEM, "c", "tools/melee_weapon");
      public static final TagKey<Item> RANGED_WEAPON_TOOLS = Tags.key(Registries.ITEM, "c", "tools/ranged_weapon");
      public static final TagKey<Item> MINING_TOOL_TOOLS = Tags.key(Registries.ITEM, "c", "tools/mining_tool");
      public static final TagKey<Item> ARMORS = Tags.key(Registries.ITEM, "c", "armors");
      public static final TagKey<Item> ENCHANTABLES = Tags.key(Registries.ITEM, "c", "enchantables");

      private Items() {
      }

      // ---- as que so o Forge tem ----
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> COBBLESTONE_NORMAL = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "cobblestone/normal"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> COBBLESTONE_INFESTED = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "cobblestone/infested"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> COBBLESTONE_MOSSY = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "cobblestone/mossy"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> COBBLESTONE_DEEPSLATE = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "cobblestone/deepslate"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> GRAVEL = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "gravel"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> GUNPOWDER = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "gunpowder"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> NETHERRACK = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "netherrack"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> SAND = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "sand"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> SAND_COLORLESS = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "sand/colorless"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> SAND_RED = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "sand/red"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> STORAGE_BLOCKS_AMETHYST = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "storage_blocks/amethyst"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> STORAGE_BLOCKS_QUARTZ = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "storage_blocks/quartz"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> DUSTS_PRISMARINE = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "dusts/prismarine"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> GLASS = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> GLASS_BLACK = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass/black"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> GLASS_BLUE = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass/blue"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> GLASS_BROWN = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass/brown"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> GLASS_COLORLESS = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass/colorless"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> GLASS_CYAN = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass/cyan"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> GLASS_GRAY = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass/gray"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> GLASS_GREEN = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass/green"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> GLASS_LIGHT_BLUE = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass/light_blue"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> GLASS_LIGHT_GRAY = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass/light_gray"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> GLASS_LIME = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass/lime"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> GLASS_MAGENTA = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass/magenta"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> GLASS_ORANGE = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass/orange"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> GLASS_PINK = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass/pink"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> GLASS_PURPLE = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass/purple"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> GLASS_RED = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass/red"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> GLASS_WHITE = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass/white"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> GLASS_YELLOW = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass/yellow"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> STAINED_GLASS = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "stained_glass"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> GLASS_PANES_BLACK = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass_panes/black"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> GLASS_PANES_BLUE = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass_panes/blue"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> GLASS_PANES_BROWN = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass_panes/brown"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> GLASS_PANES_CYAN = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass_panes/cyan"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> GLASS_PANES_GRAY = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass_panes/gray"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> GLASS_PANES_GREEN = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass_panes/green"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> GLASS_PANES_LIGHT_BLUE = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass_panes/light_blue"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> GLASS_PANES_LIGHT_GRAY = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass_panes/light_gray"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> GLASS_PANES_LIME = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass_panes/lime"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> GLASS_PANES_MAGENTA = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass_panes/magenta"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> GLASS_PANES_ORANGE = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass_panes/orange"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> GLASS_PANES_PINK = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass_panes/pink"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> GLASS_PANES_PURPLE = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass_panes/purple"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> GLASS_PANES_RED = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass_panes/red"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> GLASS_PANES_WHITE = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass_panes/white"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> GLASS_PANES_YELLOW = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "glass_panes/yellow"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> STAINED_GLASS_PANES = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "stained_glass_panes"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> ARMORS_HELMETS = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "armors/helmets"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> ARMORS_CHESTPLATES = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "armors/chestplates"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> ARMORS_LEGGINGS = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "armors/leggings"));
      public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> ARMORS_BOOTS = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "armors/boots"));
   }

   public static final class Structures {
      public static final TagKey<Structure> HIDDEN_FROM_DISPLAYERS = Tags.key(Registries.STRUCTURE, "c", "hidden_from_displayers");
      public static final TagKey<Structure> HIDDEN_FROM_LOCATOR_SELECTION = Tags.key(Registries.STRUCTURE, "c", "hidden_from_locator_selection");

      private Structures() {
      }
   }
}
