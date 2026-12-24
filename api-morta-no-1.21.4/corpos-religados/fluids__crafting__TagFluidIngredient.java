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

   @Override
   protected Stream<FluidStack> generateStacks() {
      return BuiltInRegistries.FLUID.getTag(this.tag).stream().flatMap(set -> set.stream()).map(h -> new FluidStack(h, FluidType.BUCKET_VOLUME));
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
}
