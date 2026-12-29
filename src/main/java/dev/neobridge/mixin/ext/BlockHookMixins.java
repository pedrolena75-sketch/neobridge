package dev.neobridge.mixin.ext;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RepairItemRecipe;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ConcretePowderBlock;
import net.minecraft.world.level.block.CoralBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.RailState;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.common.extensions.IBaseRailBlockExtension;
import net.neoforged.neoforge.common.extensions.IBlockExtension;
import net.neoforged.neoforge.common.extensions.IBlockStateExtension;
import net.neoforged.neoforge.common.extensions.IFallableExtension;
import net.neoforged.neoforge.common.extensions.IFluidStateExtension;
import net.neoforged.neoforge.common.extensions.IItemStackExtension;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Perguntas do NeoForge aos blocos e as mesas de trabalho que a vanilla nao faz. */
public final class BlockHookMixins {
   private BlockHookMixins() {
   }
   /** canBeHydrated: betao, coral e terra lavrada molhados por liquidos de mods. */
   @Mixin(ConcretePowderBlock.class)
   public abstract static class Concrete {
      @WrapOperation(
         method = {"shouldSolidify", "touchesLiquid"},
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/ConcretePowderBlock;canSolidify(Lnet/minecraft/world/level/block/state/BlockState;)Z")
      )
      private static boolean neobridge$hydrate(BlockState liquid, Operation<Boolean> original, @Local(argsOnly = true) BlockGetter level, @Local(argsOnly = true) BlockPos pos) {
         FluidState fluid = liquid.getFluidState();
         return original.call(liquid) || !fluid.isEmpty() && ((IFluidStateExtension)(Object)fluid).canHydrate(level, pos, level.getBlockState(pos), pos);
      }
   }

   @Mixin(CoralBlock.class)
   public abstract static class Coral {
      @WrapOperation(method = "scanForWater", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/material/FluidState;is(Lnet/minecraft/tags/TagKey;)Z"))
      private boolean neobridge$hydrate(
         FluidState fluid, TagKey<Fluid> water, Operation<Boolean> original, @Local(argsOnly = true) BlockGetter level, @Local(argsOnly = true) BlockPos pos, @Local Direction side
      ) {
         return original.call(fluid, water) || !fluid.isEmpty() && ((IBlockStateExtension)level.getBlockState(pos)).canBeHydrated(level, pos, fluid, pos.relative(side));
      }
   }

   @Mixin(FarmBlock.class)
   public abstract static class Farm {
      @WrapOperation(method = "isNearWater", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/material/FluidState;is(Lnet/minecraft/tags/TagKey;)Z"))
      private static boolean neobridge$hydrate(
         FluidState fluid, TagKey<Fluid> water, Operation<Boolean> original, @Local(argsOnly = true) LevelReader level, @Local(argsOnly = true) BlockPos pos,
         @Local(ordinal = 1) BlockPos at
      ) {
         return original.call(fluid, water) || !fluid.isEmpty() && ((IBlockStateExtension)level.getBlockState(pos)).canBeHydrated(level, pos, fluid, at);
      }
   }

   /** isFireSource (fogo que nao se apaga) e onCaughtFire (blocos que reagem ao fogo como o TNT). */
   @Mixin(FireBlock.class)
   public abstract static class Fire {
      @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/tags/TagKey;)Z", ordinal = 0))
      private boolean neobridge$source(
         BlockState below, TagKey<Block> infiniburn, Operation<Boolean> original, @Local(argsOnly = true) ServerLevel level, @Local(argsOnly = true) BlockPos pos
      ) {
         return ((IBlockStateExtension)below).isFireSource(level, pos.below(), Direction.UP);
      }

      @Inject(method = "checkBurnOut", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getBlock()Lnet/minecraft/world/level/block/Block;"))
      private void neobridge$caught(Level level, BlockPos pos, int chance, RandomSource random, int age, CallbackInfo ci, @Local BlockState state) {
         ((IBlockStateExtension)state).onCaughtFire(level, pos, null, null);
      }
   }

   /** Trilhos que nao sobem (canMakeSlopes) ou que curvam conforme o sitio (isFlexibleRail). */
   @Mixin(RailState.class)
   public abstract static class Rails {
      @Shadow
      @Final
      private Level level;
      @Shadow
      @Final
      private BlockPos pos;
      @Shadow
      @Final
      private BaseRailBlock block;
      @Shadow
      private BlockState state;

      @WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/BaseRailBlock;isStraight()Z"))
      private boolean neobridge$straight(BaseRailBlock rail, Operation<Boolean> original) {
         return !((IBaseRailBlockExtension)rail).isFlexibleRail(this.state, this.level, this.pos);
      }

      @ModifyExpressionValue(
         method = {"connectTo", "place"},
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/BaseRailBlock;isRail(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)Z")
      )
      private boolean neobridge$slope(boolean rail) {
         return rail && ((IBaseRailBlockExtension)this.block).canMakeSlopes(this.state, this.level, this.pos);
      }
   }

