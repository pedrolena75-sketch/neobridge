package dev.neobridge.mixin.ext;

import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import dev.neobridge.compat.VanillaStatics;
import dev.neobridge.event.BridgeEventBus;
import dev.neobridge.ext.FluidPhysics;
import dev.neobridge.ext.LevelCurve;
import dev.neobridge.ext.LightningDamage;
import dev.neobridge.ext.ModWeapons;
import dev.neobridge.ext.HiddenPack;
import dev.neobridge.ext.RemovedTag;
import dev.neobridge.loot.GlobalLootModifiers;
import dev.neobridge.pack.NeoModPackSource;
import it.unimi.dsi.fastutil.ints.Int2DoubleFunction;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.CrashReportCategory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.resources.HolderSetCodec;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.OverlayMetadataSection;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagEntry;
import net.minecraft.tags.TagLoader;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.behavior.StartAttacking;
import net.minecraft.world.entity.ai.behavior.Swim;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.placement.EnvironmentScanPlacement;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.conditions.ConditionalOps;
import net.neoforged.neoforge.common.extensions.IBlockStateExtension;
import net.neoforged.neoforge.common.extensions.IEntityExtension;
import net.neoforged.neoforge.common.util.AttributeUtil;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.network.IContainerFactory;
import net.neoforged.neoforge.network.connection.ConnectionType;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.holdersets.ICustomHolderSet;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Mais metodos que o NeoForge acrescenta a classes do jogo (vistos um a um contra o jogo do NeoForge). */
public final class MissingMemberMixins {
   private MissingMemberMixins() {
   }

   @Mixin(Entity.class)
   public abstract static class Tracked implements IEntityExtension {
      @Unique
      private boolean neobridge$inLevel;

      @Override
      public boolean isAddedToLevel() {
         return this.neobridge$inLevel;
      }

      @Override
      public void onAddedToLevel() {
         this.neobridge$inLevel = true;
      }

      @Override
      public void onRemovedFromLevel() {
         this.neobridge$inLevel = false;
      }

      @ModifyExpressionValue(method = "thunderHit", at = @At(value = "CONSTANT", args = "floatValue=5.0"))
      private float neobridge$lightning(float damage, @Local(argsOnly = true) LightningBolt bolt) {
         return ((LightningDamage)bolt).getDamage();
      }
   }

   @Mixin(LightningBolt.class)
   public abstract static class Lightning implements LightningDamage {
      @Unique
      private float neobridge$damage = 5.0F;

      public void setDamage(float damage) {
         this.neobridge$damage = damage;
      }

      @Override
      public float getDamage() {
         return this.neobridge$damage;
      }
   }

   @Mixin(MenuType.class)
   public abstract static class Menus<T extends AbstractContainerMenu> {
      @Shadow
      @Final
      private MenuType.MenuSupplier<T> constructor;

      public T create(int windowId, Inventory inventory, RegistryFriendlyByteBuf data) {
         return this.constructor instanceof IContainerFactory<T> factory ? factory.create(windowId, inventory, data) : this.constructor.create(windowId, inventory);
      }
   }

   /** A forca do efeito por nivel dada por uma funcao, em vez de sempre a multiplicar. */
   @Mixin(MobEffect.class)
   public abstract static class Effect {
      @Shadow
      @Final
      private Map<Holder<Attribute>, MobEffect.AttributeTemplate> attributeModifiers;

      public MobEffect addAttributeModifier(Holder<Attribute> attribute, ResourceLocation id, AttributeModifier.Operation operation, Int2DoubleFunction curve) {
         MobEffect.AttributeTemplate template = new MobEffect.AttributeTemplate(id, curve.get(0), operation);
         ((LevelCurve)(Object)template).neobridge$curve(curve);
         this.attributeModifiers.put(attribute, template);
         return (MobEffect)(Object)this;
      }
   }

   @Mixin(MobEffect.AttributeTemplate.class)
   public abstract static class EffectTemplate implements LevelCurve {
      @Unique
      private Int2DoubleFunction neobridge$curve;

      @Override
      public void neobridge$curve(Int2DoubleFunction curve) {
         this.neobridge$curve = curve;
      }

      @ModifyReturnValue(method = "create", at = @At("RETURN"))
      private AttributeModifier neobridge$level(AttributeModifier modifier, int level) {
         return this.neobridge$curve == null ? modifier : new AttributeModifier(modifier.id(), this.neobridge$curve.get(level), modifier.operation());
      }
   }

