/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.registries;

import com.mojang.serialization.MapCodec;
import dev.neobridge.registry.ExtraRegistries;
import net.minecraft.core.Registry;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.crafting.IngredientType;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.crafting.FluidIngredientType;

public final class NeoForgeRegistries {
   public static final Registry<AttachmentType<?>> ATTACHMENT_TYPES = ExtraRegistries.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES);
   public static final Registry<IngredientType<?>> INGREDIENT_TYPES = ExtraRegistries.create(NeoForgeRegistries.Keys.INGREDIENT_TYPES);
   public static final Registry<FluidIngredientType<?>> FLUID_INGREDIENT_TYPES = ExtraRegistries.create(NeoForgeRegistries.Keys.FLUID_INGREDIENT_TYPES);
   public static final Registry<MapCodec<? extends IGlobalLootModifier>> GLOBAL_LOOT_MODIFIER_SERIALIZERS = ExtraRegistries.create(
      NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS
   );
   public static final Registry<MapCodec<? extends ICondition>> CONDITION_SERIALIZERS = ExtraRegistries.create(NeoForgeRegistries.Keys.CONDITION_CODECS);
   // shortcut: estes dois registam-se mas nao mudam a geracao; ligar quando um mod precisar de modificar estruturas
   public static final Registry<com.mojang.serialization.MapCodec<? extends net.neoforged.neoforge.common.world.StructureModifier>> STRUCTURE_MODIFIER_SERIALIZERS = ExtraRegistries.create(
      NeoForgeRegistries.Keys.STRUCTURE_MODIFIER_SERIALIZERS
   );
   public static final Registry<net.neoforged.neoforge.registries.holdersets.HolderSetType> HOLDER_SET_TYPES = ExtraRegistries.create(NeoForgeRegistries.Keys.HOLDER_SET_TYPES);
   public static final Registry<MapCodec<? extends BiomeModifier>> BIOME_MODIFIER_SERIALIZERS = ExtraRegistries.create(
      NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS
   );
   public static final Registry<FluidType> FLUID_TYPES = ExtraRegistries.create(NeoForgeRegistries.Keys.FLUID_TYPES);
   public static final Registry<EntityDataSerializer<?>> ENTITY_DATA_SERIALIZERS = ExtraRegistries.create(NeoForgeRegistries.Keys.ENTITY_DATA_SERIALIZERS);

   private NeoForgeRegistries() {
   }

   /**
    * Liga os serializadores de dados de entidade ao vanilla. Este registo e so uma lista: quem le e escreve os dados
    * sincronizados das entidades e o EntityDataSerializers do vanilla, e um serializador que nao esteja la devolve id
    * -1, o que parte a ligacao do jogador com "Unknown serializer type". E o caso das carruagens do Create.
    *
    * <p>A ordem tem de ser a mesma no cliente e no servidor, e e: percorre-se o registo pela ordem dos ids, que vem da
    * ordem por que os mods registaram, igual dos dois lados.
    */
   public static void neobridge$bakeEntityDataSerializers() {
      for (EntityDataSerializer<?> serializer : ENTITY_DATA_SERIALIZERS) {
         if (net.minecraft.network.syncher.EntityDataSerializers.getSerializedId(serializer) < 0) {
            net.minecraft.network.syncher.EntityDataSerializers.registerSerializer(serializer);
         }
      }
   }

   public static final class Keys {
      public static final ResourceKey<Registry<AttachmentType<?>>> ATTACHMENT_TYPES = key("attachment_types");
      public static final ResourceKey<Registry<IngredientType<?>>> INGREDIENT_TYPES = key("ingredient_serializer");
      public static final ResourceKey<Registry<FluidIngredientType<?>>> FLUID_INGREDIENT_TYPES = key("fluid_ingredient_type");
      public static final ResourceKey<Registry<MapCodec<? extends IGlobalLootModifier>>> GLOBAL_LOOT_MODIFIER_SERIALIZERS = key(
         "global_loot_modifier_serializers"
      );
      public static final ResourceKey<Registry<MapCodec<? extends ICondition>>> CONDITION_CODECS = key("condition_codecs");
      public static final ResourceKey<Registry<MapCodec<? extends BiomeModifier>>> BIOME_MODIFIER_SERIALIZERS = key("biome_modifier_serializers");
      public static final ResourceKey<Registry<com.mojang.serialization.MapCodec<? extends net.neoforged.neoforge.common.world.StructureModifier>>> STRUCTURE_MODIFIER_SERIALIZERS = key("structure_modifier_serializers");
      public static final ResourceKey<Registry<net.neoforged.neoforge.common.world.StructureModifier>> STRUCTURE_MODIFIERS = key("structure_modifier");
      public static final ResourceKey<Registry<net.neoforged.neoforge.registries.holdersets.HolderSetType>> HOLDER_SET_TYPES = key("holder_set_type");
      public static final ResourceKey<Registry<BiomeModifier>> BIOME_MODIFIERS = key("biome_modifier");
      public static final ResourceKey<Registry<FluidType>> FLUID_TYPES = key("fluid_type");
      public static final ResourceKey<Registry<EntityDataSerializer<?>>> ENTITY_DATA_SERIALIZERS = key("entity_data_serializers");

      private Keys() {
      }

      private static <T> ResourceKey<Registry<T>> key(String name) {
         ResourceKey<Registry<T>> key = ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath("neoforge", name));
         return key;
      }

      static {
         ExtraRegistries.create(ATTACHMENT_TYPES);
      }
   }
}
