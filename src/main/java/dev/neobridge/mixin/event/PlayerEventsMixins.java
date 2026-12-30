package dev.neobridge.mixin.event;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.datafixers.util.Either;
import dev.neobridge.event.BridgeEventBus;
import dev.neobridge.ext.BehaviourOverrides;
import dev.neobridge.ext.GrindstoneExt;
import dev.neobridge.ext.ItemEnchantmentsExt;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.io.File;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.ToIntFunction;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.CriterionProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.server.players.PlayerList;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.stats.StatsCounter;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Unit;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.PhantomSpawner;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.PlayerDataStorage;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.extensions.IItemExtension;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.GrindstoneEvent;
import net.neoforged.neoforge.event.StatAwardEvent;
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;
import net.neoforged.neoforge.event.entity.player.ClientInformationUpdatedEvent;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.entity.player.ItemFishedEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerSpawnPhantomsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerXpEvent;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Eventos do jogador e dos seus menus que a Fabric API nao tem, nos sitios em que o NeoForge os dispara. */
public final class PlayerEventsMixins {
   private PlayerEventsMixins() {
   }

   @Mixin(PlayerAdvancements.class)
   public abstract static class Advancements {
      @Shadow
      private ServerPlayer player;

      @WrapOperation(method = {"award", "revoke"}, at = @At(value = "INVOKE", target = "Ljava/util/Set;add(Ljava/lang/Object;)Z"))
      private boolean neobridge$progressed(
         Set<Object> changed, Object holder, Operation<Boolean> original, @Local(argsOnly = true) String criterion, @Local AdvancementProgress progress
      ) {
         boolean added = original.call(changed, holder);
         CriterionProgress state = progress.getCriterion(criterion);
         EventHooks.onAdvancementProgressedEvent(
            this.player, (AdvancementHolder)holder, progress, criterion,
            state != null && state.isDone() ? AdvancementEvent.AdvancementProgressEvent.ProgressType.GRANT : AdvancementEvent.AdvancementProgressEvent.ProgressType.REVOKE
         );
         return added;
      }

      @WrapOperation(method = "award", at = @At(value = "INVOKE", target = "Ljava/util/Optional;ifPresent(Ljava/util/function/Consumer;)V"))
      private void neobridge$earned(Optional<Object> display, Consumer<Object> announce, Operation<Void> original, @Local(argsOnly = true) AdvancementHolder holder) {
         original.call(display, announce);
         if (display.isPresent()) {
            EventHooks.onAdvancementEarnedEvent(this.player, holder);
         }
      }
   }

   @Mixin(Player.class)
   public abstract static class Players {
      @Unique
      private Component neobridge$displayName;

      @Inject(method = "stopSleepInBed", at = @At("HEAD"))
      private void neobridge$wakeUp(boolean wakeImmediately, boolean updateLevel, CallbackInfo ci) {
         EventHooks.onPlayerWakeup((Player)(Object)this, wakeImmediately, updateLevel);
      }

      @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;isDay()Z"))
      private boolean neobridge$keepSleeping(boolean day) {
         return !EventHooks.canEntityContinueSleeping((Player)(Object)this, day ? Player.BedSleepingProblem.NOT_POSSIBLE_NOW : null);
      }

      @Inject(method = "causeFallDamage", at = @At("HEAD"))
      private void neobridge$flyableFall(float distance, float multiplier, DamageSource source, CallbackInfoReturnable<Boolean> cir) {
         Player self = (Player)(Object)this;
         if (self.getAbilities().mayfly) {
            EventHooks.onPlayerFall(self, distance, multiplier);
         }
      }

      @WrapMethod(method = "giveExperiencePoints")
      private void neobridge$xp(int amount, Operation<Void> original) {
         PlayerXpEvent.XpChange event = new PlayerXpEvent.XpChange((Player)(Object)this, amount);
         if (!NeoForge.EVENT_BUS.post(event).isCanceled()) {
            original.call(event.getAmount());
         }
      }

      @WrapMethod(method = "giveExperienceLevels")
      private void neobridge$xpLevels(int levels, Operation<Void> original) {
         PlayerXpEvent.LevelChange event = new PlayerXpEvent.LevelChange((Player)(Object)this, levels);
         if (!NeoForge.EVENT_BUS.post(event).isCanceled()) {
            original.call(event.getLevels());
         }
      }

