package net.neoforged.neoforge.fluids.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Ingrediente de fluido. Formatos JSON aceitos: {"fluid": id}, {"tag": id}, lista desses, ou {"type": ..., ...}
 * para os tipos registrados em neoforge:fluid_ingredient_type.
 */
public abstract class FluidIngredient implements Predicate<FluidStack> {
   public static final MapCodec<FluidIngredient> SIMPLE_MAP_CODEC = simpleMapCodec();
   public static final MapCodec<FluidIngredient> MAP_CODEC_NONEMPTY = either(SIMPLE_MAP_CODEC, dispatchedMapCodec());
   public static final Codec<FluidIngredient> CODEC_NON_EMPTY = Codec.withAlternative(
      MAP_CODEC_NONEMPTY.codec(),
      Codec.lazyInitialized(() -> MAP_CODEC_NONEMPTY.codec().listOf().flatXmap(
         list -> list.isEmpty() ? DataResult.error(() -> "Lista vazia") : DataResult.success(CompoundFluidIngredient.of(list.toArray(FluidIngredient[]::new))),
         i -> DataResult.success(List.of(i))
      ))
   );
   public static final Codec<FluidIngredient> CODEC = Codec.withAlternative(CODEC_NON_EMPTY, MapCodec.unit(() -> (FluidIngredient)EmptyFluidIngredient.INSTANCE).codec());
   public static final StreamCodec<RegistryFriendlyByteBuf, FluidIngredient> STREAM_CODEC = ByteBufCodecs.fromCodecWithRegistries(CODEC);
   private FluidStack[] stacks;

   private static MapCodec<FluidIngredient> simpleMapCodec() {
      // sem ler os CODEC das subclasses: a inicializacao delas inicializa esta classe primeiro (ciclo -> null)
      MapCodec<FluidIngredient> single = BuiltInRegistries.FLUID.holderByNameCodec().fieldOf("fluid")
         .xmap(h -> (FluidIngredient)new SingleFluidIngredient(h), i -> ((SingleFluidIngredient)i).fluid);
      MapCodec<FluidIngredient> tag = TagKey.codec(Registries.FLUID).fieldOf("tag")
         .xmap(t -> (FluidIngredient)new TagFluidIngredient(t), i -> ((TagFluidIngredient)i).tag());
      return Codec.mapEither(single, tag)
         .xmap(e -> e.map(a -> a, b -> b), i -> i instanceof SingleFluidIngredient ? com.mojang.datafixers.util.Either.left(i) : com.mojang.datafixers.util.Either.right(i));
   }

   @SuppressWarnings("unchecked")
   private static MapCodec<FluidIngredient> dispatchedMapCodec() {
      Codec<FluidIngredientType<?>> types = NeoForgeRegistries.FLUID_INGREDIENT_TYPES.byNameCodec();
      return types.dispatchMap(FluidIngredient::getType, t -> (MapCodec<FluidIngredient>)(MapCodec<?>)t.codec());
   }

   private static MapCodec<FluidIngredient> either(MapCodec<FluidIngredient> simple, MapCodec<FluidIngredient> dispatched) {
      return Codec.mapEither(simple, dispatched)
         .xmap(e -> e.map(a -> a, b -> b), i -> i.isSimple() ? com.mojang.datafixers.util.Either.left(i) : com.mojang.datafixers.util.Either.right(i));
   }

   public final FluidStack[] getStacks() {
      if (this.stacks == null) {
         this.stacks = this.generateStacks().toArray(FluidStack[]::new);
      }

      return this.stacks;
   }

   @Override
   public abstract boolean test(FluidStack stack);

   protected abstract Stream<FluidStack> generateStacks();

   public abstract boolean isSimple();

   public abstract FluidIngredientType<?> getType();

   public final boolean isEmpty() {
      return this == empty();
   }

   public boolean hasNoFluids() {
      return this.getStacks().length == 0;
   }

   public static FluidIngredient empty() {
      return EmptyFluidIngredient.INSTANCE;
   }

   public static FluidIngredient of() {
      return empty();
   }

   public static FluidIngredient of(FluidStack... fluids) {
      return of(Arrays.stream(fluids).map(FluidStack::getFluid));
   }

   public static FluidIngredient of(Fluid... fluids) {
      return of(Arrays.stream(fluids));
   }

   private static FluidIngredient of(Stream<Fluid> fluids) {
      FluidIngredient[] parts = fluids.map(f -> (FluidIngredient)single(f)).toArray(FluidIngredient[]::new);
      return parts.length == 0 ? empty() : parts.length == 1 ? parts[0] : CompoundFluidIngredient.of(parts);
   }

   public static FluidIngredient single(FluidStack stack) {
      return single(stack.getFluid());
   }

   public static FluidIngredient single(Fluid fluid) {
      return new SingleFluidIngredient(fluid.builtInRegistryHolder());
   }

   public static FluidIngredient single(Holder<Fluid> holder) {
      return new SingleFluidIngredient(holder);
   }

   public static FluidIngredient tag(TagKey<Fluid> tag) {
      return TagFluidIngredient.tag(tag);
   }

   public static final class SingleFluidIngredient extends FluidIngredient {
      public static final MapCodec<SingleFluidIngredient> CODEC = BuiltInRegistries.FLUID.holderByNameCodec().fieldOf("fluid").xmap(SingleFluidIngredient::new, s -> s.fluid);
      public static final FluidIngredientType<SingleFluidIngredient> TYPE = new FluidIngredientType<>(CODEC);
      private final Holder<Fluid> fluid;

      public SingleFluidIngredient(Holder<Fluid> fluid) {
         this.fluid = fluid;
      }

      @Override
      public boolean test(FluidStack stack) {
         return stack.is(this.fluid);
      }

      @Override
      protected Stream<FluidStack> generateStacks() {
         return Stream.of(new FluidStack(this.fluid, net.neoforged.neoforge.fluids.FluidType.BUCKET_VOLUME));
      }

      @Override
      public boolean isSimple() {
         return true;
      }

      @Override
      public FluidIngredientType<?> getType() {
         return TYPE;
      }

      public Holder<Fluid> fluid() {
         return this.fluid;
      }
   }
}
