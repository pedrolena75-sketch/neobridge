package dev.neobridge.mixin.event;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import dev.neobridge.event.BridgeEventBus;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.portal.TeleportTransition;
import net.neoforged.neoforge.common.extensions.IBlockStateExtension;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.EntityEvent;
import net.neoforged.neoforge.event.entity.living.ArmorHurtEvent;
import net.neoforged.neoforge.event.entity.living.BabyEntitySpawnEvent;
import net.neoforged.neoforge.event.entity.living.EffectParticleModificationEvent;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;
import net.neoforged.neoforge.event.entity.living.LivingDrownEvent;
import net.neoforged.neoforge.event.entity.living.LivingSwapItemsEvent;
import net.neoforged.neoforge.event.entity.living.MobDespawnEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;
import net.neoforged.neoforge.event.entity.living.SpawnClusterSizeEvent;
import net.neoforged.neoforge.event.entity.player.TradeWithVillagerEvent;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Eventos de criaturas que a Fabric API nao tem, nos sitios em que o NeoForge os dispara. */
public final class LivingEventsMixins {
   private LivingEventsMixins() {
   }

   @Mixin(LivingEntity.class)
   public abstract static class Effects {
      @Shadow
      @Final
      private Map<Holder<MobEffect>, MobEffectInstance> activeEffects;

      @Shadow
      protected abstract void onEffectsRemoved(Collection<MobEffectInstance> effects);

      @WrapOperation(
         method = {"addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z", "forceAddEffect"},
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;canBeAffected(Lnet/minecraft/world/effect/MobEffectInstance;)Z")
      )
      private boolean neobridge$applicable(LivingEntity self, MobEffectInstance effect, Operation<Boolean> original) {
         return BridgeEventBus.heard(MobEffectEvent.Applicable.class) ? CommonHooks.canMobEffectBeApplied(self, effect) : original.call(self, effect);
      }

      @ModifyExpressionValue(
         method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z",
         at = @At(value = "INVOKE", target = "Ljava/util/Map;get(Ljava/lang/Object;)Ljava/lang/Object;")
      )
      private Object neobridge$added(Object old, @Local(argsOnly = true) MobEffectInstance effect, @Local(argsOnly = true) @Nullable Entity source) {
         NeoForge.EVENT_BUS.post(new MobEffectEvent.Added((LivingEntity)(Object)this, (MobEffectInstance)old, effect, source));
         return old;
      }

      @Inject(method = "removeEffect", at = @At("HEAD"), cancellable = true)
      private void neobridge$remove(Holder<MobEffect> effect, CallbackInfoReturnable<Boolean> cir) {
         if (EventHooks.onEffectRemoved((LivingEntity)(Object)this, effect)) {
            cir.setReturnValue(false);
         }
      }

      @WrapMethod(method = "removeAllEffects")
      private boolean neobridge$removeAll(Operation<Boolean> original) {
         LivingEntity self = (LivingEntity)(Object)this;
         if (self.level().isClientSide || !BridgeEventBus.heard(MobEffectEvent.Remove.class)) {
            return original.call();
         }

         List<MobEffectInstance> removed = new ArrayList<>();
         for (MobEffectInstance effect : new ArrayList<>(this.activeEffects.values())) {
            if (!EventHooks.onEffectRemoved(self, effect.getEffect())) {
               this.activeEffects.remove(effect.getEffect());
               removed.add(effect);
            }
         }

         if (!removed.isEmpty()) {
            this.onEffectsRemoved(removed);
         }

         return !removed.isEmpty();
      }

      @ModifyExpressionValue(
         method = "tickEffects",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/effect/MobEffectInstance;tick(Lnet/minecraft/world/entity/LivingEntity;Ljava/lang/Runnable;)Z")
      )
      private boolean neobridge$expired(boolean active, @Local MobEffectInstance effect) {
         LivingEntity self = (LivingEntity)(Object)this;
         return active || !self.level().isClientSide && NeoForge.EVENT_BUS.post(new MobEffectEvent.Expired(self, effect)).isCanceled();
      }

