package dev.neobridge.mixin.event;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.neobridge.event.BridgeEventBus;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;
import net.neoforged.neoforge.event.entity.living.LivingDrownEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.LivingUseTotemEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Cura, efeitos, totem, respirar e acabar de usar um item. */
@Mixin(LivingEntity.class)
public abstract class LivingEffectsMixin {
   @Shadow
   @Final
   private Map<Holder<MobEffect>, MobEffectInstance> activeEffects;
   /** O NeoBridge ja tratou do ar deste tick: o vanilla nao volta a encher. */
   @Unique
   private boolean neobridge$airDone;

   @Shadow
   protected abstract int decreaseAirSupply(int air);

   @Shadow
   protected abstract int increaseAirSupply(int air);

   @Shadow
   protected abstract void onEffectRemoved(MobEffectInstance effect);

   @Shadow
   public abstract int getUseItemRemainingTicks();

   @Unique
   private static BridgeEventBus neobridge$gameBus() {
      return (BridgeEventBus)NeoForge.EVENT_BUS;
   }

   @WrapMethod(method = "heal")
   private void neobridge$heal(float amount, Operation<Void> original) {
      if (neobridge$gameBus().hasListeners(LivingHealEvent.class)) {
         LivingHealEvent event = neobridge$gameBus().post(new LivingHealEvent((LivingEntity)(Object)this, amount));
         if (event.isCanceled() || event.getAmount() <= 0.0F) {
            return;
         }

         amount = event.getAmount();
      }

      original.call(amount);
   }

   @WrapOperation(
      method = {
         "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z",
         "forceAddEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)V"
      },
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;canBeAffected(Lnet/minecraft/world/effect/MobEffectInstance;)Z")
   )
   private boolean neobridge$effectApplicable(LivingEntity self, MobEffectInstance effect, Operation<Boolean> original) {
      if (neobridge$gameBus().hasListeners(MobEffectEvent.Applicable.class)) {
         MobEffectEvent.Applicable.Result result = neobridge$gameBus().post(new MobEffectEvent.Applicable(self, effect)).getResult();
         if (result != MobEffectEvent.Applicable.Result.DEFAULT) {
            return result == MobEffectEvent.Applicable.Result.APPLY;
         }
      }

      return original.call(self, effect);
   }

   @Inject(
      method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z",
      at = @At(value = "INVOKE", target = "Ljava/util/Map;get(Ljava/lang/Object;)Ljava/lang/Object;", ordinal = 0)
   )
   private void neobridge$effectAdded(MobEffectInstance effect, Entity source, CallbackInfoReturnable<Boolean> cir) {
      if (neobridge$gameBus().hasListeners(MobEffectEvent.Added.class)) {
         neobridge$gameBus()
            .post(new MobEffectEvent.Added((LivingEntity)(Object)this, this.activeEffects.get(effect.getEffect()), effect, source));
      }
   }

   /** Cancelar o Expired deixa o efeito na entidade: volta a perguntar no tick seguinte. */
   @WrapOperation(
      method = "tickEffects",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/effect/MobEffectInstance;tick(Lnet/minecraft/world/entity/LivingEntity;Ljava/lang/Runnable;)Z")
   )
   private boolean neobridge$effectExpired(MobEffectInstance effect, LivingEntity self, Runnable onUpdate, Operation<Boolean> original) {
      boolean alive = original.call(effect, self, onUpdate);
      return alive
         || !self.level().isClientSide
            && neobridge$gameBus().hasListeners(MobEffectEvent.Expired.class)
            && neobridge$gameBus().post(new MobEffectEvent.Expired(self, effect)).isCanceled();
   }

   @Inject(method = "removeEffect", at = @At("HEAD"), cancellable = true)
   private void neobridge$effectRemoved(Holder<MobEffect> effect, CallbackInfoReturnable<Boolean> cir) {
      if (neobridge$gameBus().hasListeners(MobEffectEvent.Remove.class)
         && neobridge$gameBus().post(new MobEffectEvent.Remove((LivingEntity)(Object)this, effect, null)).isCanceled()) {
         cir.setReturnValue(false);
      }
   }

   /** Como o vanilla, mas cada efeito pode ser poupado por um mod. */
   @WrapMethod(method = "removeAllEffects")
   private boolean neobridge$allEffectsRemoved(Operation<Boolean> original) {
      LivingEntity self = (LivingEntity)(Object)this;
      if (self.level().isClientSide || !neobridge$gameBus().hasListeners(MobEffectEvent.Remove.class)) {
         return original.call();
      }

      boolean any = false;
      Iterator<MobEffectInstance> it = this.activeEffects.values().iterator();
      while (it.hasNext()) {
         MobEffectInstance effect = it.next();
         if (!neobridge$gameBus().post(new MobEffectEvent.Remove(self, effect, null)).isCanceled()) {
            this.onEffectRemoved(effect);
            it.remove();
            any = true;
         }
      }

      return any;
   }

