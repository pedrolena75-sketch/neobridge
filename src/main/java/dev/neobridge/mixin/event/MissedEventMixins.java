package dev.neobridge.mixin.event;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import dev.neobridge.event.BridgeEventBus;
import dev.neobridge.loader.EnumExtender;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.CombatEntry;
import net.minecraft.world.damagesource.CombatTracker;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.AlterGroundDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.material.LavaFluid;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.damagesource.IDeathMessageProvider;
import net.neoforged.neoforge.common.damagesource.IScalingFunction;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.ItemStackedOnOtherEvent;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.level.AlterGroundEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.PistonEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Eventos do NeoForge (e um do Forge) que existiam mas ninguem disparava. */
public final class MissedEventMixins {
   private MissedEventMixins() {
   }

   @Mixin(PistonBaseBlock.class)
   public abstract static class Piston {
      @Inject(
         method = "triggerEvent",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/piston/PistonBaseBlock;moveBlocks(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;Z)Z", ordinal = 0),
         cancellable = true
      )
      private void neobridge$extend(BlockState state, Level level, BlockPos pos, int id, int param, CallbackInfoReturnable<Boolean> cir) {
         if (BridgeEventBus.heard(PistonEvent.Pre.class) && EventHooks.onPistonMovePre(level, pos, state.getValue(PistonBaseBlock.FACING), true)) {
            cir.setReturnValue(false);
         }
      }

      @Inject(
         method = "triggerEvent",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getBlockEntity(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/entity/BlockEntity;", ordinal = 0),
         cancellable = true
      )
      private void neobridge$retract(BlockState state, Level level, BlockPos pos, int id, int param, CallbackInfoReturnable<Boolean> cir) {
         if (BridgeEventBus.heard(PistonEvent.Pre.class) && EventHooks.onPistonMovePre(level, pos, state.getValue(PistonBaseBlock.FACING), false)) {
            cir.setReturnValue(false);
         }
      }

      @Inject(method = "triggerEvent", at = @At("TAIL"))
      private void neobridge$moved(BlockState state, Level level, BlockPos pos, int id, int param, CallbackInfoReturnable<Boolean> cir) {
         if (BridgeEventBus.heard(PistonEvent.Post.class)) {
            EventHooks.onPistonMovePost(level, pos, state.getValue(PistonBaseBlock.FACING), id == 0);
         }
      }
   }

   @Mixin(LivingEntity.class)
   public abstract static class Living {
      /** Do Forge: antes de cada tick de um ser vivo; cancelar salta-o. */
      @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
      private void neobridge$livingTick(CallbackInfo ci) {
         if (BridgeEventBus.heard(LivingEvent.LivingTickEvent.class)
            && NeoForge.EVENT_BUS.post(new LivingEvent.LivingTickEvent((LivingEntity)(Object)this)).isCanceled()) {
            ci.cancel();
         }
      }

      @WrapOperation(
         method = "completeUsingItem",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;finishUsingItem(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/item/ItemStack;")
      )
      private ItemStack neobridge$useFinish(ItemStack stack, Level level, LivingEntity self, Operation<ItemStack> original) {
         if (!BridgeEventBus.heard(LivingEntityUseItemEvent.Finish.class)) {
            return original.call(stack, level, self);
         }

         ItemStack before = stack.copy();
         int left = self.getUseItemRemainingTicks();
         return EventHooks.onItemUseFinish(self, before, left, original.call(stack, level, self));
      }
   }

   @Mixin(EnderMan.class)
   public abstract static class Enderman {
      @WrapOperation(
         method = "teleport(DDD)Z",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/EnderMan;randomTeleport(DDDZ)Z")
      )
      private boolean neobridge$teleport(EnderMan self, double x, double y, double z, boolean particles, Operation<Boolean> original) {
         if (!BridgeEventBus.heard(EntityTeleportEvent.EnderEntity.class)) {
            return original.call(self, x, y, z, particles);
         }

         EntityTeleportEvent.EnderEntity event = EventHooks.onEnderTeleport(self, x, y, z);
         return !event.isCanceled() && original.call(self, event.getTargetX(), event.getTargetY(), event.getTargetZ(), particles);
      }
   }

   @Mixin(Shulker.class)
   public abstract static class ShulkerTeleport {
      @WrapOperation(
         method = "teleportSomewhere",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/Shulker;findAttachableSurface(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/core/Direction;")
      )
      private Direction neobridge$teleport(Shulker self, BlockPos pos, Operation<Direction> original, @Local(ordinal = 1) LocalRef<BlockPos> target) {
         Direction side = original.call(self, pos);
         if (side == null || !BridgeEventBus.heard(EntityTeleportEvent.EnderEntity.class)) {
            return side;
         }

         EntityTeleportEvent.EnderEntity event = EventHooks.onEnderTeleport(self, pos.getX(), pos.getY(), pos.getZ());
         target.set(BlockPos.containing(event.getTargetX(), event.getTargetY(), event.getTargetZ()));
         return event.isCanceled() ? null : side;
      }
   }

