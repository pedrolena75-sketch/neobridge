/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.fluids.capability.wrappers;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.templates.VoidFluidHandler;

/** "Encher" isto e por o bloco no mundo, um balde de cada vez. */
public class BlockWrapper extends VoidFluidHandler {
   protected final BlockState state;
   protected final Level world;
   protected final BlockPos blockPos;

   public BlockWrapper(BlockState state, Level world, BlockPos blockPos) {
      this.state = state;
      this.world = world;
      this.blockPos = blockPos;
   }

   @Override
   public int fill(FluidStack resource, FluidAction action) {
      if (resource.getAmount() < FluidType.BUCKET_VOLUME) {
         return 0;
      }
      if (action.execute()) {
         BlockState old = this.world.getBlockState(this.blockPos);
         if (!this.world.isClientSide && !old.isAir() && old.canBeReplaced(resource.getFluid()) && !old.liquid()) {
            this.world.destroyBlock(this.blockPos, true);
         }
         this.world.setBlock(this.blockPos, this.state, 11);
      }
      return FluidType.BUCKET_VOLUME;
   }

   /** Um bloco que recebe liquido la dentro, como uma escada que fica alagada. */
   public static class LiquidContainerBlockWrapper extends VoidFluidHandler {
      protected final LiquidBlockContainer liquidContainer;
      protected final Level world;
      protected final BlockPos blockPos;

      public LiquidContainerBlockWrapper(LiquidBlockContainer liquidContainer, Level world, BlockPos blockPos) {
         this.liquidContainer = liquidContainer;
         this.world = world;
         this.blockPos = blockPos;
      }

      @Override
      public int fill(FluidStack resource, FluidAction action) {
         if (resource.getAmount() < FluidType.BUCKET_VOLUME) {
            return 0;
         }
         BlockState state = this.world.getBlockState(this.blockPos);
         if (!this.liquidContainer.canPlaceLiquid(null, this.world, this.blockPos, state, resource.getFluid())) {
            return 0;
         }
         if (action.execute()) {
            this.liquidContainer.placeLiquid(this.world, this.blockPos, state, resource.getFluid().defaultFluidState());
         }
         return FluidType.BUCKET_VOLUME;
      }
   }
}
