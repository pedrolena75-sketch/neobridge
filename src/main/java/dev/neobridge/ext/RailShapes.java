package dev.neobridge.ext;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.neoforge.common.extensions.IBaseRailBlockExtension;

/** O NeoForge pergunta a forma ao carril (getRailDirection), que pode responder conforme o sitio ou o carrinho; o jogo le-a do estado. */
public final class RailShapes {
   public interface Powered {
      boolean isActivatorRail();
   }

   private RailShapes() {
   }

   public static Comparable<?> value(
      BlockState state, Property<?> property, Operation<Comparable<?>> original, BlockGetter level, BlockPos pos, AbstractMinecart cart
   ) {
      return state.getBlock() instanceof BaseRailBlock rail && property == rail.getShapeProperty()
         ? ((IBaseRailBlockExtension)rail).getRailDirection(state, level, pos, cart)
         : original.call(state, property);
   }

   /** Os carris eletricos e ativadores dos mods contam como os do jogo. */
   public static boolean is(BlockState state, Block block, Operation<Boolean> original) {
      if (block != Blocks.POWERED_RAIL && block != Blocks.ACTIVATOR_RAIL) {
         return original.call(state, block);
      }

      return state.getBlock() instanceof PoweredRailBlock rail && ((Powered)rail).isActivatorRail() == (block == Blocks.ACTIVATOR_RAIL);
   }
}
