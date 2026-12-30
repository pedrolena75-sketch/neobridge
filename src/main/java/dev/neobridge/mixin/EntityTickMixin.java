package dev.neobridge.mixin;

import dev.neobridge.event.BridgeEventBus;
import java.util.function.Consumer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// O NeoForge dispara EntityTickEvent em volta de cada tick de entidade em Level.guardEntityTick.
@Mixin(Level.class)
public abstract class EntityTickMixin {
   @Inject(method = "guardEntityTick", at = @At("HEAD"), cancellable = true)
   private <T extends Entity> void neobridge$entityTickPre(Consumer<T> consumer, T entity, CallbackInfo ci) {
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (bus.hasListeners(EntityTickEvent.Pre.class) && bus.post(new EntityTickEvent.Pre(entity)).isCanceled()) {
         ci.cancel();
      } else if (entity instanceof net.minecraft.world.entity.LivingEntity living
         && bus.hasListeners(net.neoforged.neoforge.event.entity.living.LivingEvent.LivingTickEvent.class)
         && bus.post(new net.neoforged.neoforge.event.entity.living.LivingEvent.LivingTickEvent(living)).isCanceled()) {
         ci.cancel();
      }
   }

   @Inject(method = "guardEntityTick", at = @At("TAIL"))
   private <T extends Entity> void neobridge$entityTickPost(Consumer<T> consumer, T entity, CallbackInfo ci) {
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (bus.hasListeners(EntityTickEvent.Post.class)) {
         bus.post(new EntityTickEvent.Post(entity));
      }
   }
}
