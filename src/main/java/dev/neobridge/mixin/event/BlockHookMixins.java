package dev.neobridge.mixin.event;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.neobridge.compat.Overrides;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SignalGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.EnchantingTableBlock;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.neoforged.neoforge.common.extensions.IBaseRailBlockExtension;
import net.neoforged.neoforge.common.extensions.IBlockEntityExtension;
import net.neoforged.neoforge.common.extensions.IBlockExtension;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** O Minecraft a perguntar aos blocos o que o NeoForge lhes pergunta. So muda alguma coisa se o bloco o reescrever. */
public final class BlockHookMixins {
   private BlockHookMixins() {
   }

   @Mixin(ServerPlayerGameMode.class)
   public abstract static class Mined {
      @Shadow
      @Final
      protected ServerPlayer player;

      @WrapOperation(
         method = "destroyBlock",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;removeBlock(Lnet/minecraft/core/BlockPos;Z)Z")
      )
      private boolean neobridge$byPlayer(ServerLevel level, BlockPos pos, boolean moving, Operation<Boolean> original) {
         BlockState state = level.getBlockState(pos);
         if (!Overrides.has(state.getBlock(), "onDestroyedByPlayer")) {
            return original.call(level, pos, moving);
         }

         boolean harvest = !this.player.isCreative() && this.player.hasCorrectToolForDrops(state);
         return ((IBlockExtension)state.getBlock()).onDestroyedByPlayer(state, level, pos, this.player, harvest, level.getFluidState(pos));
      }
   }

   @Mixin(BlockBehaviour.class)
   public abstract static class Exploded {
      @WrapOperation(
         method = "onExplosionHit",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z")
      )
      private boolean neobridge$exploded(
         Level level, BlockPos pos, BlockState air, int flags, Operation<Boolean> original,
         @Local(argsOnly = true) BlockState state, @Local(argsOnly = true) Explosion explosion
      ) {
         if (!Overrides.has(state.getBlock(), "onBlockExploded")) {
            return original.call(level, pos, air, flags);
         }

         ((IBlockExtension)state.getBlock()).onBlockExploded(state, level, pos, explosion);
         return true;
      }

