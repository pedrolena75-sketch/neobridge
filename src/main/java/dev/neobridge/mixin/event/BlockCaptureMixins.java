package dev.neobridge.mixin.event;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.neobridge.ext.BlockCapture;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** EntityPlaceEvent e EntityMultiPlaceEvent (portas, camas) como no NeoForge: ver BlockCapture. */
public final class BlockCaptureMixins {
   private BlockCaptureMixins() {
   }

   @Mixin(Level.class)
   public abstract static class Levels implements BlockCapture.Holder {
      @Unique
      private final BlockCapture neobridge$capture = new BlockCapture();

      @Override
      public BlockCapture neobridge$capture() {
         return this.neobridge$capture;
      }

      @Inject(
         method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/chunk/LevelChunk;setBlockState(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Z)Lnet/minecraft/world/level/block/state/BlockState;"),
         cancellable = true
      )
      private void neobridge$captured(BlockPos pos, BlockState state, int flags, int recursion, CallbackInfoReturnable<Boolean> cir, @Local LevelChunk chunk) {
         if (this.neobridge$capture.capturing) {
            Level self = (Level)(Object)this;
            BlockPos fixed = pos.immutable();
            BlockSnapshot snapshot = BlockSnapshot.create(self.dimension(), self, fixed, flags);
            boolean changed = chunk.setBlockState(fixed, state, (flags & 64) != 0) != null;
            if (changed) {
               this.neobridge$capture.captured.add(snapshot);
            }

            cir.setReturnValue(changed);
         }
      }
   }

   @Mixin(LevelChunk.class)
   public abstract static class Chunks {
      @Shadow
      @Final
      Level level;

      @WrapOperation(
         method = "setBlockState",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;onPlace(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Z)V")
      )
      private void neobridge$later(BlockState state, Level level, BlockPos pos, BlockState before, boolean moved, Operation<Void> original) {
         if (!BlockCapture.of(this.level).capturing) {
            original.call(state, level, pos, before, moved);
         }
      }
   }

   @Mixin(Block.class)
   public abstract static class NoDrops {
      @Inject(
         method = "popResource(Lnet/minecraft/world/level/Level;Ljava/util/function/Supplier;Lnet/minecraft/world/item/ItemStack;)V",
         at = @At("HEAD"),
         cancellable = true
      )
      private static void neobridge$restoring(Level level, Supplier<ItemEntity> item, ItemStack stack, CallbackInfo ci) {
         if (BlockCapture.of(level).restoring) {
            ci.cancel();
         }
      }

      @Inject(method = "popExperience", at = @At("HEAD"), cancellable = true)
      private void neobridge$restoringXp(ServerLevel level, BlockPos pos, int amount, CallbackInfo ci) {
         if (BlockCapture.of(level).restoring) {
            ci.cancel();
         }
      }
   }

   @Mixin(ItemStack.class)
   public abstract static class Use {
      @WrapOperation(
         method = "useOn",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/Item;useOn(Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/InteractionResult;")
      )
      private InteractionResult neobridge$place(Item item, UseOnContext context, Operation<InteractionResult> original) {
         return BlockCapture.use(context, () -> original.call(item, context));
      }
   }
}
