package dev.neobridge.mixin.event;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Cancellable;
import com.llamalad7.mixinextras.sugar.Local;
import dev.neobridge.event.BridgeEventBus;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.commands.SpreadPlayersCommand;
import net.minecraft.server.commands.TeleportCommand;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProgressListener;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.ai.village.VillageSiege;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.consume_effects.TeleportRandomlyConsumeEffect;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.storage.PrimaryLevelData;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.extensions.IBlockStateExtension;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.VanillaGameEvent;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.level.ExplosionKnockbackEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.level.NoteBlockEvent;
import net.neoforged.neoforge.event.level.block.CreateFluidSourceEvent;
import net.neoforged.neoforge.event.village.VillageSiegeEvent;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Eventos do mundo, dos blocos e dos comandos que a Fabric API nao tem, nos sitios em que o NeoForge os dispara. */
public final class LevelEventsMixins {
   private LevelEventsMixins() {
   }

   @Mixin(Block.class)
   public abstract static class Drops {
      /** Enquanto nao e null, os itens e o xp do bloco que se esta a partir ficam aqui em vez de irem para o mundo. */
      @Unique
      private static List<ItemEntity> neobridge$captured;
      @Unique
      private static int neobridge$xp;

      @Shadow
      protected abstract void popExperience(ServerLevel level, BlockPos pos, int amount);

      @WrapMethod(method = "dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V")
      private static void neobridge$drops(BlockState state, Level level, BlockPos pos, Operation<Void> original) {
         neobridge$drop(state, level, pos, null, null, ItemStack.EMPTY, () -> original.call(state, level, pos));
      }

      @WrapMethod(
         method = "dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;)V"
      )
      private static void neobridge$drops(BlockState state, LevelAccessor level, BlockPos pos, @Nullable BlockEntity blockEntity, Operation<Void> original) {
         neobridge$drop(state, level, pos, blockEntity, null, ItemStack.EMPTY, () -> original.call(state, level, pos, blockEntity));
      }

      @WrapMethod(
         method = "dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;)V"
      )
      private static void neobridge$drops(
         BlockState state, Level level, BlockPos pos, @Nullable BlockEntity blockEntity, @Nullable Entity breaker, ItemStack tool, Operation<Void> original
      ) {
         neobridge$drop(state, level, pos, blockEntity, breaker, tool, () -> original.call(state, level, pos, blockEntity, breaker, tool));
      }

      @Unique
      private static void neobridge$drop(
         BlockState state, LevelAccessor accessor, BlockPos pos, @Nullable BlockEntity blockEntity, @Nullable Entity breaker, ItemStack tool, Runnable original
      ) {
         if (!(accessor instanceof ServerLevel level) || neobridge$captured != null) {
            original.run();
            return;
         }

         int xp;
         if (BridgeEventBus.heard(BlockDropsEvent.class)) {
            List<ItemEntity> drops = new ArrayList<>();
            neobridge$captured = drops;
            neobridge$xp = 0;
            try {
               original.run();
            } finally {
               neobridge$captured = null;
            }

            BlockDropsEvent event = new BlockDropsEvent(level, pos, state, blockEntity, drops, breaker, tool);
            event.setDroppedExperience(event.getDroppedExperience() + neobridge$xp);
            if (NeoForge.EVENT_BUS.post(event).isCanceled()) {
               return;
            }

            event.getDrops().forEach(level::addFreshEntity);
            xp = event.getDroppedExperience();
         } else {
            original.run();
            xp = ((IBlockStateExtension)state).getExpDrop(level, pos, blockEntity, breaker, tool);
         }

         if (xp > 0) {
            ((Drops)(Object)state.getBlock()).popExperience(level, pos, xp);
         }
      }

      @WrapOperation(
         method = "popResource(Lnet/minecraft/world/level/Level;Ljava/util/function/Supplier;Lnet/minecraft/world/item/ItemStack;)V",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z")
      )
      private static boolean neobridge$capture(Level level, Entity item, Operation<Boolean> original) {
         return neobridge$captured != null && level instanceof ServerLevel ? neobridge$captured.add((ItemEntity)item) : original.call(level, item);
      }

      @Inject(method = "popExperience", at = @At("HEAD"), cancellable = true)
      private void neobridge$captureXp(ServerLevel level, BlockPos pos, int amount, CallbackInfo ci) {
         if (neobridge$captured != null) {
            neobridge$xp += amount;
            ci.cancel();
         }
      }
   }

