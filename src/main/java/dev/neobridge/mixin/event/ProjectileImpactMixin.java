package dev.neobridge.mixin.event;

import dev.neobridge.event.BridgeEventBus;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Projectile.class)
public abstract class ProjectileImpactMixin {
   @Inject(method = "onHit", at = @At("HEAD"), cancellable = true)
   private void neobridge$impact(HitResult result, CallbackInfo ci) {
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (bus.hasListeners(ProjectileImpactEvent.class) && bus.post(new ProjectileImpactEvent((Projectile)(Object)this, result)).isCanceled()) {
         ci.cancel();
      }
   }
}