   /** canRedstoneConnectTo: a que blocos de mods o po de redstone se liga. */
   @Mixin(RedStoneWireBlock.class)
   public abstract static class Redstone {
      @WrapOperation(
         method = "getConnectingSide(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;Z)Lnet/minecraft/world/level/block/state/properties/RedstoneSide;",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/RedStoneWireBlock;shouldConnectTo(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;)Z")
      )
      private boolean neobridge$side(BlockState state, Direction side, Operation<Boolean> original, @Local(argsOnly = true) BlockGetter level, @Local(ordinal = 1) BlockPos pos) {
         return ((IBlockStateExtension)state).canRedstoneConnectTo(level, pos, side);
      }

      @WrapOperation(
         method = "getConnectingSide(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;Z)Lnet/minecraft/world/level/block/state/properties/RedstoneSide;",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/RedStoneWireBlock;shouldConnectTo(Lnet/minecraft/world/level/block/state/BlockState;)Z", ordinal = 0)
      )
      private boolean neobridge$above(BlockState state, Operation<Boolean> original, @Local(argsOnly = true) BlockGetter level, @Local(ordinal = 1) BlockPos pos) {
         return ((IBlockStateExtension)state).canRedstoneConnectTo(level, pos.above(), null);
      }

      @WrapOperation(
         method = "getConnectingSide(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;Z)Lnet/minecraft/world/level/block/state/properties/RedstoneSide;",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/RedStoneWireBlock;shouldConnectTo(Lnet/minecraft/world/level/block/state/BlockState;)Z", ordinal = 1)
      )
      private boolean neobridge$below(BlockState state, Operation<Boolean> original, @Local(argsOnly = true) BlockGetter level, @Local(ordinal = 1) BlockPos pos) {
         return ((IBlockStateExtension)state).canRedstoneConnectTo(level, pos.below(), null);
      }
   }

   /** Blocos de mods que ressaltam como o de slime quando um pistao os empurra. */
   @Mixin(PistonMovingBlockEntity.class)
   public abstract static class Pistons {
      @WrapOperation(method = "moveCollidedEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"))
      private static boolean neobridge$slime(BlockState state, Block slime, Operation<Boolean> original) {
         return ((IBlockStateExtension)state).isSlimeBlock();
      }
   }

   /** Cor no mapa decidida pelo bloco com o mundo a vista. */
   @Mixin(BlockBehaviour.BlockStateBase.class)
   public abstract static class Colors {
      @ModifyReturnValue(method = "getMapColor", at = @At("RETURN"))
      private MapColor neobridge$mapColor(MapColor color, BlockGetter level, BlockPos pos) {
         BlockState state = (BlockState)(Object)this;
         return ((IBlockExtension)state.getBlock()).getMapColor(state, level, pos, color);
      }
   }

   /** Itens que se podem limpar na mo, e os que nao se podem juntar para reparar. */
   @Mixin(targets = {"net.minecraft.world.inventory.GrindstoneMenu$2", "net.minecraft.world.inventory.GrindstoneMenu$3"})
   public abstract static class GrindstoneSlots {
      @ModifyReturnValue(method = "mayPlace", at = @At("RETURN"))
      private boolean neobridge$grind(boolean allowed, ItemStack stack) {
         return allowed || ((IItemStackExtension)(Object)stack).canGrindstoneRepair();
      }
   }

   @Mixin(GrindstoneMenu.class)
   public abstract static class Grindstone {
      @ModifyExpressionValue(method = "mergeItems", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isDamageableItem()Z", ordinal = 0))
      private boolean neobridge$combine(boolean damageable, @Local(argsOnly = true, ordinal = 0) ItemStack stack) {
         return damageable && ((IItemStackExtension)(Object)stack).isCombineRepairable();
      }
   }

   @Mixin(RepairItemRecipe.class)
   public abstract static class Repair {
      @ModifyReturnValue(method = "canCombine", at = @At("RETURN"))
      private static boolean neobridge$combine(boolean allowed, ItemStack first, ItemStack second) {
         return allowed && ((IItemStackExtension)(Object)first).isCombineRepairable() && ((IItemStackExtension)(Object)second).isCombineRepairable();
      }
   }

   /** Itens que o botao do meio nao pode tirar da barra. */
   @Mixin(Inventory.class)
   public abstract static class Hotbar {
      @Shadow
      @Final
      public Player player;

      @WrapOperation(method = "getSuitableHotbarSlot", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isEnchanted()Z"))
      private boolean neobridge$pick(ItemStack stack, Operation<Boolean> original, @Local(ordinal = 1) int slot) {
         return original.call(stack) || ((IItemStackExtension)(Object)stack).isNotReplaceableByPickAction(this.player, slot);
      }
   }

   /** IFallableExtension.fallingTick. */
   @Mixin(FallingBlockEntity.class)
   public abstract static class Falling {
      @Inject(method = "tick", at = @At("TAIL"))
      private void neobridge$falling(CallbackInfo ci) {
         FallingBlockEntity self = (FallingBlockEntity)(Object)this;
         if (self.isAlive() && self.getBlockState().getBlock() instanceof IFallableExtension fallable) {
            fallable.fallingTick(self.level(), self.blockPosition(), self);
         }
      }
   }
}
