package dev.neobridge.mixin.event;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import dev.neobridge.ext.Grief;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Evoker;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** EntityMobGriefingEvent em cada sitio onde o NeoForge o pergunta em vez de ler so a regra do jogo. */
public final class GriefMixins {
   private static final String RULE = "Lnet/minecraft/world/level/GameRules;getBoolean(Lnet/minecraft/world/level/GameRules$Key;)Z";

   private GriefMixins() {
   }

   @Mixin(net.minecraft.world.entity.LivingEntity.class)
   public abstract static class Living {
      @WrapOperation(method = "createWitherRose", at = @At(value = "INVOKE", target = RULE))
      private boolean neobridge$grief(GameRules rules, GameRules.Key<?> key, Operation<Boolean> original) {
         return Grief.ask(original.call(rules, key), key, (Entity)(Object)this);
      }
   }

   @Mixin(net.minecraft.world.entity.Mob.class)
   public abstract static class Mobs {
      @WrapOperation(method = "aiStep", at = @At(value = "INVOKE", target = RULE))
      private boolean neobridge$grief(GameRules rules, GameRules.Key<?> key, Operation<Boolean> original) {
         return Grief.ask(original.call(rules, key), key, (Entity)(Object)this);
      }
   }

   @Mixin(net.minecraft.world.entity.animal.SnowGolem.class)
   public abstract static class Snow {
      @WrapOperation(method = "aiStep", at = @At(value = "INVOKE", target = RULE))
      private boolean neobridge$grief(GameRules rules, GameRules.Key<?> key, Operation<Boolean> original) {
         return Grief.ask(original.call(rules, key), key, (Entity)(Object)this);
      }
   }

   @Mixin(net.minecraft.world.entity.animal.allay.Allay.class)
   public abstract static class Allays {
      @WrapOperation(method = "wantsToPickUp", at = @At(value = "INVOKE", target = RULE))
      private boolean neobridge$grief(GameRules rules, GameRules.Key<?> key, Operation<Boolean> original) {
         return Grief.ask(original.call(rules, key), key, (Entity)(Object)this);
      }
   }

   @Mixin(net.minecraft.world.entity.boss.enderdragon.EnderDragon.class)
   public abstract static class Dragon {
      @WrapOperation(method = "checkWalls", at = @At(value = "INVOKE", target = RULE))
      private boolean neobridge$grief(GameRules rules, GameRules.Key<?> key, Operation<Boolean> original) {
         return Grief.ask(original.call(rules, key), key, (Entity)(Object)this);
      }
   }

   @Mixin(net.minecraft.world.entity.boss.wither.WitherBoss.class)
   public abstract static class Wither {
      @WrapOperation(method = "customServerAiStep", at = @At(value = "INVOKE", target = RULE))
      private boolean neobridge$grief(GameRules rules, GameRules.Key<?> key, Operation<Boolean> original) {
         return Grief.ask(original.call(rules, key), key, (Entity)(Object)this);
      }
   }

   @Mixin(net.minecraft.world.entity.monster.Ravager.class)
   public abstract static class Ravagers {
      @WrapOperation(method = {"aiStep", "roar"}, at = @At(value = "INVOKE", target = RULE))
      private boolean neobridge$grief(GameRules rules, GameRules.Key<?> key, Operation<Boolean> original) {
         return Grief.ask(original.call(rules, key), key, (Entity)(Object)this);
      }
   }

   @Mixin(net.minecraft.world.entity.monster.piglin.Piglin.class)
   public abstract static class Piglins {
      @WrapOperation(method = "wantsToPickUp", at = @At(value = "INVOKE", target = RULE))
      private boolean neobridge$grief(GameRules rules, GameRules.Key<?> key, Operation<Boolean> original) {
         return Grief.ask(original.call(rules, key), key, (Entity)(Object)this);
      }
   }

   @Mixin(net.minecraft.world.entity.projectile.LargeFireball.class)
   public abstract static class BigFireball {
      @WrapOperation(method = "onHit", at = @At(value = "INVOKE", target = RULE))
      private boolean neobridge$grief(GameRules rules, GameRules.Key<?> key, Operation<Boolean> original) {
         return Grief.ask(original.call(rules, key), key, ((Projectile)(Object)this).getOwner());
      }
   }