      /** Guardado como no NeoForge: o nome so volta a ser pedido aos mods num jogador novo (entrar, renascer). */
      @ModifyExpressionValue(
         method = "getDisplayName",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getName()Lnet/minecraft/network/chat/Component;")
      )
      private Component neobridge$name(Component name) {
         if (!BridgeEventBus.heard(PlayerEvent.NameFormat.class)) {
            return name;
         }

         if (this.neobridge$displayName == null) {
            this.neobridge$displayName = EventHooks.getPlayerDisplayName((Player)(Object)this, name);
         }

         return this.neobridge$displayName;
      }

      public void refreshDisplayName() {
         this.neobridge$displayName = null;
      }

      @ModifyVariable(method = "attack", at = @At("STORE"), index = 9)
      private boolean neobridge$critical(boolean critical, @Local(argsOnly = true) Entity target, @Share("critico") LocalFloatRef multiplier) {
         CriticalHitEvent event = CommonHooks.fireCriticalHit((Player)(Object)this, target, critical, critical ? 1.5F : 1.0F);
         multiplier.set(event.getDamageMultiplier());
         return event.isCriticalHit();
      }

      @ModifyExpressionValue(method = "attack", at = @At(value = "CONSTANT", args = "floatValue=1.5"))
      private float neobridge$criticalDamage(float vanilla, @Share("critico") LocalFloatRef multiplier) {
         return multiplier.get();
      }

      @ModifyVariable(
         method = "attack",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getDeltaMovement()Lnet/minecraft/world/phys/Vec3;", ordinal = 0),
         index = 11
      )
      private boolean neobridge$sweep(boolean sweep, @Local(argsOnly = true) Entity target) {
         return CommonHooks.fireSweepAttack((Player)(Object)this, target, sweep).isSweeping();
      }
   }

   @Mixin(ServerPlayer.class)
   public abstract static class ServerPlayers {
      @Shadow
      @Final
      public ServerPlayerGameMode gameMode;
      @Unique
      private boolean neobridge$askingBed;

      @Inject(method = "setRespawnPosition", at = @At("HEAD"), cancellable = true)
      private void neobridge$setSpawn(ResourceKey<Level> dimension, @Nullable BlockPos pos, float angle, boolean forced, boolean message, CallbackInfo ci) {
         if (EventHooks.onPlayerSpawnSet((ServerPlayer)(Object)this, pos == null ? Level.OVERWORLD : dimension, pos, forced)) {
            ci.cancel();
         }
      }

      @WrapMethod(method = "setGameMode")
      private boolean neobridge$gameMode(GameType type, Operation<Boolean> original) {
         GameType chosen = CommonHooks.onChangeGameType((ServerPlayer)(Object)this, this.gameMode.getGameModeForPlayer(), type);
         return chosen != null && original.call(chosen);
      }

      @ModifyReturnValue(method = "getTabListDisplayName", at = @At("RETURN"))
      private Component neobridge$tabName(Component name) {
         return name == null && BridgeEventBus.heard(PlayerEvent.TabListNameFormat.class) ? EventHooks.getPlayerTabListDisplayName((ServerPlayer)(Object)this) : name;
      }

      @Inject(
         method = "teleport(Lnet/minecraft/world/level/portal/TeleportTransition;)Lnet/minecraft/server/level/ServerPlayer;",
         at = @At("HEAD"),
         cancellable = true
      )
      private void neobridge$travel(TeleportTransition transition, CallbackInfoReturnable<ServerPlayer> cir) {
         if (!CommonHooks.onTravelToDimension((ServerPlayer)(Object)this, transition.newLevel().dimension())) {
            cir.setReturnValue(null);
         }
      }

      @WrapMethod(method = "updateOptions")
      private void neobridge$options(ClientInformation information, Operation<Void> original) {
         ServerPlayer self = (ServerPlayer)(Object)this;
         ClientInformation old = self.clientInformation();
         original.call(information);
         NeoForge.EVENT_BUS.post(new ClientInformationUpdatedEvent(self, old, information));
      }

