package dev.neobridge.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import dev.neobridge.ext.BehaviourOverrides;
import dev.neobridge.ext.BlockClicks;
import dev.neobridge.ext.MultipartLevel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.extensions.IBlockEntityExtension;
import net.neoforged.neoforge.common.extensions.IBlockStateExtension;
import net.neoforged.neoforge.common.extensions.IEntityExtension;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** O lado do cliente dos BehaviourMixins. */
public final class ClientBehaviourMixins {
   private ClientBehaviourMixins() {
   }

   @Mixin(MultiPlayerGameMode.class)
   public abstract static class ClientClicks {
      @Inject(method = "performUseItemOn", at = @At("HEAD"), cancellable = true)
      private void neobridge$rightClick(
         LocalPlayer player, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir,
         @Share("clique") LocalRef<PlayerInteractEvent.RightClickBlock> click
      ) {
         PlayerInteractEvent.RightClickBlock event = CommonHooks.onRightClickBlock(player, hand, hit.getBlockPos(), hit);
         click.set(event);
         if (event.isCanceled()) {
            cir.setReturnValue(event.getCancellationResult());
         }
      }

      @Inject(method = "performUseItemOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getMainHandItem()Lnet/minecraft/world/item/ItemStack;", ordinal = 0), cancellable = true)
      private void neobridge$itemFirst(
         LocalPlayer player, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir,
         @Share("clique") LocalRef<PlayerInteractEvent.RightClickBlock> click
      ) {
         ItemStack stack = player.getItemInHand(hand);
         InteractionResult result = BlockClicks.itemFirst(click.get(), stack, new UseOnContext(player.level(), player, hand, stack, hit));
         if (result != InteractionResult.PASS) {
            cir.setReturnValue(result);
         }
      }

      @ModifyVariable(method = "performUseItemOn", at = @At("STORE"), index = 7)
      private boolean neobridge$skipBlock(
         boolean skip, @Local(argsOnly = true) LocalPlayer player, @Local(argsOnly = true) BlockHitResult hit,
         @Share("clique") LocalRef<PlayerInteractEvent.RightClickBlock> click
      ) {
         return BlockClicks.skipBlock(skip, click.get(), player, hit.getBlockPos());
      }

      @ModifyExpressionValue(method = "performUseItemOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isEmpty()Z", ordinal = 2))
      private boolean neobridge$skipItem(boolean empty, @Share("clique") LocalRef<PlayerInteractEvent.RightClickBlock> click) {
         return empty || click.get().getUseItem().isFalse();
      }

      @WrapOperation(
         method = "destroyBlock",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;playerWillDestroy(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/entity/player/Player;)Lnet/minecraft/world/level/block/state/BlockState;")
      )
      private BlockState neobridge$willDestroy(Block block, Level level, BlockPos pos, BlockState state, Player player, Operation<BlockState> original) {
         return BehaviourOverrides.DESTROYED_BY_PLAYER.in(block) ? state : original.call(block, level, pos, state, player);
      }

      @WrapOperation(
         method = "destroyBlock",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z")
      )
      private boolean neobridge$destroy(Level level, BlockPos pos, BlockState fluid, int flags, Operation<Boolean> original) {
         BlockState state = level.getBlockState(pos);
         return BehaviourOverrides.DESTROYED_BY_PLAYER.in(state.getBlock())
            ? ((IBlockStateExtension)state).onDestroyedByPlayer(level, pos, Minecraft.getInstance().player, false, level.getFluidState(pos))
            : original.call(level, pos, fluid, flags);
      }

      @WrapOperation(
         method = "continueDestroyBlock",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getSoundType()Lnet/minecraft/world/level/block/SoundType;")
      )
      private SoundType neobridge$hitSound(BlockState state, Operation<SoundType> original, @Local(argsOnly = true) BlockPos pos) {
         Minecraft minecraft = Minecraft.getInstance();
         return BehaviourOverrides.SOUND.in(state.getBlock())
            ? ((IBlockStateExtension)state).getSoundType(minecraft.level, pos, minecraft.player)
            : original.call(state);
      }
   }

   @Mixin(ClientPacketListener.class)
   public abstract static class DataPackets {
      @WrapOperation(
         method = "method_38542",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/BlockEntity;loadWithComponents(Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/core/HolderLookup$Provider;)V")
      )
      private void neobridge$dataPacket(
         BlockEntity blockEntity, CompoundTag tag, HolderLookup.Provider lookup, Operation<Void> original, @Local(argsOnly = true) ClientboundBlockEntityDataPacket packet
      ) {
         if (!BehaviourOverrides.DATA_PACKET.in(blockEntity)) {
            original.call(blockEntity, tag, lookup);
         }
      }

      /** Fora do "se tem dados": quem redefine onDataPacket tambem quer saber dos pacotes vazios. */
      @Inject(method = "method_38542", at = @At("HEAD"))
      private void neobridge$ownPacket(ClientboundBlockEntityDataPacket packet, BlockEntity blockEntity, CallbackInfo ci) {
         if (BehaviourOverrides.DATA_PACKET.in(blockEntity)) {
            ClientPacketListener self = (ClientPacketListener)(Object)this;
            ((IBlockEntityExtension)blockEntity).onDataPacket(self.getConnection(), packet, self.registryAccess());
         }
      }
   }

   @Mixin(targets = "net.minecraft.client.multiplayer.ClientLevel$EntityCallbacks")
   public abstract static class ClientTracking {
      @Inject(method = "onTrackingStart(Lnet/minecraft/world/entity/Entity;)V", at = @At("TAIL"))
      private void neobridge$start(Entity entity, CallbackInfo ci) {
         MultipartLevel.track(entity.level(), entity, true);
      }

      @Inject(method = "onTrackingEnd(Lnet/minecraft/world/entity/Entity;)V", at = @At("TAIL"))
      private void neobridge$end(Entity entity, CallbackInfo ci) {
         MultipartLevel.track(entity.level(), entity, false);
         ((IEntityExtension)entity).onRemovedFromLevel();
      }
   }

   @Mixin(ClientLevel.class)
   public abstract static class ClientAdded {
      @Inject(method = "addEntity", at = @At("TAIL"))
      private void neobridge$added(Entity entity, CallbackInfo ci) {
         ((IEntityExtension)entity).onAddedToLevel();
      }
   }

   @Mixin(HumanoidMobRenderer.class)
   public abstract static class Riders {
      @WrapOperation(method = "extractHumanoidRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isPassenger()Z"))
      private static boolean neobridge$sits(LivingEntity entity, Operation<Boolean> original) {
         return original.call(entity) && (entity.getVehicle() == null || ((IEntityExtension)entity.getVehicle()).shouldRiderSit());
      }
   }
}
