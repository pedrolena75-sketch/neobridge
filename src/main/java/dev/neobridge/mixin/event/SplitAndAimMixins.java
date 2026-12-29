package dev.neobridge.mixin.event;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import dev.neobridge.event.BridgeEventBus;
import dev.neobridge.ext.HoldSpawn;
import dev.neobridge.ext.WeaponAmmo;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.extensions.IBlockStateExtension;
import net.neoforged.neoforge.entity.XpOrbTargetingEvent;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.living.MobSplitEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** MobSplitEvent, LivingGetProjectileEvent, HarvestCheck e XpOrbTargetingEvent, que ninguem lancava. */
public final class SplitAndAimMixins {
   private SplitAndAimMixins() {
   }

   @Mixin(Mob.class)
   public abstract static class Hold implements HoldSpawn {
      @Unique
      private boolean neobridge$hold;

      @Override
      public void neobridge$holdSpawn(boolean hold) {
         this.neobridge$hold = hold;
      }

      @WrapOperation(
         method = "convertTo(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/entity/ConversionParams;Lnet/minecraft/world/entity/EntitySpawnReason;Lnet/minecraft/world/entity/ConversionParams$AfterConversion;)Lnet/minecraft/world/entity/Mob;",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z")
      )
      private boolean neobridge$later(ServerLevel level, Entity mob, Operation<Boolean> original) {
         return this.neobridge$hold || original.call(level, mob);
      }
   }

   @Mixin(Slime.class)
   public abstract static class Split {
      @WrapOperation(
         method = "remove",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/Slime;convertTo(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/entity/ConversionParams;Lnet/minecraft/world/entity/EntitySpawnReason;Lnet/minecraft/world/entity/ConversionParams$AfterConversion;)Lnet/minecraft/world/entity/Mob;")
      )
      private Mob neobridge$child(
         Slime self, EntityType<?> type, ConversionParams params, EntitySpawnReason reason, ConversionParams.AfterConversion<?> after, Operation<Mob> original,
         @Share("children") LocalRef<List<Mob>> children
      ) {
         if (!BridgeEventBus.heard(MobSplitEvent.class)) {
            return original.call(self, type, params, reason, after);
         }

         ((HoldSpawn)this).neobridge$holdSpawn(true);
         try {
            Mob child = original.call(self, type, params, reason, after);
            if (children.get() == null) {
               children.set(new ArrayList<>());
            }

            if (child != null) {
               children.get().add(child);
            }

            return child;
         } finally {
            ((HoldSpawn)this).neobridge$holdSpawn(false);
         }
      }

      @Inject(method = "remove", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;remove(Lnet/minecraft/world/entity/Entity$RemovalReason;)V"))
      private void neobridge$split(Entity.RemovalReason reason, CallbackInfo ci, @Share("children") LocalRef<List<Mob>> children) {
         Slime self = (Slime)(Object)this;
         if (children.get() != null && !EventHooks.onMobSplit(self, children.get()).isCanceled()) {
            children.get().forEach(self.level()::addFreshEntity);
         }
      }
   }

   @Mixin(ProjectileWeaponItem.class)
   public abstract static class Weapons implements WeaponAmmo {
   }

   @Mixin(LivingEntity.class)
   public abstract static class LivingAmmo {
      @ModifyReturnValue(method = "getProjectile", at = @At("RETURN"))
      private ItemStack neobridge$ammo(ItemStack ammo, ItemStack weapon) {
         return CommonHooks.getProjectile((LivingEntity)(Object)this, weapon, ammo);
      }
   }

