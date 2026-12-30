package dev.neobridge.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.neobridge.event.BridgeEventBus;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({LivingEntity.class})
public abstract class LivingEntityDamageMixin {
   @WrapMethod(
      method = {"hurt"}
   )
   private boolean neobridge$incomingDamage(DamageSource source, float amount, Operation<Boolean> original) {
      LivingEntity self = (LivingEntity)(Object)this;
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (!self.level().isClientSide() && bus.hasListeners(net.neoforged.neoforge.event.entity.living.LivingHurtEvent.class)) {
         amount = dev.neobridge.event.ForgeEventBridge.hurt(self, source, amount);
         if (amount < 0.0F) {
            return false;
         }
      }

      if (!self.level().isClientSide() && bus.hasListeners(LivingIncomingDamageEvent.class)) {
         LivingIncomingDamageEvent event = bus.post(new LivingIncomingDamageEvent(self, new DamageContainer(source, amount)));
         return event.isCanceled() ? false : (Boolean)original.call(new Object[]{source, event.getAmount()});
      } else {
         return (Boolean)original.call(new Object[]{source, amount});
      }
   }
}
