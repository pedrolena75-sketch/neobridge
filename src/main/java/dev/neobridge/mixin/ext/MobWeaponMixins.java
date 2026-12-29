package dev.neobridge.mixin.ext;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.neobridge.ext.ModWeapons;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.behavior.CrossbowAttack;
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.world.entity.ai.goal.RangedCrossbowAttackGoal;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.CrossbowAttackMob;
import net.minecraft.world.entity.monster.Illusioner;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** As criaturas procuram qualquer arco ou besta, nao so os do jogo. Como no NeoForge, muda quem pergunta e nao o isHolding. */
public final class MobWeaponMixins {
   private MobWeaponMixins() {
   }

   @Mixin(CrossbowAttack.class)
   public abstract static class CrossbowBrain {
      @WrapOperation(method = {"checkExtraStartConditions", "stop"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;isHolding(Lnet/minecraft/world/item/Item;)Z"))
      private boolean neobridge$holds(Mob mob, Item item, Operation<Boolean> original) {
         return ModWeapons.holds(mob, item) || original.call(mob, item);
      }

      @WrapOperation(method = "crossbowAttack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/ProjectileUtil;getWeaponHoldingHand(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/Item;)Lnet/minecraft/world/InteractionHand;"))
      private InteractionHand neobridge$hand(LivingEntity mob, Item item, Operation<InteractionHand> original) {
         return ModWeapons.matches(mob.getMainHandItem(), item) ? InteractionHand.MAIN_HAND : original.call(mob, item);
      }
   }

   @Mixin(RangedBowAttackGoal.class)
   public abstract static class BowGoal {
      @WrapOperation(method = "isHoldingBow", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/Monster;isHolding(Lnet/minecraft/world/item/Item;)Z"))
      private boolean neobridge$holds(Monster mob, Item item, Operation<Boolean> original) {
         return ModWeapons.holds(mob, item) || original.call(mob, item);
      }

      @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/ProjectileUtil;getWeaponHoldingHand(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/Item;)Lnet/minecraft/world/InteractionHand;"))
      private InteractionHand neobridge$hand(LivingEntity mob, Item item, Operation<InteractionHand> original) {
         return ModWeapons.matches(mob.getMainHandItem(), item) ? InteractionHand.MAIN_HAND : original.call(mob, item);
      }
   }

   @Mixin(RangedCrossbowAttackGoal.class)
   public abstract static class CrossbowGoal {
      @WrapOperation(method = "isHoldingCrossbow", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/Monster;isHolding(Lnet/minecraft/world/item/Item;)Z"))
      private boolean neobridge$holds(Monster mob, Item item, Operation<Boolean> original) {
         return ModWeapons.holds(mob, item) || original.call(mob, item);
      }

      @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/ProjectileUtil;getWeaponHoldingHand(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/Item;)Lnet/minecraft/world/InteractionHand;"))
      private InteractionHand neobridge$hand(LivingEntity mob, Item item, Operation<InteractionHand> original) {
         return ModWeapons.matches(mob.getMainHandItem(), item) ? InteractionHand.MAIN_HAND : original.call(mob, item);
      }
   }

   @Mixin(AbstractSkeleton.class)
   public abstract static class SkeletonHand {
      @WrapOperation(method = {"reassessWeaponGoal", "performRangedAttack"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/ProjectileUtil;getWeaponHoldingHand(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/Item;)Lnet/minecraft/world/InteractionHand;"))
      private InteractionHand neobridge$hand(LivingEntity mob, Item item, Operation<InteractionHand> original) {
         return ModWeapons.matches(mob.getMainHandItem(), item) ? InteractionHand.MAIN_HAND : original.call(mob, item);
      }
   }

   @Mixin(Illusioner.class)
   public abstract static class Illusion {
      @WrapOperation(method = "performRangedAttack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/ProjectileUtil;getWeaponHoldingHand(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/Item;)Lnet/minecraft/world/InteractionHand;"))
      private InteractionHand neobridge$hand(LivingEntity mob, Item item, Operation<InteractionHand> original) {
         return ModWeapons.matches(mob.getMainHandItem(), item) ? InteractionHand.MAIN_HAND : original.call(mob, item);
      }
   }

   @Mixin(Piglin.class)
   public abstract static class PiglinPose {
      @WrapOperation(method = "getArmPose", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/piglin/Piglin;isHolding(Lnet/minecraft/world/item/Item;)Z"))
      private boolean neobridge$holds(Piglin mob, Item item, Operation<Boolean> original) {
         return ModWeapons.holds(mob, item) || original.call(mob, item);
      }
   }

   @Mixin(PiglinAi.class)
   public abstract static class PiglinBrain {
      @WrapOperation(method = "hasCrossbow", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isHolding(Lnet/minecraft/world/item/Item;)Z"))
      private static boolean neobridge$holds(LivingEntity mob, Item item, Operation<Boolean> original) {
         return ModWeapons.holds(mob, item) || original.call(mob, item);
      }
   }

   @Mixin(Pillager.class)
   public abstract static class PillagerPose {
      @WrapOperation(method = "getArmPose", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/Pillager;isHolding(Lnet/minecraft/world/item/Item;)Z"))
      private boolean neobridge$holds(Pillager mob, Item item, Operation<Boolean> original) {
         return ModWeapons.holds(mob, item) || original.call(mob, item);
      }
   }

   @Mixin(CrossbowAttackMob.class)
   public interface CrossbowShot {
      @WrapOperation(method = "performCrossbowAttack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/ProjectileUtil;getWeaponHoldingHand(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/Item;)Lnet/minecraft/world/InteractionHand;"))
      private InteractionHand neobridge$hand(LivingEntity mob, Item item, Operation<InteractionHand> original) {
         return ModWeapons.matches(mob.getMainHandItem(), item) ? InteractionHand.MAIN_HAND : original.call(mob, item);
      }
   }
}
