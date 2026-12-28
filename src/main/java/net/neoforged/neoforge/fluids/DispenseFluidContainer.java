package net.neoforged.neoforge.fluids;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

/** O ejetor enche ou despeja um recipiente de fluido no bloco da frente; se nao der, atira o item. */
public class DispenseFluidContainer extends DefaultDispenseItemBehavior {
   private static final DispenseFluidContainer INSTANCE = new DispenseFluidContainer();
   private final DefaultDispenseItemBehavior dispenseBehavior = new DefaultDispenseItemBehavior();

   private DispenseFluidContainer() {
   }

   public static DispenseFluidContainer getInstance() {
      return INSTANCE;
   }

   @Override
   public ItemStack execute(BlockSource source, ItemStack stack) {
      return FluidUtil.getFluidContained(stack).isPresent() ? this.dumpContainer(source, stack) : this.fillContainer(source, stack);
   }

   private ItemStack fillContainer(BlockSource source, ItemStack stack) {
      Direction facing = source.state().getValue(DispenserBlock.FACING);
      BlockPos pos = source.pos().relative(facing);
      FluidActionResult result = FluidUtil.tryPickUpFluid(stack, null, source.level(), pos, facing.getOpposite());
      return result.isSuccess() ? this.consumeWithRemainder(source, stack, result.getResult()) : super.execute(source, stack);
   }

   private ItemStack dumpContainer(BlockSource source, ItemStack stack) {
      ItemStack single = stack.copyWithCount(1);
      IFluidHandlerItem handler = FluidUtil.getFluidHandler(single).orElse(null);
      if (handler == null) {
         return super.execute(source, stack);
      }
      FluidStack fluid = handler.drain(FluidType.BUCKET_VOLUME, IFluidHandler.FluidAction.EXECUTE);
      BlockPos pos = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
      FluidActionResult result = fluid.isEmpty() ? FluidActionResult.FAILURE : FluidUtil.tryPlaceFluid(null, source.level(), null, pos, stack, fluid);
      return result.isSuccess() ? this.consumeWithRemainder(source, stack, result.getResult()) : this.dispenseBehavior.dispense(source, stack);
   }
}
