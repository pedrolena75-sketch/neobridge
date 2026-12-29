/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.fluids.crafting;

import com.mojang.serialization.MapCodec;
import java.util.stream.Stream;
import net.neoforged.neoforge.fluids.FluidStack;

public final class EmptyFluidIngredient extends FluidIngredient {
   public static final EmptyFluidIngredient INSTANCE = new EmptyFluidIngredient();
   public static final MapCodec<EmptyFluidIngredient> CODEC = MapCodec.unit(INSTANCE);
   public static final FluidIngredientType<EmptyFluidIngredient> TYPE = new FluidIngredientType<>(CODEC);

   private EmptyFluidIngredient() {
   }

   @Override
   public boolean test(FluidStack stack) {
      return stack.isEmpty();
   }

   // Sem @Override no 1.21.4: a assinatura mudou no supertipo.
   // Fica como metodo proprio, para o nome nao sair da API.
   protected Stream<FluidStack> generateStacks() {
      return Stream.empty();
   }

   @Override
   public boolean isSimple() {
      return true;
   }

   @Override
   public FluidIngredientType<?> getType() {
      return TYPE;
   }
   
   // Gerado para o 1.21.4: o EmptyFluidIngredient so declarava a forma publica e este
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
      return java.util.stream.Stream.empty();
   }

}
