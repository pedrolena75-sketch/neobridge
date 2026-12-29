package dev.neobridge.mixin.ext;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import dev.neobridge.ext.FluidPhysics;
import it.unimi.dsi.fastutil.objects.Object2DoubleArrayMap;
import it.unimi.dsi.fastutil.objects.Object2DoubleMap;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.vehicle.AbstractBoat;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.common.extensions.IEntityExtension;
import net.neoforged.neoforge.common.extensions.ILivingEntityExtension;
import net.neoforged.neoforge.fluids.FluidType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Os fluidos proprios dos mods passam a ter corpo: anda-se, nada-se, flutua-se e navega-se neles. */
public final class FluidMixins {
   private FluidMixins() {
   }

   @Mixin(Entity.class)
   public abstract static class Entities implements FluidPhysics.Holder {
      @Unique
      private final Object2DoubleMap<FluidType> neobridge$fluids = new Object2DoubleArrayMap<>(0);

      @Override
      public Object2DoubleMap<FluidType> neobridge$fluids() {
         return this.neobridge$fluids;
      }

      @ModifyReturnValue(method = "updateInWaterStateAndDoFluidPushing", at = @At("RETURN"))
      private boolean neobridge$ownFluids(boolean inFluid) {
         Entity self = (Entity)(Object)this;
         if (!FluidType.neobridge$anyOwn() || !FluidPhysics.update(self)) {
            return inFluid;
         }

         if (!(self.getVehicle() instanceof AbstractBoat)) {
            IEntityExtension ext = (IEntityExtension)self;
            float fall = 1.0F;
            boolean extinguishes = false;
            for (FluidType type : this.neobridge$fluids.keySet()) {
               fall = Math.min(fall, ext.getFluidFallDistanceModifier(type));
               extinguishes |= ext.canFluidExtinguish(type);
            }

            self.fallDistance *= fall;
            if (extinguishes) {
               self.clearFire();
            }
         }

         return true;
      }

      @ModifyExpressionValue(method = "updateSwimming", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;isInWater()Z"))
      private boolean neobridge$keepSwimming(boolean water) {
         return water || FluidPhysics.swims((Entity)(Object)this);
      }

      @ModifyExpressionValue(method = "updateSwimming", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;isUnderWater()Z"))
      private boolean neobridge$startSwimming(boolean water) {
         if (water || this.neobridge$fluids.isEmpty()) {
            return water;
         }

         FluidType eyes = ((IEntityExtension)this).getEyeInFluidType();
         return eyes.neobridge$isOwn() && FluidPhysics.swimsIn((Entity)(Object)this, eyes);
      }

      @WrapOperation(method = "updateSwimming", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/material/FluidState;is(Lnet/minecraft/tags/TagKey;)Z"))
      private boolean neobridge$swimHere(FluidState state, TagKey<Fluid> tag, Operation<Boolean> original) {
         return original.call(state, tag) || FluidPhysics.swimsIn((Entity)(Object)this, FluidPhysics.own(state));
      }
   }

   @Mixin(LivingEntity.class)
   public abstract static class Livings {
      @ModifyExpressionValue(method = "travel", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isInWater()Z"))
      private boolean neobridge$travels(boolean water, @Local FluidState state) {
         return water || FluidPhysics.own(state) != null && ((IEntityExtension)this).isInFluidType(state);
      }

      @Inject(method = "travelInFluid", at = @At("HEAD"), cancellable = true)
      private void neobridge$ownMovement(Vec3 input, CallbackInfo ci, @Share("proprio") LocalBooleanRef own) {
         LivingEntity self = (LivingEntity)(Object)this;
         FluidState state = self.level().getFluidState(self.blockPosition());
         if (!self.isInWater() && !self.isInLava() && FluidPhysics.own(state) != null) {
            own.set(true);
            if (((ILivingEntityExtension)self).moveInFluid(state, input, self.getEffectiveGravity())) {
               ci.cancel();
            }
         }
      }

      @ModifyExpressionValue(method = "travelInFluid", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isInWater()Z"))
      private boolean neobridge$likeWater(boolean water, @Share("proprio") LocalBooleanRef own) {
         return water || own.get();
      }

      /** Sem isto qualquer criatura a nadar parava o jogo ("Can't find attribute neoforge:swim_speed"). */
      @Inject(method = "createLivingAttributes", at = @At("RETURN"))
      private static void neobridge$neoforgeAttributes(CallbackInfoReturnable<AttributeSupplier.Builder> cir) {
         cir.getReturnValue().add(NeoForgeMod.SWIM_SPEED).add(NeoForgeMod.NAMETAG_DISTANCE);
      }

      /** O atributo da velocidade de nado do NeoForge, que so conta na agua. */
      @WrapOperation(method = "travelInFluid", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;moveRelative(FLnet/minecraft/world/phys/Vec3;)V", ordinal = 0))
      private void neobridge$swimSpeed(LivingEntity self, float speed, Vec3 input, Operation<Void> original) {
         original.call(self, speed * (float)self.getAttributeValue(NeoForgeMod.SWIM_SPEED), input);
      }

      @org.spongepowered.asm.mixin.injection.ModifyArg(method = "jumpInLiquid", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;add(DDD)Lnet/minecraft/world/phys/Vec3;"), index = 1)
      private double neobridge$riseSpeed(double up) {
         LivingEntity self = (LivingEntity)(Object)this;
         return self.isInWater() ? up * self.getAttributeValue(NeoForgeMod.SWIM_SPEED) : up;
      }

      /** Saltar dentro de um fluido de um mod: sobe por ele, a nao ser que esteja pousado e o fluido seja raso. */
      @ModifyExpressionValue(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isAffectedByFluids()Z"))
      private boolean neobridge$jumps(boolean affected) {
         LivingEntity self = (LivingEntity)(Object)this;
         if (!affected || self.isInWater() || self.isInLava() || ((FluidPhysics.Holder)self).neobridge$fluids().isEmpty()) {
            return affected;
         }

         IEntityExtension ext = (IEntityExtension)self;
         FluidType type = ext.getMaxHeightFluidType();
         if (self.onGround() && ext.getFluidTypeHeight(type) <= self.getFluidJumpThreshold()) {
            return true;
         }

         ((ILivingEntityExtension)self).jumpInFluid(type);
         return false;
      }
   }

   @Mixin(ItemEntity.class)
   public abstract static class Items {
      @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/item/ItemEntity;applyGravity()V"))
      private void neobridge$floats(ItemEntity self, Operation<Void> original) {
         if (!((FluidPhysics.Holder)self).neobridge$fluids().isEmpty()) {
            IEntityExtension ext = (IEntityExtension)self;
            FluidType type = ext.getMaxHeightFluidType();
            if (ext.getFluidTypeHeight(type) > 0.1F) {
               type.setItemMovement(self);
               return;
            }
         }

         original.call(self);
      }
   }

   @Mixin(AbstractBoat.class)
   public abstract static class Boats {
      @WrapOperation(
         method = {"getWaterLevelAbove", "checkInWater", "isUnderwater", "checkFallDamage"},
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/material/FluidState;is(Lnet/minecraft/tags/TagKey;)Z")
      )
      private boolean neobridge$boats(FluidState state, TagKey<Fluid> tag, Operation<Boolean> original) {
         if (original.call(state, tag)) {
            return true;
         }

         FluidType type = FluidPhysics.own(state);
         return type != null && type.supportsBoating(state, (AbstractBoat)(Object)this);
      }
   }
}