      /** O jogo decide primeiro (sem deitar ninguem), os mods podem mudar a resposta, e so depois o jogador se deita. */
      @WrapMethod(method = "startSleepInBed")
      private Either<Player.BedSleepingProblem, Unit> neobridge$sleep(BlockPos pos, Operation<Either<Player.BedSleepingProblem, Unit>> original) {
         ServerPlayer self = (ServerPlayer)(Object)this;
         if (!BridgeEventBus.heard(CanPlayerSleepEvent.class)
            && !BridgeEventBus.heard(net.neoforged.neoforge.event.entity.player.PlayerSleepInBedEvent.class)
            && !BridgeEventBus.heard(net.neoforged.neoforge.event.entity.player.SleepingTimeCheckEvent.class)) {
            return original.call(pos);
         }

         Either<Player.BedSleepingProblem, Unit> answer = Either.right(Unit.INSTANCE);
         if (self.level().getBlockState(pos).hasProperty(HorizontalDirectionalBlock.FACING)) {
            this.neobridge$askingBed = true;
            try {
               answer = original.call(pos);
            } finally {
               this.neobridge$askingBed = false;
            }
         }

         answer = EventHooks.canPlayerStartSleeping(self, pos, answer);
         if (answer.left().isPresent()) {
            return answer;
         }

         self.startSleeping(pos);
         self.sleepCounter = 0;
         self.awardStat(Stats.SLEEP_IN_BED);
         CriteriaTriggers.SLEPT_IN_BED.trigger(self);
         if (!self.serverLevel().canSleepThroughNights()) {
            self.displayClientMessage(Component.translatable("sleep.not_possible"), true);
         }

         self.serverLevel().updateSleepingPlayerList();
         return answer;
      }

      @Inject(
         method = "startSleepInBed",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;startSleepInBed(Lnet/minecraft/core/BlockPos;)Lcom/mojang/datafixers/util/Either;"),
         cancellable = true
      )
      private void neobridge$onlyAsking(BlockPos pos, CallbackInfoReturnable<Either<Player.BedSleepingProblem, Unit>> cir) {
         if (this.neobridge$askingBed) {
            cir.setReturnValue(Either.right(Unit.INSTANCE));
         }
      }
   }

   @Mixin(PlayerList.class)
   public abstract static class Respawns {
      @Shadow
      @Final
      private MinecraftServer server;

      @ModifyExpressionValue(
         method = "respawn",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;findRespawnPositionAndUseSpawnBlock(ZLnet/minecraft/world/level/portal/TeleportTransition$PostTeleportTransition;)Lnet/minecraft/world/level/portal/TeleportTransition;")
      )
      private TeleportTransition neobridge$respawnPosition(
         TeleportTransition transition, @Local(argsOnly = true) ServerPlayer player, @Local(argsOnly = true) boolean fromEndFight
      ) {
         return EventHooks.firePlayerRespawnPositionEvent(player, transition, fromEndFight).getTeleportTransition();
      }

      @ModifyReturnValue(method = "load", at = @At("RETURN"))
      private Optional<CompoundTag> neobridge$loaded(Optional<CompoundTag> data, @Local(argsOnly = true) ServerPlayer player) {
         if (data.isPresent()) {
            EventHooks.firePlayerLoadingEvent(player, this.server.getWorldPath(LevelResource.PLAYER_DATA_DIR).toFile(), player.getStringUUID());
         }

         return data;
      }
   }

   @Mixin(PlayerDataStorage.class)
   public abstract static class Saves {
      @Shadow
      @Final
      private File playerDir;

      @Inject(
         method = "save",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/Util;safeReplaceFile(Ljava/nio/file/Path;Ljava/nio/file/Path;Ljava/nio/file/Path;)V", shift = At.Shift.AFTER)
      )
      private void neobridge$saved(Player player, CallbackInfo ci) {
         EventHooks.firePlayerSavingEvent(player, this.playerDir, player.getStringUUID());
      }
   }

   @Mixin(StatsCounter.class)
   public abstract static class StatAwards {
      @WrapOperation(method = "setValue", at = @At(value = "INVOKE", target = "Lit/unimi/dsi/fastutil/objects/Object2IntMap;put(Ljava/lang/Object;I)I"))
      private int neobridge$award(Object2IntMap<Object> stats, Object stat, int value, Operation<Integer> original, @Local(argsOnly = true) Player player) {
         if (!BridgeEventBus.heard(StatAwardEvent.class)) {
            return original.call(stats, stat, value);
         }

         StatAwardEvent event = EventHooks.onStatAward(player, (Stat<?>)stat, value);
         return event.isCanceled() ? value : original.call(stats, event.getStat(), event.getValue());
      }
   }