   @Mixin(net.minecraft.world.entity.projectile.SmallFireball.class)
   public abstract static class Fireball {
      @WrapOperation(method = "onHitBlock", at = @At(value = "INVOKE", target = RULE))
      private boolean neobridge$grief(GameRules rules, GameRules.Key<?> key, Operation<Boolean> original) {
         return Grief.ask(original.call(rules, key), key, ((Projectile)(Object)this).getOwner());
      }
   }

   @Mixin(net.minecraft.world.entity.projectile.Projectile.class)
   public abstract static class Shot {
      @WrapOperation(method = "mayInteract", at = @At(value = "INVOKE", target = RULE))
      private boolean neobridge$grief(GameRules rules, GameRules.Key<?> key, Operation<Boolean> original) {
         return Grief.ask(original.call(rules, key), key, ((Projectile)(Object)this).getOwner());
      }
   }

   @Mixin(net.minecraft.world.entity.ai.goal.BreakDoorGoal.class)
   public abstract static class Door extends net.minecraft.world.entity.ai.goal.DoorInteractGoal {
      protected Door(net.minecraft.world.entity.Mob mob) {
         super(mob);
      }

      @WrapOperation(method = "canUse", at = @At(value = "INVOKE", target = RULE))
      private boolean neobridge$grief(GameRules rules, GameRules.Key<?> key, Operation<Boolean> original) {
         return Grief.ask(original.call(rules, key), key, this.mob);
      }
   }

   @Mixin(net.minecraft.world.entity.ai.goal.EatBlockGoal.class)
   public abstract static class EatGrass {
      @Shadow
      @Final
      private net.minecraft.world.entity.Mob mob;

