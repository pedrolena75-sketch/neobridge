package dev.neobridge.mixin.event;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.datafixers.util.Either;
import dev.neobridge.event.BridgeEventBus;
import dev.neobridge.event.ForgeEventBridge;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Unit;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;
import net.neoforged.neoforge.event.level.BlockGrowFeatureEvent;
import net.neoforged.neoforge.event.level.SaplingGrowTreeEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Plantas, arvores, camas e ferramentas: eventos que existiam nas duas APIs e nunca disparavam. */
public final class ForgeWorldMixins {
   private ForgeWorldMixins() {
   }

   @Mixin({CropBlock.class, StemBlock.class, CocoaBlock.class, SweetBerryBushBlock.class, NetherWartBlock.class})
   public abstract static class Crops {
      /** O sorteio decide se a planta cresce: zero quer dizer sim. */
      @WrapOperation(method = "randomTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I"))
      private int neobridge$grows(
         RandomSource random, int bound, Operation<Integer> original, @Local(argsOnly = true) BlockState state, @Local(argsOnly = true) ServerLevel level,
         @Local(argsOnly = true) BlockPos pos
      ) {
         int roll = original.call(random, bound);
         boolean grows = ForgeEventBridge.cropGrows(level, pos, state, roll == 0);
         return grows == (roll == 0) ? roll : grows ? 0 : 1;
      }

      /** Em volta do metodo: a verruga do Nether guarda o estado novo no proprio argumento. */
      @WrapMethod(method = "randomTick")
      private void neobridge$grew(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, Operation<Void> original) {
         original.call(state, level, pos, random);
         ForgeEventBridge.cropGrew(level, pos, state);
      }
   }

   @Mixin(TreeGrower.class)
   public abstract static class Trees {
      @WrapOperation(
         method = "growTree",
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/levelgen/feature/ConfiguredFeature;place(Lnet/minecraft/world/level/WorldGenLevel;Lnet/minecraft/world/level/chunk/ChunkGenerator;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;)Z"
         )
      )
      private boolean neobridge$tree(
         ConfiguredFeature<?, ?> feature, WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos pos, Operation<Boolean> original
      ) {
         BridgeEventBus bus = ForgeEventBridge.bus();
         boolean neo = bus.hasListeners(BlockGrowFeatureEvent.class);
         boolean forge = bus.hasListeners(SaplingGrowTreeEvent.class);
         if (!neo && !forge) {
            return original.call(feature, level, generator, random, pos);
         }

         net.minecraft.core.Holder<ConfiguredFeature<?, ?>> holder = level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).wrapAsHolder(feature);
         if (neo) {
            BlockGrowFeatureEvent event = bus.post(new BlockGrowFeatureEvent(level, random, pos, holder));
            holder = event.isCanceled() ? null : event.getFeature();
         }

         if (forge && holder != null) {
            SaplingGrowTreeEvent event = bus.post(new SaplingGrowTreeEvent(level, random, pos, holder));
            holder = event.neobridge$result == Event.Result.DENY ? null : event.getFeature();
         }

         return holder != null && original.call(holder.value(), level, generator, random, pos);
      }
   }

   @Mixin(ServerPlayer.class)
   public abstract static class Beds {
      @WrapMethod(method = "startSleepInBed")
      private Either<Player.BedSleepingProblem, Unit> neobridge$bed(BlockPos pos, Operation<Either<Player.BedSleepingProblem, Unit>> original) {
         Player.BedSleepingProblem problem = ForgeEventBridge.sleepInBed((ServerPlayer)(Object)this, Optional.of(pos));
         return problem != null ? Either.left(problem) : original.call(pos);
      }

      @WrapOperation(method = "startSleepInBed", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;isDay()Z"))
      private boolean neobridge$isDay(Level level, Operation<Boolean> original, @Local(argsOnly = true) BlockPos pos) {
         ServerPlayer self = (ServerPlayer)(Object)this;
         boolean night = ForgeEventBridge.sleepingTime(self, Optional.of(pos), !original.call(level));
         return !night && ForgeEventBridge.canSleep(self, pos, Player.BedSleepingProblem.NOT_POSSIBLE_NOW) != null;
      }

      @WrapOperation(
         method = "startSleepInBed",
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;startSleepInBed(Lnet/minecraft/core/BlockPos;)Lcom/mojang/datafixers/util/Either;"
         )
      )
      private Either<Player.BedSleepingProblem, Unit> neobridge$allowed(
         ServerPlayer self, BlockPos pos, Operation<Either<Player.BedSleepingProblem, Unit>> original
      ) {
         Player.BedSleepingProblem problem = ForgeEventBridge.canSleep(self, pos, null);
         return problem != null ? Either.left(problem) : original.call(self, pos);
      }
   }

   @Mixin(Player.class)
   public abstract static class Asleep {
      @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;isDay()Z"))
      private boolean neobridge$wakeUp(Level level, Operation<Boolean> original) {
         Player self = (Player)(Object)this;
         boolean night = ForgeEventBridge.sleepingTime(self, self.getSleepingPos(), !original.call(level));
         return !ForgeEventBridge.continueSleeping(self, night);
      }
   }

   @Mixin(HoeItem.class)
   public abstract static class Hoe {
      @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
      private void neobridge$till(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
         InteractionResult result = ForgeEventBridge.useTool(context, ItemAbilities.HOE_TILL, SoundEvents.HOE_TILL);
         if (result != null) {
            cir.setReturnValue(result);
         }
      }
   }

   @Mixin(ShovelItem.class)
   public abstract static class Shovel {
      @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
      private void neobridge$flatten(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
         if (context.getClickedFace() != Direction.DOWN && context.getLevel().getBlockState(context.getClickedPos().above()).isAir()) {
            InteractionResult result = ForgeEventBridge.useTool(context, ItemAbilities.SHOVEL_FLATTEN, SoundEvents.SHOVEL_FLATTEN);
            if (result != null) {
               cir.setReturnValue(result);
            }
         }
      }
   }

   @Mixin(AxeItem.class)
   public abstract static class Axe {
      @WrapOperation(
         method = "useOn",
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/AxeItem;evaluateNewBlockState(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/block/state/BlockState;)Ljava/util/Optional;"
         )
      )
      private Optional<BlockState> neobridge$strip(
         AxeItem self, Level level, BlockPos pos, Player player, BlockState state, Operation<Optional<BlockState>> original,
         @Local(argsOnly = true) UseOnContext context
      ) {
         boolean scrape = WeatheringCopper.getPrevious(state).isPresent();
         boolean wax = HoneycombItem.WAX_OFF_BY_BLOCK.get().containsKey(state.getBlock());
         ItemAbility ability = scrape ? ItemAbilities.AXE_SCRAPE : wax ? ItemAbilities.AXE_WAX_OFF : ItemAbilities.AXE_STRIP;
         BlockState changed = ForgeEventBridge.toolChange(state, context, ability);
         if (changed == null) {
            return Optional.empty();
         }

         if (changed == state) {
            return original.call(self, level, pos, player, state);
         }

         level.playSound(player, pos, scrape ? SoundEvents.AXE_SCRAPE : wax ? SoundEvents.AXE_WAX_OFF : SoundEvents.AXE_STRIP, SoundSource.BLOCKS, 1.0F, 1.0F);
         return Optional.of(changed);
      }
   }
}
