package dev.neobridge.mixin.ext;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.extensions.IBlockStateExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Farol. */
public final class BeaconMixins {
   private BeaconMixins() {
   }
   /** IBlockExtension.getBeaconColorMultiplier: vidros dos mods que pintam o feixe sem serem BeaconBeamBlock. */
   @Mixin(BeaconBlockEntity.class)
   public abstract static class Beam {
      @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getBlock()Lnet/minecraft/world/level/block/Block;"))
      private static Block neobridge$color(
         BlockState state, Operation<Block> original, @Local(argsOnly = true) Level level, @Local(argsOnly = true, ordinal = 0) BlockPos beacon, @Local(ordinal = 1) BlockPos pos,
         @Share("color") LocalRef<Integer> color
      ) {
         color.set(((IBlockStateExtension)state).getBeaconColorMultiplier(level, pos, beacon));
         return color.get() == null ? Blocks.AIR : Blocks.WHITE_STAINED_GLASS;
      }

      @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/DyeColor;getTextureDiffuseColor()I"))
      private static int neobridge$tint(int vanilla, @Share("color") LocalRef<Integer> color) {
         return color.get();
      }
   }
}