      @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = RULE))
      private boolean neobridge$grief(GameRules rules, GameRules.Key<?> key, Operation<Boolean> original) {
         return Grief.ask(original.call(rules, key), key, this.mob);
      }
   }

   @Mixin(net.minecraft.world.entity.ai.goal.RemoveBlockGoal.class)
   public abstract static class Remove {
      @Shadow
      @Final
      private net.minecraft.world.entity.Mob removerMob;

      @WrapOperation(method = "canUse", at = @At(value = "INVOKE", target = RULE))
      private boolean neobridge$grief(GameRules rules, GameRules.Key<?> key, Operation<Boolean> original) {
         return Grief.ask(original.call(rules, key), key, this.removerMob);
      }
   }

   @Mixin(targets = "net.minecraft.world.entity.animal.Fox$FoxEatBerriesGoal")
   public abstract static class Berries extends net.minecraft.world.entity.ai.goal.MoveToBlockGoal {
      protected Berries(net.minecraft.world.entity.PathfinderMob mob) {
         super(mob, 0.0, 0);
      }

      @WrapOperation(method = "onReachedTarget", at = @At(value = "INVOKE", target = RULE))
      private boolean neobridge$grief(GameRules rules, GameRules.Key<?> key, Operation<Boolean> original) {
         return Grief.ask(original.call(rules, key), key, this.mob);
      }
   }

   @Mixin(targets = "net.minecraft.world.entity.animal.Rabbit$RaidGardenGoal")
   public abstract static class Garden {
      @Shadow
      @Final
      private net.minecraft.world.entity.animal.Rabbit rabbit;

      @WrapOperation(method = "canUse", at = @At(value = "INVOKE", target = RULE))
      private boolean neobridge$grief(GameRules rules, GameRules.Key<?> key, Operation<Boolean> original) {
         return Grief.ask(original.call(rules, key), key, this.rabbit);
      }
   }

   @Mixin(targets = "net.minecraft.world.entity.monster.EnderMan$EndermanLeaveBlockGoal")
   public abstract static class EnderLeave {
      @Shadow
      @Final
      private net.minecraft.world.entity.monster.EnderMan enderman;

      @WrapOperation(method = "canUse", at = @At(value = "INVOKE", target = RULE))
      private boolean neobridge$grief(GameRules rules, GameRules.Key<?> key, Operation<Boolean> original) {
         return Grief.ask(original.call(rules, key), key, this.enderman);
      }
   }

   @Mixin(targets = "net.minecraft.world.entity.monster.EnderMan$EndermanTakeBlockGoal")
   public abstract static class EnderTake {
      @Shadow
      @Final
      private net.minecraft.world.entity.monster.EnderMan enderman;

      @WrapOperation(method = "canUse", at = @At(value = "INVOKE", target = RULE))
      private boolean neobridge$grief(GameRules rules, GameRules.Key<?> key, Operation<Boolean> original) {
         return Grief.ask(original.call(rules, key), key, this.enderman);
      }
   }

   @Mixin(targets = "net.minecraft.world.entity.monster.Silverfish$SilverfishMergeWithStoneGoal")
   public abstract static class FishMerge extends net.minecraft.world.entity.ai.goal.RandomStrollGoal {
      protected FishMerge(net.minecraft.world.entity.PathfinderMob mob) {
         super(mob, 0.0);
      }

      @WrapOperation(method = "canUse", at = @At(value = "INVOKE", target = RULE))
      private boolean neobridge$grief(GameRules rules, GameRules.Key<?> key, Operation<Boolean> original) {
         return Grief.ask(original.call(rules, key), key, this.mob);
      }
   }

   @Mixin(targets = "net.minecraft.world.entity.monster.Silverfish$SilverfishWakeUpFriendsGoal")
   public abstract static class FishWake {
      @Shadow
      @Final
      private net.minecraft.world.entity.monster.Silverfish silverfish;

      @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = RULE))
      private boolean neobridge$grief(GameRules rules, GameRules.Key<?> key, Operation<Boolean> original) {
         return Grief.ask(original.call(rules, key), key, this.silverfish);
      }
   }

   @Mixin(net.minecraft.world.entity.ai.behavior.HarvestFarmland.class)
   public abstract static class Farmer {
      @WrapOperation(method = "checkExtraStartConditions(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/npc/Villager;)Z", at = @At(value = "INVOKE", target = RULE))
      private boolean neobridge$grief(GameRules rules, GameRules.Key<?> key, Operation<Boolean> original, @Local(argsOnly = true) net.minecraft.world.entity.npc.Villager who) {
         return Grief.ask(original.call(rules, key), key, who);
      }
   }

   @Mixin(net.minecraft.world.level.block.CropBlock.class)
   public abstract static class Crop {
      @WrapOperation(method = "entityInside", at = @At(value = "INVOKE", target = RULE))
      private boolean neobridge$grief(GameRules rules, GameRules.Key<?> key, Operation<Boolean> original, @Local(argsOnly = true) Entity who) {
         return Grief.ask(original.call(rules, key), key, who);
      }
   }

   @Mixin(net.minecraft.world.level.block.FarmBlock.class)
   public abstract static class Farm {
      @WrapOperation(method = "fallOn", at = @At(value = "INVOKE", target = RULE))
      private boolean neobridge$grief(GameRules rules, GameRules.Key<?> key, Operation<Boolean> original, @Local(argsOnly = true) Entity who) {
         return Grief.ask(original.call(rules, key), key, who);
      }
   }

   @Mixin(net.minecraft.world.level.block.TurtleEggBlock.class)
   public abstract static class Eggs {
      @WrapOperation(method = "canDestroyEgg", at = @At(value = "INVOKE", target = RULE))
      private boolean neobridge$grief(GameRules rules, GameRules.Key<?> key, Operation<Boolean> original, @Local(argsOnly = true) Entity who) {
         return Grief.ask(original.call(rules, key), key, who);
      }
   }

   @Mixin(net.minecraft.server.level.ServerLevel.class)
   public abstract static class Blast {
      @WrapOperation(method = "explode", at = @At(value = "INVOKE", target = RULE))
      private boolean neobridge$grief(GameRules rules, GameRules.Key<?> key, Operation<Boolean> original, @Local(argsOnly = true) Entity who) {
         return Grief.ask(original.call(rules, key), key, who);
      }
   }

   /** O objetivo e uma classe de dentro do Evoker: apanha-se o dono quando ele pergunta pelo mundo. */
   @Mixin(targets = "net.minecraft.world.entity.monster.Evoker$EvokerWololoSpellGoal")
   public abstract static class Wololo {
      @WrapOperation(method = "canUse", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/Evoker;level()Lnet/minecraft/world/level/Level;"))
      private Level neobridge$who(Evoker evoker, Operation<Level> original, @Share("who") LocalRef<Evoker> who) {
         who.set(evoker);
         return original.call(evoker);
      }

      @WrapOperation(method = "canUse", at = @At(value = "INVOKE", target = RULE))
      private boolean neobridge$grief(GameRules rules, GameRules.Key<?> key, Operation<Boolean> original, @Share("who") LocalRef<Evoker> who) {
         return Grief.ask(original.call(rules, key), key, who.get());
      }
   }
}
