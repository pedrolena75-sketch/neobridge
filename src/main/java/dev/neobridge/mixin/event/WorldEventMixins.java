package dev.neobridge.mixin.event;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.mojang.brigadier.ParseResults;
import dev.neobridge.event.BlockDropCapture;
import dev.neobridge.event.BridgeEventBus;
import java.util.List;
import java.util.Optional;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.PlayerChunkSender;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.util.ProgressListener;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.level.portal.PortalShape;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.CommandEvent;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.living.AnimalTameEvent;
import net.neoforged.neoforge.event.entity.living.BabyEntitySpawnEvent;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.ChunkWatchEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Eventos do mundo que o vanilla nao anuncia: explosoes, comandos, avancos, drops de blocos, chunks, dimensoes, animais. */
public final class WorldEventMixins {
   private WorldEventMixins() {
   }

   private static final String EXPLODE = "explode(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;Lnet/minecraft/world/level/ExplosionDamageCalculator;DDDFZLnet/minecraft/world/level/Level$ExplosionInteraction;ZLnet/minecraft/core/particles/ParticleOptions;Lnet/minecraft/core/particles/ParticleOptions;Lnet/minecraft/core/Holder;)Lnet/minecraft/world/level/Explosion;";

   @Mixin(Level.class)
   public abstract static class ExplosionStart {
      @WrapOperation(method = EXPLODE, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Explosion;explode()V"))
      private void neobridge$start(Explosion explosion, Operation<Void> original, @Share("cancelada") LocalBooleanRef canceled) {
         canceled.set(EventHooks.onExplosionStart((Level)(Object)this, explosion));
         if (!canceled.get()) {
            original.call(explosion);
         }
      }

      @WrapOperation(method = EXPLODE, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Explosion;finalizeExplosion(Z)V"))
      private void neobridge$finish(Explosion explosion, boolean particles, Operation<Void> original, @Share("cancelada") LocalBooleanRef canceled) {
         if (!canceled.get()) {
            original.call(explosion, particles);
         }
      }
   }

   @Mixin(Explosion.class)
   public abstract static class ExplosionDetonate {
      @Shadow
      @Final
      private Level level;
      @Shadow
      @Final
      private float radius;

      @ModifyExpressionValue(
         method = "explode",
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;getEntities(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;"
         )
      )
      private List<Entity> neobridge$detonate(List<Entity> entities) {
         EventHooks.onExplosionDetonate(this.level, (Explosion)(Object)this, entities, this.radius * 2.0F);
         return entities;
      }
   }

   @Mixin(Commands.class)
   public abstract static class CommandRun {
      @WrapMethod(method = "performCommand")
      private void neobridge$command(ParseResults<CommandSourceStack> parsed, String command, Operation<Void> original) {
         if (((BridgeEventBus)NeoForge.EVENT_BUS).hasListeners(CommandEvent.class)) {
            CommandEvent event = NeoForge.EVENT_BUS.post(new CommandEvent(parsed));
            if (event.isCanceled()) {
               if (event.getException() instanceof RuntimeException unchecked) {
                  throw unchecked;
               }

               return;
            }

            parsed = event.getParseResults();
         }

         original.call(parsed, command);
      }
   }

   @Mixin(PlayerAdvancements.class)
   public abstract static class Advancements {
      @Shadow
      private ServerPlayer player;

      @Inject(method = "award", at = @At(value = "INVOKE", target = "Lnet/minecraft/advancements/AdvancementRewards;grant(Lnet/minecraft/server/level/ServerPlayer;)V", shift = At.Shift.AFTER))
      private void neobridge$earned(AdvancementHolder advancement, String criterion, CallbackInfoReturnable<Boolean> cir) {
         NeoForge.EVENT_BUS.post(new AdvancementEvent.AdvancementEarnEvent(this.player, advancement));
      }

      @Inject(method = "award", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/PlayerAdvancements;unregisterListeners(Lnet/minecraft/advancements/AdvancementHolder;)V"))
      private void neobridge$granted(AdvancementHolder advancement, String criterion, CallbackInfoReturnable<Boolean> cir) {
         this.neobridge$progress(advancement, criterion, AdvancementEvent.AdvancementProgressEvent.ProgressType.GRANT);
      }

      @Inject(method = "revoke", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/PlayerAdvancements;registerListeners(Lnet/minecraft/advancements/AdvancementHolder;)V"))
      private void neobridge$revoked(AdvancementHolder advancement, String criterion, CallbackInfoReturnable<Boolean> cir) {
         this.neobridge$progress(advancement, criterion, AdvancementEvent.AdvancementProgressEvent.ProgressType.REVOKE);
      }

      private void neobridge$progress(AdvancementHolder advancement, String criterion, AdvancementEvent.AdvancementProgressEvent.ProgressType type) {
         NeoForge.EVENT_BUS
            .post(
               new AdvancementEvent.AdvancementProgressEvent(
                  this.player, advancement, ((PlayerAdvancements)(Object)this).getOrStartProgress(advancement), criterion, type
               )
            );
      }
   }

   @Mixin(BaseFireBlock.class)
   public abstract static class PortalLit {
      @ModifyExpressionValue(
         method = "onPlace",
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/portal/PortalShape;findEmptyPortalShape(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction$Axis;)Ljava/util/Optional;"
         )
      )
      private Optional<PortalShape> neobridge$portal(
         Optional<PortalShape> shape, @Local(argsOnly = true) Level level, @Local(argsOnly = true) BlockPos pos
      ) {
         return EventHooks.onTrySpawnPortal(level, pos, shape);
      }
   }

   @Mixin(Block.class)
   public abstract static class BlockDrops {
      @WrapMethod(
         method = "dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;)V"
      )
      private static void neobridge$drops(
         BlockState state, Level level, BlockPos pos, BlockEntity blockEntity, Entity breaker, ItemStack tool, Operation<Void> original
      ) {
         if (!(level instanceof ServerLevel server)
            || BlockDropCapture.current() != null
            || !((BridgeEventBus)NeoForge.EVENT_BUS).hasListeners(BlockDropsEvent.class)) {
            original.call(state, level, pos, blockEntity, breaker, tool);
            return;
         }

         BlockDropCapture capture = BlockDropCapture.run(() -> original.call(state, level, pos, blockEntity, breaker, tool));
         BlockDropsEvent event = new BlockDropsEvent(server, pos, state, blockEntity, capture.items, breaker, tool);
         event.setDroppedExperience(capture.experience);
         if (!NeoForge.EVENT_BUS.post(event).isCanceled()) {
            event.getDrops().forEach(server::addFreshEntity);
            if (event.getDroppedExperience() > 0) {
               state.getBlock().popExperience(server, pos, event.getDroppedExperience());
            }
         }
      }

      @WrapOperation(
         method = "popResource(Lnet/minecraft/world/level/Level;Ljava/util/function/Supplier;Lnet/minecraft/world/item/ItemStack;)V",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z")
      )
      private static boolean neobridge$capture(Level level, Entity item, Operation<Boolean> original) {
         BlockDropCapture capture = BlockDropCapture.current();
         return capture != null && item instanceof ItemEntity drop ? capture.items.add(drop) : original.call(level, item);
      }

      @Inject(method = "popExperience", at = @At("HEAD"), cancellable = true)
      private void neobridge$captureExperience(ServerLevel level, BlockPos pos, int amount, CallbackInfo ci) {
         BlockDropCapture capture = BlockDropCapture.current();
         if (capture != null) {
            capture.experience += amount;
            ci.cancel();
         }
      }
   }

   @Mixin(Animal.class)
   public abstract static class Breeding {
      @ModifyExpressionValue(
         method = "spawnChildFromBreeding",
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/animal/Animal;getBreedOffspring(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/AgeableMob;)Lnet/minecraft/world/entity/AgeableMob;"
         )
      )
      private AgeableMob neobridge$baby(AgeableMob child, @Local(argsOnly = true) Animal mate) {
         if (!((BridgeEventBus)NeoForge.EVENT_BUS).hasListeners(BabyEntitySpawnEvent.class)) {
            return child;
         }

         Animal self = (Animal)(Object)this;
         BabyEntitySpawnEvent event = NeoForge.EVENT_BUS.post(new BabyEntitySpawnEvent(self, mate, child));
         if (!event.isCanceled()) {
            return event.getChild();
         }

         // sem cria, mas os pais descansam na mesma: senao tentavam outra vez no tick seguinte
         for (Animal parent : List.of(self, mate)) {
            parent.setAge(6000);
            parent.resetLove();
         }

         return null;
      }
   }

   @Mixin(TamableAnimal.class)
   public abstract static class Taming {
      @Inject(method = "tame", at = @At("HEAD"), cancellable = true)
      private void neobridge$tame(Player player, CallbackInfo ci) {
         if (NeoForge.EVENT_BUS.post(new AnimalTameEvent((TamableAnimal)(Object)this, player)).isCanceled()) {
            ci.cancel();
         }
      }
   }

   @Mixin(AbstractHorse.class)
   public abstract static class HorseTaming {
      @Inject(method = "tameWithName", at = @At("HEAD"), cancellable = true)
      private void neobridge$tame(Player player, CallbackInfoReturnable<Boolean> cir) {
         if (NeoForge.EVENT_BUS.post(new AnimalTameEvent((AbstractHorse)(Object)this, player)).isCanceled()) {
            cir.setReturnValue(false);
         }
      }
   }

   @Mixin(LightningBolt.class)
   public abstract static class Lightning {
      @WrapOperation(
         method = "tick",
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;thunderHit(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LightningBolt;)V"
         )
      )
      private void neobridge$struck(Entity entity, ServerLevel level, LightningBolt bolt, Operation<Void> original) {
         if (!EventHooks.onEntityStruckByLightning(entity, bolt)) {
            original.call(entity, level, bolt);
         }
      }
   }

