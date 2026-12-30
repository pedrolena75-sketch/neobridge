package dev.neobridge.mixin.ext;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import dev.neobridge.ext.BehaviourOverrides;
import dev.neobridge.ext.BlockClicks;
import dev.neobridge.ext.CapabilityListeners;
import dev.neobridge.ext.MultipartLevel;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.item.v1.EnchantingContext;
import net.fabricmc.fabric.api.item.v1.FabricItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.EquipmentDispenseItemBehavior;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.RemoveBlockGoal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.SignalGetter;
import net.minecraft.world.level.block.BambooSaplingBlock;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.BigDripleafBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BubbleColumnBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.ChorusFlowerBlock;
import net.minecraft.world.level.block.ChorusPlantBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.EnchantingTableBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.PowderSnowBlock;
import net.minecraft.world.level.block.PumpkinBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.TripWireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ConduitBlockEntity;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.piston.PistonStructureResolver;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.lighting.BlockLightEngine;
import net.minecraft.world.level.lighting.LightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.level.portal.PortalShape;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.capabilities.CapabilityListenerHolder;
import net.neoforged.neoforge.capabilities.ICapabilityInvalidationListener;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.enums.BubbleColumnDirection;
import net.neoforged.neoforge.common.extensions.IBlockEntityExtension;
import net.neoforged.neoforge.common.extensions.IBlockExtension;
import net.neoforged.neoforge.common.extensions.IBlockStateExtension;
import net.neoforged.neoforge.common.extensions.IEntityExtension;
import net.neoforged.neoforge.common.extensions.IFluidStateExtension;
import net.neoforged.neoforge.common.extensions.IItemExtension;
import net.neoforged.neoforge.common.extensions.ILevelExtension;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Comportamentos que os mods definem nas interfaces de extensao e que so o jogo do NeoForge pergunta. */
public final class BehaviourMixins {
   private BehaviourMixins() {
   }

   @Mixin(ServerPlayerGameMode.class)
   public abstract static class ServerClicks {
      @Shadow
      protected ServerLevel level;
      @Shadow
      @Final
      protected ServerPlayer player;

      @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
      private void neobridge$rightClick(
         ServerPlayer player, Level level, ItemStack stack, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir,
         @Share("clique") LocalRef<PlayerInteractEvent.RightClickBlock> click
      ) {
         PlayerInteractEvent.RightClickBlock event = CommonHooks.onRightClickBlock(player, hand, hit.getBlockPos(), hit);
         click.set(event);
         if (event.isCanceled()) {
            cir.setReturnValue(event.getCancellationResult());
         }
      }

      @Inject(method = "useItemOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;getMainHandItem()Lnet/minecraft/world/item/ItemStack;", ordinal = 0), cancellable = true)
      private void neobridge$itemFirst(
         ServerPlayer player, Level level, ItemStack stack, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir,
         @Share("clique") LocalRef<PlayerInteractEvent.RightClickBlock> click
      ) {
         InteractionResult result = BlockClicks.itemFirst(click.get(), stack, new UseOnContext(player.level(), player, hand, stack, hit));
         if (result != InteractionResult.PASS) {
            cir.setReturnValue(result);
         }
      }

      @ModifyVariable(method = "useItemOn", at = @At("STORE"), index = 9)
      private boolean neobridge$skipBlock(
         boolean skip, @Local(argsOnly = true) ServerPlayer player, @Local(argsOnly = true) BlockHitResult hit,
         @Share("clique") LocalRef<PlayerInteractEvent.RightClickBlock> click
      ) {
         return BlockClicks.skipBlock(skip, click.get(), player, hit.getBlockPos());
      }