      @WrapOperation(
         method = "onExplosionHit",
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/Block;wasExploded(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/Explosion;)V"
         )
      )
      private void neobridge$already(Block block, Level level, BlockPos pos, Explosion explosion, Operation<Void> original) {
         if (!Overrides.has(block, "onBlockExploded")) {
            original.call(block, level, pos, explosion);
         }
      }
   }

   @Mixin(RedStoneWireBlock.class)
   public abstract static class Redstone {
      private static final String CONNECT =
         "getConnectingSide(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;Z)Lnet/minecraft/world/level/block/state/properties/RedstoneSide;";

      @WrapOperation(
         method = CONNECT,
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/RedStoneWireBlock;shouldConnectTo(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;)Z"
         )
      )
      private boolean neobridge$side(
         BlockState state, Direction side, Operation<Boolean> original,
         @Local(argsOnly = true) BlockGetter level, @Local(argsOnly = true) BlockPos pos, @Local(argsOnly = true) Direction direction
      ) {
         return Overrides.has(state.getBlock(), "canConnectRedstone")
            ? ((IBlockExtension)state.getBlock()).canConnectRedstone(state, level, pos.relative(direction), side)
            : original.call(state, side);
      }

      @WrapOperation(
         method = CONNECT,
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/RedStoneWireBlock;shouldConnectTo(Lnet/minecraft/world/level/block/state/BlockState;)Z",
            ordinal = 0
         )
      )
      private boolean neobridge$above(
         BlockState state, Operation<Boolean> original,
         @Local(argsOnly = true) BlockGetter level, @Local(argsOnly = true) BlockPos pos, @Local(argsOnly = true) Direction direction
      ) {
         return Overrides.has(state.getBlock(), "canConnectRedstone")
            ? ((IBlockExtension)state.getBlock()).canConnectRedstone(state, level, pos.relative(direction).above(), null)
            : original.call(state);
      }

      @WrapOperation(
         method = CONNECT,
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/RedStoneWireBlock;shouldConnectTo(Lnet/minecraft/world/level/block/state/BlockState;)Z",
            ordinal = 1
         )
      )
      private boolean neobridge$below(
         BlockState state, Operation<Boolean> original,
         @Local(argsOnly = true) BlockGetter level, @Local(argsOnly = true) BlockPos pos, @Local(argsOnly = true) Direction direction
      ) {
         return Overrides.has(state.getBlock(), "canConnectRedstone")
            ? ((IBlockExtension)state.getBlock()).canConnectRedstone(state, level, pos.relative(direction).below(), null)
            : original.call(state);
      }
   }

   /** Blocos que nao deixam passar sinal fraco (cabos, eixos do Create). */
   @Mixin(SignalGetter.class)
   public interface WeakPower {
      @WrapOperation(
         method = "getSignal",
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;isRedstoneConductor(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Z"
         )
      )
      private boolean neobridge$weak(
         BlockState state, BlockGetter level, BlockPos pos, Operation<Boolean> original, @Local(argsOnly = true) Direction side
      ) {
         return Overrides.has(state.getBlock(), "shouldCheckWeakPower")
            ? ((IBlockExtension)state.getBlock()).shouldCheckWeakPower(state, (SignalGetter)this, pos, side)
            : original.call(state, level, pos);
      }
   }

   @Mixin(BlockBehaviour.BlockStateBase.class)
   public abstract static class Pushed {
      @Shadow
      public abstract Block getBlock();

      @Shadow
      protected abstract BlockState asState();

      @ModifyReturnValue(method = "getPistonPushReaction", at = @At("RETURN"))
      private PushReaction neobridge$push(PushReaction vanilla) {
         if (!Overrides.has(this.getBlock(), "getPistonPushReaction")) {
            return vanilla;
         }

         PushReaction own = ((IBlockExtension)this.getBlock()).getPistonPushReaction(this.asState());
         return own != null ? own : vanilla;
      }
   }

   @Mixin(LivingEntity.class)
   public abstract static class Landing {
      @WrapOperation(
         method = "checkFallDamage",
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerLevel;sendParticles(Lnet/minecraft/core/particles/ParticleOptions;DDDIDDDD)I"
         )
      )
      private int neobridge$land(
         ServerLevel level, ParticleOptions particle, double x, double y, double z, int count, double dx, double dy, double dz, double speed,
         Operation<Integer> original, @Local(argsOnly = true) BlockState state, @Local(argsOnly = true) BlockPos pos
      ) {
         return Overrides.has(state.getBlock(), "addLandingEffects")
               && ((IBlockExtension)state.getBlock()).addLandingEffects(state, level, pos, state, (LivingEntity)(Object)this, count)
            ? 0
            : original.call(level, particle, x, y, z, count, dx, dy, dz, speed);
      }

      @WrapOperation(
         method = "handleOnClimbable",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z")
      )
      private boolean neobridge$scaffolding(BlockState state, Block block, Operation<Boolean> original) {
         LivingEntity self = (LivingEntity)(Object)this;
         return original.call(state, block)
            || Overrides.has(state.getBlock(), "isScaffolding")
               && ((IBlockExtension)state.getBlock()).isScaffolding(state, self.level(), self.blockPosition(), self);
      }
   }

   @Mixin(Entity.class)
   public abstract static class Running {
      @WrapOperation(
         method = "spawnSprintParticle",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getRenderShape()Lnet/minecraft/world/level/block/RenderShape;")
      )
      private RenderShape neobridge$run(BlockState state, Operation<RenderShape> original) {
         Entity self = (Entity)(Object)this;
         return Overrides.has(state.getBlock(), "addRunningEffects")
               && ((IBlockExtension)state.getBlock()).addRunningEffects(state, self.level(), self.getOnPosLegacy(), self)
            ? RenderShape.INVISIBLE
            : original.call(state);
      }
   }

   @Mixin(WalkNodeEvaluator.class)
   public abstract static class Paths {
      @Inject(method = "getPathTypeFromState", at = @At("HEAD"), cancellable = true)
      private static void neobridge$path(BlockGetter level, BlockPos pos, CallbackInfoReturnable<PathType> cir) {
         BlockState state = level.getBlockState(pos);
         if (Overrides.has(state.getBlock(), "getBlockPathType")) {
            PathType type = ((IBlockExtension)state.getBlock()).getBlockPathType(state, level, pos, null);
            if (type != null) {
               cir.setReturnValue(type);
            }
         }
      }
   }

   @Mixin(Level.class)
   public abstract static class Neighbors {
      @Inject(method = "updateNeighbourForOutputSignal", at = @At("HEAD"))
      private void neobridge$changed(BlockPos pos, Block block, CallbackInfo ci) {
         Level level = (Level)(Object)this;
         for (Direction direction : Direction.values()) {
            BlockPos side = pos.relative(direction);
            if (level.hasChunkAt(side)) {
               BlockState state = level.getBlockState(side);
               if (Overrides.has(state.getBlock(), "onNeighborChange")) {
                  ((IBlockExtension)state.getBlock()).onNeighborChange(state, level, side, pos);
               }
            }
         }
      }
   }

   @Mixin(Block.class)
   public abstract static class Faces {
      /** Blocos com forma emprestada (copycats do Create) que tapam a face do vizinho. */
      @Inject(method = "shouldRenderFace", at = @At("HEAD"), cancellable = true)
      private static void neobridge$hidden(
         BlockState state, BlockGetter level, BlockPos pos, Direction face, BlockPos side, CallbackInfoReturnable<Boolean> cir
      ) {
         BlockState other = level.getBlockState(side);
         if (Overrides.has(other.getBlock(), "hidesNeighborFace")
            && ((IBlockExtension)state.getBlock()).supportsExternalFaceHiding(state)
            && ((IBlockExtension)other.getBlock()).hidesNeighborFace(level, side, other, state, face.getOpposite())) {
            cir.setReturnValue(false);
         }
      }
   }

   @Mixin(Block.class)
   public abstract static class Experience {
      @Inject(
         method = "dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;)V",
         at = @At("TAIL")
      )
      private static void neobridge$drop(
         BlockState state, Level level, BlockPos pos, BlockEntity blockEntity, Entity breaker, ItemStack tool, CallbackInfo ci
      ) {
         // os DropExperienceBlock ja largam a deles pelo vanilla
         if (level instanceof ServerLevel server && Overrides.has(state.getBlock(), "getExpDrop") && !(state.getBlock() instanceof DropExperienceBlock)) {
            int amount = ((IBlockExtension)state.getBlock()).getExpDrop(state, level, pos, blockEntity, breaker, tool);
            amount = EnchantmentHelper.processBlockExperience(server, tool, amount);
            if (amount > 0) {
               state.getBlock().popExperience(server, pos, amount);
            }
         }
      }
   }

   /** Dados de um bloco que chegam com o chunk (maquinas do Mekanism). */
   @Mixin(LevelChunk.class)
   public abstract static class ChunkTag {
      @WrapOperation(
         method = "method_31716",
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/entity/BlockEntity;loadWithComponents(Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/core/HolderLookup$Provider;)V"
         )
      )
      private void neobridge$tag(BlockEntity blockEntity, CompoundTag tag, HolderLookup.Provider lookup, Operation<Void> original) {
         if (Overrides.has(blockEntity, "handleUpdateTag")) {
            ((IBlockEntityExtension)blockEntity).handleUpdateTag(tag, lookup);
         } else {
            original.call(blockEntity, tag, lookup);
         }
      }
   }

   @Mixin(FireBlock.class)
   public abstract static class Burnt {
      @WrapOperation(
         method = "checkBurnOut",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getBlock()Lnet/minecraft/world/level/block/Block;")
      )
      private Block neobridge$caught(
         BlockState state, Operation<Block> original, @Local(argsOnly = true) Level level, @Local(argsOnly = true) BlockPos pos
      ) {
         Block block = original.call(state);
         if (!Overrides.has(block, "onCaughtFire")) {
            return block;
         }

         ((IBlockExtension)block).onCaughtFire(state, level, pos, null, null);
         return Blocks.AIR;
      }
   }

   /** TNT de mods: o NeoForge pergunta ao bloco em vez de por logo a TNT do vanilla. */
   @Mixin(TntBlock.class)
   public abstract static class Tnt {
      @Unique
      private static final ThreadLocal<Boolean> neobridge$asking = ThreadLocal.withInitial(() -> false);

      @Inject(
         method = "explode(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/LivingEntity;)V",
         at = @At("HEAD"),
         cancellable = true
      )
      private static void neobridge$primed(Level level, BlockPos pos, LivingEntity igniter, CallbackInfo ci) {
         BlockState state = level.getBlockState(pos);
         if (!neobridge$asking.get() && Overrides.has(state.getBlock(), "onCaughtFire")) {
            neobridge$asking.set(true);
            try {
               ((IBlockExtension)state.getBlock()).onCaughtFire(state, level, pos, null, igniter);
            } finally {
               neobridge$asking.set(false);
            }

            ci.cancel();
         }
      }
   }

   @Mixin(EnchantingTableBlock.class)
   public abstract static class Shelf {
      @WrapOperation(
         method = "isValidBookShelf",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/tags/TagKey;)Z", ordinal = 0)
      )
      private static boolean neobridge$power(
         BlockState state, TagKey<Block> tag, Operation<Boolean> original, @Local(argsOnly = true) Level level,
         @Local(argsOnly = true, ordinal = 0) BlockPos table, @Local(argsOnly = true, ordinal = 1) BlockPos offset
      ) {
         return Overrides.has(state.getBlock(), "getEnchantPowerBonus")
            ? ((IBlockExtension)state.getBlock()).getEnchantPowerBonus(state, level, table.offset(offset)) > 0
            : original.call(state, tag);
      }
   }

   /** O carrinho passou por este carril (montador de engenhocas do Create). */
   @Mixin(AbstractMinecart.class)
   public abstract static class Rails {
      @Inject(method = "moveAlongTrack", at = @At("TAIL"))
      private void neobridge$passed(BlockPos pos, BlockState state, CallbackInfo ci) {
         if (Overrides.has(state.getBlock(), "onMinecartPass")) {
            AbstractMinecart self = (AbstractMinecart)(Object)this;
            ((IBaseRailBlockExtension)state.getBlock()).onMinecartPass(state, self.level(), pos, self);
         }
      }
   }
}