   @Mixin(EnchantmentMenu.class)
   public abstract static class Enchanting {
      @Shadow
      @Final
      private Container enchantSlots;

      @WrapOperation(
         method = "method_17411",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;getEnchantmentCost(Lnet/minecraft/util/RandomSource;IILnet/minecraft/world/item/ItemStack;)I")
      )
      private int neobridge$cost(
         RandomSource random, int row, int power, ItemStack stack, Operation<Integer> original, @Local(argsOnly = true) Level level, @Local(argsOnly = true) BlockPos pos
      ) {
         int cost = original.call(random, row, power, stack);
         return EventHooks.onEnchantmentLevelSet(level, pos, row, power, stack, cost < row + 1 ? 0 : cost);
      }

      @ModifyExpressionValue(
         method = "method_17410",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/EnchantmentMenu;getEnchantmentList(Lnet/minecraft/core/RegistryAccess;Lnet/minecraft/world/item/ItemStack;II)Ljava/util/List;")
      )
      private List<EnchantmentInstance> neobridge$chosen(List<EnchantmentInstance> chosen, @Share("encantos") LocalRef<List<EnchantmentInstance>> enchantments) {
         enchantments.set(chosen);
         return chosen;
      }

      /** applyEnchantments: ha itens que se transformam ao serem encantados, como o livro do jogo. */
      @WrapOperation(method = "method_17410", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z", ordinal = 0))
      private boolean neobridge$transform(
         ItemStack stack, Item book, Operation<Boolean> original, @Local(ordinal = 2) LocalRef<ItemStack> result,
         @Share("encantos") LocalRef<List<EnchantmentInstance>> enchantments, @Share("encantado") LocalBooleanRef applied
      ) {
         applied.set(BehaviourOverrides.APPLY_ENCHANTMENTS.in(stack.getItem()));
         if (!applied.get()) {
            return original.call(stack, book);
         }

         result.set(((IItemExtension)stack.getItem()).applyEnchantments(stack, enchantments.get()));
         this.enchantSlots.setItem(0, result.get());
         return false;
      }

      @ModifyExpressionValue(method = "method_17410", at = @At(value = "INVOKE", target = "Ljava/util/List;iterator()Ljava/util/Iterator;"))
      private Iterator<EnchantmentInstance> neobridge$already(Iterator<EnchantmentInstance> each, @Share("encantado") LocalBooleanRef applied) {
         return applied.get() ? Collections.emptyIterator() : each;
      }

      @Inject(
         method = "method_17410",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;awardStat(Lnet/minecraft/resources/ResourceLocation;)V")
      )
      private void neobridge$enchanted(
         CallbackInfo ci, @Local(argsOnly = true) Player player, @Share("encantos") LocalRef<List<EnchantmentInstance>> enchantments
      ) {
         CommonHooks.onPlayerEnchantItem(player, this.enchantSlots.getItem(0), enchantments.get());
      }
   }

   @Mixin(EnchantmentHelper.class)
   public abstract static class EnchantmentLevels {
      /** O item (e depois os mods) podem dar ou tirar encantamentos sem os ter escritos no item. */
      @ModifyReturnValue(method = "getItemEnchantmentLevel", at = @At("RETURN"))
      private static int neobridge$level(int level, @Local(argsOnly = true) Holder<Enchantment> enchantment, @Local(argsOnly = true) ItemStack stack) {
         if (ItemEnchantmentsExt.asksForItself(stack.getItem())) {
            level = ((IItemExtension)stack.getItem()).getEnchantmentLevel(stack, enchantment);
         }

         return BridgeEventBus.heard(GetEnchantmentLevelEvent.class) ? EventHooks.getEnchantmentLevelSpecific(level, stack, enchantment) : level;
      }

      @ModifyExpressionValue(
         method = "runIterationOnItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/enchantment/EnchantmentHelper$EnchantmentVisitor;)V",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getOrDefault(Lnet/minecraft/core/component/DataComponentType;Ljava/lang/Object;)Ljava/lang/Object;")
      )
      private static Object neobridge$all(Object enchantments, @Local(argsOnly = true) ItemStack stack) {
         return ItemEnchantmentsExt.all((ItemEnchantments)enchantments, stack);
      }