   @Mixin(ThrownEnderpearl.class)
   public abstract static class Pearl {
      /** O jogador so chega aqui com o jogo a aceitar mensagens dele; cancelado, a perola desaparece e nada mais. */
      @ModifyExpressionValue(
         method = "onHit",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;isAcceptingMessages()Z")
      )
      private boolean neobridge$land(
         boolean accepting, HitResult hit, @Local ServerPlayer player, @Local ServerLevel level, @Local LocalRef<Vec3> target
      ) {
         if (!accepting || !BridgeEventBus.heard(EntityTeleportEvent.EnderPearl.class)) {
            return accepting;
         }

         ThrownEnderpearl self = (ThrownEnderpearl)(Object)this;
         EntityTeleportEvent.EnderPearl event = EventHooks.onEnderPearlLand(player, self.getX(), self.getY(), self.getZ(), self, 5.0F, hit);
         this.neobridge$damage = event.getAttackDamage();
         if (event.isCanceled()) {
            return false;
         }

         // o evento parte de onde a perola esta e o jogo usa de onde vinha: so conta se um mod a mandou para outro lado
         if (!event.getTarget().equals(self.position())) {
            target.set(event.getTarget());
         }

         return true;
      }

      @Unique
      private float neobridge$damage = 5.0F;

      @ModifyArg(
         method = "onHit",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;hurtServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z"),
         index = 2
      )
      private float neobridge$attackDamage(float damage) {
         return this.neobridge$damage == 5.0F ? damage : this.neobridge$damage;
      }
   }

   @Mixin(AbstractContainerMenu.class)
   public abstract static class Menu {
      @Shadow
      protected abstract SlotAccess createCarriedSlotAccess();

      @Inject(method = "tryItemClickBehaviourOverride", at = @At("HEAD"), cancellable = true)
      private void neobridge$stackedOn(Player player, ClickAction action, Slot slot, ItemStack clicked, ItemStack carried, CallbackInfoReturnable<Boolean> cir) {
         if (BridgeEventBus.heard(ItemStackedOnOtherEvent.class)
            && CommonHooks.onItemStackedOn(clicked, carried, slot, action, player, this.createCarriedSlotAccess())) {
            cir.setReturnValue(true);
         }
      }
   }

   @Mixin(AlterGroundDecorator.class)
   public abstract static class AlterGround {
      @Shadow
      @Final
      private BlockStateProvider provider;
      /** O decorador e um so para todos os fios que geram mundo. */
      @Unique
      private static final ThreadLocal<AlterGroundEvent.StateProvider> neobridge$states = new ThreadLocal<>();

      @WrapMethod(method = "place")
      private void neobridge$done(TreeDecorator.Context context, Operation<Void> original) {
         try {
            original.call(context);
         } finally {
            neobridge$states.remove();
         }
      }

      @ModifyExpressionValue(method = "place", at = @At(value = "INVOKE", target = "Ljava/util/List;isEmpty()Z", ordinal = 2))
      private boolean neobridge$event(boolean empty, TreeDecorator.Context context, @Local(ordinal = 0) List<BlockPos> positions) {
         if (!empty && BridgeEventBus.heard(AlterGroundEvent.class)) {
            neobridge$states.set(EventHooks.alterGround(context, positions, this.provider::getState));
         }

         return empty;
      }

      @WrapOperation(
         method = "placeBlockAt",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/levelgen/feature/stateproviders/BlockStateProvider;getState(Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;")
      )
      private BlockState neobridge$state(BlockStateProvider provider, RandomSource random, BlockPos pos, Operation<BlockState> original) {
         AlterGroundEvent.StateProvider states = neobridge$states.get();
         return states == null ? original.call(provider, random, pos) : states.getState(random, pos);
      }
   }

   @Mixin(LavaFluid.class)
   public abstract static class Lava {
      @WrapOperation(
         method = "randomTick",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z")
      )
      private boolean neobridge$fire(ServerLevel level, BlockPos pos, BlockState fire, Operation<Boolean> original, @Local(argsOnly = true) BlockPos lava) {
         return original.call(level, pos, BridgeEventBus.heard(BlockEvent.FluidPlaceBlockEvent.class) ? EventHooks.fireFluidPlaceBlockEvent(level, pos, lava, fire) : fire);
      }

