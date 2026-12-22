package dev.neobridge.mixin.event;

import dev.neobridge.event.BridgeEventBus;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.level.BlockEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** BlockEvent.EntityPlaceEvent: disparado depois de colocar; se cancelado o bloco anterior e restaurado. */
@Mixin(BlockItem.class)
public abstract class BlockItemPlaceMixin {
   private static final ThreadLocal<BlockSnapshot> NEOBRIDGE$SNAPSHOT = new ThreadLocal<>();

   @Inject(method = "placeBlock", at = @At("HEAD"))
   private void neobridge$snapshot(BlockPlaceContext context, BlockState state, CallbackInfoReturnable<Boolean> cir) {
      Level level = context.getLevel();
      if (!level.isClientSide && ((BridgeEventBus)NeoForge.EVENT_BUS).hasListeners(BlockEvent.EntityPlaceEvent.class)) {
         NEOBRIDGE$SNAPSHOT.set(BlockSnapshot.create(level.dimension(), level, context.getClickedPos()));
      }
   }

   @Inject(method = "placeBlock", at = @At("RETURN"), cancellable = true)
   private void neobridge$fire(BlockPlaceContext context, BlockState state, CallbackInfoReturnable<Boolean> cir) {
      BlockSnapshot snapshot = NEOBRIDGE$SNAPSHOT.get();
      NEOBRIDGE$SNAPSHOT.remove();
      if (snapshot != null && cir.getReturnValueZ()) {
         BlockPos against = context.getClickedPos().relative(context.getClickedFace().getOpposite());
         BlockState placedAgainst = context.getLevel().getBlockState(against);
         if (NeoForge.EVENT_BUS.post(new BlockEvent.EntityPlaceEvent(snapshot, placedAgainst, context.getPlayer())).isCanceled()) {
            snapshot.restore(3);
            cir.setReturnValue(false);
         }
      }
   }
}
