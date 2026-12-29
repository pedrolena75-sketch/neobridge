/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.fluids.crafting;

import com.mojang.serialization.MapCodec;
import java.util.stream.Stream;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;

public final class TagFluidIngredient extends FluidIngredient {
   public static final MapCodec<TagFluidIngredient> CODEC = TagKey.codec(Registries.FLUID).xmap(TagFluidIngredient::new, TagFluidIngredient::tag).fieldOf("tag");
   public static final FluidIngredientType<TagFluidIngredient> TYPE = new FluidIngredientType<>(CODEC);
   private final TagKey<Fluid> tag;

   public TagFluidIngredient(TagKey<Fluid> tag) {
      this.tag = tag;
   }

   public static FluidIngredient tag(TagKey<Fluid> tag) {
      return new TagFluidIngredient(tag);
   }

   @Override
   public boolean test(FluidStack stack) {
      return stack.is(this.tag);
   }

   // Sem @Override no 1.21.4: a assinatura mudou no supertipo.
   // Fica como metodo proprio, para o nome nao sair da API.
   protected Stream<FluidStack> generateStacks() {
      return this.generateFluids().map(h -> new FluidStack(h, FluidType.BUCKET_VOLUME));
   }

   @Override
   public boolean isSimple() {
      return true;
   }

   @Override
   public FluidIngredientType<?> getType() {
      return TYPE;
   }

   public TagKey<Fluid> tag() {
      return this.tag;
   }
   
   // Gerado para o 1.21.4: o TagFluidIngredient so declarava a forma publica e este
   // metodo abstrato do supertipo ficou por implementar.
   public boolean equals(Object outro) {
      return outro instanceof TagFluidIngredient other && other.tag.equals(this.tag);
   }
   
   // Gerado para o 1.21.4, pelo mesmo motivo do metodo acima.
   public int hashCode() {
      return this.tag.hashCode();
   }

   // Gerados para o 1.21.4: abstratos do FluidIngredient que a casca nao trazia.
   protected java.util.stream.Stream<net.minecraft.core.Holder<net.minecraft.world.level.material.Fluid>> generateFluids() {
      return BuiltInRegistries.FLUID.get(this.tag).stream().flatMap(set -> set.stream());
   }

}
