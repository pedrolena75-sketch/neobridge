package dev.neobridge.mixin.ext;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.serialization.Codec;
import dev.neobridge.ext.CustomArrows;
import dev.neobridge.ext.FuelUse;
import dev.neobridge.ext.StructureHooks;
import dev.neobridge.ext.ToolHooks;
import dev.neobridge.registry.DataMapLoader;
import it.unimi.dsi.fastutil.objects.ObjectList;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.resource.ModResourcePack;
import net.fabricmc.fabric.impl.resource.loader.ModResourcePackUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.behavior.GiveGiftToHero;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.armadillo.Armadillo;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.FireChargeItem;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CauldronBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.MangrovePropaguleBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SmallDripleafBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.FuelValues;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import net.minecraft.world.level.levelgen.Beardifier;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.functions.SmeltItemFunction;
import net.neoforged.neoforge.common.IShearable;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.extensions.IBlockExtension;
import net.neoforged.neoforge.common.extensions.IBlockStateExtension;
import net.neoforged.neoforge.common.extensions.IFluidExtension;
import net.neoforged.neoforge.common.extensions.IItemStackExtension;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.common.world.PieceBeardifierModifier;
import net.neoforged.neoforge.fluids.FluidInteractionRegistry;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.datamaps.builtin.BiomeVillagerType;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;
import net.neoforged.neoforge.registries.datamaps.builtin.ParrotImitation;
import net.neoforged.neoforge.registries.datamaps.builtin.RaidHeroGift;
import net.neoforged.neoforge.registries.datamaps.builtin.VibrationFrequency;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Regras do mundo em que o NeoForge pergunta ao mod e o jogo so conhece as suas coisas. */
public final class WorldRuleMixins {
   private WorldRuleMixins() {
   }

   /** As reacoes dos fluidos dos mods (FluidInteractionRegistry), depois das do jogo. */
   @Mixin(LiquidBlock.class)
   public abstract static class Liquids {
      @ModifyReturnValue(method = "shouldSpreadLiquid", at = @At("RETURN"))
      private boolean neobridge$react(boolean spread, Level level, BlockPos pos, BlockState state) {
         return spread && !FluidInteractionRegistry.canInteract(level, pos);
      }
   }

   @Mixin(ExplosionDamageCalculator.class)
   public abstract static class Blast {
      @WrapOperation(method = "getBlockExplosionResistance", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;getExplosionResistance()F"))
      private float neobridge$resistance(
         Block block, Operation<Float> original, @Local(argsOnly = true) Explosion explosion, @Local(argsOnly = true) BlockGetter level,
         @Local(argsOnly = true) BlockPos pos, @Local(argsOnly = true) BlockState state
      ) {
         return ((IBlockStateExtension)state).getExplosionResistance(level, pos, explosion);
      }
   }

   @Mixin(LivingEntity.class)
   public abstract static class Climb {
      @ModifyReturnValue(method = "trapdoorUsableAsLadder", at = @At("RETURN"))
      private boolean neobridge$trapdoor(boolean ladder, BlockPos pos, BlockState trapdoor) {
         if (ladder || !trapdoor.getValue(TrapDoorBlock.OPEN)) {
            return ladder;
         }

         Level level = ((LivingEntity)(Object)this).level();
         BlockState below = level.getBlockState(pos.below());
         return ((IBlockExtension)below.getBlock()).makesOpenTrapdoorAboveClimbable(below, level, pos.below(), trapdoor);
      }
   }