      @WrapOperation(method = "updateSynchronizedMobEffectParticles", at = @At(value = "INVOKE", target = "Ljava/util/stream/Stream;toList()Ljava/util/List;"))
      private List<ParticleOptions> neobridge$particles(Stream<ParticleOptions> stream, Operation<List<ParticleOptions>> original) {
         if (!BridgeEventBus.heard(EffectParticleModificationEvent.class)) {
            return original.call(stream);
         }

         return this.activeEffects.values().stream()
            .map(effect -> NeoForge.EVENT_BUS.post(new EffectParticleModificationEvent((LivingEntity)(Object)this, effect)))
            .filter(EffectParticleModificationEvent::isVisible)
            .map(EffectParticleModificationEvent::getParticleOptions)
            .toList();
      }
   }

   @Mixin(LivingEntity.class)
   public abstract static class Living {
      @Shadow
      private void swapHandItems() {
      }

      /** Com ouvintes, respirar e afogar passam para o CommonHooks (que inclui a regra do jogo). */
      @WrapOperation(
         method = "baseTick",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isEyeInFluid(Lnet/minecraft/tags/TagKey;)Z")
      )
      private boolean neobridge$breathe(LivingEntity self, TagKey<Fluid> fluid, Operation<Boolean> original, @Share("respirou") LocalBooleanRef done) {
         if (!BridgeEventBus.heard(LivingBreatheEvent.class) && !BridgeEventBus.heard(LivingDrownEvent.class)) {
            return original.call(self, fluid);
         }

         int air = self.getAirSupply();
         CommonHooks.onLivingBreathe(self, air - self.decreaseAirSupply(air), self.increaseAirSupply(air) - air);
         done.set(true);
         return false;
      }

      @WrapOperation(
         method = "baseTick",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;setAirSupply(I)V", ordinal = 3)
      )
      private void neobridge$refill(LivingEntity self, int air, Operation<Void> original, @Share("respirou") LocalBooleanRef done) {
         if (!done.get()) {
            original.call(self, air);
         }
      }

      @ModifyExpressionValue(
         method = "checkTotemDeathProtection",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;get(Lnet/minecraft/core/component/DataComponentType;)Ljava/lang/Object;")
      )
      private Object neobridge$totem(Object protection, @Local(argsOnly = true) DamageSource source, @Local(index = 4) ItemStack stack, @Local(index = 8) InteractionHand hand) {
         return protection == null || CommonHooks.onLivingUseTotem((LivingEntity)(Object)this, source, stack, hand) ? protection : null;
      }

      @Inject(method = "doHurtEquipment", at = @At("HEAD"), cancellable = true)
      private void neobridge$armorHurt(DamageSource source, float damage, EquipmentSlot[] slots, CallbackInfo ci) {
         if (damage > 0.0F && BridgeEventBus.heard(ArmorHurtEvent.class)) {
            CommonHooks.onArmorHurt(source, slots, (int)Math.max(1.0F, damage / 4.0F), (LivingEntity)(Object)this);
            ci.cancel();
         }
      }

      @Inject(method = "swapHandItems", at = @At("HEAD"), cancellable = true)
      private void neobridge$swapHands(CallbackInfo ci) {
         if (BridgeEventBus.heard(LivingSwapItemsEvent.Hands.class)) {
            LivingEntity self = (LivingEntity)(Object)this;
            LivingSwapItemsEvent.Hands event = CommonHooks.onLivingSwapHandItems(self);
            if (!event.isCanceled()) {
               self.setItemSlot(EquipmentSlot.OFFHAND, event.getItemSwappedToOffHand());
               self.setItemSlot(EquipmentSlot.MAINHAND, event.getItemSwappedToMainHand());
            }

            ci.cancel();
         }
      }