   @Mixin(NoteBlock.class)
   public abstract static class Notes {
      @WrapOperation(
         method = "useWithoutItem",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;cycle(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Object;")
      )
      private Object neobridge$change(
         BlockState state, Property<Integer> note, Operation<Object> original, @Local(argsOnly = true) Level level, @Local(argsOnly = true) BlockPos pos,
         @Cancellable CallbackInfoReturnable<InteractionResult> cir
      ) {
         BlockState next = (BlockState)original.call(state, note);
         int chosen = CommonHooks.onNoteChange(level, pos, state, state.getValue(note), next.getValue(note));
         if (chosen == -1) {
            cir.setReturnValue(InteractionResult.FAIL);
            return state;
         }

         return state.setValue(note, chosen);
      }

      @WrapMethod(method = "triggerEvent")
      private boolean neobridge$play(BlockState state, Level level, BlockPos pos, int id, int param, Operation<Boolean> original) {
         NoteBlockEvent.Play event = new NoteBlockEvent.Play(level, pos, state, state.getValue(NoteBlock.NOTE), state.getValue(NoteBlock.INSTRUMENT));
         return !NeoForge.EVENT_BUS.post(event).isCanceled()
            && original.call(state.setValue(NoteBlock.NOTE, event.getVanillaNoteId()).setValue(NoteBlock.INSTRUMENT, event.getInstrument()), level, pos, id, param);
      }
   }

   @Mixin(FarmBlock.class)
   public abstract static class Trampling {
      @WrapOperation(
         method = "fallOn",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/FarmBlock;turnToDirt(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V")
      )
      private void neobridge$trample(Entity entity, BlockState state, Level level, BlockPos pos, Operation<Void> original, @Local(argsOnly = true) float distance) {
         if (!NeoForge.EVENT_BUS.post(new BlockEvent.FarmlandTrampleEvent(level, pos, Blocks.DIRT.defaultBlockState(), distance, entity)).isCanceled()) {
            original.call(entity, state, level, pos);
         }
      }
   }

   @Mixin(ServerExplosion.class)
   public abstract static class Explosions {
      @Shadow
      @Final
      private ServerLevel level;
      @Unique
      private List<BlockPos> neobridge$blocks;

      @ModifyExpressionValue(
         method = "explode", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/ServerExplosion;calculateExplodedPositions()Ljava/util/List;")
      )
      private List<BlockPos> neobridge$blocks(List<BlockPos> blocks) {
         return this.neobridge$blocks = blocks;
      }

      @ModifyExpressionValue(
         method = "hurtEntities",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;getEntities(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;")
      )
      private List<Entity> neobridge$detonate(List<Entity> entities) {
         if (BridgeEventBus.heard(ExplosionEvent.Detonate.class)) {
            EventHooks.onExplosionDetonate(this.level, (ServerExplosion)(Object)this, entities, this.neobridge$blocks);
         }

         return entities;
      }

      @ModifyVariable(
         method = "hurtEntities",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;push(Lnet/minecraft/world/phys/Vec3;)V"),
         index = 28
      )
      private Vec3 neobridge$knockback(Vec3 push, @Local Entity entity) {
         return BridgeEventBus.heard(ExplosionKnockbackEvent.class)
            ? EventHooks.getExplosionKnockback(this.level, (ServerExplosion)(Object)this, entity, push, this.neobridge$blocks)
            : push;
      }
   }

   @Mixin(ServerLevel.class)
   public abstract static class Levels {
      @Shadow
      @Final
      @Mutable
      private List<CustomSpawner> customSpawners;

      @Inject(method = "<init>", at = @At("TAIL"))
      private void neobridge$spawners(CallbackInfo ci) {
         this.customSpawners = EventHooks.getCustomSpawners((ServerLevel)(Object)this, this.customSpawners);
      }

      @Inject(method = "explode", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/ServerExplosion;explode()V"), cancellable = true)
      private void neobridge$explosionStart(CallbackInfo ci, @Local ServerExplosion explosion) {
         if (EventHooks.onExplosionStart((ServerLevel)(Object)this, explosion)) {
            ci.cancel();
         }
      }

      @Inject(method = "save", at = @At("TAIL"))
      private void neobridge$save(ProgressListener progress, boolean flush, boolean skip, CallbackInfo ci) {
         if (!skip) {
            NeoForge.EVENT_BUS.post(new LevelEvent.Save((ServerLevel)(Object)this));
         }
      }

      @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;setDayTime(J)V"))
      private void neobridge$slept(ServerLevel self, long time, Operation<Void> original) {
         original.call(self, EventHooks.onSleepFinished(self, time, self.getDayTime()));
      }

      @Inject(
         method = "gameEvent(Lnet/minecraft/core/Holder;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/level/gameevent/GameEvent$Context;)V",
         at = @At("HEAD"),
         cancellable = true
      )
      private void neobridge$gameEvent(Holder<GameEvent> event, Vec3 pos, GameEvent.Context context, CallbackInfo ci) {
         if (BridgeEventBus.heard(VanillaGameEvent.class) && !CommonHooks.onVanillaGameEvent((ServerLevel)(Object)this, event, pos, context)) {
            ci.cancel();
         }
      }
   }

   @Mixin(MinecraftServer.class)
   public abstract static class WorldSpawn {
      @Inject(
         method = "setInitialSpawn",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;getChunkSource()Lnet/minecraft/server/level/ServerChunkCache;"),
         cancellable = true
      )
      private static void neobridge$createSpawn(ServerLevel level, ServerLevelData data, boolean bonusChest, boolean debug, CallbackInfo ci) {
         if (EventHooks.onCreateWorldSpawn(level, data)) {
            ci.cancel();
         }
      }
   }