      @WrapOperation(
         method = "spreadTo",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/LevelAccessor;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z")
      )
      private boolean neobridge$stone(LevelAccessor level, BlockPos pos, BlockState stone, int flags, Operation<Boolean> original) {
         return original.call(level, pos, BridgeEventBus.heard(BlockEvent.FluidPlaceBlockEvent.class) ? EventHooks.fireFluidPlaceBlockEvent(level, pos, pos, stone) : stone, flags);
      }
   }

   @Mixin(ServerLevel.class)
   public abstract static class Neighbors {
      @Inject(method = "updateNeighborsAt(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;)V", at = @At("HEAD"))
      private void neobridge$all(BlockPos pos, Block block, CallbackInfo ci) {
         if (BridgeEventBus.heard(BlockEvent.NeighborNotifyEvent.class)) {
            ServerLevel self = (ServerLevel)(Object)this;
            EventHooks.onNeighborNotify(self, pos, self.getBlockState(pos), EnumSet.allOf(Direction.class), false);
         }
      }

      @Inject(method = "updateNeighborsAtExceptFromFacing", at = @At("HEAD"), cancellable = true)
      private void neobridge$allButOne(BlockPos pos, Block block, Direction skip, Orientation orientation, CallbackInfo ci) {
         if (BridgeEventBus.heard(BlockEvent.NeighborNotifyEvent.class)) {
            ServerLevel self = (ServerLevel)(Object)this;
            EnumSet<Direction> sides = EnumSet.allOf(Direction.class);
            sides.remove(skip);
            if (EventHooks.onNeighborNotify(self, pos, self.getBlockState(pos), sides, false).isCanceled()) {
               ci.cancel();
            }
         }
      }
   }

   @Mixin(DiodeBlock.class)
   public abstract static class Diode {
      @Inject(method = "updateNeighborsInFront", at = @At("HEAD"), cancellable = true)
      private void neobridge$front(Level level, BlockPos pos, BlockState state, CallbackInfo ci) {
         if (BridgeEventBus.heard(BlockEvent.NeighborNotifyEvent.class)
            && EventHooks.onNeighborNotify(level, pos, level.getBlockState(pos), EnumSet.of(state.getValue(DiodeBlock.FACING).getOpposite()), false).isCanceled()) {
            ci.cancel();
         }
      }
   }

   @Mixin(ResultSlot.class)
   public abstract static class Crafting {
      /** CommonHooks.getCraftingPlayer: quem esta a fabricar, para os itens que deixam um resto. */
      @WrapOperation(
         method = "onTake",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/ResultSlot;getRemainingItems(Lnet/minecraft/world/item/crafting/CraftingInput;Lnet/minecraft/world/level/Level;)Lnet/minecraft/core/NonNullList;")
      )
      private NonNullList<ItemStack> neobridge$player(ResultSlot self, CraftingInput input, Level level, Operation<NonNullList<ItemStack>> original, @Local(argsOnly = true) Player player) {
         CommonHooks.setCraftingPlayer(player);
         try {
            return original.call(self, input, level);
         } finally {
            CommonHooks.setCraftingPlayer(null);
         }
      }
   }

   /** Os enums do dano que os mods alargam trazem uma funcao: a da dificuldade e a da mensagem de morte. */
   @Mixin(Player.class)
   public abstract static class Scaling {
      @ModifyVariable(method = "hurtServer", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/damagesource/DamageSource;scalesWithDifficulty()Z"), argsOnly = true)
      private float neobridge$scale(float amount, ServerLevel level, DamageSource source) {
         return EnumExtender.extra(source.type().scaling()) instanceof IScalingFunction scaling
            ? Math.max(0.0F, scaling.scaleDamage(source, (Player)(Object)this, amount, level.getDifficulty()))
            : amount;
      }
   }

   @Mixin(CombatTracker.class)
   public abstract static class DeathMessage {
      @Shadow
      @Final
      private List<CombatEntry> entries;
      @Shadow
      @Final
      private LivingEntity mob;

      @Shadow
      protected abstract CombatEntry getMostSignificantFall();

      @Inject(method = "getDeathMessage", at = @At("HEAD"), cancellable = true)
      private void neobridge$message(CallbackInfoReturnable<Component> cir) {
         if (!this.entries.isEmpty()) {
            CombatEntry last = this.entries.get(this.entries.size() - 1);
            if (EnumExtender.extra(last.source().type().deathMessageType()) instanceof IDeathMessageProvider provider) {
               cir.setReturnValue(provider.getDeathMessage(this.mob, last, this.getMostSignificantFall()));
            }
         }
      }
   }
}