      @ModifyReturnValue(method = "checkBedExists", at = @At("RETURN"))
      private boolean neobridge$keepSleeping(boolean bed) {
         LivingEntity self = (LivingEntity)(Object)this;
         bed = bed || self.getSleepingPos().map(pos -> ((IBlockStateExtension)self.level().getBlockState(pos)).isBed(self.level(), pos, self)).orElse(false);
         if (self.getSleepingPos().isPresent()) {
            bed = EventHooks.bedCheck(self, self.getSleepingPos().get(), bed);
         }

         return EventHooks.canEntityContinueSleeping(self, bed ? null : Player.BedSleepingProblem.NOT_POSSIBLE_HERE);
      }
   }

   @Mixin(ServerGamePacketListenerImpl.class)
   public abstract static class SwapKey {
      @Shadow
      public ServerPlayer player;

      @Inject(
         method = "handlePlayerAction",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;getItemInHand(Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/item/ItemStack;", ordinal = 0),
         cancellable = true
      )
      private void neobridge$swapHands(ServerboundPlayerActionPacket packet, CallbackInfo ci) {
         if (packet.getAction() == ServerboundPlayerActionPacket.Action.SWAP_ITEM_WITH_OFFHAND && BridgeEventBus.heard(LivingSwapItemsEvent.Hands.class)) {
            LivingSwapItemsEvent.Hands event = CommonHooks.onLivingSwapHandItems(this.player);
            if (!event.isCanceled()) {
               this.player.setItemInHand(InteractionHand.OFF_HAND, event.getItemSwappedToOffHand());
               this.player.setItemInHand(InteractionHand.MAIN_HAND, event.getItemSwappedToMainHand());
               this.player.stopUsingItem();
            }

            ci.cancel();
         }
      }
   }

   @Mixin(EnderMan.class)
   public abstract static class EnderManStare {
      @ModifyReturnValue(method = "isBeingStaredBy", at = @At("RETURN"))
      private boolean neobridge$anger(boolean stared, @Local(argsOnly = true) Player player) {
         return stared && !CommonHooks.shouldSuppressEnderManAnger((EnderMan)(Object)this, player);
      }
   }

   @Mixin(LightningBolt.class)
   public abstract static class Lightning {
      @WrapOperation(
         method = "tick",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;thunderHit(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LightningBolt;)V")
      )
      private void neobridge$struck(Entity entity, ServerLevel level, LightningBolt bolt, Operation<Void> original) {
         if (!EventHooks.onEntityStruckByLightning(entity, bolt)) {
            original.call(entity, level, bolt);
         }
      }
   }

   @Mixin(Mob.class)
   public abstract static class Mobs {
      @Inject(method = "checkDespawn", at = @At("HEAD"), cancellable = true)
      private void neobridge$despawn(CallbackInfo ci) {
         if (BridgeEventBus.heard(MobDespawnEvent.class) && EventHooks.checkMobDespawn((Mob)(Object)this)) {
            ci.cancel();
         }
      }

      // shortcut: o NeoForge pergunta antes de cada conversao; aqui e no sitio comum, por isso o temporizador do mob nao se adia
      @WrapMethod(
         method = "convertTo(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/entity/ConversionParams;Lnet/minecraft/world/entity/EntitySpawnReason;Lnet/minecraft/world/entity/ConversionParams$AfterConversion;)Lnet/minecraft/world/entity/Mob;"
      )
      private Mob neobridge$convert(
         EntityType<? extends Mob> type, ConversionParams params, EntitySpawnReason reason, ConversionParams.AfterConversion<? extends Mob> after, Operation<Mob> original
      ) {
         Mob self = (Mob)(Object)this;
         if (!EventHooks.canLivingConvert(self, type, timer -> {})) {
            return null;
         }

         Mob outcome = original.call(type, params, reason, after);
         if (outcome != null) {
            EventHooks.onLivingConvert(self, outcome);
         }

         return outcome;
      }
   }