   @Mixin(PrimaryLevelData.class)
   public abstract static class DifficultyChanges {
      @Inject(method = "setDifficulty", at = @At("HEAD"))
      private void neobridge$difficulty(Difficulty difficulty, CallbackInfo ci) {
         CommonHooks.onDifficultyChange(difficulty, ((PrimaryLevelData)(Object)this).getDifficulty());
      }
   }

   @Mixin(FlowingFluid.class)
   public abstract static class FluidSources {
      @ModifyExpressionValue(
         method = "getNewLiquid",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/material/FluidState;isSource()Z", ordinal = 0)
      )
      private boolean neobridge$source(boolean source, @Local(argsOnly = true) ServerLevel level, @Local(ordinal = 1) BlockPos pos, @Local(ordinal = 1) BlockState state) {
         return source && (!BridgeEventBus.heard(CreateFluidSourceEvent.class) || EventHooks.canCreateFluidSource(level, pos, state));
      }
   }

   @Mixin(VillageSiege.class)
   public abstract static class Sieges {
      @ModifyExpressionValue(
         method = "tryToSetupSiege",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/village/VillageSiege;findRandomSpawnPos(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/Vec3;")
      )
      private Vec3 neobridge$siege(Vec3 pos, @Local(argsOnly = true) ServerLevel level, @Local Player player, @Cancellable CallbackInfoReturnable<Boolean> cir) {
         if (pos != null && NeoForge.EVENT_BUS.post(new VillageSiegeEvent((VillageSiege)(Object)this, level, player, pos)).isCanceled()) {
            cir.setReturnValue(false);
         }

         return pos;
      }
   }

   @Mixin(TeleportCommand.class)
   public abstract static class Teleports {
      @WrapOperation(
         method = "performTeleport",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;teleportTo(Lnet/minecraft/server/level/ServerLevel;DDDLjava/util/Set;FFZ)Z")
      )
      private static boolean neobridge$teleport(
         Entity entity, ServerLevel level, double x, double y, double z, Set<Relative> relatives, float yaw, float pitch, boolean resetCamera, Operation<Boolean> original
      ) {
         EntityTeleportEvent.TeleportCommand event = EventHooks.onEntityTeleportCommand(entity, x, y, z);
         return !event.isCanceled() && original.call(entity, level, event.getTargetX(), event.getTargetY(), event.getTargetZ(), relatives, yaw, pitch, resetCamera);
      }
   }

   @Mixin(SpreadPlayersCommand.class)
   public abstract static class Spreads {
      @WrapOperation(
         method = "setPlayerPositions",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;teleportTo(Lnet/minecraft/server/level/ServerLevel;DDDLjava/util/Set;FFZ)Z")
      )
      private static boolean neobridge$spread(
         Entity entity, ServerLevel level, double x, double y, double z, Set<Relative> relatives, float yaw, float pitch, boolean resetCamera, Operation<Boolean> original
      ) {
         EntityTeleportEvent.SpreadPlayersCommand event = EventHooks.onEntityTeleportSpreadPlayersCommand(entity, x, y, z);
         return !event.isCanceled() && original.call(entity, level, event.getTargetX(), event.getTargetY(), event.getTargetZ(), relatives, yaw, pitch, resetCamera);
      }
   }

   @Mixin(TeleportRandomlyConsumeEffect.class)
   public abstract static class EatenTeleports {
      @WrapOperation(method = "apply", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;randomTeleport(DDDZ)Z"))
      private boolean neobridge$teleport(
         LivingEntity entity, double x, double y, double z, boolean particles, Operation<Boolean> original, @Local(argsOnly = true) ItemStack stack,
         @Cancellable CallbackInfoReturnable<Boolean> cir
      ) {
         EntityTeleportEvent.ItemConsumption event = EventHooks.onItemConsumptionTeleport(entity, stack, x, y, z);
         if (event.isCanceled()) {
            cir.setReturnValue(false);
            return false;
         }

         return original.call(entity, event.getTargetX(), event.getTargetY(), event.getTargetZ(), particles);
      }
   }

   @Mixin(ItemStack.class)
   public abstract static class ItemOnBlock {
      @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
      private void neobridge$afterBlock(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
         UseItemOnBlockEvent event = NeoForge.EVENT_BUS.post(new UseItemOnBlockEvent(context, UseItemOnBlockEvent.UsePhase.ITEM_AFTER_BLOCK));
         if (event.isCanceled()) {
            cir.setReturnValue(event.getCancellationResult());
         }
      }
   }

   @Mixin(BlockBehaviour.BlockStateBase.class)
   public abstract static class BlockUse {
      @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
      private void neobridge$onBlock(
         ItemStack stack, Level level, Player player, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir
      ) {
         if (BridgeEventBus.heard(UseItemOnBlockEvent.class)) {
            UseOnContext context = new UseOnContext(level, player, hand, player.getItemInHand(hand).copy(), hit);
            UseItemOnBlockEvent event = NeoForge.EVENT_BUS.post(new UseItemOnBlockEvent(context, UseItemOnBlockEvent.UsePhase.BLOCK));
            if (event.isCanceled()) {
               cir.setReturnValue(event.getCancellationResult());
            }
         }
      }
   }
}