      @ModifyExpressionValue(method = "useItemOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isEmpty()Z", ordinal = 2))
      private boolean neobridge$skipItem(boolean empty, @Share("clique") LocalRef<PlayerInteractEvent.RightClickBlock> click) {
         return empty || click.get().getUseItem().isFalse();
      }

      /** Quem redefine onDestroyedByPlayer chama ele proprio o playerWillDestroy (ou o super, que o faz). */
      @WrapOperation(
         method = "destroyBlock",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;playerWillDestroy(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/entity/player/Player;)Lnet/minecraft/world/level/block/state/BlockState;")
      )
      private BlockState neobridge$willDestroy(Block block, Level level, BlockPos pos, BlockState state, Player player, Operation<BlockState> original) {
         return BehaviourOverrides.DESTROYED_BY_PLAYER.in(block) ? state : original.call(block, level, pos, state, player);
      }

      @WrapOperation(method = "destroyBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;removeBlock(Lnet/minecraft/core/BlockPos;Z)Z"))
      private boolean neobridge$destroy(ServerLevel level, BlockPos pos, boolean moving, Operation<Boolean> original) {
         BlockState state = level.getBlockState(pos);
         if (!BehaviourOverrides.DESTROYED_BY_PLAYER.in(state.getBlock())) {
            return original.call(level, pos, moving);
         }

         IBlockStateExtension extension = (IBlockStateExtension)state;
         boolean harvest = !this.player.isCreative() && extension.canHarvestBlock(level, pos, this.player);
         return extension.onDestroyedByPlayer(level, pos, this.player, harvest, level.getFluidState(pos));
      }
   }

   @Mixin(ServerGamePacketListenerImpl.class)
   public abstract static class Picking {
      @Shadow
      public ServerPlayer player;

      @WrapOperation(
         method = "handlePickItemFromBlock",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getCloneItemStack(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;Z)Lnet/minecraft/world/item/ItemStack;")
      )
      private ItemStack neobridge$clone(BlockState state, LevelReader level, BlockPos pos, boolean includeData, Operation<ItemStack> original) {
         Block block = state.getBlock();
         return BehaviourOverrides.CLONE.in(block) || BehaviourOverrides.FORGE_CLONE.in(block)
            ? ((IBlockExtension)block).getCloneItemStack(level, pos, state, includeData, this.player)
            : original.call(state, level, pos, includeData);
      }
   }

   @Mixin(LevelChunk.class)
   public abstract static class ChunkTags {
      @WrapOperation(
         method = "method_31716",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/BlockEntity;loadWithComponents(Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/core/HolderLookup$Provider;)V")
      )
      private void neobridge$updateTag(BlockEntity blockEntity, CompoundTag tag, HolderLookup.Provider lookup, Operation<Void> original) {
         ((IBlockEntityExtension)blockEntity).handleUpdateTag(tag, lookup);
      }
   }

   @Mixin(BlockBehaviour.class)
   public abstract static class Exploded {
      @WrapOperation(
         method = "onExplosionHit",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;dropFromExplosion(Lnet/minecraft/world/level/Explosion;)Z")
      )
      private boolean neobridge$drops(
         Block block, Explosion explosion, Operation<Boolean> original, @Local(argsOnly = true) BlockState state, @Local(argsOnly = true) ServerLevel level, @Local(argsOnly = true) BlockPos pos
      ) {
         return ((IBlockStateExtension)state).canDropFromExplosion(level, pos, explosion);
      }

      /** O setBlock e o wasExploded do jogo estao os dois no onBlockExploded de base. */
      @WrapOperation(
         method = "onExplosionHit",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z")
      )
      private boolean neobridge$exploded(
         ServerLevel level, BlockPos pos, BlockState air, int flags, Operation<Boolean> original, @Local(argsOnly = true, ordinal = 0) BlockState state, @Local(argsOnly = true) Explosion explosion
      ) {
         if (!BehaviourOverrides.EXPLODED.in(state.getBlock()) && !BehaviourOverrides.FORGE_EXPLODED.in(state.getBlock())) {
            return original.call(level, pos, air, flags);
         }

         ((IBlockStateExtension)state).onBlockExploded(level, pos, explosion);
         return true;
      }

      @WrapOperation(
         method = "onExplosionHit",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;wasExploded(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/Explosion;)V")
      )
      private void neobridge$wasExploded(Block block, ServerLevel level, BlockPos pos, Explosion explosion, Operation<Void> original) {
         if (!BehaviourOverrides.EXPLODED.in(block) && !BehaviourOverrides.FORGE_EXPLODED.in(block)) {
            original.call(block, level, pos, explosion);
         }
      }
   }

   @Mixin(BlockBehaviour.BlockStateBase.class)
   public abstract static class States {
      @ModifyReturnValue(method = "getPistonPushReaction", at = @At("RETURN"))
      private PushReaction neobridge$push(PushReaction reaction) {
         BlockState state = (BlockState)(Object)this;
         PushReaction own = ((IBlockExtension)state.getBlock()).getPistonPushReaction(state);
         return own != null ? own : reaction;
      }
   }

   @Mixin(Level.class)
   public abstract static class Levels implements MultipartLevel, dev.neobridge.ext.FreshBlockEntities {
      /** So um sitio onde os mods se prendem: quem guarda os blocos ate ao onLoad e o BlockEntityLoads. */
      @Override
      public void addFreshBlockEntities(java.util.Collection<net.minecraft.world.level.block.entity.BlockEntity> blockEntities) {
      }

      @Unique
      private final Map<Integer, PartEntity<?>> neobridge$parts = new ConcurrentHashMap<>();

      @Override
      public void neobridge$parts(PartEntity<?>[] parts, boolean add) {
         for (PartEntity<?> part : parts) {
            if (add) {
               this.neobridge$parts.put(part.getId(), part);
            } else {
               this.neobridge$parts.remove(part.getId());
            }
         }
      }

      @Override
      public PartEntity<?> neobridge$part(int id) {
         return this.neobridge$parts.get(id);
      }

      @Inject(
         method = "getEntities(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;",
         at = @At("RETURN")
      )
      private void neobridge$partsIn(Entity except, AABB area, Predicate<? super Entity> filter, CallbackInfoReturnable<List<Entity>> cir) {
         for (PartEntity<?> part : this.neobridge$parts.values()) {
            if (part != except && part.getParent() != except && part.getBoundingBox().intersects(area) && filter.test(part)) {
               cir.getReturnValue().add(part);
            }
         }
      }

      @Inject(
         method = "getEntities(Lnet/minecraft/world/level/entity/EntityTypeTest;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;Ljava/util/List;I)V",
         at = @At("TAIL")
      )
      private <T extends Entity> void neobridge$typedPartsIn(EntityTypeTest<Entity, T> type, AABB area, Predicate<? super T> filter, List<? super T> found, int limit, CallbackInfo ci) {
         for (PartEntity<?> part : this.neobridge$parts.values()) {
            T entity = found.size() < limit ? type.tryCast(part) : null;
            if (entity != null && part.getBoundingBox().intersects(area) && filter.test(entity)) {
               found.add(entity);
            }
         }
      }

      @ModifyExpressionValue(
         method = "updateNeighbourForOutputSignal",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;", ordinal = 0)
      )
      private BlockState neobridge$neighborChange(BlockState state, @Local(argsOnly = true) BlockPos changed, @Local(ordinal = 1) BlockPos pos) {
         ((IBlockStateExtension)state).onNeighborChange((Level)(Object)this, pos, changed);
         return state;
      }

      @WrapOperation(method = "updateNeighbourForOutputSignal", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z", ordinal = 1))
      private boolean neobridge$weakChanges(BlockState state, Block comparator, Operation<Boolean> original, @Local(ordinal = 1) BlockPos pos) {
         return original.call(state, comparator) || ((IBlockStateExtension)state).getWeakChanges((Level)(Object)this, pos);
      }
   }

   @Mixin(ServerLevel.class)
   public abstract static class ServerLevels implements CapabilityListeners, ILevelExtension {
      @Unique
      private final CapabilityListenerHolder neobridge$listeners = new CapabilityListenerHolder();

      @Override
      public void registerCapabilityListener(BlockPos pos, ICapabilityInvalidationListener listener) {
         this.neobridge$listeners.addListener(pos, listener);
      }

      @Override
      public void cleanCapabilityListenerReferences() {
         this.neobridge$listeners.clean();
      }

      @Override
      public void invalidateCapabilities(BlockPos pos) {
         this.neobridge$listeners.invalidatePos(pos);
      }

      @Override
      public void invalidateCapabilities(ChunkPos pos) {
         this.neobridge$listeners.invalidateChunk(pos);
      }

      @ModifyReturnValue(method = "getEntityOrPart", at = @At("RETURN"))
      private Entity neobridge$part(Entity entity, @Local(argsOnly = true) int id) {
         return entity != null ? entity : ((MultipartLevel)this).neobridge$part(id);
      }
   }

   @Mixin(targets = "net.minecraft.server.level.ServerLevel$EntityCallbacks")
   public abstract static class ServerTracking {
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

   @Mixin(PersistentEntitySectionManager.class)
   public abstract static class Added {
      @Inject(method = "addEntity", at = @At("RETURN"))
      private void neobridge$added(EntityAccess access, boolean existing, CallbackInfoReturnable<Boolean> cir) {
         if (cir.getReturnValue() && access instanceof Entity entity) {
            ((IEntityExtension)entity).onAddedToLevel();
         }
      }
   }

   @Mixin(BlockEntity.class)
   public abstract static class Invalidations {
      @Inject(method = {"setRemoved", "clearRemoved"}, at = @At("TAIL"))
      private void neobridge$invalidate(CallbackInfo ci) {
         ((IBlockEntityExtension)this).invalidateCapabilities();
      }
   }

   @Mixin(targets = "net.minecraft.world.inventory.ArmorSlot")
   public abstract static class ArmorSlots {
      @Shadow
      @Final
      private LivingEntity owner;
      @Shadow
      @Final
      private EquipmentSlot slot;

      @ModifyReturnValue(method = "mayPlace", at = @At("RETURN"))
      private boolean neobridge$canEquip(boolean fits, @Local(argsOnly = true) ItemStack stack) {
         return BehaviourOverrides.CAN_EQUIP.in(stack.getItem()) ? ((IItemExtension)stack.getItem()).canEquip(stack, this.slot, this.owner) : fits;
      }
   }

   @Mixin(EquipmentDispenseItemBehavior.class)
   public abstract static class ArmorDispensers {
      @Inject(
         method = "dispenseEquipment",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;split(I)Lnet/minecraft/world/item/ItemStack;"),
         cancellable = true
      )
      private static void neobridge$canEquip(
         BlockSource source, ItemStack stack, CallbackInfoReturnable<Boolean> cir, @Local LivingEntity entity, @Local EquipmentSlot slot
      ) {
         if (!((IItemExtension)stack.getItem()).canEquip(stack, slot, entity)) {
            cir.setReturnValue(false);
         }
      }
   }

   @Mixin(ItemEntity.class)
   public abstract static class DroppedItems {
      @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
      private void neobridge$tick(CallbackInfo ci) {
         ItemEntity self = (ItemEntity)(Object)this;
         if (((IItemExtension)self.getItem().getItem()).onEntityItemUpdate(self.getItem(), self)) {
            ci.cancel();
         }
      }

      @WrapOperation(
         method = "hurtServer", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;onDestroyed(Lnet/minecraft/world/entity/item/ItemEntity;)V")
      )
      private void neobridge$destroyed(ItemStack stack, ItemEntity entity, Operation<Void> original, @Local(argsOnly = true) DamageSource source) {
         ((IItemExtension)stack.getItem()).onDestroyed(entity, source);
      }
   }

   @Mixin(ServerPlayer.class)
   public abstract static class Dropping {
      @Inject(method = "drop(Z)Z", at = @At("HEAD"), cancellable = true)
      private void neobridge$dropped(boolean all, CallbackInfoReturnable<Boolean> cir) {
         ServerPlayer self = (ServerPlayer)(Object)this;
         ItemStack selected = self.getInventory().getSelected();
         if (!selected.isEmpty() && !((IItemExtension)selected.getItem()).onDroppedByPlayer(selected, self)) {
            cir.setReturnValue(false);
         }
      }
   }

   @Mixin(LivingEntity.class)
   public abstract static class Livings {
      @Inject(method = "getEquipmentSlotForItem", at = @At("HEAD"), cancellable = true)
      private void neobridge$slot(ItemStack stack, CallbackInfoReturnable<EquipmentSlot> cir) {
         EquipmentSlot own = ((IItemExtension)stack.getItem()).getEquipmentSlot(stack);
         if (own != null) {
            cir.setReturnValue(own);
         }
      }

      @WrapOperation(method = "handleOnClimbable", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"))
      private boolean neobridge$scaffolding(BlockState state, Block scaffolding, Operation<Boolean> original) {
         return original.call(state, scaffolding) || ((IBlockStateExtension)state).isScaffolding((LivingEntity)(Object)this);
      }

      @WrapOperation(
         method = "checkFallDamage",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;sendParticles(Lnet/minecraft/core/particles/ParticleOptions;DDDIDDDD)I")
      )
      private int neobridge$landing(
         ServerLevel level, ParticleOptions particle, double x, double y, double z, int count, double dx, double dy, double dz, double speed, Operation<Integer> original,
         @Local(argsOnly = true) BlockState state, @Local(argsOnly = true) BlockPos pos
      ) {
         return ((IBlockStateExtension)state).addLandingEffects(level, pos, state, (LivingEntity)(Object)this, count)
            ? 0
            : original.call(level, particle, x, y, z, count, dx, dy, dz, speed);
      }

      @WrapOperation(
         method = "getItemBlockingWith",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/Item;getUseAnimation(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/ItemUseAnimation;")
      )
      private ItemUseAnimation neobridge$blocks(Item item, ItemStack stack, Operation<ItemUseAnimation> original) {
         return ((IItemExtension)item).canPerformAction(stack, ItemAbilities.SHIELD_BLOCK) ? ItemUseAnimation.BLOCK : original.call(item, stack);
      }

      @ModifyExpressionValue(
         method = "playBlockFallSound", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getSoundType()Lnet/minecraft/world/level/block/SoundType;")
      )
      private SoundType neobridge$fallSound(SoundType sound, @Local BlockState state) {
         LivingEntity self = (LivingEntity)(Object)this;
         return BehaviourOverrides.SOUND.in(state.getBlock()) ? ((IBlockStateExtension)state).getSoundType(self.level(), self.blockPosition().below(), self) : sound;
      }
   }

   @Mixin(Entity.class)
   public abstract static class Entities {
      @WrapOperation(
         method = "spawnSprintParticle",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getRenderShape()Lnet/minecraft/world/level/block/RenderShape;")
      )
      private RenderShape neobridge$running(BlockState state, Operation<RenderShape> original, @Local BlockPos pos) {
         Entity self = (Entity)(Object)this;
         return ((IBlockStateExtension)state).addRunningEffects(self.level(), pos, self) ? RenderShape.INVISIBLE : original.call(state);
      }

      @WrapOperation(
         method = {"playStepSound", "playMuffledStepSound", "playCombinationStepSounds"},
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getSoundType()Lnet/minecraft/world/level/block/SoundType;")
      )
      private SoundType neobridge$stepSound(BlockState state, Operation<SoundType> original) {
         Entity self = (Entity)(Object)this;
         return BehaviourOverrides.SOUND.in(state.getBlock()) ? ((IBlockStateExtension)state).getSoundType(self.level(), self.getOnPos(), self) : original.call(state);
      }
   }

   @Mixin(BlockItem.class)
   public abstract static class Placing {
      @WrapOperation(
         method = "place", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getSoundType()Lnet/minecraft/world/level/block/SoundType;")
      )
      private SoundType neobridge$placeSound(BlockState state, Operation<SoundType> original, @Local(argsOnly = true) BlockPlaceContext context) {
         return BehaviourOverrides.SOUND.in(state.getBlock())
            ? ((IBlockStateExtension)state).getSoundType(context.getLevel(), context.getClickedPos(), context.getPlayer())
            : original.call(state);
      }
   }

   @Mixin(ItemStack.class)
   public abstract static class Durability {
      @ModifyReturnValue(method = "getMaxDamage", at = @At("RETURN"))
      private int neobridge$maxDamage(int max) {
         ItemStack self = (ItemStack)(Object)this;
         return BehaviourOverrides.MAX_DAMAGE.in(self.getItem()) ? ((IItemExtension)self.getItem()).getMaxDamage(self) : max;
      }

      @ModifyReturnValue(method = "getDamageValue", at = @At("RETURN"))
      private int neobridge$damage(int damage) {
         ItemStack self = (ItemStack)(Object)this;
         return BehaviourOverrides.DAMAGE.in(self.getItem()) ? ((IItemExtension)self.getItem()).getDamage(self) : damage;
      }

      @Inject(method = "setDamageValue", at = @At("HEAD"), cancellable = true)
      private void neobridge$setDamage(int damage, CallbackInfo ci) {
         ItemStack self = (ItemStack)(Object)this;
         if (BehaviourOverrides.SET_DAMAGE.in(self.getItem())) {
            ((IItemExtension)self.getItem()).setDamage(self, damage);
            ci.cancel();
         }
      }

      @ModifyReturnValue(method = "isDamaged", at = @At("RETURN"))
      private boolean neobridge$damaged(boolean damaged) {
         ItemStack self = (ItemStack)(Object)this;
         return BehaviourOverrides.DAMAGED.in(self.getItem()) ? self.isDamageableItem() && ((IItemExtension)self.getItem()).isDamaged(self) : damaged;
      }

      @ModifyVariable(
         method = "hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/server/level/ServerPlayer;Ljava/util/function/Consumer;)V",
         at = @At("HEAD"),
         argsOnly = true
      )
      private int neobridge$damageItem(int amount, @Local(argsOnly = true) ServerPlayer player, @Local(argsOnly = true) Consumer<Item> onBroken) {
         ItemStack self = (ItemStack)(Object)this;
         return ((IItemExtension)self.getItem()).damageItem(self, amount, player, onBroken);
      }
   }

   /** A Fabric API ja chama estes metodos do item nos sitios certos do jogo; aqui so se respondem com os do NeoForge. */
   @Mixin(Item.class)
   public abstract static class Items implements FabricItem {
      @Unique
      private static int neobridge$lastSlot = -1;

      @Override
      public ItemStack getRecipeRemainder(ItemStack stack) {
         return ((IItemExtension)this).getCraftingRemainder(stack);
      }

      @Override
      public boolean canBeEnchantedWith(ItemStack stack, Holder<Enchantment> enchantment, EnchantingContext context) {
         IItemExtension self = (IItemExtension)this;
         return context == EnchantingContext.PRIMARY ? self.isPrimaryItemFor(stack, enchantment) : self.supportsEnchantment(stack, enchantment);
      }

      @Override
      public boolean allowComponentsUpdateAnimation(Player player, InteractionHand hand, ItemStack oldStack, ItemStack newStack) {
         boolean slotChanged = false;
         if (hand == InteractionHand.MAIN_HAND) {
            int slot = player.getInventory().selected;
            slotChanged = slot != neobridge$lastSlot;
            neobridge$lastSlot = slot;
         }

         return ((IItemExtension)this).shouldCauseReequipAnimation(oldStack, newStack, slotChanged);
      }

      @Override
      public boolean allowContinuingBlockBreaking(Player player, ItemStack oldStack, ItemStack newStack) {
         return !((IItemExtension)this).shouldCauseBlockBreakReset(oldStack, newStack);
      }
   }

   @Mixin(AnvilMenu.class)
   public abstract static class BookAnvils {
      @Shadow
      @Final
      private DataSlot cost;

      @Inject(method = "createResult", at = @At("HEAD"), cancellable = true)
      private void neobridge$bookEnchantable(CallbackInfo ci) {
         AnvilMenu self = (AnvilMenu)(Object)this;
         ItemStack stack = self.getSlot(0).getItem();
         ItemStack book = self.getSlot(1).getItem();
         if (!stack.isEmpty() && book.has(DataComponents.STORED_ENCHANTMENTS) && !((IItemExtension)stack.getItem()).isBookEnchantable(stack, book)) {
            self.getSlot(2).set(ItemStack.EMPTY);
            this.cost.set(0);
            ci.cancel();
         }
      }
   }

   @Mixin(EnchantmentMenu.class)
   public abstract static class EnchantPower {
      /** O jogo soma 1 por estante; aqui acerta-se a conta para o que cada bloco vale. */
      @WrapOperation(
         method = "method_17411",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/EnchantingTableBlock;isValidBookShelf(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;)Z")
      )
      private boolean neobridge$power(
         Level level, BlockPos table, BlockPos offset, Operation<Boolean> original, @Local(index = 5) LocalIntRef shelves, @Share("poder") LocalFloatRef power
      ) {
         if (!original.call(level, table, offset)) {
            return false;
         }

         BlockPos shelf = table.offset(offset);
         power.set(power.get() + ((IBlockStateExtension)level.getBlockState(shelf)).getEnchantPowerBonus(level, shelf));
         shelves.set((int)power.get() - 1);
         return true;
      }
   }

   @Mixin(EnchantingTableBlock.class)
   public abstract static class BookShelves {
      @WrapOperation(method = "isValidBookShelf", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/tags/TagKey;)Z", ordinal = 0))
      private static boolean neobridge$powers(
         BlockState state, TagKey<Block> tag, Operation<Boolean> original, @Local(argsOnly = true) Level level, @Local(argsOnly = true, ordinal = 0) BlockPos table, @Local(argsOnly = true, ordinal = 1) BlockPos offset
      ) {
         return original.call(state, tag) || ((IBlockStateExtension)state).getEnchantPowerBonus(level, table.offset(offset)) != 0.0F;
      }
   }

   @Mixin(BaseFireBlock.class)
   public abstract static class PortalFires {
      @WrapOperation(method = "isPortal", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"))
      private static boolean neobridge$frame(
         BlockState state, Block obsidian, Operation<Boolean> original, @Local(argsOnly = true) Level level, @Local BlockPos.MutableBlockPos pos
      ) {
         return original.call(state, obsidian) || ((IBlockStateExtension)state).isPortalFrame(level, pos);
      }
   }

   @Mixin(PortalShape.class)
   public abstract static class PortalFrames {
      @ModifyReturnValue(method = "method_30487", at = @At("RETURN"))
      private static boolean neobridge$frame(boolean frame, @Local(argsOnly = true) BlockState state, @Local(argsOnly = true) BlockGetter level, @Local(argsOnly = true) BlockPos pos) {
         return frame || ((IBlockStateExtension)state).isPortalFrame(level, pos);
      }
   }

   @Mixin({BushBlock.class, SugarCaneBlock.class, BambooStalkBlock.class, BambooSaplingBlock.class, ChorusPlantBlock.class, ChorusFlowerBlock.class, BigDripleafBlock.class})
   public abstract static class Plants {
      @Inject(method = "canSurvive", at = @At("HEAD"), cancellable = true)
      private void neobridge$soil(BlockState state, LevelReader level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
         BlockPos below = pos.below();
         TriState soil = ((IBlockStateExtension)level.getBlockState(below)).canSustainPlant(level, below, Direction.UP, state);
         if (!soil.isDefault()) {
            cir.setReturnValue(soil.isTrue());
         }
      }
   }

   @Mixin(CactusBlock.class)
   public abstract static class Cacti {
      @WrapOperation(method = "canSurvive", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/tags/TagKey;)Z"))
      private boolean neobridge$soil(
         BlockState below, TagKey<Block> tag, Operation<Boolean> original, @Local(argsOnly = true) BlockState state, @Local(argsOnly = true) LevelReader level, @Local(argsOnly = true) BlockPos pos
      ) {
         TriState soil = ((IBlockStateExtension)below).canSustainPlant(level, pos.below(), Direction.UP, state);
         return soil.isDefault() ? original.call(below, tag) : soil.isTrue();
      }
   }

   @Mixin(TrunkPlacer.class)
   public abstract static class Trunks {
      @Inject(method = "setDirtAt", at = @At("HEAD"), cancellable = true)
      private static void neobridge$treeGrow(
         LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> placer, RandomSource random, BlockPos pos, TreeConfiguration config, CallbackInfo ci
      ) {
         if (level instanceof LevelReader reader && ((IBlockStateExtension)reader.getBlockState(pos)).onTreeGrow(reader, placer, random, pos, config)) {
            ci.cancel();
         }
      }
   }

   @Mixin(EnderDragon.class)
   public abstract static class DragonWalls {
      @WrapOperation(method = "checkWalls", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/tags/TagKey;)Z", ordinal = 1))
      private boolean neobridge$immune(
         BlockState state, TagKey<Block> tag, Operation<Boolean> original, @Local(argsOnly = true) ServerLevel level, @Local BlockPos pos
      ) {
         return original.call(state, tag) || !((IBlockStateExtension)state).canEntityDestroy(level, pos, (Entity)(Object)this);
      }
   }

   @Mixin(WitherBoss.class)
   public abstract static class WitherBreaks {
      @WrapOperation(
         method = "customServerAiStep",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/boss/wither/WitherBoss;canDestroy(Lnet/minecraft/world/level/block/state/BlockState;)Z")
      )
      private boolean neobridge$canDestroy(BlockState state, Operation<Boolean> original, @Local(argsOnly = true) ServerLevel level, @Local BlockPos pos) {
         return original.call(state)
            && ((IBlockStateExtension)state).canEntityDestroy(level, pos, (Entity)(Object)this)
            && EventHooks.onEntityDestroyBlock((LivingEntity)(Object)this, pos, state);
      }
   }

   @Mixin(WitherSkull.class)
   public abstract static class WitherSkulls {
      @WrapOperation(
         method = "getBlockExplosionResistance",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/boss/wither/WitherBoss;canDestroy(Lnet/minecraft/world/level/block/state/BlockState;)Z")
      )
      private boolean neobridge$canDestroy(BlockState state, Operation<Boolean> original, @Local(argsOnly = true) BlockGetter level, @Local(argsOnly = true) BlockPos pos) {
         return original.call(state) && ((IBlockStateExtension)state).canEntityDestroy(level, pos, (Entity)(Object)this);
      }
   }

   @Mixin(RemoveBlockGoal.class)
   public abstract static class RemovedBlocks {
      @Shadow
      @Final
      private Mob removerMob;

      @WrapOperation(method = "isValidTarget", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"))
      private boolean neobridge$canDestroy(
         BlockState state, Block target, Operation<Boolean> original, @Local(argsOnly = true) LevelReader level, @Local(argsOnly = true) BlockPos pos
      ) {
         return original.call(state, target) && ((IBlockStateExtension)state).canEntityDestroy(level, pos, this.removerMob);
      }
   }

   @Mixin(PistonStructureResolver.class)
   public abstract static class Pistons {
      @ModifyReturnValue(method = "isSticky", at = @At("RETURN"))
      private static boolean neobridge$sticky(boolean sticky, @Local(argsOnly = true) BlockState state) {
         return sticky || ((IBlockStateExtension)state).isStickyBlock();
      }

      @ModifyReturnValue(method = "canStickToEachOther", at = @At("RETURN"))
      private static boolean neobridge$sticks(boolean sticks, @Local(argsOnly = true, ordinal = 0) BlockState first, @Local(argsOnly = true, ordinal = 1) BlockState second) {
         return sticks && ((IBlockStateExtension)first).canStickTo(second) && ((IBlockStateExtension)second).canStickTo(first);
      }
   }

   @Mixin(ConduitBlockEntity.class)
   public abstract static class Conduits {
      /** O jogo compara com 4 blocos e junta a posicao uma vez por cada igual; assim entra uma vez ou nenhuma. */
      @WrapOperation(
         method = "updateShape",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;")
      )
      private static BlockState neobridge$frame(Level level, BlockPos pos, Operation<BlockState> original, @Local(argsOnly = true) BlockPos conduit) {
         BlockState state = original.call(level, pos);
         return ((IBlockStateExtension)state).isConduitFrame(level, pos, conduit) ? Blocks.PRISMARINE.defaultBlockState() : state;
      }
   }

   @Mixin(BubbleColumnBlock.class)
   public abstract static class Bubbles {
      @Inject(method = "getColumnState", at = @At("HEAD"), cancellable = true)
      private static void neobridge$column(BlockState below, CallbackInfoReturnable<BlockState> cir) {
         BubbleColumnDirection direction = ((IBlockStateExtension)below).getBubbleColumnDirection();
         if (direction != BubbleColumnDirection.NONE) {
            cir.setReturnValue(
               Blocks.BUBBLE_COLUMN.defaultBlockState().setValue(BlockStateProperties.DRAG, direction == BubbleColumnDirection.DOWNWARD)
            );
         }
      }

      @ModifyReturnValue(method = "canSurvive", at = @At("RETURN"))
      private boolean neobridge$source(boolean survives, @Local(argsOnly = true) LevelReader level, @Local(argsOnly = true) BlockPos pos) {
         return survives || ((IBlockStateExtension)level.getBlockState(pos.below())).getBubbleColumnDirection() != BubbleColumnDirection.NONE;
      }
   }

   @Mixin(PowderSnowBlock.class)
   public abstract static class PowderSnow {
      @ModifyReturnValue(method = "canEntityWalkOnPowderSnow", at = @At("RETURN"))
      private static boolean neobridge$walk(boolean walks, @Local(argsOnly = true) Entity entity) {
         if (walks || !(entity instanceof LivingEntity living)) {
            return walks;
         }

         ItemStack boots = living.getItemBySlot(EquipmentSlot.FEET);
         return ((IItemExtension)boots.getItem()).canWalkOnPowderedSnow(boots, living);
      }
   }

   @Mixin(ExperienceOrb.class)
   public abstract static class Mending {
      @ModifyArg(
         method = "repairPlayerItems",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;modifyDurabilityToRepairFromXp(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/ItemStack;I)I"),
         index = 2
      )
      private int neobridge$ratio(int xp, @Local ItemStack stack) {
         return (int)(xp * ((IItemExtension)stack.getItem()).getXpRepairRatio(stack));
      }
   }

   @Mixin(PiglinAi.class)
   public abstract static class Piglins {
      @WrapOperation(method = "isWearingSafeArmor", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/tags/TagKey;)Z"))
      private static boolean neobridge$neutral(ItemStack stack, TagKey<Item> tag, Operation<Boolean> original, @Local(argsOnly = true) LivingEntity wearer) {
         return original.call(stack, tag) || ((IItemExtension)stack.getItem()).makesPiglinsNeutral(stack, wearer);
      }

      @ModifyReturnValue(method = "isBarterCurrency", at = @At("RETURN"))
      private static boolean neobridge$currency(boolean gold, @Local(argsOnly = true) ItemStack stack) {
         return gold || ((IItemExtension)stack.getItem()).isPiglinCurrency(stack);
      }
   }

   @Mixin(FishingHook.class)
   public abstract static class FishingRods {
      @WrapOperation(method = "shouldStopFishing", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"))
      private boolean neobridge$casts(ItemStack stack, Item rod, Operation<Boolean> original) {
         return original.call(stack, rod) || ((IItemExtension)stack.getItem()).canPerformAction(stack, ItemAbilities.FISHING_ROD_CAST);
      }
   }

   @Mixin(BeehiveBlock.class)
   public abstract static class Hives {
      @WrapOperation(method = "useItemOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z", ordinal = 0))
      private boolean neobridge$shears(ItemStack stack, Item shears, Operation<Boolean> original) {
         return original.call(stack, shears) || ((IItemExtension)stack.getItem()).canPerformAction(stack, ItemAbilities.SHEARS_HARVEST);
      }
   }

   @Mixin(PumpkinBlock.class)
   public abstract static class Pumpkins {
      @WrapOperation(method = "useItemOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z", ordinal = 0))
      private boolean neobridge$shears(ItemStack stack, Item shears, Operation<Boolean> original) {
         return original.call(stack, shears) || ((IItemExtension)stack.getItem()).canPerformAction(stack, ItemAbilities.SHEARS_CARVE);
      }
   }

   @Mixin(TripWireBlock.class)
   public abstract static class TripWires {
      @WrapOperation(method = "playerWillDestroy", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"))
      private boolean neobridge$shears(ItemStack stack, Item shears, Operation<Boolean> original) {
         return original.call(stack, shears) || ((IItemExtension)stack.getItem()).canPerformAction(stack, ItemAbilities.SHEARS_DISARM);
      }
   }

   @Mixin(ProjectileUtil.class)
   public abstract static class Projectiles {
      /** Sem raiz comum com quem dispara, a entidade montada volta a poder ser atingida. */
      @WrapOperation(
         method = "getEntityHitResult(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;D)Lnet/minecraft/world/phys/EntityHitResult;",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getRootVehicle()Lnet/minecraft/world/entity/Entity;", ordinal = 0)
      )
      private static Entity neobridge$ridden(Entity hit, Operation<Entity> original) {
         return ((IEntityExtension)hit).canRiderInteract() ? null : original.call(hit);
      }
   }

   @Mixin(WalkNodeEvaluator.class)
   public abstract static class Paths {
      @Inject(
         method = "getPathTypeFromState",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;isAir()Z"),
         cancellable = true
      )
      private static void neobridge$pathType(BlockGetter level, BlockPos pos, CallbackInfoReturnable<PathType> cir, @Local BlockState state) {
         if (BehaviourOverrides.PATH_TYPE.in(state.getBlock())) {
            PathType type = ((IBlockStateExtension)state).getBlockPathType(level, pos, null);
            if (type != null) {
               cir.setReturnValue(type);
            }
         }
      }

      /** Os liquidos dos mods dizem aos bichos o que sao; sem isto passavam por chao livre. */
      @Inject(
         method = "getPathTypeFromState",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/material/FluidState;is(Lnet/minecraft/tags/TagKey;)Z", ordinal = 0),
         cancellable = true
      )
      private static void neobridge$fluidPath(BlockGetter level, BlockPos pos, CallbackInfoReturnable<PathType> cir, @Local FluidState fluid) {
         PathType type = ((IFluidStateExtension)(Object)fluid).getBlockPathType(level, pos, null, false);
         if (type != null) {
            cir.setReturnValue(type);
         }
      }

      @WrapOperation(
         method = "checkNeighbourBlocks",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/pathfinder/PathfindingContext;getPathTypeFromState(III)Lnet/minecraft/world/level/pathfinder/PathType;")
      )
      private static PathType neobridge$beside(
         PathfindingContext context, int x, int y, int z, Operation<PathType> original, @Share("vizinho") LocalRef<PathType> beside
      ) {
         PathType type = original.call(context, x, y, z);
         if (BehaviourOverrides.anyAdjacentPath()) {
            BlockPos pos = new BlockPos(x, y, z);
            BlockState state = context.getBlockState(pos);
            PathType found = BehaviourOverrides.ADJACENT_PATH_TYPE.in(state.getBlock())
               ? ((IBlockStateExtension)state).getAdjacentBlockPathType(context.level(), pos, null, type)
               : null;
            beside.set(found != null ? found : ((IFluidStateExtension)(Object)state.getFluidState()).getAdjacentBlockPathType(context.level(), pos, null, type));
         }

         return type;
      }

      @Inject(
         method = "checkNeighbourBlocks",
         at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/pathfinder/PathType;DAMAGE_OTHER:Lnet/minecraft/world/level/pathfinder/PathType;", ordinal = 0),
         cancellable = true
      )
      private static void neobridge$besideFound(CallbackInfoReturnable<PathType> cir, @Share("vizinho") LocalRef<PathType> beside) {
         if (beside.get() != null) {
            cir.setReturnValue(beside.get());
         }
      }
   }

   /** Terra de cultivo dos mods: conta como terra boa (e regada) para o que cresce em cima. */
   @Mixin(CropBlock.class)
   public abstract static class Crops {
      @ModifyExpressionValue(method = "getGrowthSpeed", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/BlockPos;offset(III)Lnet/minecraft/core/BlockPos;"))
      private static BlockPos neobridge$soilPos(BlockPos soil, @Share("terra") LocalRef<BlockPos> pos) {
         pos.set(soil);
         return soil;
      }

      @WrapOperation(
         method = "getGrowthSpeed",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z", ordinal = 0)
      )
      private static boolean neobridge$soil(
         BlockState soil, Block farmland, Operation<Boolean> original, @Local(argsOnly = true) Block crop, @Local(argsOnly = true) BlockGetter level, @Share("terra") LocalRef<BlockPos> pos
      ) {
         TriState sustains = ((IBlockStateExtension)soil).canSustainPlant(level, pos.get(), Direction.UP, crop.defaultBlockState());
         return sustains.isDefault() ? original.call(soil, farmland) || soil.getBlock() instanceof FarmBlock : sustains.isTrue();
      }

      @WrapOperation(
         method = "getGrowthSpeed",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getValue(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;")
      )
      private static Comparable<?> neobridge$fertile(
         BlockState soil, Property<?> moisture, Operation<Comparable<?>> original, @Local(argsOnly = true) BlockGetter level, @Share("terra") LocalRef<BlockPos> pos
      ) {
         return ((IBlockStateExtension)soil).isFertile(level, pos.get()) ? 1 : 0;
      }
   }

   /** onDestroyedByPushReaction: o bloco de um mod decide o que fica quando um pistao o parte. */
   @Mixin(PistonBaseBlock.class)
   public abstract static class PistonBreaks {
      @WrapOperation(
         method = "moveBlocks",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z", ordinal = 1)
      )
      private boolean neobridge$break(
         Level level, BlockPos pos, BlockState air, int flags, Operation<Boolean> original,
         @Local(argsOnly = true) Direction facing, @Local(argsOnly = true) boolean extending, @Share("partido") LocalBooleanRef handled
      ) {
         BlockState state = level.getBlockState(pos);
         handled.set(BehaviourOverrides.PUSH_DESTROYED.in(state.getBlock()));
         if (!handled.get()) {
            return original.call(level, pos, air, flags);
         }

         ((IBlockStateExtension)state).onDestroyedByPushReaction(level, pos, extending ? facing : facing.getOpposite(), level.getFluidState(pos));
         return true;
      }

      @WrapWithCondition(
         method = "moveBlocks",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;gameEvent(Lnet/minecraft/core/Holder;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/gameevent/GameEvent$Context;)V", ordinal = 0)
      )
      private boolean neobridge$breakEvent(Level level, Holder<GameEvent> event, BlockPos pos, GameEvent.Context context, @Share("partido") LocalBooleanRef handled) {
         return !handled.get();
      }
   }

   @Mixin(SignalGetter.class)
   public interface Signals {
      @WrapOperation(
         method = "getSignal",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;isRedstoneConductor(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Z")
      )
      private boolean neobridge$weakPower(BlockState state, BlockGetter level, BlockPos pos, Operation<Boolean> original, @Local(argsOnly = true) Direction side) {
         return BehaviourOverrides.WEAK_POWER.in(state.getBlock())
            ? ((IBlockStateExtension)state).shouldCheckWeakPower((SignalGetter)this, pos, side)
            : original.call(state, level, pos);
      }
   }

   @Mixin(BlockLightEngine.class)
   public abstract static class Lights {
      @WrapOperation(
         method = "getEmission", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getLightEmission()I")
      )
      private int neobridge$emission(BlockState state, Operation<Integer> original, @Local(argsOnly = true) long pos) {
         return neobridge$at(state, BlockPos.of(pos), original);
      }

      @WrapOperation(
         method = "method_51532", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getLightEmission()I")
      )
      private int neobridge$source(BlockState state, Operation<Integer> original, @Local(argsOnly = true) BlockPos pos) {
         return neobridge$at(state, pos, original);
      }

      @Unique
      private int neobridge$at(BlockState state, BlockPos pos, Operation<Integer> original) {
         return BehaviourOverrides.LIGHT.in(state.getBlock())
            ? ((IBlockStateExtension)state).getLightEmission(((LightEngineAccess)this).neobridge$chunkSource().getLevel(), pos)
            : original.call(state);
      }
   }

   @Mixin(LightEngine.class)
   public interface LightEngineAccess {
      @Accessor("chunkSource")
      LightChunkGetter neobridge$chunkSource();
   }

   @Mixin(LightEngine.class)
   public abstract static class LightChanges {
      @ModifyReturnValue(method = "hasDifferentLightProperties", at = @At("RETURN"))
      private static boolean neobridge$dynamic(boolean different, @Local(argsOnly = true, ordinal = 0) BlockState before, @Local(argsOnly = true, ordinal = 1) BlockState after) {
         return different || ((IBlockStateExtension)before).hasDynamicLightEmission() || ((IBlockStateExtension)after).hasDynamicLightEmission();
      }
   }

   @Mixin(ChunkAccess.class)
   public abstract static class LightSources {
      @ModifyReturnValue(method = "method_51523", at = @At("RETURN"))
      private static boolean neobridge$dynamic(boolean emits, @Local(argsOnly = true) BlockState state) {
         return emits || ((IBlockStateExtension)state).hasDynamicLightEmission();
      }
   }
}