   @Mixin(NaturalSpawner.class)
   public abstract static class NaturalSpawns {
      @WrapOperation(
         method = {"isValidPositionForMob", "spawnMobsForChunkGeneration"},
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;checkSpawnRules(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/world/entity/EntitySpawnReason;)Z")
      )
      private static boolean neobridge$position(Mob mob, LevelAccessor level, EntitySpawnReason reason, Operation<Boolean> original, @Share("decidido") LocalBooleanRef decided) {
         decided.set(BridgeEventBus.heard(MobSpawnEvent.PositionCheck.class));
         return decided.get() ? EventHooks.checkSpawnPosition(mob, (ServerLevelAccessor)level, reason) : original.call(mob, level, reason);
      }

      @WrapOperation(
         method = {"isValidPositionForMob", "spawnMobsForChunkGeneration"},
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;checkSpawnObstruction(Lnet/minecraft/world/level/LevelReader;)Z")
      )
      private static boolean neobridge$obstruction(Mob mob, LevelReader level, Operation<Boolean> original, @Share("decidido") LocalBooleanRef decided) {
         return decided.get() || original.call(mob, level);
      }

      @WrapOperation(
         method = "spawnCategoryForPosition(Lnet/minecraft/world/entity/MobCategory;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/chunk/ChunkAccess;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/NaturalSpawner$SpawnPredicate;Lnet/minecraft/world/level/NaturalSpawner$AfterSpawnCallback;)V",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;getMaxSpawnClusterSize()I")
      )
      private static int neobridge$clusterSize(Mob mob, Operation<Integer> original) {
         return BridgeEventBus.heard(SpawnClusterSizeEvent.class) ? EventHooks.getMaxSpawnClusterSize(mob) : original.call(mob);
      }
   }

   @Mixin(BaseSpawner.class)
   public abstract static class SpawnerSpawns {
      @WrapOperation(
         method = "serverTick",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;checkSpawnRules(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/world/entity/EntitySpawnReason;)Z")
      )
      private boolean neobridge$rules(Mob mob, LevelAccessor level, EntitySpawnReason reason, Operation<Boolean> original) {
         return BridgeEventBus.heard(MobSpawnEvent.PositionCheck.class) || original.call(mob, level, reason);
      }

      @WrapOperation(
         method = "serverTick",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;checkSpawnObstruction(Lnet/minecraft/world/level/LevelReader;)Z")
      )
      private boolean neobridge$position(Mob mob, LevelReader level, Operation<Boolean> original, @Local SpawnData data) {
         return BridgeEventBus.heard(MobSpawnEvent.PositionCheck.class)
            ? EventHooks.checkSpawnPositionSpawner(mob, (ServerLevelAccessor)level, EntitySpawnReason.SPAWNER, data, (BaseSpawner)(Object)this)
            : original.call(mob, level);
      }
   }

   @Mixin(SpawnPlacements.class)
   public abstract static class Placements {
      @ModifyReturnValue(method = "checkSpawnRules", at = @At("RETURN"))
      private static boolean neobridge$placement(
         boolean result, @Local(argsOnly = true) EntityType<?> type, @Local(argsOnly = true) ServerLevelAccessor level,
         @Local(argsOnly = true) EntitySpawnReason reason, @Local(argsOnly = true) BlockPos pos, @Local(argsOnly = true) RandomSource random
      ) {
         return BridgeEventBus.heard(MobSpawnEvent.SpawnPlacementCheck.class) ? EventHooks.checkSpawnPlacements(type, level, reason, pos, random, result) : result;
      }
   }

