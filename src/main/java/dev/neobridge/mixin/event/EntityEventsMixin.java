package dev.neobridge.mixin.event;

import dev.neobridge.event.BridgeEventBus;
import java.util.Collection;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.extensions.IEntityExtension;
import net.neoforged.neoforge.event.entity.EntityEvent;
import net.neoforged.neoforge.event.entity.EntityInvulnerabilityCheckEvent;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityEventsMixin {
   @Shadow
   private Entity vehicle;

   private static BridgeEventBus neobridge$bus() {
      return (BridgeEventBus)NeoForge.EVENT_BUS;
   }

   private Entity neobridge$self() {
      return (Entity)(Object)this;
   }

   @Inject(method = "<init>", at = @At("TAIL"))
   private void neobridge$constructing(EntityType<?> type, Level level, CallbackInfo ci) {
      if (neobridge$bus().hasListeners(EntityEvent.EntityConstructing.class)) {
         neobridge$bus().post(new EntityEvent.EntityConstructing(this.neobridge$self()));
      }
   }

   /** Drops capturados (LivingDropsEvent): o item entra na colecao em vez de ir para o mundo. */
   @Inject(method = "spawnAtLocation(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/ItemStack;F)Lnet/minecraft/world/entity/item/ItemEntity;", at = @At("HEAD"), cancellable = true)
   private void neobridge$captureDrop(net.minecraft.server.level.ServerLevel level, ItemStack stack, float offsetY, CallbackInfoReturnable<ItemEntity> cir) {
      Collection<ItemEntity> captured = ((IEntityExtension)this).captureDrops();
      if (captured != null && !stack.isEmpty()) {
         Entity self = this.neobridge$self();
         ItemEntity item = new ItemEntity(level, self.getX(), self.getY() + offsetY, self.getZ(), stack);
         item.setDefaultPickUpDelay();
         captured.add(item);
         cir.setReturnValue(item);
      }
   }

   @Inject(method = "startRiding(Lnet/minecraft/world/entity/Entity;Z)Z", at = @At("HEAD"), cancellable = true)
   private void neobridge$mount(Entity vehicle, boolean force, CallbackInfoReturnable<Boolean> cir) {
      if (neobridge$bus().hasListeners(EntityMountEvent.class)
         && neobridge$bus().post(new EntityMountEvent(this.neobridge$self(), vehicle, this.neobridge$self().level(), true)).isCanceled()) {
         cir.setReturnValue(false);
      }
   }

   @Inject(method = "removeVehicle", at = @At("HEAD"), cancellable = true)
   private void neobridge$dismount(CallbackInfo ci) {
      if (this.vehicle != null
         && neobridge$bus().hasListeners(EntityMountEvent.class)
         && neobridge$bus().post(new EntityMountEvent(this.neobridge$self(), this.vehicle, this.neobridge$self().level(), false)).isCanceled()) {
         ci.cancel();
      }
   }

   // o 1.21.4 renomeou o isInvulnerableTo para isInvulnerableToBase (protected final); mesma forma, outro nome
   @Inject(method = "isInvulnerableToBase(Lnet/minecraft/world/damagesource/DamageSource;)Z", at = @At("RETURN"), cancellable = true)
   private void neobridge$invulnerable(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
      if (neobridge$bus().hasListeners(EntityInvulnerabilityCheckEvent.class)) {
         cir.setReturnValue(neobridge$bus().post(new EntityInvulnerabilityCheckEvent(this.neobridge$self(), source, cir.getReturnValueZ())).isInvulnerable());
      }
   }
}
