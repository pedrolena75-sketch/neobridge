package dev.neobridge.mixin.event;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.npc.Villager;
import net.neoforged.neoforge.event.EventHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * LivingConversionEvent: uma criatura que se transforma noutra. Shortcut: o porco e o aldeao atingidos por um raio, a
 * mooshroom tosquiada e o girino que cresce nao passam por aqui; juntar quando um mod precisar.
 */
public final class ConversionMixins {
   private ConversionMixins() {
   }

   @Mixin(Mob.class)
   public abstract static class Done {
      @Inject(method = "convertTo", at = @At("RETURN"))
      private void neobridge$converted(EntityType<?> type, boolean keepEquipment, CallbackInfoReturnable<Mob> cir) {
         if (cir.getReturnValue() != null) {
            EventHooks.onLivingConvert((Mob)(Object)this, cir.getReturnValue());
         }
      }
   }

   @Mixin({Zombie.class, Husk.class})
   public abstract static class Drowning {
      @Inject(method = "doUnderWaterConversion", at = @At("HEAD"), cancellable = true)
      private void neobridge$drowning(CallbackInfo ci) {
         Zombie self = (Zombie)(Object)this;
         if (!EventHooks.canLivingConvert(self, self instanceof Husk ? EntityType.ZOMBIE : EntityType.DROWNED, t -> self.conversionTime = t)) {
            ci.cancel();
         }
      }
   }

   @Mixin(Zombie.class)
   public abstract static class Infecting {
      @WrapOperation(
         method = "killedEntity",
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/npc/Villager;convertTo(Lnet/minecraft/world/entity/EntityType;Z)Lnet/minecraft/world/entity/Mob;"
         )
      )
      private Mob neobridge$infect(Villager villager, EntityType<?> type, boolean keepEquipment, Operation<Mob> original) {
         return EventHooks.canLivingConvert(villager, EntityType.ZOMBIE_VILLAGER, t -> {}) ? original.call(villager, type, keepEquipment) : null;
      }
   }

   @Mixin(Skeleton.class)
   public abstract static class Freezing {
      @Shadow
      private int conversionTime;

      @Inject(method = "doFreezeConversion", at = @At("HEAD"), cancellable = true)
      private void neobridge$freezing(CallbackInfo ci) {
         if (!EventHooks.canLivingConvert((Skeleton)(Object)this, EntityType.STRAY, t -> this.conversionTime = t)) {
            ci.cancel();
         }
      }
   }

   @Mixin(ZombieVillager.class)
   public abstract static class Curing {
      @Shadow
      private int villagerConversionTime;

      @Inject(method = "finishConversion", at = @At("HEAD"), cancellable = true)
      private void neobridge$curing(CallbackInfo ci) {
         if (!EventHooks.canLivingConvert((ZombieVillager)(Object)this, EntityType.VILLAGER, t -> this.villagerConversionTime = t)) {
            ci.cancel();
         }
      }
   }

   /** O som da transformacao vem antes dela: recusar aqui, no limite de tempo, evita-o tambem. */
   @Mixin(AbstractPiglin.class)
   public abstract static class PiglinZombifying {
      @Shadow
      protected int timeInOverworld;

      @ModifyExpressionValue(method = "customServerAiStep", at = @At(value = "CONSTANT", args = "intValue=300"))
      private int neobridge$zombifying(int limit) {
         return this.timeInOverworld > limit
               && !EventHooks.canLivingConvert((AbstractPiglin)(Object)this, EntityType.ZOMBIFIED_PIGLIN, t -> this.timeInOverworld = t)
            ? Integer.MAX_VALUE
            : limit;
      }
   }

   @Mixin(Hoglin.class)
   public abstract static class HoglinZombifying {
      @Shadow
      private int timeInOverworld;

      @ModifyExpressionValue(method = "customServerAiStep", at = @At(value = "CONSTANT", args = "intValue=300"))
      private int neobridge$zombifying(int limit) {
         return this.timeInOverworld > limit
               && !EventHooks.canLivingConvert((Hoglin)(Object)this, EntityType.ZOGLIN, t -> this.timeInOverworld = t)
            ? Integer.MAX_VALUE
            : limit;
      }
   }
}
