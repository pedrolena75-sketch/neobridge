package net.neoforged.neoforge.common;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.crafting.IngredientType;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Constantes do proprio NeoForge. Os atributos (voo criativo, velocidade de nado, distancia do nome) sao registrados
 * de verdade e aplicados ao jogador; o leite fluido nao existe no NeoBridge.
 */
public final class NeoForgeMod {
   public static final String MOD_ID = "neoforge";
   public static final ResourceKey<DamageType> POISON_DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, id("poison"));
   public static final Holder<Attribute> SWIM_SPEED = attribute("swim_speed", new RangedAttribute("neoforge.swim_speed", 1.0, 0.0, 1024.0).setSyncable(true));
   public static final Holder<Attribute> NAMETAG_DISTANCE = attribute("nametag_distance", new RangedAttribute("neoforge.name_tag_distance", 64.0, 0.0, 64.0).setSyncable(true));
   public static final Holder<Attribute> CREATIVE_FLIGHT = attribute("creative_flight", new RangedAttribute("neoforge.creative_flight", 0.0, 0.0, 1.0).setSyncable(true));
   public static final Holder<FluidType> EMPTY_TYPE = DeferredHolder.neobridge$of(
      ResourceKey.create(NeoForgeRegistries.Keys.FLUID_TYPES, ResourceLocation.withDefaultNamespace("empty")), FluidType.of(Fluids.EMPTY)
   );
   public static final Holder<FluidType> WATER_TYPE = DeferredHolder.neobridge$of(
      ResourceKey.create(NeoForgeRegistries.Keys.FLUID_TYPES, ResourceLocation.withDefaultNamespace("water")), FluidType.of(Fluids.WATER)
   );
   public static final Holder<FluidType> LAVA_TYPE = DeferredHolder.neobridge$of(
      ResourceKey.create(NeoForgeRegistries.Keys.FLUID_TYPES, ResourceLocation.withDefaultNamespace("lava")), FluidType.of(Fluids.LAVA)
   );
   public static final DeferredHolder<FluidType, FluidType> MILK_TYPE = DeferredHolder.create(NeoForgeRegistries.Keys.FLUID_TYPES, id("milk"));
   public static final DeferredHolder<Fluid, Fluid> MILK = DeferredHolder.create(Registries.FLUID, id("milk"));
   public static final DeferredHolder<Fluid, Fluid> FLOWING_MILK = DeferredHolder.create(Registries.FLUID, id("flowing_milk"));
   public static final DeferredHolder<IngredientType<?>, IngredientType<?>> COMPOUND_INGREDIENT_TYPE = DeferredHolder.create(
      NeoForgeRegistries.Keys.INGREDIENT_TYPES, id("compound")
   );
   public static final DeferredHolder<IngredientType<?>, IngredientType<?>> BLOCK_TAG_INGREDIENT = DeferredHolder.create(
      NeoForgeRegistries.Keys.INGREDIENT_TYPES, id("block_tag")
   );

   private NeoForgeMod() {
   }

   public static void enableMilkFluid() {
   }

   public static void neobridge$init() {
   }

   private static ResourceLocation id(String path) {
      return ResourceLocation.fromNamespaceAndPath("neoforge", path);
   }

   private static Holder<Attribute> attribute(String name, Attribute attribute) {
      ResourceLocation id = id(name);
      return BuiltInRegistries.ATTRIBUTE.containsKey(id)
         ? BuiltInRegistries.ATTRIBUTE.getHolderOrThrow(ResourceKey.create(Registries.ATTRIBUTE, id))
         : Registry.registerForHolder(BuiltInRegistries.ATTRIBUTE, id, attribute);
   }
}