      @ModifyExpressionValue(
         method = "runIterationOnItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/EquipmentSlot;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/enchantment/EnchantmentHelper$EnchantmentInSlotVisitor;)V",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;get(Lnet/minecraft/core/component/DataComponentType;)Ljava/lang/Object;")
      )
      private static Object neobridge$allInSlot(Object enchantments, @Local(argsOnly = true) ItemStack stack) {
         return ItemEnchantmentsExt.all(enchantments == null ? ItemEnchantments.EMPTY : (ItemEnchantments)enchantments, stack);
      }
   }

   @Mixin(BrewingStandBlockEntity.class)
   public abstract static class Brewing {
      @Inject(method = "doBrew", at = @At("HEAD"), cancellable = true)
      private static void neobridge$tryBrew(Level level, BlockPos pos, NonNullList<ItemStack> items, CallbackInfo ci) {
         if (EventHooks.onPotionAttemptBrew(items)) {
            ci.cancel();
         }
      }

      @Inject(method = "doBrew", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"))
      private static void neobridge$brewed(Level level, BlockPos pos, NonNullList<ItemStack> items, CallbackInfo ci) {
         EventHooks.onPotionBrewed(items);
      }
   }

   @Mixin(targets = "net.minecraft.world.inventory.BrewingStandMenu$PotionSlot")
   public abstract static class PotionTaken {
      @Inject(
         method = "onTake",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/advancements/critereon/BrewedPotionTrigger;trigger(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/core/Holder;)V")
      )
      private void neobridge$brewed(Player player, ItemStack stack, CallbackInfo ci) {
         EventHooks.onPlayerBrewedPotion(player, stack);
      }
   }

   @Mixin(AnvilMenu.class)
   public abstract static class AnvilRepair {
      /** O estrago e tirado a sorte num metodo estatico chamado logo a seguir, na mesma thread. */
      @Unique
      private static float neobridge$breakChance = 0.12F;

      @Inject(method = "onTake", at = @At("HEAD"))
      private void neobridge$repaired(Player player, ItemStack output, CallbackInfo ci) {
         AnvilMenu self = (AnvilMenu)(Object)this;
         float chance = CommonHooks.onAnvilRepair(player, output, self.getSlot(0).getItem(), self.getSlot(1).getItem());
         if (!player.level().isClientSide) {
            neobridge$breakChance = chance;
         }
      }

      @ModifyExpressionValue(method = "method_24922", at = @At(value = "CONSTANT", args = "floatValue=0.12"))
      private static float neobridge$chance(float vanilla) {
         return neobridge$breakChance;
      }
   }

   @Mixin(GrindstoneMenu.class)
   public abstract static class Grindstone implements GrindstoneExt {
      @Shadow
      @Final
      private Container resultSlots;
      @Shadow
      @Final
      Container repairSlots;
      @Shadow
      @Final
      private ContainerLevelAccess access;
      @Unique
      private int neobridge$xp = -1;

      @Inject(method = "createResult", at = @At("HEAD"), cancellable = true)
      private void neobridge$placed(CallbackInfo ci) {
         this.neobridge$xp = CommonHooks.onGrindstoneChange(this.repairSlots.getItem(0), this.repairSlots.getItem(1), this.resultSlots, -1);
         if (this.neobridge$xp != Integer.MIN_VALUE) {
            ((GrindstoneMenu)(Object)this).broadcastChanges();
            ci.cancel();
         }
      }

      @Override
      public boolean neobridge$take(ToIntFunction<Level> vanillaXp) {
         return (this.neobridge$xp > -1 || BridgeEventBus.heard(GrindstoneEvent.OnTakeItem.class))
            && CommonHooks.onGrindstoneTake(this.repairSlots, this.access, level -> this.neobridge$xp > -1 ? this.neobridge$xp : vanillaXp.applyAsInt(level));
      }
   }

   @Mixin(targets = "net.minecraft.world.inventory.GrindstoneMenu$4")
   public abstract static class GrindstoneTaken {
      @Shadow
      private int getExperienceAmount(Level level) {
         return 0;
      }

      @Inject(method = "onTake", at = @At("HEAD"), cancellable = true)
      private void neobridge$taken(Player player, ItemStack stack, CallbackInfo ci) {
         if (player.containerMenu instanceof GrindstoneExt menu && menu.neobridge$take(this::getExperienceAmount)) {
            ci.cancel();
         }
      }
   }

