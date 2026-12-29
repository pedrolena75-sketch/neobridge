/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.fluids;

import com.mojang.serialization.MapCodec;
import java.util.Objects;
import java.util.function.Predicate;
import net.minecraft.core.HolderSet;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.DataComponentUtil;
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

   public static java.util.Optional<FluidStack> parse(HolderLookup.Provider lookupProvider, Tag tag) {
      return CODEC.parse(lookupProvider.createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), tag)
         .resultOrPartial(error -> dev.neobridge.NeoBridge.LOG.error("Tried to load invalid fluid: '{}'", error));
   }

   public static FluidStack parseOptional(HolderLookup.Provider lookupProvider, CompoundTag tag) {
      return tag.isEmpty() ? EMPTY : parse(lookupProvider, tag).orElse(EMPTY);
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

    public boolean is(Predicate<Holder<Fluid>> holderPredicate) {
        return holderPredicate.test(this.getFluidHolder());
    }

    public boolean is(HolderSet<Fluid> holderSet) {
        return holderSet.contains(this.getFluidHolder());
    }

    /**
     * Saves this stack to a tag, directly writing the keys into the passed tag.
     *
     * @throws IllegalStateException if this stack is empty
     */
    public Tag save(HolderLookup.Provider lookupProvider, Tag prefix) {
        if (this.isEmpty()) {
            throw new IllegalStateException("Cannot encode empty FluidStack");
        } else {
            return DataComponentUtil.wrapEncodingExceptions(this, CODEC, lookupProvider, prefix);
        }
    }

    public static MapCodec<FluidStack> lenientOtionalFieldOf(String fieldName) {
        return CODEC.lenientOptionalFieldOf(fieldName)
                .xmap(optional -> optional.orElse(EMPTY), stack -> stack.isEmpty() ? Optional.empty() : Optional.of(stack));
    }

    /**
     * Check if the fluid type of this stack is equal to the given fluid type.
     */
    public boolean is(FluidType fluidType) {
        return getFluidType() == fluidType;
    }

    // Deprecated pre-1.20.5 methods that are kept around for a while to allow for a transition go below

    /**
     * @deprecated Use {@link #getHoverName} instead.
     */
    @Deprecated(forRemoval = true, since = "1.20.5")
    public Component getDisplayName() {
        return getHoverName();
    }

    /**
     * @deprecated Prefer {@link #getHoverName()}.
     */
    @Deprecated(forRemoval = true, since = "1.20.5")
    public String getTranslationKey() {
        return getFluidType().getDescriptionId(this);
    }

    /**
     * Determines if the fluid and the components are equal. This does not check amounts.
     * 
     * @deprecated Use {@link #isSameFluidSameComponents} instead.
     */
    @Deprecated(forRemoval = true, since = "1.20.5")
    public boolean isFluidEqual(FluidStack other) {
        return isSameFluidSameComponents(this, other);
    }

    /**
     * Determines if components are equal.
     */
    @Deprecated(forRemoval = true, since = "1.20.5")
    public static boolean areFluidStackTagsEqual(FluidStack first, FluidStack second) {
        return Objects.equals(first.components, second.components);
    }

    /**
     * Determines if Fluids are equal and this stack is larger.
     *
     * @return true if this FluidStack contains the other FluidStack (same fluid, same components and >= amount)
     */
    @Deprecated(forRemoval = true, since = "1.20.5")
    public boolean containsFluid(FluidStack other) {
        return isFluidEqual(other) && amount >= other.amount;
    }

    /**
     * Determines if Fluids, Amounts, and components are all equal.
     * 
     * @deprecated Use {@link #matches} instead.
     */
    @Deprecated(forRemoval = true, since = "1.20.5")
    public boolean isFluidStackIdentical(FluidStack other) {
        return matches(this, other);
    }

    /**
     * Determines if the FluidIDs and components are equal compared to a container item stack. This does not check amounts.
     */
    @Deprecated(forRemoval = true, since = "1.20.5")
    public boolean isFluidEqual(ItemStack other) {
        return FluidUtil.getFluidContained(other).map(this::isFluidEqual).orElse(false);
    }
}