   @Mixin(AbstractSkeleton.class)
   public abstract static class Archers {
      @WrapOperation(method = "reassessWeaponGoal", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"))
      private boolean neobridge$bow(ItemStack stack, Item item, Operation<Boolean> original) {
         return original.call(stack, item) || item == Items.BOW && stack.getItem() instanceof BowItem;
      }

      @ModifyExpressionValue(
         method = "performRangedAttack",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/AbstractSkeleton;getArrow(Lnet/minecraft/world/item/ItemStack;FLnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/entity/projectile/AbstractArrow;")
      )
      private AbstractArrow neobridge$arrow(AbstractArrow arrow, @Local(ordinal = 0) ItemStack weapon, @Local(ordinal = 1) ItemStack ammo) {
         return weapon.getItem() instanceof ProjectileWeaponItem item ? ((CustomArrows)item).customArrow(arrow, ammo, weapon) : arrow;
      }

      @ModifyReturnValue(method = "canFireProjectileWeapon", at = @At("RETURN"))
      private boolean neobridge$usable(boolean usable, ProjectileWeaponItem weapon) {
         return usable || weapon.builtInRegistryHolder().is(Tags.Items.SKELETON_USABLE_BOWS);
      }
   }

   @Mixin(Pillager.class)
   public abstract static class Pillagers {
      @ModifyReturnValue(method = "canFireProjectileWeapon", at = @At("RETURN"))
      private boolean neobridge$usable(boolean usable, ProjectileWeaponItem weapon) {
         return usable || weapon.builtInRegistryHolder().is(Tags.Items.PILLAGER_USABLE_CROSSBOWS);
      }
   }

   @Mixin(Piglin.class)
   public abstract static class Piglins {
      @ModifyReturnValue(method = "canFireProjectileWeapon", at = @At("RETURN"))
      private boolean neobridge$usable(boolean usable, ProjectileWeaponItem weapon) {
         return usable || weapon.builtInRegistryHolder().is(Tags.Items.PIGLIN_USABLE_CROSSBOWS);
      }
   }

   @Mixin(ShulkerBoxBlockEntity.class)
   public abstract static class Shulkers {
      @ModifyReturnValue(method = "canPlaceItemThroughFace", at = @At("RETURN"))
      private boolean neobridge$fits(boolean fits, int slot, ItemStack stack, Direction side) {
         return fits && stack.getItem().canFitInsideContainerItems();
      }
   }

   @Mixin(MangrovePropaguleBlock.class)
   public abstract static class Mangrove {
      @ModifyReturnValue(method = "canSurvive", at = @At("RETURN"))
      private boolean neobridge$soil(boolean survives, BlockState state, LevelReader level, BlockPos pos) {
         if (!state.getValue(MangrovePropaguleBlock.HANGING)) {
            return survives;
         }

         TriState soil = ((IBlockStateExtension)level.getBlockState(pos.above())).canSustainPlant(level, pos.above(), Direction.DOWN, state);
         return soil.isDefault() ? survives : soil.isTrue();
      }
   }

   @Mixin(SmallDripleafBlock.class)
   public abstract static class Dripleaf {
      @ModifyReturnValue(method = "canSurvive", at = @At("RETURN"))
      private boolean neobridge$soil(boolean survives, BlockState state, LevelReader level, BlockPos pos) {
         if (state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER) {
            return survives;
         }

         TriState soil = ((IBlockStateExtension)level.getBlockState(pos.below())).canSustainPlant(level, pos.below(), Direction.UP, state);
         return soil.isDefault() ? survives : soil.isTrue();
      }
   }

   @Mixin(FireBlock.class)
   public abstract static class Fires {
      public boolean canCatchFire(BlockGetter level, BlockPos pos, Direction face) {
         return ((IBlockStateExtension)level.getBlockState(pos)).isFlammable(level, pos, face);
      }

      @ModifyReturnValue(method = "isValidFireLocation", at = @At("RETURN"))
      private boolean neobridge$near(boolean valid, BlockGetter level, BlockPos pos) {
         if (!valid) {
            for (Direction direction : Direction.values()) {
               if (this.canCatchFire(level, pos.relative(direction), direction.getOpposite())) {
                  return true;
               }
            }
         }

         return valid;
      }
   }

   @Mixin(AbstractFurnaceBlockEntity.class)
   public abstract static class Furnaces {
      @Unique
      private RecipeType<?> neobridge$type;

      @Inject(method = "<init>", at = @At("RETURN"))
      private void neobridge$keepType(CallbackInfo ci, @Local(argsOnly = true) RecipeType<?> type) {
         this.neobridge$type = type;
      }

      @WrapOperation(method = "getBurnDuration", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/FuelValues;burnDuration(Lnet/minecraft/world/item/ItemStack;)I"))
      private int neobridge$burn(FuelValues fuels, ItemStack stack, Operation<Integer> original) {
         return FuelUse.with(this.neobridge$type, () -> original.call(fuels, stack));
      }

      @WrapOperation(method = "canPlaceItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/FuelValues;isFuel(Lnet/minecraft/world/item/ItemStack;)Z"))
      private boolean neobridge$isFuel(FuelValues fuels, ItemStack stack, Operation<Boolean> original) {
         return FuelUse.with(this.neobridge$type, () -> original.call(fuels, stack));
      }

      /** Uma receita pode dar mais do que um item: "cabe mais um" passa a "cabem todos". */
      @ModifyExpressionValue(method = "canBurn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getCount()I"))
      private static int neobridge$room(int count, @Local(ordinal = 0) ItemStack result) {
         return count + result.getCount() - 1;
      }

      @WrapOperation(method = "burn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;grow(I)V"))
      private static void neobridge$grow(ItemStack slot, int one, Operation<Void> original, @Local(ordinal = 1) ItemStack result) {
         original.call(slot, result.getCount());
      }
   }

