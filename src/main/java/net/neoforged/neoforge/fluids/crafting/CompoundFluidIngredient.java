package net.neoforged.neoforge.fluids.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import net.neoforged.neoforge.fluids.FluidStack;

public final class CompoundFluidIngredient extends FluidIngredient {
   public static final MapCodec<CompoundFluidIngredient> CODEC = dev.neobridge.compat.NeoIngredientJson.aliasedField(
         Codec.lazyInitialized(() -> FluidIngredient.CODEC.listOf()), "children", "ingredients"
      )
      .xmap(l -> new CompoundFluidIngredient(List.copyOf(l)), c -> c.children);
   public static final FluidIngredientType<CompoundFluidIngredient> TYPE = new FluidIngredientType<>(CODEC);
   private final List<FluidIngredient> children;

   public CompoundFluidIngredient(List<? extends FluidIngredient> children) {
      if (children.isEmpty()) {
         throw new IllegalArgumentException("Compound fluid ingredient must have at least one child");
      }

      this.children = List.copyOf(children);
   }

   public static FluidIngredient of(FluidIngredient... children) {
      return of(List.of(children));
   }

   public static FluidIngredient of(List<FluidIngredient> children) {
      return (FluidIngredient)dev.neobridge.runtime.LateLink.stub(FluidIngredient.class, null, CompoundFluidIngredient.class, "net/neoforged/neoforge/fluids/crafting/CompoundFluidIngredient", "of");
   }

   // No 1.21.4 o FluidIngredient ja declara of(Stream<Fluid>) publico; as duas apagam para of(Stream),
   // por isso nenhuma esconde a outra. Fica comentado, com o corpo intacto, para nao perder o rasto.
//    public static FluidIngredient of(Stream<FluidIngredient> stream) {
//       return (FluidIngredient)dev.neobridge.runtime.LateLink.stub(FluidIngredient.class, null, CompoundFluidIngredient.class, "net/neoforged/neoforge/fluids/crafting/CompoundFluidIngredient", "of");
//    }

   public List<FluidIngredient> children() {
      return this.children;
   }

   @Override
   public boolean test(FluidStack stack) {
      return this.children.stream().anyMatch(c -> c.test(stack));
   }

   // Sem @Override no 1.21.4: a assinatura mudou no supertipo.
   // Fica como metodo proprio, para o nome nao sair da API.
   protected Stream<FluidStack> generateStacks() {
      return (Stream<FluidStack>)dev.neobridge.runtime.LateLink.stub(Stream.class, this, CompoundFluidIngredient.class, "net/neoforged/neoforge/fluids/crafting/CompoundFluidIngredient", "generateStacks");
   }

   @Override
   public boolean isSimple() {
      return this.children.stream().allMatch(FluidIngredient::isSimple);
   }

   @Override
   public FluidIngredientType<?> getType() {
      return TYPE;
   }

   @Override
   public int hashCode() {
      return this.children.hashCode();
   }

   @Override
   public boolean equals(Object obj) {
      return this == obj || obj instanceof CompoundFluidIngredient other && other.children.equals(this.children);
   }
   
   // Gerado para o 1.21.4: o CompoundFluidIngredient so declarava a forma publica e este
   // metodo abstrato do supertipo ficou por implementar.
   protected java.util.stream.Stream<net.minecraft.core.Holder<net.minecraft.world.level.material.Fluid>> generateFluids() {
      return java.util.stream.Stream.empty();
   }
}
