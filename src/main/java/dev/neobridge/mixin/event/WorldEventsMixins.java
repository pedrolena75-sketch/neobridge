package dev.neobridge.mixin.event;

import net.neoforged.neoforge.common.world.LevelChunkAuxiliaryLightManager;
import net.neoforged.neoforge.common.extensions.IBlockGetterExtension;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import com.llamalad7.mixinextras.sugar.Share;
import net.minecraft.world.level.block.FungusBlock;
import net.minecraft.world.level.block.ChorusFlowerBlock;
import net.minecraft.world.level.block.GrowingPlantBlock;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.BambooStalkBlock;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.ParseResults;
import com.mojang.datafixers.util.Pair;
import dev.neobridge.ext.ToolHooks;
import java.util.List;
import java.util.Optional;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.PlayerChunkSender;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.players.PlayerList;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.portal.PortalShape;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.CommandEvent;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.level.BlockGrowFeatureEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Eventos do mundo que a Fabric API nao tem, disparados nos mesmos sitios em que o NeoForge os dispara. */
public final class WorldEventsMixins {
   private WorldEventsMixins() {
   }

   /** Ja com a lista de jogadores criada e ainda sem mundos, como no NeoForge. */
   @Mixin(MinecraftServer.class)
   public abstract static class ServerStart {
      @Inject(method = "loadLevel", at = @At("HEAD"))
      private void neobridge$aboutToStart(CallbackInfo ci) {
         NeoForge.EVENT_BUS.post(new ServerAboutToStartEvent((MinecraftServer)(Object)this));
      }
   }

   @Mixin({CropBlock.class, StemBlock.class, SweetBerryBushBlock.class, CocoaBlock.class, NetherWartBlock.class})
   public abstract static class CropGrowth {
      @WrapOperation(method = "randomTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I", ordinal = 0))
      private int neobridge$canGrow(
         RandomSource random, int bound, Operation<Integer> original,
         @Local(argsOnly = true) BlockState state, @Local(argsOnly = true) ServerLevel level, @Local(argsOnly = true) BlockPos pos
      ) {
         return CommonHooks.canCropGrow(level, pos, state, original.call(random, bound) == 0) ? 0 : 1;
      }

