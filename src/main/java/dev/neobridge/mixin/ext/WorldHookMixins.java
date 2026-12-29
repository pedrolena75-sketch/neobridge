package dev.neobridge.mixin.ext;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import dev.neobridge.compat.Overrides;
import dev.neobridge.ext.BlockAnswers;
import dev.neobridge.ext.RailShapes;
import net.fabricmc.fabric.api.item.v1.FabricItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MinecartItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BambooSaplingBlock;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.BigDripleafBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.ChorusFlowerBlock;
import net.minecraft.world.level.block.ChorusPlantBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.RailState;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.LavaFluid;
import net.minecraft.world.level.portal.PortalShape;
import net.neoforged.neoforge.common.extensions.IBaseRailBlockExtension;
import net.neoforged.neoforge.common.extensions.IBlockStateExtension;
import net.neoforged.neoforge.common.extensions.IItemExtension;
import net.neoforged.neoforge.common.util.TriState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Perguntas que o NeoForge faz aos blocos e itens dos mods e que o jogo decide sozinho. */
public final class WorldHookMixins {
   private static final String FRICTION = "Lnet/minecraft/world/level/block/Block;getFriction()F";
   private static final String SOUND = "Lnet/minecraft/world/level/block/state/BlockState;getSoundType()Lnet/minecraft/world/level/block/SoundType;";
   private static final String VALUE = "Lnet/minecraft/world/level/block/state/BlockState;getValue(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;";

   private WorldHookMixins() {
   }

   /** A ferramenta nao "salta" na mao quando so muda a energia ou outro dado (shouldCauseReequipAnimation). */
   @Mixin(Item.class)
   public abstract static class Held implements FabricItem {
      @Unique
      private static int neobridge$lastSlot = -1;

      @Override
      public boolean allowComponentsUpdateAnimation(Player player, InteractionHand hand, ItemStack oldStack, ItemStack newStack) {
         boolean slotChanged = false;
         if (hand == InteractionHand.MAIN_HAND) {
            slotChanged = player.getInventory().selected != neobridge$lastSlot;
            neobridge$lastSlot = player.getInventory().selected;
         }

         return !Overrides.has(this, "shouldCauseReequipAnimation") || ((IItemExtension)this).shouldCauseReequipAnimation(oldStack, newStack, slotChanged);
      }

      @Override
      public boolean allowContinuingBlockBreaking(Player player, ItemStack oldStack, ItemStack newStack) {
         return Overrides.has(this, "shouldCauseBlockBreakReset") && !((IItemExtension)this).shouldCauseBlockBreakReset(oldStack, newStack);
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

   /** getFriction com a entidade: o chao que escorrega conforme quem o pisa. */
   @Mixin(LivingEntity.class)
   public abstract static class Walking {
      @WrapOperation(method = "travel", at = @At(value = "INVOKE", target = FRICTION))
      private float neobridge$friction(Block block, Operation<Float> original, @Local BlockPos pos) {
         return BlockAnswers.friction((Entity)(Object)this, pos, block, original);
      }

      @WrapOperation(method = "playBlockFallSound", at = @At(value = "INVOKE", target = SOUND))
      private SoundType neobridge$fallSound(BlockState state, Operation<SoundType> original) {
         LivingEntity self = (LivingEntity)(Object)this;
         return BlockAnswers.sound(state, self.level(), BlockPos.containing(self.getX(), self.getY() - 0.2F, self.getZ()), self, original);
      }
   }

   @Mixin({ItemEntity.class, ExperienceOrb.class})
   public abstract static class Sliding {
      @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = FRICTION))
      private float neobridge$friction(Block block, Operation<Float> original) {
         Entity entity = (Entity)(Object)this;
         return BlockAnswers.friction(entity, entity.getBlockPosBelowThatAffectsMyMovement(), block, original);
      }
   }

   @Mixin(FlyingMob.class)
   public abstract static class Flying {
      @WrapOperation(method = "travel", at = @At(value = "INVOKE", target = FRICTION))
      private float neobridge$friction(Block block, Operation<Float> original) {
         Entity entity = (Entity)(Object)this;
         return BlockAnswers.friction(entity, entity.getBlockPosBelowThatAffectsMyMovement(), block, original);
      }
   }

