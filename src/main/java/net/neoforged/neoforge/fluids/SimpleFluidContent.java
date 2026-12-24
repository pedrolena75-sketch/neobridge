package net.neoforged.neoforge.fluids;

public class SimpleFluidContent implements net.minecraft.core.component.DataComponentHolder {
   public static final net.neoforged.neoforge.fluids.SimpleFluidContent EMPTY = null;
   public static final com.mojang.serialization.Codec<net.neoforged.neoforge.fluids.SimpleFluidContent> CODEC = null;
   public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, net.neoforged.neoforge.fluids.SimpleFluidContent> STREAM_CODEC = null;
   private net.neoforged.neoforge.fluids.FluidStack fluidStack;
   private SimpleFluidContent(net.neoforged.neoforge.fluids.FluidStack p0) {
      this.fluidStack = p0;
   }
   public static net.neoforged.neoforge.fluids.SimpleFluidContent copyOf(net.neoforged.neoforge.fluids.FluidStack p0) {
      return (net.neoforged.neoforge.fluids.SimpleFluidContent)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.fluids.SimpleFluidContent.class, null, SimpleFluidContent.class, "net/neoforged/neoforge/fluids/SimpleFluidContent", "copyOf");
   }
   public net.neoforged.neoforge.fluids.FluidStack copy() {
      return (net.neoforged.neoforge.fluids.FluidStack)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.fluids.FluidStack.class, this, SimpleFluidContent.class, "net/neoforged/neoforge/fluids/SimpleFluidContent", "copy");
   }
   public boolean isEmpty() {
      return false;
   }
   public net.minecraft.world.level.material.Fluid getFluid() {
      return (net.minecraft.world.level.material.Fluid)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.level.material.Fluid.class, this, SimpleFluidContent.class, "net/neoforged/neoforge/fluids/SimpleFluidContent", "getFluid");
   }
   public net.minecraft.core.Holder<net.minecraft.world.level.material.Fluid> getFluidHolder() {
      return (net.minecraft.core.Holder<net.minecraft.world.level.material.Fluid>)dev.neobridge.runtime.LateLink.stub(net.minecraft.core.Holder.class, this, SimpleFluidContent.class, "net/neoforged/neoforge/fluids/SimpleFluidContent", "getFluidHolder");
   }
   public boolean is(net.minecraft.tags.TagKey<net.minecraft.world.level.material.Fluid> p0) {
      return false;
   }
   public boolean is(net.minecraft.world.level.material.Fluid p0) {
      return false;
   }
   public boolean is(java.util.function.Predicate<net.minecraft.core.Holder<net.minecraft.world.level.material.Fluid>> p0) {
      return false;
   }
   public boolean is(net.minecraft.core.Holder<net.minecraft.world.level.material.Fluid> p0) {
      return false;
   }
   public boolean is(net.minecraft.core.HolderSet<net.minecraft.world.level.material.Fluid> p0) {
      return false;
   }
   public int getAmount() {
      return 0;
   }
   public net.neoforged.neoforge.fluids.FluidType getFluidType() {
      return (net.neoforged.neoforge.fluids.FluidType)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.fluids.FluidType.class, this, SimpleFluidContent.class, "net/neoforged/neoforge/fluids/SimpleFluidContent", "getFluidType");
   }
   public boolean is(net.neoforged.neoforge.fluids.FluidType p0) {
      return false;
   }
   public boolean matches(net.neoforged.neoforge.fluids.FluidStack p0) {
      return false;
   }
   public boolean isSameFluid(net.neoforged.neoforge.fluids.FluidStack p0) {
      return false;
   }
   public boolean isSameFluidSameComponents(net.neoforged.neoforge.fluids.FluidStack p0) {
      return false;
   }
   public boolean isSameFluidSameComponents(net.neoforged.neoforge.fluids.SimpleFluidContent p0) {
      return false;
   }
   public net.minecraft.core.component.DataComponentMap getComponents() {
      return (net.minecraft.core.component.DataComponentMap)dev.neobridge.runtime.LateLink.stub(net.minecraft.core.component.DataComponentMap.class, this, SimpleFluidContent.class, "net/neoforged/neoforge/fluids/SimpleFluidContent", "getComponents");
   }
   public boolean equals(java.lang.Object p0) {
      return false;
   }
   public int hashCode() {
      return 0;
   }
}
