package net.neoforged.neoforge.fluids.capability.wrappers;

import dev.neobridge.NeoBridge;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** Tira do mundo o fluido que um balde apanharia, um balde de cada vez. */
public class BucketPickupHandlerWrapper implements IFluidHandler {
   protected final Player player;
   protected final BucketPickup bucketPickupHandler;
   protected final Level world;
   protected final BlockPos blockPos;

   public BucketPickupHandlerWrapper(Player player, BucketPickup bucketPickupHandler, Level world, BlockPos blockPos) {
      this.player = player;
      this.bucketPickupHandler = bucketPickupHandler;
      this.world = world;
      this.blockPos = blockPos;
   }

   @Override
   public int getTanks() {
      return 1;
   }

   @Override
   public FluidStack getFluidInTank(int tank) {
      FluidState state = this.world.getFluidState(this.blockPos);
      return state.isSource() ? new FluidStack(state.getType(), FluidType.BUCKET_VOLUME) : FluidStack.EMPTY;
   }

   @Override
   public int getTankCapacity(int tank) {
      return FluidType.BUCKET_VOLUME;
   }

   @Override
   public boolean isFluidValid(int tank, FluidStack stack) {
      return true;
   }

   @Override
   public int fill(FluidStack resource, FluidAction action) {
      return 0;
   }

   @Override
   public FluidStack drain(FluidStack resource, FluidAction action) {
      return !resource.isEmpty() && FluidStack.isSameFluidSameComponents(resource, this.getFluidInTank(0)) ? this.drain(resource.getAmount(), action) : FluidStack.EMPTY;
   }

   @Override
   public FluidStack drain(int maxDrain, FluidAction action) {
      FluidStack fluid = this.getFluidInTank(0);
      if (maxDrain < FluidType.BUCKET_VOLUME || fluid.isEmpty() || action.simulate()) {
         return maxDrain < FluidType.BUCKET_VOLUME ? FluidStack.EMPTY : fluid;
      }
      ItemStack picked = this.bucketPickupHandler.pickupBlock(this.player, this.world, this.blockPos, this.world.getBlockState(this.blockPos));
      if (picked.isEmpty()) {
         return FluidStack.EMPTY;
      }
      if (picked.getItem() instanceof BucketItem bucket) {
         return new FluidStack(bucket.content, FluidType.BUCKET_VOLUME);
      }
      NeoBridge.LOG.warn("O bloco em {} devolveu {} em vez de um balde; o fluido perdeu-se", this.blockPos, picked);
      return FluidStack.EMPTY;
   }
}