   @Mixin(Animal.class)
   public abstract static class Breeding {
      @ModifyExpressionValue(
         method = "spawnChildFromBreeding",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/Animal;getBreedOffspring(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/AgeableMob;)Lnet/minecraft/world/entity/AgeableMob;")
      )
      private AgeableMob neobridge$baby(AgeableMob child, @Local(argsOnly = true) Animal partner) {
         Animal self = (Animal)(Object)this;
         BabyEntitySpawnEvent event = new BabyEntitySpawnEvent(self, partner, child);
         if (NeoForge.EVENT_BUS.post(event).isCanceled()) {
            self.setAge(6000);
            partner.setAge(6000);
            self.resetLove();
            partner.resetLove();
            return null;
         }

         return event.getChild();
      }
   }

   @Mixin(TamableAnimal.class)
   public abstract static class Taming {
      @Inject(method = "tame", at = @At("HEAD"), cancellable = true)
      private void neobridge$tame(Player player, CallbackInfo ci) {
         if (EventHooks.onAnimalTame((Animal)(Object)this, player)) {
            ci.cancel();
         }
      }
   }

   @Mixin(AbstractHorse.class)
   public abstract static class HorseTaming {
      @Inject(method = "tameWithName", at = @At("HEAD"), cancellable = true)
      private void neobridge$tame(Player player, CallbackInfoReturnable<Boolean> cir) {
         if (EventHooks.onAnimalTame((Animal)(Object)this, player)) {
            cir.setReturnValue(false);
         }
      }
   }

   @Mixin(AbstractVillager.class)
   public abstract static class Trades {
      @Inject(method = "notifyTrade", at = @At("TAIL"))
      private void neobridge$traded(MerchantOffer offer, CallbackInfo ci) {
         AbstractVillager self = (AbstractVillager)(Object)this;
         NeoForge.EVENT_BUS.post(new TradeWithVillagerEvent(self.getTradingPlayer(), offer, self));
      }
   }

   @Mixin(Entity.class)
   public abstract static class Entities {
      @ModifyExpressionValue(
         method = "refreshDimensions",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getDimensions(Lnet/minecraft/world/entity/Pose;)Lnet/minecraft/world/entity/EntityDimensions;")
      )
      private EntityDimensions neobridge$size(EntityDimensions size, @Local EntityDimensions old, @Local Pose pose) {
         return BridgeEventBus.heard(EntityEvent.Size.class) ? EventHooks.getEntitySizeForge((Entity)(Object)this, pose, old, size).getNewSize() : size;
      }

      @Inject(method = "teleport", at = @At("HEAD"), cancellable = true)
      private void neobridge$travel(TeleportTransition transition, CallbackInfoReturnable<Entity> cir) {
         if (!CommonHooks.onTravelToDimension((Entity)(Object)this, transition.newLevel().dimension())) {
            cir.setReturnValue(null);
         }
      }
   }

   @Mixin(targets = "net.minecraft.world.level.entity.PersistentEntitySectionManager$Callback")
   public abstract static class Sections {
      @Shadow
      @Final
      private EntityAccess entity;

      @Shadow
      private long currentSectionKey;

      @WrapMethod(method = "onMove")
      private void neobridge$enterSection(Operation<Void> original) {
         long before = this.currentSectionKey;
         original.call();
         if (before != this.currentSectionKey && this.entity instanceof Entity moved) {
            CommonHooks.onEntityEnterSection(moved, before, this.currentSectionKey);
         }
      }
   }

   @Mixin(targets = "net.minecraft.world.level.entity.TransientEntitySectionManager$Callback")
   public abstract static class ClientSections {
      @Shadow
      @Final
      private EntityAccess entity;

      @Shadow
      private long currentSectionKey;

      @WrapMethod(method = "onMove")
      private void neobridge$enterSection(Operation<Void> original) {
         long before = this.currentSectionKey;
         original.call();
         if (before != this.currentSectionKey && this.entity instanceof Entity moved) {
            CommonHooks.onEntityEnterSection(moved, before, this.currentSectionKey);
         }
      }
   }
}
