package dev.neobridge.mixin.event;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import dev.neobridge.event.BridgeEventBus;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;
import net.neoforged.neoforge.event.entity.player.PlayerXpEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Experiencia, acordar e golpes criticos do jogador. */
@Mixin(Player.class)
public abstract class PlayerProgressMixin {
   @Unique
   private static BridgeEventBus neobridge$progressBus() {
      return (BridgeEventBus)NeoForge.EVENT_BUS;
   }

   @WrapMethod(method = "giveExperiencePoints")
   private void neobridge$xp(int amount, Operation<Void> original) {
      if (neobridge$progressBus().hasListeners(PlayerXpEvent.XpChange.class)) {
         PlayerXpEvent.XpChange event = neobridge$progressBus().post(new PlayerXpEvent.XpChange((Player)(Object)this, amount));
         if (event.isCanceled()) {
            return;
         }

         amount = event.getAmount();
      }

      original.call(amount);
   }

   @WrapMethod(method = "giveExperienceLevels")
   private void neobridge$levels(int levels, Operation<Void> original) {
      if (neobridge$progressBus().hasListeners(PlayerXpEvent.LevelChange.class)) {
         PlayerXpEvent.LevelChange event = neobridge$progressBus().post(new PlayerXpEvent.LevelChange((Player)(Object)this, levels));
         if (event.isCanceled()) {
            return;
         }

         levels = event.getLevels();
      }

      original.call(levels);
   }

   @Inject(method = "stopSleepInBed", at = @At("HEAD"))
   private void neobridge$wakeUp(boolean immediately, boolean updateLevel, CallbackInfo ci) {
      if (neobridge$progressBus().hasListeners(PlayerWakeUpEvent.class)) {
         neobridge$progressBus().post(new PlayerWakeUpEvent((Player)(Object)this, immediately, updateLevel));
      }
   }

   /** A variavel 9 do attack e o "e um golpe critico" do vanilla. */
   @ModifyVariable(method = "attack", at = @At("STORE"), index = 9)
   private boolean neobridge$critical(
      boolean critical, @Local(argsOnly = true) Entity target, @Share("critico") LocalRef<CriticalHitEvent> event
   ) {
      if (!neobridge$progressBus().hasListeners(CriticalHitEvent.class)) {
         return critical;
      }

      event.set(neobridge$progressBus().post(new CriticalHitEvent((Player)(Object)this, target, critical ? 1.5F : 1.0F, critical)));
      return event.get().isCriticalHit();
   }

   @ModifyExpressionValue(method = "attack", at = @At(value = "CONSTANT", args = "floatValue=1.5"))
   private float neobridge$criticalDamage(float multiplier, @Share("critico") LocalRef<CriticalHitEvent> event) {
      return event.get() == null ? multiplier : event.get().getDamageMultiplier();
   }
}