   @Mixin({Entity.class, ServerPlayer.class})
   public abstract static class DimensionTravel {
      @Inject(method = "changeDimension", at = @At("HEAD"), cancellable = true)
      private void neobridge$travel(DimensionTransition transition, CallbackInfoReturnable<Entity> cir) {
         Entity self = (Entity)(Object)this;
         if (self.level() instanceof ServerLevel && !self.isRemoved() && !CommonHooks.onTravelToDimension(self, transition.newLevel().dimension())) {
            cir.setReturnValue(null);
         }
      }
   }

   @Mixin(ServerLevel.class)
   public abstract static class LevelSaved {
      @Inject(method = "save", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerChunkCache;save(Z)V"))
      private void neobridge$save(ProgressListener progress, boolean flush, boolean skip, CallbackInfo ci) {
         NeoForge.EVENT_BUS.post(new LevelEvent.Save((ServerLevel)(Object)this));
      }
   }

   @Mixin(ChunkMap.class)
   public abstract static class ChunkWatch {
      @Inject(method = "markChunkPendingToSend(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/level/chunk/LevelChunk;)V", at = @At("TAIL"))
      private static void neobridge$watch(ServerPlayer player, LevelChunk chunk, CallbackInfo ci) {
         NeoForge.EVENT_BUS.post(new ChunkWatchEvent.Watch(player, chunk, player.serverLevel()));
      }