   @Mixin(AttributeSupplier.Builder.class)
   public abstract static class Attributes {
      @Shadow
      @Final
      private ImmutableMap.Builder<Holder<Attribute>, AttributeInstance> builder;

      public void combine(AttributeSupplier.Builder other) {
         this.builder.putAll(((Attributes)(Object)other).builder.buildKeepingLast());
      }

      public boolean hasAttribute(Holder<Attribute> attribute) {
         return this.builder.buildKeepingLast().containsKey(attribute);
      }
   }

   @Mixin(AbstractHorse.class)
   public abstract static class Horse {
      @Shadow
      protected SimpleContainer inventory;

      public Container getInventory() {
         return this.inventory;
      }
   }

   @Mixin(ServerPlayer.class)
   public abstract static class ListName {
      public void refreshTabListName() {
         ServerPlayer self = (ServerPlayer)(Object)this;
         self.server.getPlayerList().broadcastAll(new ClientboundPlayerInfoUpdatePacket(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_DISPLAY_NAME, self));
      }
   }

   @Mixin(BlockItem.class)
   public abstract static class Placing {
      protected SoundEvent getPlaceSound(BlockState state, Level level, BlockPos pos, Player player) {
         return ((IBlockStateExtension)state).getSoundType(level, pos, player).getPlaceSound();
      }

      @WrapOperation(
         method = "place",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/BlockItem;getPlaceSound(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/sounds/SoundEvent;")
      )
      private SoundEvent neobridge$sound(BlockItem self, BlockState state, Operation<SoundEvent> original, @Local(argsOnly = true) BlockPlaceContext context) {
         SoundEvent vanilla = original.call(self, state);
         SoundEvent modded = this.getPlaceSound(state, context.getLevel(), context.getClickedPos(), context.getPlayer());
         // um mod Fabric (ou um mais antigo) que troque so o metodo do jogo continua a mandar
         return vanilla != state.getSoundType().getPlaceSound() ? vanilla : modded;
      }
   }

   @Mixin(LootTable.class)
   public abstract static class TableId {
      public ResourceLocation getLootTableId() {
         return GlobalLootModifiers.idOf((LootTable)(Object)this);
      }
   }

   @Mixin(LootPool.class)
   public abstract static class Rolls {
      @Shadow
      @Final
      @Mutable
      private NumberProvider rolls;
      @Shadow
      @Final
      @Mutable
      private NumberProvider bonusRolls;

      public void setRolls(NumberProvider rolls) {
         this.rolls = rolls;
      }

      public void setBonusRolls(NumberProvider rolls) {
         this.bonusRolls = rolls;
      }
   }

   @Mixin(CrashReportCategory.class)
   public abstract static class CrashTrace {
      @Shadow
      private StackTraceElement[] stackTrace;

      public void applyStackTrace(Throwable throwable) {
         this.stackTrace = throwable.getStackTrace();
      }

      public void setStackTrace(StackTraceElement[] trace) {
         this.stackTrace = trace;
      }
   }

   @Mixin(MobSpawnSettings.class)
   public abstract static class Spawns {
      @Shadow
      @Final
      private Map<MobCategory, WeightedRandomList<MobSpawnSettings.SpawnerData>> spawners;
      @Shadow
      @Final
      private Map<EntityType<?>, MobSpawnSettings.MobSpawnCost> mobSpawnCosts;

      public Set<MobCategory> getSpawnerTypes() {
         return Collections.unmodifiableSet(this.spawners.keySet());
      }

      public Set<EntityType<?>> getEntityTypes() {
         return Collections.unmodifiableSet(this.mobSpawnCosts.keySet());
      }
   }

   @Mixin(ChunkAccess.class)
   public abstract static class ChunkSearch {
      @Shadow
      public abstract void findBlocks(Predicate<BlockState> filter, BiConsumer<BlockPos, BlockState> found);

      public void findBlocks(BiPredicate<BlockState, BlockPos> filter, BiConsumer<BlockPos, BlockState> found) {
         this.findBlocks(state -> true, filter, found);
      }

      public void findBlocks(Predicate<BlockState> rough, BiPredicate<BlockState, BlockPos> fine, BiConsumer<BlockPos, BlockState> found) {
         this.findBlocks(rough, (pos, state) -> {
            if (fine.test(state, pos)) {
               found.accept(pos, state);
            }
         });
      }

      public Level getLevel() {
         return (Object)this instanceof LevelChunk chunk ? chunk.getLevel() : null;
      }
   }

