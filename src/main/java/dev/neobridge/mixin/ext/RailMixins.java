package dev.neobridge.mixin.ext;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import dev.neobridge.compat.VanillaStatics;
import dev.neobridge.ext.RailShapes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.MinecartDispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.MinecartBehavior;
import net.minecraft.world.entity.vehicle.NewMinecartBehavior;
import net.minecraft.world.entity.vehicle.OldMinecartBehavior;
import net.minecraft.world.item.MinecartItem;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.RailState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.shapes.MinecartCollisionContext;
import net.neoforged.neoforge.common.extensions.IBaseRailBlockExtension;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** getRailDirection e isActivatorRail nos sitios onde o NeoForge os usa. */
public final class RailMixins {
   private RailMixins() {
   }

   @Mixin(OldMinecartBehavior.class)
   public abstract static class Old extends MinecartBehavior {
      private Old() {
         super(null);
      }

      @WrapOperation(method = "moveAlongTrack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getValue(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;"))
      private Comparable<?> neobridge$shape(BlockState state, Property<?> property, Operation<Comparable<?>> original, @Local(ordinal = 0) BlockPos pos) {
         return RailShapes.value(state, property, original, this.level(), pos, this.minecart);
      }

      @WrapOperation(method = {"getPos", "getPosOffs"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getValue(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;"))
      private Comparable<?> neobridge$shapeAt(BlockState state, Property<?> property, Operation<Comparable<?>> original, @Local(ordinal = 0) int x, @Local(ordinal = 1) int y, @Local(ordinal = 2) int z) {
         return RailShapes.value(state, property, original, this.level(), new BlockPos(x, y, z), this.minecart);
      }

      @WrapOperation(method = {"tick", "moveAlongTrack"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"))
      private boolean neobridge$rail(BlockState state, Block block, Operation<Boolean> original) {
         return RailShapes.is(state, block, original);
      }
   }

   @Mixin(NewMinecartBehavior.class)
   public abstract static class New extends MinecartBehavior {
      private New() {
         super(null);
      }

      @WrapOperation(method = "moveAlongTrack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getValue(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;"))
      private Comparable<?> neobridge$shape(BlockState state, Property<?> property, Operation<Comparable<?>> original, @Local(ordinal = 0) BlockPos pos) {
         return RailShapes.value(state, property, original, this.level(), pos, this.minecart);
      }

      @WrapOperation(method = "adjustToRails", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getValue(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;"))
      private Comparable<?> neobridge$adjust(BlockState state, Property<?> property, Operation<Comparable<?>> original, @Local(argsOnly = true) BlockPos pos) {
         return RailShapes.value(state, property, original, this.level(), pos, this.minecart);
      }

      @ModifyExpressionValue(method = "stepAlongTrack", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/BlockPos;containing(Lnet/minecraft/core/Position;)Lnet/minecraft/core/BlockPos;"))
      private BlockPos neobridge$next(BlockPos pos, @Share("next") LocalRef<BlockPos> next) {
         next.set(pos);
         return pos;
      }

      @WrapOperation(method = "stepAlongTrack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getValue(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;"))
      private Comparable<?> neobridge$step(BlockState state, Property<?> property, Operation<Comparable<?>> original, @Share("next") LocalRef<BlockPos> next) {
         return RailShapes.value(state, property, original, this.level(), next.get(), this.minecart);
      }

      @WrapOperation(method = {"moveAlongTrack", "calculateHaltTrackSpeed", "calculateBoostTrackSpeed"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"))
      private boolean neobridge$rail(BlockState state, Block block, Operation<Boolean> original) {
         return RailShapes.is(state, block, original);
      }
   }

   @Mixin(AbstractMinecart.class)
   public abstract static class Cart {
      @WrapOperation(method = "getRedstoneDirection", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getValue(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;"))
      private Comparable<?> neobridge$shape(BlockState state, Property<?> property, Operation<Comparable<?>> original, @Local(argsOnly = true) BlockPos pos) {
         return RailShapes.value(state, property, original, ((AbstractMinecart)(Object)this).level(), pos, (AbstractMinecart)(Object)this);
      }

      @WrapOperation(method = "getRedstoneDirection", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"))
      private boolean neobridge$rail(BlockState state, Block block, Operation<Boolean> original) {
         return RailShapes.is(state, block, original);
      }
   }

   @Mixin(MinecartCollisionContext.class)
   public abstract static class Collision {
      @WrapOperation(method = "setupContext", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getValue(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;"))
      private Comparable<?> neobridge$shape(BlockState state, Property<?> property, Operation<Comparable<?>> original, @Local(argsOnly = true) AbstractMinecart cart, @Local BlockPos pos) {
         return RailShapes.value(state, property, original, cart.level(), pos, cart);
      }
   }

   @Mixin(MinecartItem.class)
   public abstract static class Item {
      @WrapOperation(method = "useOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getValue(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;"))
      private Comparable<?> neobridge$shape(BlockState state, Property<?> property, Operation<Comparable<?>> original, @Local Level level, @Local BlockPos pos) {
         return RailShapes.value(state, property, original, level, pos, null);
      }
   }

   @Mixin(MinecartDispenseItemBehavior.class)
   public abstract static class Dispenser {
      @WrapOperation(
         method = "execute",
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/core/dispenser/MinecartDispenseItemBehavior;getRailShape(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/level/block/state/properties/RailShape;"
         )
      )
      private RailShape neobridge$shape(BlockState state, Operation<RailShape> original, @Local ServerLevel level, @Local BlockPos front) {
         return state.getBlock() instanceof BaseRailBlock rail
            ? ((IBaseRailBlockExtension)rail).getRailDirection(state, level, level.getBlockState(front) == state ? front : front.below(), null)
            : original.call(state);
      }
   }

   @Mixin(RailState.class)
   public abstract static class State {
      @Shadow
      @Final
      private Level level;
      @Shadow
      @Final
      private BlockPos pos;

      @WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getValue(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;"))
      private Comparable<?> neobridge$shape(BlockState state, Property<?> property, Operation<Comparable<?>> original) {
         return RailShapes.value(state, property, original, this.level, this.pos, null);
      }
   }

   @Mixin(BaseRailBlock.class)
   public abstract static class Base {
      @WrapOperation(method = "getShape", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getValue(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;"))
      private Comparable<?> neobridge$outline(BlockState state, Property<?> property, Operation<Comparable<?>> original, @Local(argsOnly = true) BlockGetter level, @Local(argsOnly = true) BlockPos pos) {
         return RailShapes.value(state, property, original, level, pos, null);
      }

      @WrapOperation(method = {"neighborChanged", "updateState(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Z)Lnet/minecraft/world/level/block/state/BlockState;", "onRemove"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getValue(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;"))
      private Comparable<?> neobridge$shape(BlockState state, Property<?> property, Operation<Comparable<?>> original, @Local(argsOnly = true) Level level, @Local(argsOnly = true) BlockPos pos) {
         return RailShapes.value(state, property, original, level, pos, null);
      }
   }

   @Mixin(PoweredRailBlock.class)
   public abstract static class Powered implements RailShapes.Powered {
      @Unique
      private boolean neobridge$activator;

      @Inject(method = "<init>", at = @At("TAIL"))
      private void neobridge$kind(CallbackInfo ci) {
         this.neobridge$activator = !VanillaStatics.takePoweredRail();
      }

      @Override
      public boolean isActivatorRail() {
         return this.neobridge$activator && (Object)this != Blocks.POWERED_RAIL;
      }

      @WrapOperation(method = {"findPoweredRailSignal", "isSameRailWithPower", "updateState"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getValue(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;"))
      private Comparable<?> neobridge$shape(BlockState state, Property<?> property, Operation<Comparable<?>> original, @Local(argsOnly = true) Level level, @Local(argsOnly = true) BlockPos pos) {
         return RailShapes.value(state, property, original, level, pos, null);
      }

      @WrapOperation(method = "isSameRailWithPower", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"))
      private boolean neobridge$sameKind(BlockState state, Block block, Operation<Boolean> original) {
         return state.getBlock() instanceof PoweredRailBlock && ((RailShapes.Powered)state.getBlock()).isActivatorRail() == this.isActivatorRail();
      }

      @WrapOperation(
         method = "isSameRailWithPower",
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/PoweredRailBlock;findPoweredRailSignal(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;ZI)Z"
         )
      )
      private boolean neobridge$askThatRail(
         PoweredRailBlock self, Level level, BlockPos pos, BlockState state, boolean forward, int depth, Operation<Boolean> original
      ) {
         return original.call(state.getBlock(), level, pos, state, forward, depth);
      }
   }
}
