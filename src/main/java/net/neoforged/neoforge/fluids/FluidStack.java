package net.neoforged.neoforge.fluids;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentHolder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

public final class FluidStack implements net.neoforged.neoforge.common.MutableDataComponentHolder {
   public static final FluidStack EMPTY = new FluidStack(null, 0, new PatchedDataComponentMap(DataComponentMap.EMPTY));
   public static final Codec<FluidStack> CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
            BuiltInRegistries.FLUID.holderByNameCodec().fieldOf("id").forGetter(FluidStack::getFluidHolder),
            ExtraCodecs.POSITIVE_INT.fieldOf("amount").forGetter(FluidStack::getAmount),
            DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(FluidStack::getComponentsPatch)
         )
         .apply(instance, FluidStack::new)
   );
   public static final Codec<Holder<Fluid>> FLUID_NON_EMPTY_CODEC = BuiltInRegistries.FLUID
      .holderByNameCodec()
      .validate(f -> f.is(Fluids.EMPTY.builtInRegistryHolder()) ? com.mojang.serialization.DataResult.error(() -> "Fluido vazio nao permitido") : com.mojang.serialization.DataResult.success(f));
   public static final Codec<FluidStack> OPTIONAL_CODEC = ExtraCodecs.optionalEmptyMap(CODEC)
      .xmap(o -> o.orElse(EMPTY), s -> s.isEmpty() ? Optional.empty() : Optional.of(s));
   public static final StreamCodec<RegistryFriendlyByteBuf, FluidStack> OPTIONAL_STREAM_CODEC = new StreamCodec<RegistryFriendlyByteBuf, FluidStack>() {
      private final StreamCodec<RegistryFriendlyByteBuf, Holder<Fluid>> fluidCodec = ByteBufCodecs.holderRegistry(Registries.FLUID);

      public FluidStack decode(RegistryFriendlyByteBuf buf) {
         int amount = buf.readVarInt();
         if (amount <= 0) {
            return FluidStack.EMPTY;
         }

         Holder<Fluid> fluid = this.fluidCodec.decode(buf);
         DataComponentPatch patch = DataComponentPatch.STREAM_CODEC.decode(buf);
         return new FluidStack(fluid, amount, patch);
      }

      public void encode(RegistryFriendlyByteBuf buf, FluidStack stack) {
         if (stack.isEmpty()) {
            buf.writeVarInt(0);
         } else {
            buf.writeVarInt(stack.getAmount());
            this.fluidCodec.encode(buf, stack.getFluidHolder());
            DataComponentPatch.STREAM_CODEC.encode(buf, stack.components.asPatch());
         }
      }
   };
   public static final StreamCodec<RegistryFriendlyByteBuf, FluidStack> STREAM_CODEC = new StreamCodec<RegistryFriendlyByteBuf, FluidStack>() {
      public FluidStack decode(RegistryFriendlyByteBuf buf) {
         FluidStack stack = FluidStack.OPTIONAL_STREAM_CODEC.decode(buf);
         if (stack.isEmpty()) {
            throw new io.netty.handler.codec.DecoderException("Empty FluidStack not allowed");
         }

         return stack;
      }

      public void encode(RegistryFriendlyByteBuf buf, FluidStack stack) {
         if (stack.isEmpty()) {
            throw new io.netty.handler.codec.EncoderException("Empty FluidStack not allowed");
         }

         FluidStack.OPTIONAL_STREAM_CODEC.encode(buf, stack);
      }
   };
   private final Fluid fluid;
   private int amount;
   private final PatchedDataComponentMap components;

   public FluidStack(Fluid fluid, int amount) {
      this(fluid.builtInRegistryHolder(), amount, DataComponentPatch.EMPTY);
   }

   public FluidStack(Holder<Fluid> fluid, int amount) {
      this(fluid, amount, DataComponentPatch.EMPTY);
   }

   public FluidStack(Holder<Fluid> fluid, int amount, DataComponentPatch patch) {
      this(fluid.value(), amount, PatchedDataComponentMap.fromPatch(DataComponentMap.EMPTY, patch));
   }

   private FluidStack(Fluid fluid, int amount, PatchedDataComponentMap components) {
      this.fluid = fluid;
      this.amount = amount;
      this.components = components;
   }

   public static Optional<FluidStack> parse(HolderLookup.Provider lookupProvider, Tag tag) {
      return CODEC.parse(lookupProvider.createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), tag)
         .resultOrPartial(error -> dev.neobridge.NeoBridge.LOG.error("Fluido guardado que nao se consegue ler: {}", error));
   }

   public static FluidStack parseOptional(HolderLookup.Provider lookupProvider, CompoundTag tag) {
      return tag.isEmpty() ? EMPTY : parse(lookupProvider, tag).orElse(EMPTY);
   }

   /** Os metodos de NBT do Forge nao recebem registos: usam-se os do servidor ou, num cliente ligado a outro, os do jogo. */
   public static HolderLookup.Provider neobridge$registries() {
      var server = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
      return server != null
         ? server.registryAccess()
         : net.minecraft.core.RegistryAccess.fromRegistryOfRegistries(net.minecraft.core.registries.BuiltInRegistries.REGISTRY);
   }

   public static FluidStack loadFluidStackFromNBT(CompoundTag tag) {
      return tag == null || !tag.contains("id") ? EMPTY : parseOptional(neobridge$registries(), tag);
   }

   public CompoundTag writeToNBT(CompoundTag tag) {
      return this.isEmpty() ? tag : tag.merge((CompoundTag)this.save(neobridge$registries()));
   }

   public String getTranslationKey() {
      return this.getDescriptionId();
   }

   public static boolean areFluidStackTagsEqual(FluidStack first, FluidStack second) {
      return first.getComponentsPatch().equals(second.getComponentsPatch());
   }

   public Tag save(HolderLookup.Provider lookupProvider) {
      if (this.isEmpty()) {
         throw new IllegalStateException("Cannot encode empty FluidStack");
      }

      return CODEC.encodeStart(lookupProvider.createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), this).getOrThrow();
   }

   public Tag saveOptional(HolderLookup.Provider lookupProvider) {
      return this.isEmpty() ? new CompoundTag() : this.save(lookupProvider);
   }

   public static Codec<FluidStack> fixedAmountCodec(int amount) {
      return RecordCodecBuilder.create(
         i -> i.group(
               FLUID_NON_EMPTY_CODEC.fieldOf("id").forGetter(FluidStack::getFluidHolder),
               DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(FluidStack::getComponentsPatch)
            )
            .apply(i, (holder, patch) -> new FluidStack(holder, amount, patch))
      );
   }

   public FluidType getFluidType() {
      return ((net.neoforged.neoforge.common.extensions.IFluidExtension)this.getFluid()).getFluidType();
   }

   public Fluid getFluid() {
      return this.isEmpty() ? Fluids.EMPTY : this.fluid;
   }

   public Holder<Fluid> getFluidHolder() {
      return this.getFluid().builtInRegistryHolder();
   }

   public java.util.stream.Stream<TagKey<Fluid>> getTags() {
      return this.getFluidHolder().tags();
   }

   public boolean is(Fluid fluid) {
      return this.getFluid() == fluid;
   }

   public boolean is(TagKey<Fluid> tag) {
      return this.getFluidHolder().is(tag);
   }

   public boolean is(java.util.function.Predicate<Holder<Fluid>> predicate) {
      return predicate.test(this.getFluidHolder());
   }

   public boolean is(net.minecraft.core.HolderSet<Fluid> holders) {
      return holders.contains(this.getFluidHolder());
   }

   public boolean is(FluidType type) {
      return this.getFluidType() == type;
   }

   public boolean is(Holder<Fluid> holder) {
      return this.getFluid() == holder.value();
   }

   public boolean isEmpty() {
      return this == EMPTY || this.fluid == null || this.fluid == Fluids.EMPTY || this.amount <= 0;
   }

   public int getAmount() {
      return this.isEmpty() ? 0 : this.amount;
   }

   public void setAmount(int amount) {
      if (this != EMPTY) {
         this.amount = amount;
      }
   }

   public void grow(int addedAmount) {
      this.setAmount(this.amount + addedAmount);
   }

   public void shrink(int removedAmount) {
      this.grow(-removedAmount);
   }

   public void limitSize(int amount) {
      if (!this.isEmpty() && this.getAmount() > amount) {
         this.setAmount(amount);
      }
   }

   public FluidStack split(int amount) {
      int i = Math.min(amount, this.amount);
      FluidStack copy = this.copyWithAmount(i);
      this.shrink(i);
      return copy;
   }

   public FluidStack copy() {
      return this.isEmpty() ? EMPTY : new FluidStack(this.fluid, this.amount, this.components.copy());
   }

   public FluidStack copyWithAmount(int amount) {
      if (this.isEmpty()) {
         return EMPTY;
      }

      FluidStack copy = this.copy();
      copy.setAmount(amount);
      return copy;
   }

   public FluidStack copyAndClear() {
      if (this.isEmpty()) {
         return EMPTY;
      }

      FluidStack copy = this.copy();
      this.setAmount(0);
      return copy;
   }

   @Override
   public PatchedDataComponentMap getComponents() {
      return this.components;
   }

   public DataComponentPatch getComponentsPatch() {
      return this.isEmpty() ? DataComponentPatch.EMPTY : this.components.asPatch();
   }

   public boolean isComponentsPatchEmpty() {
      return this.components.asPatch().isEmpty();
   }

   @Override
   public <T> T set(DataComponentType<? super T> type, T value) {
      return this.components.set(type, value);
   }

   @Override
   public <T> T remove(DataComponentType<? extends T> type) {
      return this.components.remove(type);
   }

   @Override
   public void applyComponents(DataComponentPatch patch) {
      this.components.applyPatch(patch);
   }

   @Override
   public void applyComponents(DataComponentMap components) {
      this.components.setAll(components);
   }

   public FluidVariant neobridge$variant() {
      return this.isEmpty() ? FluidVariant.blank() : FluidVariant.of(this.fluid, this.getComponentsPatch());
   }

   public Component getDisplayName() {
      return this.getHoverName();
   }

   public Component getHoverName() {
      return this.isEmpty() ? Component.empty() : FluidVariantAttributes.getName(this.neobridge$variant());
   }

   public String getDescriptionId() {
      return this.getHoverName().getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents t ? t.getKey() : "";
   }

   public static boolean isSameFluid(FluidStack first, FluidStack second) {
      return first.is(second.getFluid());
   }

   public static boolean isSameFluidSameComponents(FluidStack first, FluidStack second) {
      if (!first.is(second.getFluid())) {
         return false;
      } else {
         return first.isEmpty() && second.isEmpty() ? true : java.util.Objects.equals(first.components, second.components);
      }
   }

   public static boolean matches(FluidStack first, FluidStack second) {
      return first == second ? true : first.getAmount() == second.getAmount() && isSameFluidSameComponents(first, second);
   }

   public static int hashFluidAndComponents(FluidStack stack) {
      if (stack == null || stack.isEmpty()) {
         return 0;
      }

      int i = 31 + stack.getFluid().hashCode();
      return 31 * i + stack.getComponents().hashCode();
   }

   @Override
   public String toString() {
      return this.getAmount() + " " + BuiltInRegistries.FLUID.getKey(this.getFluid());
   }
}
