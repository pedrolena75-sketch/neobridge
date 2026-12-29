package dev.neobridge.ext;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.neobridge.compat.Overrides;
import dev.neobridge.event.BridgeEventBus;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.extensions.IBlockStateExtension;
import net.neoforged.neoforge.event.level.BlockEvent;

/** A resposta do bloco do mod quando ele a redefine, e a do jogo quando nao. */
public final class BlockAnswers {
   private BlockAnswers() {
   }

   public static float friction(Entity entity, BlockPos pos, Block block, Operation<Float> original) {
      return Overrides.has(block, "getFriction") ? ((IBlockStateExtension)entity.level().getBlockState(pos)).getFriction(entity.level(), pos, entity) : original.call(block);
   }

   public static SoundType sound(BlockState state, Level level, BlockPos pos, Entity entity, Operation<SoundType> original) {
      return Overrides.has(state.getBlock(), "getSoundType") ? ((IBlockStateExtension)state).getSoundType(level, pos, entity) : original.call(state);
   }

   /** O bloco que fica quando um liquido poe um: o mod pode trocar, ou recusar e fica o que la estava. */
   public static BlockState fluidPlaces(LevelAccessor level, BlockPos pos, BlockPos liquid, BlockState state) {
      if (!((BridgeEventBus)NeoForge.EVENT_BUS).hasListeners(BlockEvent.FluidPlaceBlockEvent.class)) {
         return state;
      }

      BlockEvent.FluidPlaceBlockEvent event = NeoForge.EVENT_BUS.post(new BlockEvent.FluidPlaceBlockEvent(level, pos, liquid, state));
      return event.isCanceled() ? event.getOriginalState() : event.getNewState();
   }
}