   @Mixin(targets = "net.minecraft.world.item.crafting.AbstractCookingRecipe$Serializer")
   public abstract static class CookingResult {
      @ModifyExpressionValue(method = "method_64665", at = @At(value = "FIELD", target = "Lnet/minecraft/world/item/ItemStack;STRICT_SINGLE_ITEM_CODEC:Lcom/mojang/serialization/Codec;"))
      private static Codec<ItemStack> neobridge$count(Codec<ItemStack> single) {
         return ItemStack.CODEC;
      }
   }

   @Mixin(SmeltItemFunction.class)
   public abstract static class SmeltedLoot {
      @WrapOperation(method = "run", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;copyWithCount(I)Lnet/minecraft/world/item/ItemStack;"))
      private ItemStack neobridge$count(ItemStack result, int count, Operation<ItemStack> original) {
         return original.call(result, count * result.getCount());
      }
   }

   @Mixin(targets = "net.minecraft.world.effect.PoisonMobEffect")
   public abstract static class Poison {
      @ModifyExpressionValue(method = "applyEffectTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/damagesource/DamageSources;magic()Lnet/minecraft/world/damagesource/DamageSource;"))
      private DamageSource neobridge$poison(DamageSource magic, @Local(argsOnly = true) ServerLevel level) {
         return level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).get(NeoForgeMod.POISON_DAMAGE).map(DamageSource::new).orElse(magic);
      }
   }

   @Mixin(Wolf.class)
   public abstract static class Wolves {
      @WrapOperation(method = "mobInteract", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"))
      private boolean neobridge$shears(ItemStack stack, Item item, Operation<Boolean> original) {
         return original.call(stack, item) || item == Items.SHEARS && ((IItemStackExtension)(Object)stack).canPerformAction(ItemAbilities.SHEARS_REMOVE_ARMOR);
      }
   }

   @Mixin(Armadillo.class)
   public abstract static class Armadillos {
      @WrapOperation(method = "mobInteract", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"))
      private boolean neobridge$brush(ItemStack stack, Item item, Operation<Boolean> original) {
         return original.call(stack, item) || item == Items.BRUSH && ((IItemStackExtension)(Object)stack).canPerformAction(ItemAbilities.BRUSH_BRUSH);
      }
   }

   /** Tosquiar as criaturas dos mods que so tem o IShearable do NeoForge. */
   @Mixin(ItemStack.class)
   public abstract static class Shearing {
      @Inject(method = "interactLivingEntity", at = @At("HEAD"), cancellable = true)
      private void neobridge$shear(Player player, LivingEntity mob, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
         ItemStack stack = (ItemStack)(Object)this;
         if (mob instanceof IShearable target && stack.getItem() instanceof ShearsItem && target.isShearable(player, stack, mob.level(), mob.blockPosition())) {
            BlockPos pos = mob.blockPosition();
            List<ItemStack> drops = target.onSheared(player, stack, mob.level(), pos);
            if (mob.level() instanceof ServerLevel level) {
               drops.forEach(drop -> target.spawnShearedDrop(level, pos, drop));
               stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            }

            mob.gameEvent(GameEvent.SHEAR, player);
            cir.setReturnValue(InteractionResult.SUCCESS);
         }
      }
   }

