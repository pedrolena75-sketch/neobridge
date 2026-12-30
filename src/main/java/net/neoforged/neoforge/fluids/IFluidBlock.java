/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.fluids;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import org.jetbrains.annotations.NotNull;

public interface IFluidBlock {
   Fluid getFluid();

   int place(Level var1, BlockPos var2, @NotNull FluidStack var3, FluidAction var4);

   @NotNull
   FluidStack drain(Level var1, BlockPos var2, FluidAction var3);

   boolean canDrain(Level var1, BlockPos var2);

   float getFilledPercentage(Level var1, BlockPos var2);
}