   @Mixin(Boat.class)
   public abstract static class Boats {
      @WrapOperation(method = "getGroundFriction", at = @At(value = "INVOKE", target = FRICTION))
      private float neobridge$friction(Block block, Operation<Float> original, @Local BlockPos.MutableBlockPos pos) {
         return BlockAnswers.friction((Entity)(Object)this, pos, block, original);
      }
   }

   /** getSoundType com o sitio: as tubagens e molduras do Create soam ao material que levam. */
   @Mixin(Entity.class)
   public abstract static class Steps {
      @WrapOperation(method = {"playStepSound", "playMuffledStepSound", "playCombinationStepSounds"}, at = @At(value = "INVOKE", target = SOUND))
      private SoundType neobridge$stepSound(BlockState state, Operation<SoundType> original) {
         Entity self = (Entity)(Object)this;
         return BlockAnswers.sound(state, self.level(), self.getOnPos(), self, original);
      }
   }

   @Mixin(BlockItem.class)
   public abstract static class Placing {
      @WrapOperation(method = "place", at = @At(value = "INVOKE", target = SOUND))
      private SoundType neobridge$placeSound(BlockState state, Operation<SoundType> original, @Local(argsOnly = true) BlockPlaceContext context) {
         return BlockAnswers.sound(state, context.getLevel(), context.getClickedPos(), context.getPlayer(), original);
      }

      @WrapOperation(
         method = "place",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/BlockItem;getPlaceSound(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/sounds/SoundEvent;")
      )
      private SoundEvent neobridge$placeEvent(BlockItem self, BlockState state, Operation<SoundEvent> original, @Local(argsOnly = true) BlockPlaceContext context) {
         return Overrides.has(state.getBlock(), "getSoundType")
            ? ((IBlockStateExtension)state).getSoundType(context.getLevel(), context.getClickedPos(), context.getPlayer()).getPlaceSound()
            : original.call(self, state);
      }
   }

   /** getRailDirection: carris que respondem conforme o sitio ou o carrinho. */
   @Mixin(AbstractMinecart.class)
   public abstract static class Carts {
      @WrapOperation(method = "moveAlongTrack", at = @At(value = "INVOKE", target = VALUE))
      private Comparable<?> neobridge$shape(BlockState state, Property<?> property, Operation<Comparable<?>> original, @Local(argsOnly = true) BlockPos pos) {
         AbstractMinecart self = (AbstractMinecart)(Object)this;
         return RailShapes.value(state, property, original, self.level(), pos, self);
      }

      @WrapOperation(method = {"getPos", "getPosOffs"}, at = @At(value = "INVOKE", target = VALUE))
      private Comparable<?> neobridge$shapeAt(
         BlockState state, Property<?> property, Operation<Comparable<?>> original, @Local(ordinal = 0) int x, @Local(ordinal = 1) int y, @Local(ordinal = 2) int z
      ) {
         AbstractMinecart self = (AbstractMinecart)(Object)this;
         return RailShapes.value(state, property, original, self.level(), new BlockPos(x, y, z), self);
      }
   }

   @Mixin(MinecartItem.class)
   public abstract static class PlacedCart {
      @WrapOperation(method = "useOn", at = @At(value = "INVOKE", target = VALUE))
      private Comparable<?> neobridge$shape(BlockState state, Property<?> property, Operation<Comparable<?>> original, @Local Level level, @Local BlockPos pos) {
         return RailShapes.value(state, property, original, level, pos, null);
      }
   }

   @Mixin(BaseRailBlock.class)
   public abstract static class RailBlocks {
      @WrapOperation(method = "getShape", at = @At(value = "INVOKE", target = VALUE))
      private Comparable<?> neobridge$outline(
         BlockState state, Property<?> property, Operation<Comparable<?>> original, @Local(argsOnly = true) BlockGetter level, @Local(argsOnly = true) BlockPos pos
      ) {
         return RailShapes.value(state, property, original, level, pos, null);
      }

