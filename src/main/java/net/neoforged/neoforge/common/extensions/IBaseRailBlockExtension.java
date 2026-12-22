package net.neoforged.neoforge.common.extensions;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;

public interface IBaseRailBlockExtension {
   private BaseRailBlock self() {
      return (BaseRailBlock)this;
   }

   default boolean isFlexibleRail(BlockState state, BlockGetter level, BlockPos pos) {
      return !this.self().isStraight();
   }

   default boolean canMakeSlopes(BlockState state, BlockGetter level, BlockPos pos) {
      return true;
   }

   default RailShape getRailDirection(BlockState state, BlockGetter level, BlockPos pos, AbstractMinecart cart) {
      return state.getValue(this.self().getShapeProperty());
   }

   default float getRailMaxSpeed(BlockState state, Level level, BlockPos pos, AbstractMinecart cart) {
      return 0.4F;
   }

   default void onMinecartPass(BlockState state, Level level, BlockPos pos, AbstractMinecart cart) {
   }

   default boolean isActivatorRail() {
      return this == Blocks.ACTIVATOR_RAIL;
   }
}
