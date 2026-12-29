package dev.neobridge.mixin.ext;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.extensions.IBlockEntityExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockEntity.class)
public abstract class BlockEntityExtensionMixin implements IBlockEntityExtension {
   /** Pelo getType(), que as subclasses dos mods mudam: o campo tem o tipo do jogo e recusava o bloco do mod. */
   @WrapOperation(
      method = "isValidBlockState",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/BlockEntityType;isValid(Lnet/minecraft/world/level/block/state/BlockState;)Z")
   )
   private boolean neobridge$ownType(BlockEntityType<?> field, BlockState state, Operation<Boolean> original) {
      BlockEntityType<?> own = ((BlockEntity)(Object)this).getType();
      return original.call(own == null ? field : own, state);
   }
}