   @WrapOperation(
      method = "checkTotemDeathProtection",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z")
   )
   private boolean neobridge$totem(
      ItemStack stack, Item totem, Operation<Boolean> original, @Local(argsOnly = true) DamageSource source, @Local InteractionHand hand
   ) {
      return original.call(stack, totem)
         && !(neobridge$gameBus().hasListeners(LivingUseTotemEvent.class)
            && neobridge$gameBus().post(new LivingUseTotemEvent((LivingEntity)(Object)this, source, stack, hand)).isCanceled());
   }

   @WrapOperation(
      method = "completeUsingItem",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/item/ItemStack;finishUsingItem(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/item/ItemStack;"
      )
   )
   private ItemStack neobridge$useFinished(ItemStack stack, Level level, LivingEntity self, Operation<ItemStack> original) {
      if (!neobridge$gameBus().hasListeners(LivingEntityUseItemEvent.Finish.class)) {
         return original.call(stack, level, self);
      }

      ItemStack before = stack.copy();
      int left = this.getUseItemRemainingTicks();
      return neobridge$gameBus().post(new LivingEntityUseItemEvent.Finish(self, before, left, original.call(stack, level, self))).getResultStack();
   }

   /**
    * O ar da entidade. Sem mods interessados corre o vanilla; com eles, o tick de ar e feito aqui (o evento decide se
    * respira, quanto gasta e quanto recupera) e o vanilla ve "nao esta debaixo de agua".
    */
   @WrapOperation(
      method = "baseTick",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isEyeInFluid(Lnet/minecraft/tags/TagKey;)Z", ordinal = 0)
   )
   private boolean neobridge$breathe(LivingEntity self, TagKey<Fluid> water, Operation<Boolean> original) {
      boolean inWater = original.call(self, water);
      BridgeEventBus bus = neobridge$gameBus();
      this.neobridge$airDone = bus.hasListeners(LivingBreatheEvent.class) || bus.hasListeners(LivingDrownEvent.class);
      if (!this.neobridge$airDone) {
         return inWater;
      }

      boolean submerged = inWater
         && !self.level().getBlockState(BlockPos.containing(self.getX(), self.getEyeY(), self.getZ())).is(Blocks.BUBBLE_COLUMN);
      boolean immune = submerged
         && (self.canBreatheUnderwater() || MobEffectUtil.hasWaterBreathing(self) || self instanceof Player p && p.getAbilities().invulnerable);
      int air = self.getAirSupply();
      LivingBreatheEvent breath = bus.post(
         new LivingBreatheEvent(self, !submerged || immune, air - this.decreaseAirSupply(air), immune ? 0 : this.increaseAirSupply(air) - air)
      );
      if (breath.canBreathe()) {
         self.setAirSupply(Math.min(self.getAirSupply() + breath.getRefillAirAmount(), self.getMaxAirSupply()));
      } else {
         self.setAirSupply(self.getAirSupply() - breath.getConsumeAirAmount());
         if (self.getAirSupply() <= 0) {
            LivingDrownEvent drown = bus.post(new LivingDrownEvent(self));
            if (!drown.isCanceled() && drown.isDrowning()) {
               self.setAirSupply(0);
               Vec3 speed = self.getDeltaMovement();
               for (int i = 0; i < drown.getBubbleCount(); i++) {
                  self.level()
                     .addParticle(
                        ParticleTypes.BUBBLE,
                        self.getX() + self.getRandom().triangle(0.0, 1.0),
                        self.getY() + self.getRandom().triangle(0.0, 1.0),
                        self.getZ() + self.getRandom().triangle(0.0, 1.0),
                        speed.x,
                        speed.y,
                        speed.z
                     );
               }

               self.hurt(self.damageSources().drown(), drown.getDamageAmount());
            }
         }
      }

      Entity vehicle = self.getVehicle();
      if (submerged && !self.level().isClientSide && vehicle != null && vehicle.dismountsUnderwater()) {
         self.stopRiding();
      }

      return false;
   }

   @WrapOperation(method = "baseTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;increaseAirSupply(I)I"))
   private int neobridge$refill(LivingEntity self, int air, Operation<Integer> original) {
      return this.neobridge$airDone ? air : original.call(self, air);
   }
}