   @Mixin({FlintAndSteelItem.class, FireChargeItem.class})
   public abstract static class Lighters {
      /** Blocos de mods que se acendem (FIRESTARTER_LIGHT); os do jogo seguem o caminho de sempre. */
      @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
      private void neobridge$light(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
         Level level = context.getLevel();
         BlockPos pos = context.getClickedPos();
         BlockState state = level.getBlockState(pos);
         BlockState lit = ToolHooks.modified(state, context, ItemAbilities.FIRESTARTER_LIGHT);
         if (lit == null || lit == state) {
            return;
         }

         ItemStack stack = context.getItemInHand();
         Player player = context.getPlayer();
         boolean flint = (Object)this instanceof FlintAndSteelItem;
         level.playSound(player, pos, flint ? SoundEvents.FLINTANDSTEEL_USE : SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 1.0F, level.getRandom().nextFloat() * 0.4F + 0.8F);
         level.setBlock(pos, lit, 11);
         level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
         if (!flint) {
            stack.shrink(1);
         } else if (player != null) {
            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(context.getHand()));
         }

         cir.setReturnValue(InteractionResult.SUCCESS);
      }
   }

   @Mixin(VibrationSystem.class)
   public interface Vibrations {
      @ModifyReturnValue(method = "getGameEventFrequency(Lnet/minecraft/resources/ResourceKey;)I", at = @At("RETURN"))
      private static int neobridge$frequency(int frequency, ResourceKey<GameEvent> key) {
         VibrationFrequency own = BuiltInRegistries.GAME_EVENT.get(key).map(event -> DataMapLoader.get(NeoForgeDataMaps.VIBRATION_FREQUENCIES, event)).orElse(null);
         return own == null ? frequency : own.frequency();
      }
   }

   @Mixin(VillagerType.class)
   public abstract static class Villagers {
      @Inject(method = "byBiome", at = @At("HEAD"), cancellable = true)
      private static void neobridge$biome(Holder<Biome> biome, CallbackInfoReturnable<VillagerType> cir) {
         BiomeVillagerType own = DataMapLoader.get(NeoForgeDataMaps.VILLAGER_TYPES, biome);
         if (own != null) {
            cir.setReturnValue(own.type());
         }
      }
   }

   @Mixin(GiveGiftToHero.class)
   public abstract static class HeroGifts {
      @ModifyReturnValue(method = "getLootTableToThrow", at = @At("RETURN"))
      private static ResourceKey<LootTable> neobridge$gift(ResourceKey<LootTable> table, Villager villager) {
         RaidHeroGift own = villager.isBaby()
            ? null
            : DataMapLoader.get(NeoForgeDataMaps.RAID_HERO_GIFTS, BuiltInRegistries.VILLAGER_PROFESSION.wrapAsHolder(villager.getVillagerData().getProfession()));
         return own == null ? table : own.lootTable();
      }
   }

   @Mixin(Parrot.class)
   public abstract static class Parrots {
      @ModifyReturnValue(method = "getImitatedSound", at = @At("RETURN"))
      private static SoundEvent neobridge$sound(SoundEvent sound, EntityType<?> type) {
         ParrotImitation own = DataMapLoader.get(NeoForgeDataMaps.PARROT_IMITATIONS, type.builtInRegistryHolder());
         return own == null ? sound : own.sound();
      }

      @ModifyExpressionValue(method = "getAmbient", at = @At(value = "INVOKE", target = "Lcom/google/common/collect/Lists;newArrayList(Ljava/lang/Iterable;)Ljava/util/ArrayList;"))
      private static ArrayList<EntityType<?>> neobridge$ambient(ArrayList<EntityType<?>> types) {
         BuiltInRegistries.ENTITY_TYPE.listElements()
            .filter(type -> !types.contains(type.value()) && DataMapLoader.get(NeoForgeDataMaps.PARROT_IMITATIONS, type) != null)
            .forEach(type -> types.add(type.value()));
         return types;
      }
   }

