package dev.neobridge.mixin.event;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.neobridge.event.BridgeEventBus;
import java.util.Collection;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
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
   @Shadow
   private EntityDimensions dimensions;
   @Shadow
   private float eyeHeight;

   private static BridgeEventBus neobridge$bus() {
      return (BridgeEventBus)NeoForge.EVENT_BUS;
   }

   private Entity neobridge$self() {
      return (Entity)(Object)this;
   }

   @Inject(method = "<init>", at = @At("TAIL"))
   private void neobridge$constructing(EntityType<?> type, Level level, CallbackInfo ci) {
      if (neobridge$bus().hasListeners(EntityEvent.Size.class)) {
         this.dimensions = neobridge$bus().post(new EntityEvent.Size(this.neobridge$self(), Pose.STANDING, this.dimensions)).getNewSize();
         this.eyeHeight = this.dimensions.eyeHeight();
      }

      if (neobridge$bus().hasListeners(EntityEvent.EntityConstructing.class)) {
         neobridge$bus().post(new EntityEvent.EntityConstructing(this.neobridge$self()));
      }
   }

   @ModifyExpressionValue(
      method = "refreshDimensions",
      at = @At(
         value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getDimensions(Lnet/minecraft/world/entity/Pose;)Lnet/minecraft/world/entity/EntityDimensions;"
      )
   )
   private EntityDimensions neobridge$resize(EntityDimensions size) {
      return neobridge$bus().hasListeners(EntityEvent.Size.class)
         ? neobridge$bus().post(new EntityEvent.Size(this.neobridge$self(), this.neobridge$self().getPose(), this.dimensions, size)).getNewSize()
         : size;
   }

   /** Drops capturados (LivingDropsEvent): o item entra na colecao em vez de ir para o mundo. */
   @Inject(method = "spawnAtLocation(Lnet/minecraft/world/item/ItemStack;F)Lnet/minecraft/world/entity/item/ItemEntity;", at = @At("HEAD"), cancellable = true)
   private void neobridge$captureDrop(ItemStack stack, float offsetY, CallbackInfoReturnable<ItemEntity> cir) {
      Collection<ItemEntity> captured = ((IEntityExtension)this).captureDrops();
      if (captured != null && !stack.isEmpty() && !this.neobridge$self().level().isClientSide) {
         Entity self = this.neobridge$self();
         ItemEntity item = new ItemEntity(self.level(), self.getX(), self.getY() + offsetY, self.getZ(), stack);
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

   @Inject(method = "isInvulnerableTo", at = @At("RETURN"), cancellable = true)
   private void neobridge$invulnerable(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
      if (neobridge$bus().hasListeners(EntityInvulnerabilityCheckEvent.class)) {
         cir.setReturnValue(neobridge$bus().post(new EntityInvulnerabilityCheckEvent(this.neobridge$self(), source, cir.getReturnValueZ())).isInvulnerable());
      }
   }
}
