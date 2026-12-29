/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.fluids;

import net.neoforged.neoforge.event.EventHooks;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

/** Interacoes entre fluidos (ex.: fluido do mod + agua = pedra). Consultadas pelo NeoBridge quando um LiquidBlock e colocado. */
public final class FluidInteractionRegistry {
   private static final Map<FluidType, List<FluidInteractionRegistry.InteractionInformation>> INTERACTIONS = new ConcurrentHashMap<>();

   private FluidInteractionRegistry() {
   }

   public static synchronized void addInteraction(FluidType source, FluidInteractionRegistry.InteractionInformation interaction) {
      INTERACTIONS.computeIfAbsent(source, s -> new ArrayList<>()).add(interaction);
   }

   public static boolean canInteract(Level level, BlockPos pos) {
      FluidState state = level.getFluidState(pos);
      List<FluidInteractionRegistry.InteractionInformation> list = INTERACTIONS.get(((net.neoforged.neoforge.common.extensions.IFluidStateExtension)(Object)state).getFluidType());
      if (list == null) {
         return false;
      }

      for (FluidInteractionRegistry.InteractionInformation info : list) {
         for (Direction direction : LiquidBlock.POSSIBLE_FLOW_DIRECTIONS) {
            BlockPos relative = pos.relative(direction.getOpposite());
            if (info.predicate().test(level, pos, relative, state)) {
               info.interaction().interact(level, pos, relative, state);
               return true;
            }
         }
      }

      return false;
   }

   public record InteractionInformation(FluidInteractionRegistry.HasFluidInteraction predicate, FluidInteractionRegistry.FluidInteraction interaction) {
      public InteractionInformation(FluidType type, BlockState state) {
         this(type, fluidState -> state);
      }

      public InteractionInformation(FluidType type, Function<FluidState, BlockState> getState) {
         this(
            (level, currentPos, relativePos, currentState) -> ((net.neoforged.neoforge.common.extensions.IFluidStateExtension)(Object)level.getFluidState(relativePos))
                  .getFluidType()
               == type,
            (level, currentPos, relativePos, currentState) -> {
               level.setBlockAndUpdate(currentPos, getState.apply(currentState));
               level.levelEvent(1501, currentPos, 0);
            }
         );
      }

        /**
         * Constructor which transforms the source state into a block.
         *
         * @param predicate a test to see whether an interaction can occur
         * @param state     the state of the block replacing the source
         */
        public InteractionInformation(HasFluidInteraction predicate, BlockState state) {
            this(predicate, fluidState -> state);
        }

        /**
         * Constructor which transforms the source state into a block.
         *
         * @param predicate a test to see whether an interaction can occur
         * @param getState  a function to transform the source fluid into a block state
         */
        public InteractionInformation(HasFluidInteraction predicate, Function<FluidState, BlockState> getState) {
            this(predicate, (level, currentPos, relativePos, currentState) -> {
                level.setBlockAndUpdate(currentPos, EventHooks.fireFluidPlaceBlockEvent(level, currentPos, currentPos, getState.apply(currentState)));
                level.levelEvent(1501, currentPos, 0);
            });
        }
}

   @FunctionalInterface
   public interface HasFluidInteraction {
      boolean test(Level level, BlockPos currentPos, BlockPos relativePos, FluidState currentState);
   }

   @FunctionalInterface
   public interface FluidInteraction {
      void interact(Level level, BlockPos currentPos, BlockPos relativePos, FluidState currentState);
   }
}
