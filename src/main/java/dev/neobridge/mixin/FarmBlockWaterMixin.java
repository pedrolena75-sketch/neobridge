package dev.neobridge.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.FarmBlock;
import net.neoforged.neoforge.common.FarmlandWaterManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A rega dos mods (FarmlandWaterManager) conta como agua perto. */
@Mixin(FarmBlock.class)
public abstract class FarmBlockWaterMixin {
   @Inject(method = "isNearWater", at = @At("RETURN"), cancellable = true)
   private static void neobridge$waterTickets(LevelReader level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
      if (!cir.getReturnValueZ() && FarmlandWaterManager.hasBlockWaterTicket(level, pos)) {
         cir.setReturnValue(true);
      }
   }
}
