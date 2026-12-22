package dev.neobridge.mixin.event;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.neobridge.event.BridgeEventBus;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Mob.class)
public abstract class MobTargetMixin {
   @WrapMethod(method = "setTarget")
   private void neobridge$changeTarget(LivingEntity target, Operation<Void> original) {
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (!bus.hasListeners(LivingChangeTargetEvent.class)) {
         original.call(target);
         return;
      }

      LivingChangeTargetEvent event = bus.post(new LivingChangeTargetEvent((Mob)(Object)this, target, LivingChangeTargetEvent.LivingTargetType.MOB_TARGET));
      if (!event.isCanceled()) {
         original.call(event.getNewAboutToBeSetTarget());
      }
   }
}
