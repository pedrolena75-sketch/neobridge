package net.neoforged.neoforge.fluids.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Arrays;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

public final class SizedFluidIngredient {
   public static final Codec<SizedFluidIngredient> FLAT_CODEC = RecordCodecBuilder.create(
      i -> i.group(
            FluidIngredient.MAP_CODEC_NONEMPTY.forGetter(SizedFluidIngredient::ingredient),
            ExtraCodecs.POSITIVE_INT.fieldOf("amount").forGetter(SizedFluidIngredient::amount)
         )
         .apply(i, SizedFluidIngredient::new)
   );
   public static final Codec<SizedFluidIngredient> NESTED_CODEC = RecordCodecBuilder.create(
      i -> i.group(
            FluidIngredient.CODEC_NON_EMPTY.fieldOf("ingredient").forGetter(SizedFluidIngredient::ingredient),
            ExtraCodecs.POSITIVE_INT.fieldOf("amount").forGetter(SizedFluidIngredient::amount)
         )
         .apply(i, SizedFluidIngredient::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, SizedFluidIngredient> STREAM_CODEC = StreamCodec.composite(
      FluidIngredient.STREAM_CODEC, SizedFluidIngredient::ingredient, ByteBufCodecs.VAR_INT, SizedFluidIngredient::amount, SizedFluidIngredient::new
   );
   private final FluidIngredient ingredient;
   private final int amount;
   private FluidStack[] cachedStacks;

   public SizedFluidIngredient(FluidIngredient ingredient, int amount) {
      if (amount <= 0) {
         throw new IllegalArgumentException("Quantidade invalida: " + amount);
      }

      this.ingredient = ingredient;
      this.amount = amount;
   }

   public static SizedFluidIngredient of(FluidStack stack) {
      return new SizedFluidIngredient(FluidIngredient.single(stack), stack.getAmount());
   }

   public static SizedFluidIngredient of(Fluid fluid, int amount) {
      return new SizedFluidIngredient(FluidIngredient.of(fluid), amount);
   }

   public static SizedFluidIngredient of(TagKey<Fluid> tag, int amount) {
      return new SizedFluidIngredient(FluidIngredient.tag(tag), amount);
   }

   public FluidIngredient ingredient() {
      return this.ingredient;
   }

   public int amount() {
      return this.amount;
   }

   public boolean test(FluidStack stack) {
      return this.ingredient.test(stack) && stack.getAmount() >= this.amount;
   }

   public FluidStack[] getFluids() {
      if (this.cachedStacks == null) {
         this.cachedStacks = Arrays.stream(this.ingredient.getStacks()).map(s -> s.copyWithAmount(this.amount)).toArray(FluidStack[]::new);
      }

      return this.cachedStacks;
   }
}