   @Mixin(Monster.class)
   public abstract static class MonsterAmmo {
      @WrapOperation(method = "getProjectile", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ProjectileWeaponItem;getSupportedHeldProjectiles()Ljava/util/function/Predicate;"))
      private Predicate<ItemStack> neobridge$held(ProjectileWeaponItem item, Operation<Predicate<ItemStack>> original, @Local(argsOnly = true) ItemStack weapon) {
         return ((WeaponAmmo)item).getSupportedHeldProjectiles(weapon);
      }

      @ModifyReturnValue(method = "getProjectile", at = @At("RETURN"))
      private ItemStack neobridge$ammo(ItemStack ammo, ItemStack weapon) {
         return CommonHooks.getProjectile((LivingEntity)(Object)this, weapon, ammo);
      }
   }

   @Mixin(Player.class)
   public abstract static class PlayerAmmo {
      @WrapOperation(method = "getProjectile", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ProjectileWeaponItem;getSupportedHeldProjectiles()Ljava/util/function/Predicate;"))
      private Predicate<ItemStack> neobridge$held(ProjectileWeaponItem item, Operation<Predicate<ItemStack>> original, @Local(argsOnly = true) ItemStack weapon) {
         return ((WeaponAmmo)item).getSupportedHeldProjectiles(weapon);
      }

      @WrapOperation(method = "getProjectile", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ProjectileWeaponItem;getAllSupportedProjectiles()Ljava/util/function/Predicate;"))
      private Predicate<ItemStack> neobridge$all(ProjectileWeaponItem item, Operation<Predicate<ItemStack>> original, @Local(argsOnly = true) ItemStack weapon) {
         return ((WeaponAmmo)item).getAllSupportedProjectiles(weapon);
      }

      @ModifyExpressionValue(method = "getProjectile", at = @At(value = "NEW", target = "(Lnet/minecraft/world/level/ItemLike;)Lnet/minecraft/world/item/ItemStack;"))
      private ItemStack neobridge$creative(ItemStack arrow, @Local(argsOnly = true) ItemStack weapon) {
         return ((WeaponAmmo)weapon.getItem()).getDefaultCreativeAmmo((Player)(Object)this, weapon);
      }

      @ModifyReturnValue(method = "getProjectile", at = @At("RETURN"))
      private ItemStack neobridge$ammo(ItemStack ammo, ItemStack weapon) {
         return CommonHooks.getProjectile((LivingEntity)(Object)this, weapon, ammo);
      }
   }

   @Mixin(BlockBehaviour.class)
   public abstract static class HarvestSpeed {
      @WrapOperation(method = "getDestroyProgress", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;hasCorrectToolForDrops(Lnet/minecraft/world/level/block/state/BlockState;)Z"))
      private boolean neobridge$harvest(Player player, BlockState state, Operation<Boolean> original, @Local(argsOnly = true) BlockGetter level, @Local(argsOnly = true) BlockPos pos) {
         return BridgeEventBus.heard(PlayerEvent.HarvestCheck.class) ? EventHooks.doPlayerHarvestCheck(player, state, level, pos) : original.call(player, state);
      }
   }

   @Mixin(ServerPlayerGameMode.class)
   public abstract static class HarvestDrops {
      @Shadow
      protected ServerLevel level;

      @WrapOperation(method = "destroyBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;hasCorrectToolForDrops(Lnet/minecraft/world/level/block/state/BlockState;)Z"))
      private boolean neobridge$harvest(ServerPlayer player, BlockState state, Operation<Boolean> original, @Local(argsOnly = true) BlockPos pos) {
         return ((IBlockStateExtension)state).canHarvestBlock(this.level, pos, player);
      }
   }

   @Mixin(ExperienceOrb.class)
   public abstract static class Orbs {
      @WrapOperation(method = "scanForEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getNearestPlayer(Lnet/minecraft/world/entity/Entity;D)Lnet/minecraft/world/entity/player/Player;"))
      private Player neobridge$follow(Level level, Entity orb, double range, Operation<Player> original) {
         return BridgeEventBus.heard(XpOrbTargetingEvent.class)
            ? NeoForge.EVENT_BUS.post(new XpOrbTargetingEvent((ExperienceOrb)orb, range)).getFollowingPlayer()
            : original.call(level, orb, range);
      }
   }
}