      @Inject(
         method = "randomTick",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z", shift = At.Shift.AFTER)
      )
      private void neobridge$grown(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
         CommonHooks.fireCropGrowPost(level, pos, state);
      }
   }

   @Mixin({SugarCaneBlock.class, CactusBlock.class})
   public abstract static class ColumnGrowth {
      @Inject(
         method = "randomTick",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getValue(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;", ordinal = 0),
         cancellable = true
      )
      private void neobridge$canGrow(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
         if (!CommonHooks.canCropGrow(level, pos, state, true)) {
            ci.cancel();
         }
      }

      @Inject(
         method = "randomTick",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z", shift = At.Shift.AFTER)
      )
      private void neobridge$grown(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
         CommonHooks.fireCropGrowPost(level, pos.above(), state);
      }
   }

   /** O sorteio do bambu e antes da altura, e o evento e depois dela. */
   @Mixin(BambooStalkBlock.class)
   public abstract static class BambooGrowth {
      @WrapOperation(method = "randomTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I", ordinal = 0))
      private int neobridge$roll(RandomSource random, int bound, Operation<Integer> original, @Share("roll") LocalIntRef roll) {
         roll.set(original.call(random, bound));
         return 0;
      }

      @WrapOperation(
         method = "randomTick",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/BambooStalkBlock;growBamboo(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;I)V")
      )
      private void neobridge$grow(
         BambooStalkBlock block, BlockState state, Level level, BlockPos pos, RandomSource random, int height, Operation<Void> original, @Share("roll") LocalIntRef roll
      ) {
         if (CommonHooks.canCropGrow(level, pos, state, roll.get() == 0)) {
            original.call(block, state, level, pos, random, height);
            CommonHooks.fireCropGrowPost(level, pos, state);
         }
      }
   }

   /** Algas, trepadeiras do Nether, bagas luminosas. */
   @Mixin(GrowingPlantHeadBlock.class)
   public abstract static class VineGrowth extends GrowingPlantBlock {
      @Shadow
      @Final
      private double growPerTickProbability;

      private VineGrowth() {
         super(null, null, null, false);
      }

      @WrapOperation(method = "randomTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextDouble()D"))
      private double neobridge$canGrow(
         RandomSource random, Operation<Double> original, @Local(argsOnly = true) BlockState state, @Local(argsOnly = true) ServerLevel level, @Local(argsOnly = true) BlockPos pos
      ) {
         boolean grows = original.call(random) < this.growPerTickProbability;
         return CommonHooks.canCropGrow(level, pos.relative(this.growthDirection), state, grows) ? -1.0 : 2.0;
      }

      @Inject(
         method = "randomTick",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z", shift = At.Shift.AFTER)
      )
      private void neobridge$grown(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
         BlockPos grown = pos.relative(this.growthDirection);
         CommonHooks.fireCropGrowPost(level, grown, level.getBlockState(grown));
      }
   }

   @Mixin(ChorusFlowerBlock.class)
   public abstract static class ChorusGrowth {
      @ModifyExpressionValue(
         method = "randomTick",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getValue(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;", ordinal = 0)
      )
      private Comparable<?> neobridge$canGrow(
         Comparable<?> age, @Local(argsOnly = true) BlockState state, @Local(argsOnly = true) ServerLevel level, @Local(argsOnly = true) BlockPos pos, @Share("grows") LocalBooleanRef grows
      ) {
         grows.set((Integer)age < ChorusFlowerBlock.DEAD_AGE && CommonHooks.canCropGrow(level, pos.above(), state, true));
         return grows.get() ? age : (Integer)ChorusFlowerBlock.DEAD_AGE;
      }

      @Inject(method = "randomTick", at = @At("RETURN"))
      private void neobridge$grown(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci, @Share("grows") LocalBooleanRef grows) {
         if (grows.get()) {
            CommonHooks.fireCropGrowPost(level, pos, state);
         }
      }
   }

   @Mixin(FungusBlock.class)
   public abstract static class Fungi {
      @SuppressWarnings("unchecked")
      @ModifyExpressionValue(
         method = "performBonemeal",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/FungusBlock;getFeature(Lnet/minecraft/world/level/LevelReader;)Ljava/util/Optional;")
      )
      private Optional<?> neobridge$growFeature(
         Optional<?> feature, @Local(argsOnly = true) ServerLevel level, @Local(argsOnly = true) BlockPos pos, @Local(argsOnly = true) RandomSource random
      ) {
         BlockGrowFeatureEvent event = EventHooks.fireBlockGrowFeature(level, random, pos, (Holder<ConfiguredFeature<?, ?>>)feature.orElse(null));
         return event.isCanceled() ? Optional.empty() : Optional.ofNullable(event.getFeature());
      }
   }

   @Mixin(TreeGrower.class)
   public abstract static class Trees {
      @SuppressWarnings("unchecked")
      @ModifyExpressionValue(method = "growTree", at = @At(value = "INVOKE", target = "Ljava/util/Optional;orElse(Ljava/lang/Object;)Ljava/lang/Object;"))
      private Object neobridge$growFeature(
         Object feature, @Local(argsOnly = true) ServerLevel level, @Local(argsOnly = true) BlockPos pos, @Local(argsOnly = true) RandomSource random
      ) {
         BlockGrowFeatureEvent event = EventHooks.fireBlockGrowFeature(level, random, pos, (Holder<ConfiguredFeature<?, ?>>)feature);
         return event.isCanceled() ? null : event.getFeature();
      }
   }

   @Mixin(MushroomBlock.class)
   public abstract static class Mushrooms {
      @SuppressWarnings("unchecked")
      @ModifyExpressionValue(
         method = "growMushroom",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/core/Registry;get(Lnet/minecraft/resources/ResourceKey;)Ljava/util/Optional;")
      )
      private Optional<?> neobridge$growFeature(
         Optional<?> feature, @Local(argsOnly = true) ServerLevel level, @Local(argsOnly = true) BlockPos pos, @Local(argsOnly = true) RandomSource random
      ) {
         BlockGrowFeatureEvent event = EventHooks.fireBlockGrowFeature(level, random, pos, (Holder<ConfiguredFeature<?, ?>>)feature.orElse(null));
         return event.isCanceled() ? Optional.empty() : Optional.ofNullable(event.getFeature());
      }
   }

   @Mixin(ChunkMap.class)
   public abstract static class ChunkWatch {
      @Inject(method = "markChunkPendingToSend(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/level/chunk/LevelChunk;)V", at = @At("TAIL"))
      private static void neobridge$watch(ServerPlayer player, LevelChunk chunk, CallbackInfo ci) {
         EventHooks.fireChunkWatch(player, chunk, player.serverLevel());
      }

      @Inject(method = "dropChunk", at = @At("HEAD"))
      private static void neobridge$unwatch(ServerPlayer player, ChunkPos pos, CallbackInfo ci) {
         EventHooks.fireChunkUnWatch(player, pos, player.serverLevel());
      }
   }

   @Mixin(PlayerChunkSender.class)
   public abstract static class ChunkSent {
      @Inject(method = "sendChunk", at = @At("TAIL"))
      private static void neobridge$sent(ServerGamePacketListenerImpl listener, ServerLevel level, LevelChunk chunk, CallbackInfo ci) {
         ((LevelChunkAuxiliaryLightManager)((IBlockGetterExtension)chunk).getAuxLightManager(chunk.getPos())).neobridge$sendTo(listener.player);
         EventHooks.fireChunkSent(listener.player, chunk, level);
      }
   }

   @Mixin(BaseFireBlock.class)
   public abstract static class Portals {
      @ModifyExpressionValue(
         method = "onPlace",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/portal/PortalShape;findEmptyPortalShape(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction$Axis;)Ljava/util/Optional;")
      )
      private Optional<PortalShape> neobridge$portal(Optional<PortalShape> shape, @Local(argsOnly = true) Level level, @Local(argsOnly = true) BlockPos pos) {
         return EventHooks.onTrySpawnPortal(level, pos, shape);
      }
   }

   @Mixin(LivingEntity.class)
   public abstract static class Healing {
      @ModifyVariable(method = "heal", at = @At("HEAD"), argsOnly = true)
      private float neobridge$heal(float amount) {
         return EventHooks.onLivingHeal((LivingEntity)(Object)this, amount);
      }
   }

   @Mixin(Commands.class)
   public abstract static class CommandRun {
      @WrapMethod(method = "performCommand")
      private void neobridge$command(ParseResults<CommandSourceStack> parse, String command, Operation<Void> original) {
         CommandEvent event = NeoForge.EVENT_BUS.post(new CommandEvent(parse));
         if (!event.isCanceled()) {
            original.call(event.getParseResults(), command);
         } else if (event.getException() != null) {
            parse.getContext().getSource().sendFailure(Component.literal(net.minecraft.Util.describeError(event.getException())));
            dev.neobridge.NeoBridge.LOG.error("Um mod parou o comando /{} com um erro", command, event.getException());
         }
      }
   }

   @Mixin(PlayerList.class)
   public abstract static class Permissions {
      @Inject(method = "op", at = @At("HEAD"), cancellable = true)
      private void neobridge$op(GameProfile profile, CallbackInfo ci) {
         PlayerList self = (PlayerList)(Object)this;
         if (EventHooks.onPermissionChanged(profile, self.getServer().getOperatorUserPermissionLevel(), self)) {
            ci.cancel();
         }
      }

      @Inject(method = "deop", at = @At("HEAD"), cancellable = true)
      private void neobridge$deop(GameProfile profile, CallbackInfo ci) {
         if (EventHooks.onPermissionChanged(profile, 0, (PlayerList)(Object)this)) {
            ci.cancel();
         }
      }

      /** No fim, como no NeoForge: o JOIN do Fabric vem antes de o jogador estar na lista e no mundo. */
      @Inject(method = "placeNewPlayer", at = @At("TAIL"))
      private void neobridge$loggedIn(
         net.minecraft.network.Connection connection, net.minecraft.server.level.ServerPlayer player, net.minecraft.server.network.CommonListenerCookie cookie, CallbackInfo ci
      ) {
         net.neoforged.neoforge.common.UsernameCache.setUsername(player.getUUID(), player.getGameProfile().getName());
         net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent(player));
      }
   }

   @Mixin(AxeItem.class)
   public abstract static class Axes {
      @WrapOperation(
         method = "useOn",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/AxeItem;evaluateNewBlockState(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/block/state/BlockState;)Ljava/util/Optional;")
      )
      private Optional<BlockState> neobridge$strip(
         AxeItem self, Level level, BlockPos pos, Player player, BlockState state, Operation<Optional<BlockState>> original, @Local(argsOnly = true) UseOnContext context
      ) {
         for (ItemAbility ability : List.of(ItemAbilities.AXE_STRIP, ItemAbilities.AXE_SCRAPE, ItemAbilities.AXE_WAX_OFF)) {
            BlockState changed = ToolHooks.modified(state, context, ability);
            if (changed == null) {
               return Optional.empty();
            }

            if (changed != state) {
               boolean strip = ability == ItemAbilities.AXE_STRIP;
               boolean scrape = ability == ItemAbilities.AXE_SCRAPE;
               SoundEvent sound = strip ? SoundEvents.AXE_STRIP : scrape ? SoundEvents.AXE_SCRAPE : SoundEvents.AXE_WAX_OFF;
               level.playSound(player, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
               if (!strip) {
                  level.levelEvent(player, scrape ? 3005 : 3004, pos, 0);
               }

               return Optional.of(changed);
            }
         }

         return original.call(self, level, pos, player, state);
      }
   }

   @Mixin(HoeItem.class)
   public abstract static class Hoes {
      @ModifyExpressionValue(method = "useOn", at = @At(value = "INVOKE", target = "Ljava/util/Map;get(Ljava/lang/Object;)Ljava/lang/Object;"))
      private Object neobridge$till(Object vanilla, @Local(argsOnly = true) UseOnContext context) {
         BlockState state = context.getLevel().getBlockState(context.getClickedPos());
         BlockState changed = ToolHooks.modified(state, context, ItemAbilities.HOE_TILL);
         return changed == state ? vanilla : changed == null ? null : Pair.of((java.util.function.Predicate<UseOnContext>)c -> true, HoeItem.changeIntoState(changed));
      }
   }

   @Mixin(ShovelItem.class)
   public abstract static class Shovels {
      @ModifyExpressionValue(method = "useOn", at = @At(value = "INVOKE", target = "Ljava/util/Map;get(Ljava/lang/Object;)Ljava/lang/Object;"))
      private Object neobridge$flatten(Object vanilla, @Local(argsOnly = true) UseOnContext context) {
         BlockState state = context.getLevel().getBlockState(context.getClickedPos());
         BlockState changed = ToolHooks.modified(state, context, ItemAbilities.SHOVEL_FLATTEN);
         return changed == state ? vanilla : changed;
      }
   }
}