      @Inject(method = "dropChunk", at = @At("HEAD"))
      private static void neobridge$unwatch(ServerPlayer player, ChunkPos pos, CallbackInfo ci) {
         NeoForge.EVENT_BUS.post(new ChunkWatchEvent.UnWatch(player, pos, player.serverLevel()));
      }
   }

   @Mixin(PlayerChunkSender.class)
   public abstract static class ChunkSent {
      @Inject(method = "sendChunk", at = @At("TAIL"))
      private static void neobridge$sent(ServerGamePacketListenerImpl connection, ServerLevel level, LevelChunk chunk, CallbackInfo ci) {
         NeoForge.EVENT_BUS.post(new ChunkWatchEvent.Sent(connection.player, chunk, level));
      }
   }

   /** Entrar noutra seccao de 16x16x16, no servidor. */
   @Mixin(targets = "net.minecraft.world.level.entity.PersistentEntitySectionManager$Callback")
   public abstract static class SectionChanged {
      @Shadow
      @Final
      private EntityAccess entity;
      @Shadow
      private long currentSectionKey;

      @WrapMethod(method = "onMove")
      private void neobridge$section(Operation<Void> original) {
         long before = this.currentSectionKey;
         original.call();
         if (before != this.currentSectionKey && this.entity instanceof Entity moved) {
            CommonHooks.onEntityEnterSection(moved, before, this.currentSectionKey);
         }
      }
   }

   /** Entrar noutra seccao de 16x16x16, no cliente. */
   @Mixin(targets = "net.minecraft.world.level.entity.TransientEntitySectionManager$Callback")
   public abstract static class ClientSectionChanged {
      @Shadow
      @Final
      private EntityAccess entity;
      @Shadow
      private long currentSectionKey;

      @WrapMethod(method = "onMove")
      private void neobridge$section(Operation<Void> original) {
         long before = this.currentSectionKey;
         original.call();
         if (before != this.currentSectionKey && this.entity instanceof Entity moved) {
            CommonHooks.onEntityEnterSection(moved, before, this.currentSectionKey);
         }
      }
   }
}