   @Mixin(RegistryFriendlyByteBuf.class)
   public abstract static class ModBuffer {
      public ConnectionType getConnectionType() {
         return ConnectionType.NEOFORGE;
      }
   }

   @Mixin(LevelStorageSource.LevelStorageAccess.class)
   public abstract static class WorldFolder {
      @Shadow
      @Final
      LevelStorageSource.LevelDirectory levelDirectory;

      public Path getWorldDir() {
         return this.levelDirectory.path().getParent();
      }
   }

   /** A agua e a lava a tocarem-se tambem passam pelo FluidPlaceBlockEvent. */
   @Mixin(LiquidBlock.class)
   public abstract static class LiquidTouch {
      @WrapOperation(
         method = "shouldSpreadLiquid",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z")
      )
      private boolean neobridge$event(Level level, BlockPos pos, BlockState state, Operation<Boolean> original) {
         return original.call(level, pos, EventHooks.fireFluidPlaceBlockEvent(level, pos, pos, state));
      }
   }

   /** Os bichos tambem boiam nos fluidos dos mods em que se nada. */
   @Mixin(FloatGoal.class)
   public abstract static class FloatAnywhere {
      @WrapOperation(method = "canUse", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;isInLava()Z"))
      private boolean neobridge$swims(Mob mob, Operation<Boolean> original) {
         return original.call(mob) || FluidPhysics.floats(mob);
      }
   }

   @Mixin(Swim.class)
   public abstract static class SwimAnywhere {
      @WrapOperation(method = "shouldSwim", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;isInLava()Z"))
      private static boolean neobridge$swims(Mob mob, Operation<Boolean> original) {
         return original.call(mob) || FluidPhysics.floats(mob);
      }
   }