   @Mixin(BowItem.class)
   public abstract static class Bows {
      @Inject(
         method = "use",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;hasInfiniteMaterials()Z"),
         cancellable = true
      )
      private void neobridge$nock(
         Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir, @Local ItemStack stack, @Local boolean hasAmmo
      ) {
         InteractionResult result = EventHooks.onArrowNock(stack, level, player, hand, hasAmmo);
         if (result != null) {
            cir.setReturnValue(result);
         }
      }

      /** Forca 0 = o arco nao dispara, que e o que um evento cancelado (-1) pede. */
      @WrapOperation(method = "releaseUsing", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/BowItem;getPowerForTime(I)F"))
      private float neobridge$loose(
         int charge, Operation<Float> original, @Local(argsOnly = true) ItemStack bow, @Local(argsOnly = true) Level level, @Local Player player, @Local(ordinal = 1) ItemStack ammo
      ) {
         int changed = EventHooks.onArrowLoose(bow, level, player, charge, !ammo.isEmpty());
         return changed < 0 ? 0.0F : original.call(changed);
      }
   }

   @Mixin(FishingHook.class)
   public abstract static class Fishing {
      @Inject(
         method = "retrieve",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/advancements/critereon/FishingRodHookedTrigger;trigger(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/projectile/FishingHook;Ljava/util/Collection;)V", ordinal = 1),
         cancellable = true
      )
      private void neobridge$fished(
         ItemStack rod, CallbackInfoReturnable<Integer> cir, @Local List<ItemStack> loot, @Share("pesca") LocalRef<ItemFishedEvent> fished
      ) {
         FishingHook self = (FishingHook)(Object)this;
         ItemFishedEvent event = new ItemFishedEvent(loot, self.onGround() ? 2 : 1, self);
         if (NeoForge.EVENT_BUS.post(event).isCanceled()) {
            self.discard();
            cir.setReturnValue(event.getRodDamage());
         } else {
            fished.set(event);
         }
      }

      @ModifyReturnValue(method = "retrieve", at = @At("RETURN"))
      private int neobridge$rodDamage(int damage, @Share("pesca") LocalRef<ItemFishedEvent> fished) {
         return fished.get() == null ? damage : fished.get().getRodDamage();
      }
   }

   @Mixin(ItemEntity.class)
   public abstract static class PickedUp {
      @WrapOperation(method = "playerTouch", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;add(Lnet/minecraft/world/item/ItemStack;)Z"))
      private boolean neobridge$pickupPost(Inventory inventory, ItemStack stack, Operation<Boolean> original) {
         if (!BridgeEventBus.heard(ItemEntityPickupEvent.Post.class)) {
            return original.call(inventory, stack);
         }

         ItemStack before = stack.copy();
         boolean added = original.call(inventory, stack);
         if (added) {
            EventHooks.fireItemPickupPost((ItemEntity)(Object)this, inventory.player, before);
         }

         return added;
      }
   }

   @Mixin(PhantomSpawner.class)
   public abstract static class Phantoms {
      @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/dimension/DimensionType;hasSkyLight()Z", ordinal = 1))
      private boolean neobridge$ask(
         DimensionType type, Operation<Boolean> original, @Local(argsOnly = true) ServerLevel level, @Local ServerPlayer player, @Share("fantasmas") LocalRef<PlayerSpawnPhantomsEvent> asked
      ) {
         if (!BridgeEventBus.heard(PlayerSpawnPhantomsEvent.class)) {
            return original.call(type);
         }

         PlayerSpawnPhantomsEvent event = EventHooks.firePlayerSpawnPhantoms(player, level, player.blockPosition());
         asked.set(event);
         return !event.shouldSpawnPhantoms(level, player.blockPosition());
      }

      @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;canSeeSky(Lnet/minecraft/core/BlockPos;)Z"))
      private boolean neobridge$denied(boolean sky, @Share("fantasmas") LocalRef<PlayerSpawnPhantomsEvent> asked) {
         return sky && asked.get() == null;
      }

      @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/DifficultyInstance;isHarderThan(F)Z"))
      private boolean neobridge$always(boolean harder, @Share("fantasmas") LocalRef<PlayerSpawnPhantomsEvent> asked) {
         return harder || asked.get() != null && asked.get().getResult() == PlayerSpawnPhantomsEvent.Result.ALLOW;
      }
   }
}