   @Mixin(targets = "net.minecraft.world.entity.animal.Parrot$1")
   public abstract static class ParrotHears {
      @ModifyReturnValue(method = "test(Lnet/minecraft/world/entity/Mob;)Z", at = @At("RETURN"))
      private boolean neobridge$known(boolean known, Mob mob) {
         return known || mob != null && DataMapLoader.get(NeoForgeDataMaps.PARROT_IMITATIONS, mob.getType().builtInRegistryHolder()) != null;
      }
   }

   /** As receitas e tabelas do NeoForge para o jogo ficam por baixo das dos outros mods, que as podem trocar. */
   @Mixin(value = ModResourcePackUtil.class, remap = false)
   public abstract static class PackOrder {
      @ModifyReturnValue(method = "getModResourcePacks", at = @At("RETURN"), require = 0)
      private static List<ModResourcePack> neobridge$first(List<ModResourcePack> packs) {
         List<ModResourcePack> sorted = new ArrayList<>(packs);
         sorted.sort(java.util.Comparator.comparing(pack -> !pack.getFabricModMetadata().getId().equals("neobridge")));
         return sorted;
      }
   }

   @Mixin(StructureProcessor.class)
   public abstract static class Processors implements StructureHooks.Processor {
   }

   @Mixin(StructureTemplate.class)
   public abstract static class Templates {
      @Shadow
      @Final
      private List<StructureTemplate.StructureEntityInfo> entityInfoList;

      @WrapOperation(
         method = "processBlockInfos(Lnet/minecraft/world/level/ServerLevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructurePlaceSettings;Ljava/util/List;)Ljava/util/List;",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureProcessor;processBlock(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplate$StructureBlockInfo;Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplate$StructureBlockInfo;Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructurePlaceSettings;)Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplate$StructureBlockInfo;")
      )
      private static StructureTemplate.StructureBlockInfo neobridge$process(
         StructureProcessor processor, LevelReader level, BlockPos offset, BlockPos pos, StructureTemplate.StructureBlockInfo original,
         StructureTemplate.StructureBlockInfo current, StructurePlaceSettings settings, Operation<StructureTemplate.StructureBlockInfo> call
      ) {
         return ((StructureHooks.Processor)processor).process(level, offset, pos, original, current, settings, StructureHooks.TEMPLATE.get());
      }

      /** A versao do NeoForge, com o modelo: e nela que injetam os mixins dos mods (o Structure Gel). */
      private static List<StructureTemplate.StructureBlockInfo> processBlockInfos(
         ServerLevelAccessor level, BlockPos offset, BlockPos pos, StructurePlaceSettings settings, List<StructureTemplate.StructureBlockInfo> blocks,
         StructureTemplate template
      ) {
         return StructureHooks.CALL.get().call(level, offset, pos, settings, blocks);
      }

      @WrapOperation(
         method = "placeInWorld",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplate;processBlockInfos(Lnet/minecraft/world/level/ServerLevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructurePlaceSettings;Ljava/util/List;)Ljava/util/List;")
      )
      private List<StructureTemplate.StructureBlockInfo> neobridge$template(
         ServerLevelAccessor level, BlockPos offset, BlockPos pos, StructurePlaceSettings settings, List<StructureTemplate.StructureBlockInfo> blocks,
         Operation<List<StructureTemplate.StructureBlockInfo>> original
      ) {
         StructureTemplate before = StructureHooks.TEMPLATE.get();
         Operation<List<StructureTemplate.StructureBlockInfo>> call = StructureHooks.CALL.get();
         StructureHooks.TEMPLATE.set((StructureTemplate)(Object)this);
         StructureHooks.CALL.set(original);
         try {
            return processBlockInfos(level, offset, pos, settings, blocks, (StructureTemplate)(Object)this);
         } finally {
            StructureHooks.CALL.set(call);
            StructureHooks.TEMPLATE.set(before);
         }
      }