   /** LivingChangeTargetEvent dos bichos com cerebro, que escolhem o alvo sem passar por setTarget. */
   @Mixin(StartAttacking.class)
   public abstract static class BrainTarget {
      @WrapOperation(method = "method_47123", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;canAttack(Lnet/minecraft/world/entity/LivingEntity;)Z"))
      private static boolean neobridge$ask(Mob mob, LivingEntity target, Operation<Boolean> original, @Share("target") LocalRef<LivingEntity> chosen) {
         chosen.set(target);
         if (!original.call(mob, target)) {
            return false;
         } else if (!BridgeEventBus.heard(LivingChangeTargetEvent.class)) {
            return true;
         }

         LivingChangeTargetEvent event = NeoForge.EVENT_BUS.post(new LivingChangeTargetEvent(mob, target, LivingChangeTargetEvent.LivingTargetType.BEHAVIOR_TARGET));
         chosen.set(event.getNewAboutToBeSetTarget());
         return !event.isCanceled() && chosen.get() != null;
      }

      @ModifyArg(method = "method_47123", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/behavior/declarative/MemoryAccessor;set(Ljava/lang/Object;)V"))
      private static Object neobridge$chosen(Object target, @Share("target") LocalRef<LivingEntity> chosen) {
         return chosen.get();
      }
   }

   /** As dicas das pocoes mostram os atributos dos mods a maneira deles (percentagens, sim ou nao). */
   @Mixin(PotionContents.class)
   public abstract static class PotionLines {
      @WrapOperation(method = "addPotionTooltip(Ljava/lang/Iterable;Ljava/util/function/Consumer;FF)V", at = @At(value = "INVOKE", target = "Ljava/util/List;isEmpty()Z"))
      private static boolean neobridge$own(List<Pair<Holder<Attribute>, AttributeModifier>> list, Operation<Boolean> original, @Local(argsOnly = true) Consumer<Component> lines) {
         if (!original.call(list)) {
            lines.accept(CommonComponents.EMPTY);
            lines.accept(Component.translatable("potion.whenDrank").withStyle(ChatFormatting.DARK_PURPLE));
            AttributeUtil.addPotionTooltip(list, lines);
         }

         return true;
      }
   }

   /** neoforge:conditions em cada pool e em cada funcao de uma tabela de saque. */
   @Mixin(LootTable.class)
   public abstract static class TableConditions {
      @WrapOperation(method = "method_53274", at = @At(value = "INVOKE", target = "Lcom/mojang/serialization/Codec;listOf()Lcom/mojang/serialization/Codec;", remap = false))
      private static <T> Codec<List<T>> neobridge$conditions(Codec<T> element, Operation<Codec<List<T>>> original) {
         return ConditionalOps.decodeListWithElementConditions(element);
      }
   }

   /** Receitas sem forma maiores do que 3x3, para as mesas grandes dos mods. */
   @Mixin(ShapelessRecipe.Serializer.class)
   public abstract static class BigShapeless {
      @WrapOperation(method = "method_53759", at = @At(value = "INVOKE", target = "Lcom/mojang/serialization/Codec;listOf(II)Lcom/mojang/serialization/Codec;", remap = false))
      private static <T> Codec<List<T>> neobridge$size(Codec<T> element, int min, int max, Operation<Codec<List<T>>> original) {
         // le-se antes de os mods pedirem a sua grelha: o limite so se sabe ao ler cada receita
         return Codec.lazyInitialized(() -> original.call(element, min, Math.max(max, VanillaStatics.craftingSize() * VanillaStatics.craftingSize())));
      }
   }

   @Mixin(EnvironmentScanPlacement.class)
   public abstract static class ScanAnyWay {
      @ModifyExpressionValue(method = "method_39626", at = @At(value = "FIELD", target = "Lnet/minecraft/core/Direction;VERTICAL_CODEC:Lcom/mojang/serialization/Codec;"))
      private static Codec<Direction> neobridge$any(Codec<Direction> vertical) {
         return Direction.CODEC;
      }
   }

   @Mixin(OverlayMetadataSection.class)
   public abstract static class OverlayConditions {
      @WrapOperation(method = "method_52429", at = @At(value = "INVOKE", target = "Lcom/mojang/serialization/Codec;listOf()Lcom/mojang/serialization/Codec;", remap = false))
      private static <T> Codec<List<T>> neobridge$conditions(Codec<T> element, Operation<Codec<List<T>>> original) {
         return ConditionalOps.decodeListWithElementConditions(element);
      }
   }

   @Mixin(Pack.class)
   public abstract static class PackHiding implements HiddenPack {
      @Unique
      private boolean neobridge$hidden;

      @Override
      public boolean neobridge$hidden() {
         return this.neobridge$hidden;
      }

      @Override
      public void neobridge$hide() {
         this.neobridge$hidden = true;
      }
   }

   /** "neoforge:overlays" no pack.mcmeta: pastas a mais que so o NeoForge le. */
   @Mixin(Pack.class)
   public abstract static class PackOverlays {
      @ModifyExpressionValue(method = "readPackMetadata", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/packs/repository/Pack$ResourcesSupplier;openPrimary(Lnet/minecraft/server/packs/PackLocationInfo;)Lnet/minecraft/server/packs/PackResources;"))
      private static PackResources neobridge$pack(PackResources pack, @Share("pack") LocalRef<PackResources> shared) {
         shared.set(pack);
         return pack;
      }

      @ModifyArg(method = "readPackMetadata", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/packs/repository/Pack$Metadata;<init>(Lnet/minecraft/network/chat/Component;Lnet/minecraft/server/packs/repository/PackCompatibility;Lnet/minecraft/world/flag/FeatureFlagSet;Ljava/util/List;)V"), index = 3)
      private static List<String> neobridge$overlays(List<String> overlays, @Local(argsOnly = true) int version, @Share("pack") LocalRef<PackResources> shared) throws IOException {
         OverlayMetadataSection more = shared.get().getMetadataSection(NeoModPackSource.NEOFORGE_OVERLAYS);
         return more == null ? overlays : Stream.concat(overlays.stream(), more.overlaysForVersion(version).stream()).toList();
      }
   }

   @Mixin(TagEntry.class)
   public abstract static class TagRemoval implements RemovedTag {
      @Shadow
      @Final
      private ResourceLocation id;
      @Shadow
      @Final
      private boolean tag;
      @Unique
      private boolean neobridge$removes;

      @Override
      public boolean neobridge$removes() {
         return this.neobridge$removes;
      }

      @Override
      public TagEntry neobridge$asRemoval() {
         TagEntry entry = this.tag ? TagEntry.optionalTag(this.id) : TagEntry.optionalElement(this.id);
         ((TagRemoval)(Object)entry).neobridge$removes = true;
         return entry;
      }
   }

   /** O "remove" dos ficheiros de etiquetas, que o jogo ignora. */
   @Mixin(TagLoader.class)
   public abstract static class TagRemovals<T> {
      @ModifyExpressionValue(method = "load", at = @At(value = "INVOKE", target = "Lcom/google/gson/JsonParser;parseReader(Ljava/io/Reader;)Lcom/google/gson/JsonElement;", remap = false))
      private JsonElement neobridge$json(JsonElement json, @Share("json") LocalRef<JsonElement> file) {
         file.set(json);
         return json;
      }

      @ModifyExpressionValue(method = "load", at = @At(value = "INVOKE", target = "Lnet/minecraft/tags/TagFile;entries()Ljava/util/List;"))
      private List<TagEntry> neobridge$withRemovals(List<TagEntry> entries, @Share("json") LocalRef<JsonElement> file) {
         JsonElement remove = file.get() instanceof JsonObject json ? json.get("remove") : null;
         if (remove == null) {
            return entries;
         }

         List<TagEntry> all = new ArrayList<>(entries);
         TagEntry.CODEC.listOf().parse(JsonOps.INSTANCE, remove).getOrThrow().forEach(entry -> all.add(((RemovedTag)entry).neobridge$asRemoval()));
         return all;
      }

      @ModifyExpressionValue(method = "tryBuildTag", at = @At(value = "NEW", target = "java/util/LinkedHashSet"))
      private LinkedHashSet<T> neobridge$set(LinkedHashSet<T> set, @Share("set") LocalRef<LinkedHashSet<T>> shared) {
         shared.set(set);
         return set;
      }

      @WrapOperation(method = "tryBuildTag", at = @At(value = "INVOKE", target = "Lnet/minecraft/tags/TagEntry;build(Lnet/minecraft/tags/TagEntry$Lookup;Ljava/util/function/Consumer;)Z"))
      private boolean neobridge$remove(TagEntry entry, TagEntry.Lookup<T> lookup, Consumer<T> add, Operation<Boolean> original, @Share("set") LocalRef<LinkedHashSet<T>> set) {
         return original.call(entry, lookup, ((RemovedTag)entry).neobridge$removes() ? (Consumer<T>)set.get()::remove : add);
      }
   }

   /** {"type": "neoforge:any|and|or|not"} nos datapacks, onde o jogo so aceita uma etiqueta ou uma lista. */
   @Mixin(HolderSetCodec.class)
   public abstract static class CustomSets<E> {
      @Shadow
      @Final
      private ResourceKey<? extends Registry<E>> registryKey;
      @Unique
      private Codec<ICustomHolderSet<E>> neobridge$custom;

      @Inject(method = "<init>", at = @At("TAIL"))
      private void neobridge$make(ResourceKey<? extends Registry<E>> key, Codec<Holder<E>> element, boolean onlyList, CallbackInfo ci) {
         this.neobridge$custom = Codec.lazyInitialized(() -> NeoForgeRegistries.HOLDER_SET_TYPES.byNameCodec().dispatch(ICustomHolderSet::type, type -> type.makeCodec(key, element, onlyList)));
      }

      @Inject(method = "decode", at = @At("HEAD"), cancellable = true)
      private <T> void neobridge$read(DynamicOps<T> ops, T value, CallbackInfoReturnable<DataResult<Pair<HolderSet<E>, T>>> cir) {
         if (ops instanceof RegistryOps<T> registry && registry.getter(this.registryKey).isPresent() && ops.get(value, "type").result().isPresent()) {
            DataResult<Pair<ICustomHolderSet<E>, T>> set = this.neobridge$custom.decode(ops, value);
            if (set.isSuccess()) {
               cir.setReturnValue(set.map(p -> p.mapFirst(custom -> custom)));
            }
         }
      }

      @Inject(method = "encode(Lnet/minecraft/core/HolderSet;Lcom/mojang/serialization/DynamicOps;Ljava/lang/Object;)Lcom/mojang/serialization/DataResult;", at = @At("HEAD"), cancellable = true)
      private <T> void neobridge$write(HolderSet<E> set, DynamicOps<T> ops, T prefix, CallbackInfoReturnable<DataResult<T>> cir) {
         if (set instanceof ICustomHolderSet<E> custom && ops instanceof RegistryOps<T> registry) {
            registry.owner(this.registryKey).filter(set::canSerializeIn).ifPresent(owner -> cir.setReturnValue(this.neobridge$custom.encode(custom, ops, prefix)));
         }
      }
   }

   @Mixin(AbstractSkeleton.class)
   public abstract static class SkeletonBow {
      @WrapOperation(method = "reassessWeaponGoal", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"))
      private boolean neobridge$anyBow(ItemStack stack, Item bow, Operation<Boolean> original) {
         return ModWeapons.matches(stack, bow) || original.call(stack, bow);
      }
   }
}
