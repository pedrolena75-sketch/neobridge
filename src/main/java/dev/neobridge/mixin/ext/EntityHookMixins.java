package dev.neobridge.mixin.ext;

import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.neobridge.ext.MenuBridge;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.creaking.Creaking;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractBoat;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.extensions.IMenuProviderExtension;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.extensions.IAbstractBoatExtension;
import net.neoforged.neoforge.common.extensions.IBlockStateExtension;
import net.neoforged.neoforge.common.extensions.IEntityExtension;
import net.neoforged.neoforge.common.extensions.IItemStackExtension;
import net.neoforged.neoforge.common.extensions.IMobEffectExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Perguntas do NeoForge a itens, blocos e criaturas que a vanilla nao faz. */
public final class EntityHookMixins {
   private EntityHookMixins() {
   }
   /** Perguntas do NeoForge ao item na mao e ao bloco onde a criatura esta. */
   @Mixin(LivingEntity.class)
   public abstract static class Living {
      @Shadow
      protected ItemStack useItem;
      @Shadow
      protected int useItemRemaining;

      @Inject(method = "swing(Lnet/minecraft/world/InteractionHand;Z)V", at = @At("HEAD"), cancellable = true)
      private void neobridge$swing(InteractionHand hand, boolean self, CallbackInfo ci) {
         LivingEntity entity = (LivingEntity)(Object)this;
         ItemStack stack = entity.getItemInHand(hand);
         if (!stack.isEmpty() && ((IItemStackExtension)(Object)stack).onEntitySwing(entity, hand)) {
            ci.cancel();
         }
      }

      @Inject(method = "stopUsingItem", at = @At("HEAD"))
      private void neobridge$stopUsing(CallbackInfo ci) {
         LivingEntity entity = (LivingEntity)(Object)this;
         if (entity.isUsingItem() && !this.useItem.isEmpty()) {
            ((IItemStackExtension)(Object)this.useItem).onStopUsing(entity, this.useItemRemaining);
         }
      }

      @WrapOperation(method = "updatingUsingItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isSameItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Z"))
      private boolean neobridge$keepUsing(ItemStack now, ItemStack before, Operation<Boolean> original) {
         return CommonHooks.canContinueUsing(before, now);
      }

      @ModifyReturnValue(method = "canDisableShield", at = @At("RETURN"))
      private boolean neobridge$disableShield(boolean vanilla) {
         LivingEntity entity = (LivingEntity)(Object)this;
         return ((IItemStackExtension)(Object)entity.getMainHandItem()).canDisableShield(this.useItem, entity, entity);
      }

