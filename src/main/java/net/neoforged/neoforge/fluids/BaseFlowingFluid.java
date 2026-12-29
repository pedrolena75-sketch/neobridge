/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.fluids;

import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.common.SoundActions;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

public abstract class BaseFlowingFluid extends FlowingFluid {
   private final Supplier<? extends FluidType> fluidType;
   private final Supplier<? extends Fluid> flowing;
   private final Supplier<? extends Fluid> still;
   private final boolean canMultiply;
   private final Supplier<? extends Item> bucket;
   private final Supplier<? extends LiquidBlock> block;
   private final int slopeFindDistance;
   private final int levelDecreasePerBlock;
   private final float explosionResistance;
   private final int tickRate;

   protected BaseFlowingFluid(BaseFlowingFluid.Properties properties) {
      this.fluidType = properties.fluidType;
      this.flowing = properties.flowing;
      this.still = properties.still;
      this.canMultiply = properties.canMultiply;
      this.bucket = properties.bucket;
      this.block = properties.block;
      this.slopeFindDistance = properties.slopeFindDistance;
      this.levelDecreasePerBlock = properties.levelDecreasePerBlock;
      this.explosionResistance = properties.explosionResistance;
      this.tickRate = properties.tickRate;
   }

   public FluidType getFluidType() {
      return this.fluidType.get();
   }

   @Override
   public Fluid getFlowing() {
      return this.flowing.get();
   }

   @Override
   public Fluid getSource() {
      return this.still.get();
   }

   // Sem @Override no 1.21.4: a assinatura mudou no supertipo.
   // Fica como metodo proprio, para o nome nao sair da API.
   protected boolean canConvertToSource(Level level) {
      return this.canMultiply;
   }

   @Override
   protected void beforeDestroyingBlock(LevelAccessor level, BlockPos pos, BlockState state) {
      BlockEntity blockEntity = state.hasBlockEntity() ? level.getBlockEntity(pos) : null;
      Block.dropResources(state, level, pos, blockEntity);
   }

   @Override
   protected int getSlopeFindDistance(LevelReader level) {
      return this.slopeFindDistance;
   }

   @Override
   protected int getDropOff(LevelReader level) {
      return this.levelDecreasePerBlock;
   }

   @Override
   public Item getBucket() {
      return this.bucket != null ? this.bucket.get() : Items.AIR;
   }

   @Override
   protected boolean canBeReplacedWith(FluidState state, BlockGetter level, BlockPos pos, Fluid fluidIn, Direction direction) {
      return direction == Direction.DOWN && !this.isSame(fluidIn);
   }

   @Override
   public int getTickDelay(LevelReader level) {
      return this.tickRate;
   }

   @Override
   protected float getExplosionResistance() {
      return this.explosionResistance;
   }

   @Override
   protected BlockState createLegacyBlock(FluidState state) {
      return this.block != null ? this.block.get().defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(state)) : Blocks.AIR.defaultBlockState();
   }

   @Override
   public boolean isSame(Fluid fluidIn) {
      return fluidIn == this.still.get() || fluidIn == this.flowing.get();
   }

   public static class Flowing extends BaseFlowingFluid {
      public Flowing(BaseFlowingFluid.Properties properties) {
         super(properties);
         this.registerDefaultState(this.getStateDefinition().any().setValue(LEVEL, 7));
      }

      @Override
      protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
         super.createFluidStateDefinition(builder);
         builder.add(LEVEL);
      }

      @Override
      public int getAmount(FluidState state) {
         return state.getValue(LEVEL);
      }

      @Override
      public boolean isSource(FluidState state) {
         return false;
      }
      
      // Gerado para o 1.21.4: o Flowing so declarava a forma publica e este
      // metodo abstrato do supertipo ficou por implementar.
      public boolean canConvertToSource(net.minecraft.server.level.ServerLevel level) {
         return false;
      }
   }

   public static class Source extends BaseFlowingFluid {
      public Source(BaseFlowingFluid.Properties properties) {
         super(properties);
      }

      @Override
      public int getAmount(FluidState state) {
         return 8;
      }

      @Override
      public boolean isSource(FluidState state) {
         return true;
      }
      
      // Gerado para o 1.21.4: o Source so declarava a forma publica e este
      // metodo abstrato do supertipo ficou por implementar.
      public boolean canConvertToSource(net.minecraft.server.level.ServerLevel level) {
         return false;
      }
   }

   public static class Properties {
      private final Supplier<? extends FluidType> fluidType;
      private final Supplier<? extends Fluid> still; // o Cyclops Core le estes dois por reflexao
      private final Supplier<? extends Fluid> flowing;
      private boolean canMultiply;
      private Supplier<? extends Item> bucket;
      private Supplier<? extends LiquidBlock> block;
      private int slopeFindDistance = 4;
      private int levelDecreasePerBlock = 1;
      private float explosionResistance = 1.0F;
      private int tickRate = 5;

      public Properties(Supplier<? extends FluidType> fluidType, Supplier<? extends Fluid> still, Supplier<? extends Fluid> flowing) {
         this.fluidType = fluidType;
         this.still = still;
         this.flowing = flowing;
      }

      public BaseFlowingFluid.Properties canMultiply() {
         this.canMultiply = true;
         return this;
      }

      public BaseFlowingFluid.Properties bucket(Supplier<? extends Item> bucket) {
         this.bucket = bucket;
         return this;
      }

      public BaseFlowingFluid.Properties block(Supplier<? extends LiquidBlock> block) {
         this.block = block;
         return this;
      }

      public BaseFlowingFluid.Properties slopeFindDistance(int slopeFindDistance) {
         this.slopeFindDistance = slopeFindDistance;
         return this;
      }

      public BaseFlowingFluid.Properties levelDecreasePerBlock(int levelDecreasePerBlock) {
         this.levelDecreasePerBlock = levelDecreasePerBlock;
         return this;
      }

      public BaseFlowingFluid.Properties explosionResistance(float explosionResistance) {
         this.explosionResistance = explosionResistance;
         return this;
      }

      public BaseFlowingFluid.Properties tickRate(int tickRate) {
         this.tickRate = tickRate;
         return this;
      }
   }

    @Override
    protected boolean canConvertToSource(ServerLevel level) {
        return false;
    }

    @Override
    public Optional<SoundEvent> getPickupSound() {
        return Optional.ofNullable(getFluidType().getSound(SoundActions.BUCKET_FILL));
    }
}
