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
      return (Stream<FluidStack>)dev.neobridge.runtime.LateLink.stub(Stream.class, this, TagFluidIngredient.class, "net/neoforged/neoforge/fluids/crafting/TagFluidIngredient", "generateStacks");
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
