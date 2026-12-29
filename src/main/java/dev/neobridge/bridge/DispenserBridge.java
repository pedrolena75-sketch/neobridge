package dev.neobridge.bridge;

import java.util.function.BiPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.core.dispenser.OptionalDispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Shearable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.IShearable;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.extensions.IBlockStateExtension;

/** A tesoura e o isqueiro num dispensador tambem servem para os blocos e bichos dos mods. O resto fica com o jogo. */
public final class DispenserBridge {
   private DispenserBridge() {
   }

   public static void install() {
      before(Items.SHEARS, DispenserBridge::shear);
      before(Items.FLINT_AND_STEEL, DispenserBridge::light);
   }

   private static void before(Item item, BiPredicate<BlockSource, ItemStack> modded) {
      DispenseItemBehavior vanilla = DispenserBlock.DISPENSER_REGISTRY.get(item);
      DispenseItemBehavior used = new OptionalDispenseItemBehavior() {
         @Override
         protected ItemStack execute(BlockSource source, ItemStack stack) {
            stack.hurtAndBreak(1, source.level(), null, broken -> {
            });
            return stack;
         }
      };
      DispenserBlock.registerBehavior(item, (source, stack) -> (modded.test(source, stack) ? used : vanilla).dispense(source, stack));
   }

   private static boolean shear(BlockSource source, ItemStack stack) {
      ServerLevel level = source.level();
      BlockPos pos = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
      // o NeoForge pergunta ao estado do proprio dispensador, e os ouvintes do evento contam com isso
      BlockState sheared = ((IBlockStateExtension)source.state())
         .getToolModifiedState(CommonHooks.dispenseUseOnContext(source, stack), ItemAbilities.SHEARS_HARVEST, false);
      if (sheared != null) {
         level.setBlock(pos, sheared, 3);
         level.gameEvent(null, GameEvent.SHEAR, pos);
         return true;
      }

      for (LivingEntity mob : level.getEntitiesOfClass(LivingEntity.class, new AABB(pos), EntitySelector.NO_SPECTATORS)) {
         // os que sao Shearable ja o jogo tosquia
         if (mob instanceof IShearable shearable && !(mob instanceof Shearable) && shearable.isShearable(null, stack, level, pos)) {
            shearable.onSheared(null, stack, level, pos).forEach(drop -> shearable.spawnShearedDrop(level, pos, drop));
            level.gameEvent(null, GameEvent.SHEAR, pos);
            return true;
         }
      }

      return false;
   }

   private static boolean light(BlockSource source, ItemStack stack) {
      ServerLevel level = source.level();
      Direction facing = source.state().getValue(DispenserBlock.FACING);
      BlockPos pos = source.pos().relative(facing);
      if (BaseFireBlock.canBePlacedAt(level, pos, facing)) {
         return false;
      }

      BlockState state = level.getBlockState(pos);
      IBlockStateExtension modded = (IBlockStateExtension)state;
      BlockState lit = modded.getToolModifiedState(CommonHooks.dispenseUseOnContext(source, stack), ItemAbilities.FIRESTARTER_LIGHT, false);
      if (lit != null) {
         level.setBlockAndUpdate(pos, lit);
         level.gameEvent(null, GameEvent.BLOCK_CHANGE, pos);
         return true;
      }

      if (state.getBlock() instanceof TntBlock || !modded.isFlammable(level, pos, facing.getOpposite())) {
         return false;
      }

      modded.onCaughtFire(level, pos, facing.getOpposite(), null);
      return true;
   }
}
