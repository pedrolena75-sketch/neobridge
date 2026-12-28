package net.neoforged.neoforge.fluids.capability.wrappers;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.CauldronFluidContent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** Um caldeirao no mundo visto como tanque. So muda de nivel em nivel, por isso so aceita quantidades exatas. */
public class CauldronWrapper implements IFluidHandler {
   private final Level level;
   private final BlockPos pos;

   public CauldronWrapper(Level level, BlockPos pos) {
      this.level = level;
      this.pos = pos;
   }

   private CauldronFluidContent content(BlockState state) {
      CauldronFluidContent content = CauldronFluidContent.getForBlock(state.getBlock());
      if (content == null) {
         throw new IllegalStateException("Nao ha caldeirao em " + this.pos + ": " + state);
      }
      return content;
   }

   @Override
   public int getTanks() {
      return 1;
   }

   @Override
   public FluidStack getFluidInTank(int tank) {
      BlockState state = this.level.getBlockState(this.pos);
      CauldronFluidContent content = this.content(state);
      return new FluidStack(content.fluid, content.totalAmount * content.currentLevel(state) / content.maxLevel);
   }

   @Override
   public int getTankCapacity(int tank) {
      return this.content(this.level.getBlockState(this.pos)).totalAmount;
   }

   @Override
   public boolean isFluidValid(int tank, FluidStack stack) {
      return CauldronFluidContent.getForFluid(stack.getFluid()) != null;
   }

   /** Quantos niveis inteiros cabem na quantidade dada, sem fracoes: 1000 mB em 3 niveis so da 0 ou 3. */
   private static int wholeLevels(CauldronFluidContent content, int amount, int maxLevels) {
      for (int levels = maxLevels; levels > 0; levels--) {
         if (content.totalAmount * levels % content.maxLevel == 0 && content.totalAmount * levels / content.maxLevel <= amount) {
            return levels;
         }
      }
      return 0;
   }

   private void setLevel(CauldronFluidContent content, int newLevel, FluidAction action) {
      if (action.execute()) {
         BlockState state = newLevel == 0 ? Blocks.CAULDRON.defaultBlockState() : content.block.defaultBlockState();
         if (newLevel > 0 && content.levelProperty != null) {
            state = state.setValue(content.levelProperty, newLevel);
         }
         this.level.setBlockAndUpdate(this.pos, state);
      }
   }

   @Override
   public int fill(FluidStack resource, FluidAction action) {
      if (resource.isEmpty() || !resource.isComponentsPatchEmpty()) {
         return 0;
      }
      CauldronFluidContent target = CauldronFluidContent.getForFluid(resource.getFluid());
      if (target == null) {
         return 0;
      }
      BlockState state = this.level.getBlockState(this.pos);
      CauldronFluidContent current = this.content(state);
      int level = current.currentLevel(state);
      if (level > 0 && current.fluid != target.fluid) {
         return 0;
      }
      int added = wholeLevels(target, resource.getAmount(), target.maxLevel - level);
      if (added > 0) {
         this.setLevel(target, level + added, action);
      }
      return target.totalAmount * added / target.maxLevel;
   }

   @Override
   public FluidStack drain(FluidStack resource, FluidAction action) {
      if (resource.isEmpty() || !resource.isComponentsPatchEmpty()) {
         return FluidStack.EMPTY;
      }
      return resource.is(this.content(this.level.getBlockState(this.pos)).fluid) ? this.drain(resource.getAmount(), action) : FluidStack.EMPTY;
   }

   @Override
   public FluidStack drain(int maxDrain, FluidAction action) {
      BlockState state = this.level.getBlockState(this.pos);
      CauldronFluidContent content = this.content(state);
      int level = content.currentLevel(state);
      int removed = wholeLevels(content, maxDrain, level);
      if (removed == 0) {
         return FluidStack.EMPTY;
      }
      this.setLevel(content, level - removed, action);
      return new FluidStack(content.fluid, content.totalAmount * removed / content.maxLevel);
   }
}