      @WrapOperation(method = "travelInAir", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;getFriction()F"))
      private float neobridge$friction(Block block, Operation<Float> original, @Local BlockPos pos) {
         Entity entity = (Entity)(Object)this;
         return ((IBlockStateExtension)entity.level().getBlockState(pos)).getFriction(entity.level(), pos, entity);
      }

      @WrapOperation(method = "onClimbable", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/tags/TagKey;)Z"))
      private boolean neobridge$ladder(BlockState state, TagKey<Block> climbable, Operation<Boolean> original, @Local LocalRef<BlockPos> pos) {
         LivingEntity entity = (LivingEntity)(Object)this;
         Optional<BlockPos> ladder = CommonHooks.isLivingOnLadder(state, entity.level(), pos.get(), entity);
         ladder.ifPresent(pos::set);
         return ladder.isPresent();
      }

      /** So as camas que nao sao BedBlock: das outras o jogo ja trata. */
      @Inject(method = "startSleeping", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;setPose(Lnet/minecraft/world/entity/Pose;)V"))
      private void neobridge$enterBed(BlockPos pos, CallbackInfo ci, @Local BlockState state) {
         LivingEntity entity = (LivingEntity)(Object)this;
         if (!(state.getBlock() instanceof BedBlock) && ((IBlockStateExtension)state).isBed(entity.level(), pos, entity)) {
            ((IBlockStateExtension)state).setBedOccupied(entity.level(), pos, entity, true);
         }
      }

      @Inject(method = "stopSleeping", at = @At("HEAD"))
      private void neobridge$leaveBed(CallbackInfo ci) {
         LivingEntity entity = (LivingEntity)(Object)this;
         BlockPos pos = entity.getSleepingPos().orElse(null);
         if (pos == null || !entity.level().hasChunkAt(pos)) {
            return;
         }

         BlockState state = entity.level().getBlockState(pos);
         IBlockStateExtension bed = (IBlockStateExtension)state;
         if (!(state.getBlock() instanceof BedBlock) && bed.isBed(entity.level(), pos, entity)) {
            Direction facing = bed.getBedDirection(entity.level(), pos);
            bed.setBedOccupied(entity.level(), pos, entity, false);
            Vec3 up = BedBlock.findStandUpPosition(entity.getType(), entity.level(), pos, facing, entity.getYRot()).orElseGet(() -> Vec3.upFromBottomCenterOf(pos, 1.1));
            entity.setPos(up.x, up.y, up.z);
         }
      }

      @ModifyReturnValue(method = "getBedOrientation", at = @At("RETURN"))
      private Direction neobridge$bedDirection(Direction vanilla) {
         LivingEntity entity = (LivingEntity)(Object)this;
         BlockPos pos = entity.getSleepingPos().orElse(null);
         if (pos == null) {
            return vanilla;
         }

         IBlockStateExtension state = (IBlockStateExtension)entity.level().getBlockState(pos);
         return state.isBed(entity.level(), pos, entity) ? state.getBedDirection(entity.level(), pos) : vanilla;
      }
   }

   /** IItemExtension.isGazeDisguise: capacetes de mods que protegem do olhar do enderman e do creaking. */
   @Mixin(EnderMan.class)
   public abstract static class Gaze {
      @WrapOperation(method = "isBeingStaredBy", at = @At(value = "INVOKE", target = "Ljava/util/function/Predicate;test(Ljava/lang/Object;)Z", remap = false))
      private boolean neobridge$disguise(Predicate<Object> test, Object player, Operation<Boolean> original) {
         return player instanceof Player p
            ? !((IItemStackExtension)(Object)p.getItemBySlot(EquipmentSlot.HEAD)).isGazeDisguise(p, (LivingEntity)(Object)this)
            : original.call(test, player);
      }
   }

   @Mixin(Creaking.class)
   public abstract static class CreakingGaze {
      @WrapOperation(method = "checkCanMove", at = @At(value = "INVOKE", target = "Ljava/util/function/Predicate;test(Ljava/lang/Object;)Z", remap = false))
      private boolean neobridge$disguise(Predicate<Object> test, Object player, Operation<Boolean> original) {
         return player instanceof Player p
            ? !((IItemStackExtension)(Object)p.getItemBySlot(EquipmentSlot.HEAD)).isGazeDisguise(p, (LivingEntity)(Object)this)
            : original.call(test, player);
      }
   }

   /** IBlockExtension.getFriction para o que escorrega no chao. */
   @Mixin({ItemEntity.class, ExperienceOrb.class})
   public abstract static class Sliding {
      @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;getFriction()F"))
      private float neobridge$friction(Block block, Operation<Float> original) {
         Entity entity = (Entity)(Object)this;
         BlockPos pos = entity.getBlockPosBelowThatAffectsMyMovement();
         return ((IBlockStateExtension)entity.level().getBlockState(pos)).getFriction(entity.level(), pos, entity);
      }
   }

   @Mixin(FlyingMob.class)
   public abstract static class Flying {
      @WrapOperation(method = "travel", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;getFriction()F"))
      private float neobridge$friction(Block block, Operation<Float> original) {
         Entity entity = (Entity)(Object)this;
         BlockPos pos = entity.getBlockPosBelowThatAffectsMyMovement();
         return ((IBlockStateExtension)entity.level().getBlockState(pos)).getFriction(entity.level(), pos, entity);
      }
   }

   /** Barcos que andam noutros liquidos (canBoatInFluid). */
   @Mixin(AbstractBoat.class)
   public abstract static class Boats {
      @WrapOperation(method = {"getWaterLevelAbove", "checkInWater", "isUnderwater", "checkFallDamage"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/material/FluidState;is(Lnet/minecraft/tags/TagKey;)Z"))
      private boolean neobridge$fluid(FluidState fluid, TagKey<Fluid> water, Operation<Boolean> original) {
         return ((IAbstractBoatExtension)this).canBoatInFluid(fluid);
      }

      @WrapOperation(method = "getGroundFriction", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;getFriction()F"))
      private float neobridge$friction(Block block, Operation<Float> original, @Local BlockState state, @Local MutableBlockPos pos) {
         Entity entity = (Entity)(Object)this;
         return ((IBlockStateExtension)state).getFriction(entity.level(), pos, entity);
      }
   }

   @Mixin(Mob.class)
   public abstract static class Armor {
      @Inject(method = "aiStep", at = @At("TAIL"))
      private void neobridge$armorTick(CallbackInfo ci) {
         Mob mob = (Mob)(Object)this;
         ItemStack armor = mob.getItemBySlot(EquipmentSlot.BODY);
         if (armor.has(DataComponents.EQUIPPABLE)) {
            ((IItemStackExtension)(Object)armor).onAnimalArmorTick(mob.level(), mob);
         }
      }
   }

   /** Cercas proprias dos mods: a colisao passa para o bloco de cima. */
   @Mixin(Entity.class)
   public abstract static class Tall {
      @WrapOperation(method = "getOnPos(F)Lnet/minecraft/core/BlockPos;", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/tags/TagKey;)Z", ordinal = 1))
      private boolean neobridge$tall(BlockState state, TagKey<Block> walls, Operation<Boolean> original, @Local BlockPos pos) {
         Entity entity = (Entity)(Object)this;
         return original.call(state, walls) || !state.is(BlockTags.FENCES) && ((IBlockStateExtension)state).collisionExtendsVertically(entity.level(), pos, entity);
      }
   }

   @Mixin(NaturalSpawner.class)
   public abstract static class Classification {
      @WrapOperation(method = "createState", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/EntityType;getCategory()Lnet/minecraft/world/entity/MobCategory;"))
      private static MobCategory neobridge$category(EntityType<?> type, Operation<MobCategory> original, @Local Entity entity) {
         return ((IEntityExtension)entity).getClassification(true);
      }
   }

   /** getRespawnPosition: blocos de mods onde se renasce sem serem cama nem ancora. */
   @Mixin(ServerPlayer.class)
   public abstract static class Respawn {
      @Inject(method = "findRespawnAndUseSpawnBlock", at = @At("HEAD"), cancellable = true)
      private static void neobridge$respawn(
         ServerLevel level, BlockPos pos, float angle, boolean forced, boolean keepCharge, CallbackInfoReturnable<Optional<ServerPlayer.RespawnPosAngle>> cir
      ) {
         BlockState state = level.getBlockState(pos);
         if (!forced && !(state.getBlock() instanceof BedBlock) && !(state.getBlock() instanceof RespawnAnchorBlock)) {
            cir.setReturnValue(((IBlockStateExtension)state).getRespawnPosition(EntityType.PLAYER, level, pos, angle));
         }
      }

      /** Dados extra do menu, mesmo antes do pacote que o abre no cliente. */
      @WrapOperation(method = "openMenu", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/MenuProvider;createMenu(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/entity/player/Player;)Lnet/minecraft/world/inventory/AbstractContainerMenu;"))
      private AbstractContainerMenu neobridge$menuData(MenuProvider provider, int id, Inventory inventory, Player player, Operation<AbstractContainerMenu> original) {
         AbstractContainerMenu menu = original.call(provider, id, inventory, player);
         if (menu != null) {
            MenuBridge.sendData((ServerPlayer)player, provider, menu);
         }

         return menu;
      }

      /** Menus que pedem para o cliente nao fechar o anterior: o rato fica onde estava. */
      @WrapOperation(method = "openMenu", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;closeContainer()V"))
      private void neobridge$keepScreen(ServerPlayer player, Operation<Void> original, @Local(argsOnly = true) MenuProvider provider) {
         if (((IMenuProviderExtension)provider).shouldTriggerClientSideContainerClosingOnOpen()) {
            original.call(player);
         } else {
            player.doCloseContainer();
         }
      }
   }

   /** Ordem dos efeitos no ecra (IMobEffectExtension.getSortOrder). */
   @Mixin(MobEffectInstance.class)
   public abstract static class EffectOrder {
      @WrapOperation(method = "compareTo(Lnet/minecraft/world/effect/MobEffectInstance;)I", at = {@At(value = "INVOKE", target = "Lnet/minecraft/world/effect/MobEffect;getColor()I", ordinal = 0), @At(value = "INVOKE", target = "Lnet/minecraft/world/effect/MobEffect;getColor()I", ordinal = 2)})
      private int neobridge$mine(MobEffect effect, Operation<Integer> original) {
         return ((IMobEffectExtension)effect).getSortOrder((MobEffectInstance)(Object)this);
      }

      @WrapOperation(method = "compareTo(Lnet/minecraft/world/effect/MobEffectInstance;)I", at = {@At(value = "INVOKE", target = "Lnet/minecraft/world/effect/MobEffect;getColor()I", ordinal = 1), @At(value = "INVOKE", target = "Lnet/minecraft/world/effect/MobEffect;getColor()I", ordinal = 3)})
      private int neobridge$other(MobEffect effect, Operation<Integer> original, @Local(argsOnly = true) MobEffectInstance other) {
         return ((IMobEffectExtension)effect).getSortOrder(other);
      }
   }
}