      @WrapOperation(
         method = "placeInWorld",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplate;placeEntities(Lnet/minecraft/world/level/ServerLevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Mirror;Lnet/minecraft/world/level/block/Rotation;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/levelgen/structure/BoundingBox;Z)V")
      )
      private void neobridge$entities(
         StructureTemplate self, ServerLevelAccessor level, BlockPos offset, Mirror mirror, Rotation rotation, BlockPos pivot, BoundingBox box, boolean finalize,
         Operation<Void> original, @Local(argsOnly = true) StructurePlaceSettings settings
      ) {
         if (settings.getProcessors().isEmpty()) {
            original.call(self, level, offset, mirror, rotation, pivot, box, finalize);
         } else {
            StructureHooks.placeEntities(self, level, offset, settings, this.entityInfoList);
         }
      }
   }

   @Mixin(Beardifier.class)
   public abstract static class Beards {
      /** Pecas de mods que dizem elas como o terreno se molda (PieceBeardifierModifier). */
      @WrapOperation(method = "method_42694", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/levelgen/structure/StructurePiece;isCloseToChunk(Lnet/minecraft/world/level/ChunkPos;I)Z"))
      private static boolean neobridge$own(
         StructurePiece piece, ChunkPos chunk, int range, Operation<Boolean> original, @Local(argsOnly = true, ordinal = 0) ObjectList<Beardifier.Rigid> rigid
      ) {
         boolean close = original.call(piece, chunk, range);
         if (close && piece instanceof PieceBeardifierModifier own) {
            if (own.getTerrainAdjustment() != TerrainAdjustment.NONE) {
               rigid.add(new Beardifier.Rigid(own.getBeardifierBox(), own.getTerrainAdjustment(), own.getGroundLevelDelta()));
            }

            return false;
         }

         return close;
      }
   }

   @Mixin(CauldronBlock.class)
   public abstract static class Cauldrons {
      @Inject(method = "receiveStalactiteDrip", at = @At("HEAD"), cancellable = true)
      private void neobridge$drip(BlockState state, Level level, BlockPos pos, Fluid fluid, CallbackInfo ci) {
         if (((IFluidExtension)fluid).getFluidType().handleCauldronDrip(fluid, level, pos)) {
            ci.cancel();
         }
      }
   }

   @Mixin(PointedDripstoneBlock.class)
   public abstract static class Dripstone {
      @Shadow
      private static boolean isStalactiteStartPos(BlockState state, LevelReader level, BlockPos pos) {
         throw new AssertionError();
      }

      @Shadow
      private static BlockPos findTip(BlockState state, LevelAccessor level, BlockPos pos, int length, boolean merge) {
         throw new AssertionError();
      }

      @Shadow
      private static BlockPos findFillableCauldronBelowStalactiteTip(Level level, BlockPos pos, Fluid fluid) {
         throw new AssertionError();
      }

      @ModifyReturnValue(method = "canFillCauldron", at = @At("RETURN"))
      private static boolean neobridge$fills(boolean fills, Fluid fluid) {
         return fills || ((IFluidExtension)fluid).getFluidType().getDripInfo() != null;
      }

      /** Os fluidos dos mods que pingam (addDripstoneDripping); a agua e a lava seguem o caminho do jogo. */
      @Inject(method = "maybeTransferFluid", at = @At("HEAD"))
      private static void neobridge$drip(BlockState state, ServerLevel level, BlockPos pos, float chance, CallbackInfo ci) {
         if (!isStalactiteStartPos(state, level, pos)) {
            return;
         }

         Fluid fluid = PointedDripstoneBlock.getCauldronFillFluidType(level, pos);
         FluidType.DripstoneDripInfo info = ((IFluidExtension)fluid).getFluidType().getDripInfo();
         BlockPos tip = info == null || chance >= info.chance() ? null : findTip(state, level, pos, 11, false);
         BlockPos cauldron = tip == null ? null : findFillableCauldronBelowStalactiteTip(level, tip, fluid);
         if (cauldron != null) {
            level.levelEvent(1504, tip, 0);
            level.scheduleTick(cauldron, level.getBlockState(cauldron).getBlock(), 50 + tip.getY() - cauldron.getY());
         }
      }
   }
}
