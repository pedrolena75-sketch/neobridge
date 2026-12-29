/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.fluids.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPredicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;

public final class DataComponentFluidIngredient extends FluidIngredient {
   public static final MapCodec<DataComponentFluidIngredient> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            // como o HolderSet do NeoForge: "fluids": "id" ou uma lista
            Codec.withAlternative(
                  BuiltInRegistries.FLUID.holderByNameCodec().listOf(),
                  BuiltInRegistries.FLUID.holderByNameCodec().xmap(List::of, l -> l.get(0))
               )
               .fieldOf("fluids")
               .forGetter(d -> d.fluids),
            DataComponentPredicate.CODEC.fieldOf("components").forGetter(d -> d.components),
            Codec.BOOL.optionalFieldOf("strict", false).forGetter(d -> d.strict)
         )
         .apply(i, DataComponentFluidIngredient::new)
   );
   public static final FluidIngredientType<DataComponentFluidIngredient> TYPE = new FluidIngredientType<>(CODEC);
   private final List<Holder<Fluid>> fluids;
   private final DataComponentPredicate components;
   private final boolean strict;

   public DataComponentFluidIngredient(List<Holder<Fluid>> fluids, DataComponentPredicate components, boolean strict) {
      this.fluids = fluids;
      this.components = components;
      this.strict = strict;
   }

   public static FluidIngredient of(boolean strict, FluidStack stack) {
      return of(strict, stack.getComponents(), stack.getFluidHolder());
   }

   @SafeVarargs
   public static FluidIngredient of(boolean strict, DataComponentMap map, Holder<Fluid>... fluids) {
      return new DataComponentFluidIngredient(List.of(fluids), DataComponentPredicate.allOf(map), strict);
   }

   public static FluidIngredient of(boolean strict, DataComponentMap map, HolderSet<Fluid> fluids) {
      return new DataComponentFluidIngredient(fluids.stream().toList(), DataComponentPredicate.allOf(map), strict);
   }

   @SafeVarargs
   public static FluidIngredient of(boolean strict, DataComponentPredicate predicate, Holder<Fluid>... fluids) {
      return new DataComponentFluidIngredient(List.of(fluids), predicate, strict);
   }

   public boolean isStrict() {
      return this.strict;
   }

   @Override
   public boolean test(FluidStack stack) {
      return this.fluids.stream().anyMatch(stack::is)
         && (this.strict ? this.components.asPatch().equals(stack.getComponentsPatch()) : this.components.test(stack.getComponents()));
   }

   // Sem @Override no 1.21.4: a assinatura mudou no supertipo.
   // Fica como metodo proprio, para o nome nao sair da API.
   protected Stream<FluidStack> generateStacks() {
      return this.fluids.stream().map(f -> new FluidStack(f, FluidType.BUCKET_VOLUME, this.components.asPatch()));
   }

   @Override
   public boolean isSimple() {
      return false;
   }

   @Override
   public FluidIngredientType<?> getType() {
      return TYPE;
   }
   
   // Gerado para o 1.21.4: o DataComponentFluidIngredient so declarava a forma publica e este
   // metodo abstrato do supertipo ficou por implementar.
   public boolean equals(Object outro) {
      return this == outro;
   }
   
   // Gerado para o 1.21.4, pelo mesmo motivo do metodo acima.
   public int hashCode() {
      return System.identityHashCode(this);
   }

   // Gerados para o 1.21.4: abstratos do FluidIngredient que a casca nao trazia.
   protected java.util.stream.Stream<net.minecraft.core.Holder<net.minecraft.world.level.material.Fluid>> generateFluids() {
      return this.fluids.stream();
   }

}