      @WrapOperation(method = {"neighborChanged", "updateDir", "onRemove"}, at = @At(value = "INVOKE", target = VALUE))
      private Comparable<?> neobridge$shape(
         BlockState state, Property<?> property, Operation<Comparable<?>> original, @Local(argsOnly = true) Level level, @Local(argsOnly = true, ordinal = 0) BlockPos pos
      ) {
         return RailShapes.value(state, property, original, level, pos, null);
      }
   }

   /** Carris que nao sobem (canMakeSlopes) ou que curvam conforme o sitio (isFlexibleRail). Subir um que nao sabe parava o jogo. */
   @Mixin(RailState.class)
   public abstract static class RailStates {
      @Shadow
      @Final
      private Level level;
      @Shadow
      @Final
      private BlockPos pos;
      @Shadow
      @Final
      private BaseRailBlock block;
      @Shadow
      private BlockState state;

      @WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = VALUE))
      private Comparable<?> neobridge$shape(BlockState state, Property<?> property, Operation<Comparable<?>> original) {
         return RailShapes.value(state, property, original, this.level, this.pos, null);
      }

      @WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/BaseRailBlock;isStraight()Z"))
      private boolean neobridge$straight(BaseRailBlock rail, Operation<Boolean> original) {
         return !((IBaseRailBlockExtension)rail).isFlexibleRail(this.state, this.level, this.pos);
      }

      @ModifyExpressionValue(
         method = {"connectTo", "place"},
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/BaseRailBlock;isRail(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)Z")
      )
      private boolean neobridge$slope(boolean rail) {
         return rail && ((IBaseRailBlockExtension)this.block).canMakeSlopes(this.state, this.level, this.pos);
      }
   }

   /** Pedra, obsidiana e basalto que os liquidos fazem: um mod pode por outro bloco (ProjectE). */
   @Mixin(LiquidBlock.class)
   public abstract static class Touching {
      @WrapOperation(
         method = "shouldSpreadLiquid",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z")
      )
      private boolean neobridge$block(Level level, BlockPos pos, BlockState state, Operation<Boolean> original) {
         return original.call(level, pos, BlockAnswers.fluidPlaces(level, pos, pos, state));
      }
   }

   @Mixin(LavaFluid.class)
   public abstract static class Lava {
      @WrapOperation(
         method = "randomTick",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z")
      )
      private boolean neobridge$fire(Level level, BlockPos pos, BlockState fire, Operation<Boolean> original, @Local(argsOnly = true) BlockPos lava) {
         return original.call(level, pos, BlockAnswers.fluidPlaces(level, pos, lava, fire));
      }

      @WrapOperation(
         method = "spreadTo",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/LevelAccessor;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z")
      )
      private boolean neobridge$stone(LevelAccessor level, BlockPos pos, BlockState stone, int flags, Operation<Boolean> original) {
         return original.call(level, pos, BlockAnswers.fluidPlaces(level, pos, pos, stone), flags);
      }
   }

   /** getBeaconColorMultiplier: blocos de mods que pintam o feixe do farol sem serem vidro do jogo. */
   @Mixin(BeaconBlockEntity.class)
   public abstract static class Beam {
      @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getBlock()Lnet/minecraft/world/level/block/Block;"))
      private static Block neobridge$color(
         BlockState state, Operation<Block> original, @Local(argsOnly = true) Level level, @Local(argsOnly = true, ordinal = 0) BlockPos beacon, @Local(ordinal = 1) BlockPos pos,
         @Share("color") LocalRef<Integer> color
      ) {
         Block block = original.call(state);
         color.set(null);
         if (!Overrides.has(block, "getBeaconColorMultiplier")) {
            return block;
         }

         color.set(((IBlockStateExtension)state).getBeaconColorMultiplier(level, pos, beacon));
         return color.get() == null ? Blocks.AIR : Blocks.WHITE_STAINED_GLASS;
      }

      @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/DyeColor;getTextureDiffuseColor()I"))
      private static int neobridge$tint(int vanilla, @Share("color") LocalRef<Integer> color) {
         return color.get() == null ? vanilla : color.get();
      }
   }
}
