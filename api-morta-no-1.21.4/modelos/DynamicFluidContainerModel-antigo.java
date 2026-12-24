package net.neoforged.neoforge.client.model;

import net.minecraft.client.color.item.ItemColor;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidUtil;

/** So a cor do fluido dentro do contentor; os mods registam-na para os baldes. */
public final class DynamicFluidContainerModel {
   private DynamicFluidContainerModel() {
   }

   public static class Colors implements ItemColor {
      @Override
      public int getColor(ItemStack stack, int tintIndex) {
         return tintIndex != 1
            ? -1
            : FluidUtil.getFluidContained(stack).map(fluid -> IClientFluidTypeExtensions.of(fluid.getFluid()).getTintColor(fluid)).orElse(-1);
      }
   }
}
