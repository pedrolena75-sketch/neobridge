package net.neoforged.neoforge.registries.datamaps.builtin;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.datamaps.DataMapType;

public final class NeoForgeDataMaps {
   public static final DataMapType<Item, Compostable> COMPOSTABLES = DataMapType.builder(id("compostables"), Registries.ITEM, Compostable.CODEC)
      .synced(Compostable.CODEC, false)
      .build();
   public static final DataMapType<Item, FurnaceFuel> FURNACE_FUELS = DataMapType.builder(id("furnace_fuels"), Registries.ITEM, FurnaceFuel.CODEC)
      .synced(FurnaceFuel.CODEC, false)
      .build();
   public static final DataMapType<Block, Oxidizable> OXIDIZABLES = DataMapType.builder(id("oxidizables"), Registries.BLOCK, Oxidizable.CODEC)
      .synced(Oxidizable.CODEC, false)
      .build();
   public static final DataMapType<Block, Waxable> WAXABLES = DataMapType.builder(id("waxables"), Registries.BLOCK, Waxable.CODEC)
      .synced(Waxable.CODEC, false)
      .build();
   public static final DataMapType<VillagerProfession, RaidHeroGift> RAID_HERO_GIFTS = DataMapType.builder(
         id("raid_hero_gifts"), Registries.VILLAGER_PROFESSION, RaidHeroGift.CODEC
      )
      .build();
   public static final DataMapType<EntityType<?>, ParrotImitation> PARROT_IMITATIONS = DataMapType.builder(
         id("parrot_imitations"), Registries.ENTITY_TYPE, ParrotImitation.CODEC
      )
      .build();

   private NeoForgeDataMaps() {
   }

   private static ResourceLocation id(String path) {
      return ResourceLocation.fromNamespaceAndPath("neoforge", path);
   }
}
